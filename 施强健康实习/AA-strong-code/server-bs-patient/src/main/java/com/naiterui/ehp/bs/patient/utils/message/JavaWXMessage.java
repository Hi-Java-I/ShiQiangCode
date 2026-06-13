package com.naiterui.ehp.bs.patient.utils.message;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.SessionFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.bo.notice.*;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.constants.RecommendTypeEnum;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.patient.service.statistics.IPatientClientStatisticsService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.MqSendUtil;
import com.naiterui.ehp.bs.patient.vo.dto.MedicationRecomDTO;
import com.naiterui.ehp.bs.wechat.config.WeChatConfig;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * @author gaoliangliang
 * @date 2019-06-24 11:24
 * @since 1.0.0
 */
@Service
public class JavaWXMessage implements MessageTemplate {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaWXMessage.class);

    private final ITemplateNoticeService templateNoticeService;
    private final IPatientService patientService;
    private final WeChatConfig weChatConfig;
    private final ICustomMsgApiService customMsgApiService;
    private final WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;

    private static final int order = 1;
    private static final int cureOrder = 2;


    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private MqSendUtil mqSendUtil;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private SessionFacade sessionFacade;

    @Autowired
    private IPatientClientStatisticsService patientClientStatisticsService;

    @Value("${new.income.version:false}")
    private Boolean newVersion;

    public JavaWXMessage(ITemplateNoticeService templateNoticeService, IPatientService patientService, WeChatConfig weChatConfig, ICustomMsgApiService customMsgApiService, WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl) {
        this.templateNoticeService = templateNoticeService;
        this.patientService = patientService;
        this.weChatConfig = weChatConfig;
        this.customMsgApiService = customMsgApiService;
        this.webAuthorizeApiServiceImpl = webAuthorizeApiServiceImpl;
    }

    @Override
    public Integer send(String json, Integer templateId) {
        LOGGER.info("send 参数:{}, templateId:{}",json,templateId);
        int status = ExceptionCodes.SUCCESS;
        JSONObject jsonObject = JSONObject.parseObject(json);
        Long patientId = jsonObject.getLong("patientId");
        Long doctorId = 0L;
        Patient patient = patientService.getPatient(patientId);
        if (patient == null) {
            return status;
        }
        //当前时间精确到分
        DateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_TIME);
        String time = dateFormat.format(new Date());
        String appId = ConfigKeyUtil.getString("wachat.miniprogram.path.appid");


        MedicationRecomDTO medicationRecomDTO = new MedicationRecomDTO();
        Doctor doctor = new Doctor();

        if (jsonObject.get("doctorId") != null) {
            doctor = doctorDao.getDoctorById(jsonObject.getLong("doctorId"));
        }
        if (jsonObject.get("recommendId") != null) {
            medicationRecomDTO = recomFeginClient.getRecomInfo(jsonObject.getLong("recommendId"), RecommendTypeEnum.RECOM.getValue());
            medicationRecomDTO.setRecomId(jsonObject.getLong("recommendId"));
        } else if (jsonObject.get("prescriptionId") != null) {
            medicationRecomDTO = recomFeginClient.getRecomInfo(jsonObject.getLong("prescriptionId"), RecommendTypeEnum.HEALTH.getValue());
            medicationRecomDTO.setRecomId(jsonObject.getLong("prescriptionId"));
        } else if (jsonObject.get("orderSn") != null) {
            medicationRecomDTO.setPrice(jsonObject.getString("price"));
            medicationRecomDTO.setOrderId(Long.valueOf(jsonObject.getString("id")));
            medicationRecomDTO.setOrderSn(StringUtils.isNotBlank(jsonObject.getString("orderSn")) ? jsonObject.getString("orderSn") : null);
        } else if (jsonObject.get("reserveDate") != null && jsonObject.get("reserveId") != null) {
            String reserveDate = jsonObject.get("reserveDate").toString();
            String doctorName = jsonObject.get("doctorName").toString();
            String reserveId = jsonObject.get("reserveId").toString();
            medicationRecomDTO.setReserveDate(reserveDate);
            medicationRecomDTO.setDoctorName(doctorName);
            medicationRecomDTO.setReserveId(reserveId);
        } else if (jsonObject.get("parentInstanceSn") != null) {
            String parentInstanceSn = jsonObject.getString("parentInstanceSn");
            medicationRecomDTO = recomFeginClient.getUnitePrescriptionDetail(parentInstanceSn);
            medicationRecomDTO.setParentInstanceSn(parentInstanceSn);
        } else if (jsonObject.get("projectId") != null && jsonObject.get("orgId") != null) {
            medicationRecomDTO.setProjectId(jsonObject.get("projectId").toString());
            medicationRecomDTO.setOrgId(jsonObject.get("orgId").toString());
        }

        //查询患者是否有关注公众号
        Integer code = patientDao.getSubscribe(patient.getUcUserId());
        if (code == 0) {
            LOGGER.info("调用用户中心获取小程序openId 参数: patientUserId:{}", patient.getUcUserId());
            Result<String> miniProgramOpenIdResult = sessionFacade.getSessionValueById(AccountTypeEnum.PATIENT.getValue(), SessionConstants.CURRENT_OPEN_ID, patient.getUcUserId());
            String openId = miniProgramOpenIdResult.getData();
            LOGGER.info("调用消息中心发送订阅消息，患者：{}，openId:{}，模板类型：{}", patient.getUcUserId(), openId, templateId);
            String parentInstanceSn = jsonObject.getString("parentInstanceSn");
            if (StringUtils.isNotEmpty(parentInstanceSn) && newVersion) {
                MedicationRecomDTO unitePrescriptionDetail = recomFeginClient.getUnitePrescriptionDetail(parentInstanceSn);
                medicationRecomDTO.setParentInstanceSn(parentInstanceSn);
                medicationRecomDTO.setNewPrice(unitePrescriptionDetail.getPrice());
            }
            //没有关注公众号，发送小程序订阅消息
            mqSendUtil.sendSubscribeMessage(templateId, miniProgramOpenIdResult.getData(), doctor, medicationRecomDTO);
            return status;
        }

        switch (templateId) {
            case MessageConstant.TEMPLATEID_DRUGREMIND:
                DrugRemind drugRemind = new DrugRemind(
                        patient.getOpenId(),
                        jsonObject.getString("drugName"));
                drugRemind.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.DRUG_REMIND.encodeWxParamStr(jsonObject.getString("recomId"))));
                LOGGER.info("用药设置模板推送，params={}", json);
//                templateNoticeService.notice(patient.getAgencyId(), drugRemind);
                //跳转路径暂时固定
                templateNoticeService.miniTemplate(patient.getAgencyId(), drugRemind, appId,"/pages/pharmacy/pharmacy-list?fromWechat=1");
                LOGGER.info("用药设置模板推送结束");
                break;
            case MessageConstant.TEMPLATEID_REVISIT:
                Revisit revisit = new Revisit(
                        patient.getOpenId(),
                        jsonObject.getString("doctorName"));
                revisit.setOpenId(patient.getOpenId());
                revisit.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.REVISIT_LIST.encodeWxParamStr(System.currentTimeMillis() + jsonObject.getString("doctorId"))));
                LOGGER.info("随访提醒模板推送，params={}", json);
                templateNoticeService.notice(patient.getAgencyId(), revisit);
                LOGGER.info("随访提醒模板推送结束");
                break;
            case MessageConstant.TEMPLATEID_ALARMCLOCK:
                AlarmClock alarmClock = new AlarmClock(
                        patient.getOpenId(),
                        jsonObject.getString("doctorName"));
                alarmClock.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.DRUG_REMIND.encodeWxParamStr(jsonObject.getString("recomId"))));
                LOGGER.info("用药闹钟模板推送，params={}", json);
//                templateNoticeService.notice(patient.getAgencyId(), alarmClock);
                templateNoticeService.miniTemplate(patient.getAgencyId(), alarmClock, appId,"/pages/pharmacy/pharmacy-list?fromWechat=1");
                LOGGER.info("用药闹钟模板推送结束");
                break;
            case MessageConstant.TEMPLATEID_ALARMCLOCK_CONFIG:
                LOGGER.info("用药闹钟保存客服消息推送，params={}", json);
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(),
                        jsonObject.getString("message"));
                LOGGER.info("用药闹钟保存客服消息推送结束");
                break;
            case MessageConstant.RECOMMEND_NOT_ORDER:
                LOGGER.info("推荐未购买提醒，params={}", json);
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), jsonObject.getString("recomContent") + "\n----------\n" +
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                                ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(jsonObject.getString("recomId")), "【查看处方】"));
                LOGGER.info("推荐未购买提醒结束");
                break;
            case MessageConstant.SESSION_FINISH:
                LOGGER.info("会话结束提醒，params={}", json);
                // 是否添加医生详情链接
                doctorId = jsonObject.getLong("doctorId");
                //结束回话，清除患者免责协议缓存
                RedisUtil.hashOps().hdel(CommonConstant.CONSULT_DISCLAIMER_ACTIVE, patientId + "_" + doctorId);
                String content = jsonObject.getString("content") + (doctorId == null ? "" : "\n----------\n" +
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                                ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.DOCTOR_DETAIL.encodeWxParamStr(doctorId.toString()), "医生信息"));
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), content);
                LOGGER.info("会话结束提醒结束");
                break;
            case MessageConstant.TEMPLATEID_RCOM_INVALID:
                RecomInvalidMsg recomInvalidMsg = RecomInvalidMsg.builder()
                        .serialNumber(jsonObject.getString("serialNumber"))
                        .price(jsonObject.getString("price"))
                        .remark(jsonObject.getString("remark"))
                        .doctorName(jsonObject.getString("doctorName"))
                        .build();
                recomInvalidMsg.setOpenId(patient.getOpenId());
                recomInvalidMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(jsonObject.getString("recomId"))));
                LOGGER.info("处方作废提醒模板推送，params={}", json);
                templateNoticeService.notice(patient.getAgencyId(), recomInvalidMsg);
                LOGGER.info("处方作废提醒结束");
                break;
            case MessageConstant.TEMPLATEID_RECOM_EXPIRY_NOTICE:
                RecomExpiryMsg recomExpiryMsg = RecomExpiryMsg.builder()
                    .patientName(Optional.ofNullable(patient.getName()).orElse("患者"+patient.getUcUserId()))
                    .build();
                recomExpiryMsg.setOpenId(patient.getOpenId());
                recomExpiryMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(jsonObject.getString("recomId"))));
                LOGGER.info("处方23小时未购即将失效通知提醒，params={}", json);
//                templateNoticeService.notice(patient.getAgencyId(), recomExpiryMsg);
                String casePagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");
                String parentInstanceSn = jsonObject.getString("parentInstanceSn");
                String recommendId = jsonObject.getString("recommendId");
                String preParam = "&prescriptionSn=" + parentInstanceSn;
                if (StrUtil.isEmpty(parentInstanceSn)) {
                    casePagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.prescriptionDetailPath");
                    preParam = "&recommendId=" + recommendId;
                }
                doctorId = jsonObject.getLong("doctorId");
                String casePath =  casePagePath +"&doctorId="+ doctorId + preParam;
                templateNoticeService.miniTemplate(patient.getAgencyId(), recomExpiryMsg, appId, casePath);
                LOGGER.info("处方23小时未购即将失效通知提醒结束");
                break;
            case MessageConstant.ORDER_DELIVERY:
                OrderDelivery orderDelivery = OrderDelivery.builder()
                        .id(jsonObject.getString("id"))
                        .orderSn(jsonObject.getString("orderSn"))
                        .deliveryId(jsonObject.getString("deliveryId"))
                        .logisticseCompany(jsonObject.getString("logisticseCompany"))
                        .userName(jsonObject.getString("userName"))
                        .time(time)
                        .build();
                orderDelivery.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.ORDER_DETAIL.encodeWxParamStr(jsonObject.getString("id"))));
                orderDelivery.setOpenId(patient.getOpenId());
                LOGGER.info("订单发货提醒，params={}", json);
                //templateNoticeService.notice(patient.getAgencyId(), orderDelivery);
                String orderPath = ConfigKeyUtil.getString("wachat.miniprogram.path.orderPath");
                String orderId = StringUtils.isNotBlank(jsonObject.getString("orderSn"))?jsonObject.getString("orderSn"):jsonObject.getString("id");
                String caseAllPath =  orderPath +"&orderId="+ orderId;
                templateNoticeService.miniTemplate(patient.getAgencyId(), orderDelivery, appId, caseAllPath);
                break;
            case MessageConstant.ORDER_NO_BUY:
                OrderNoBuy orderNoBuy = OrderNoBuy.builder()
                        .id(jsonObject.getString("id"))
                        .orderSn(jsonObject.getString("orderSn"))
                        .time(time)
                        .build();
                orderNoBuy.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.ORDER_DETAIL.encodeWxParamStr(jsonObject.getString("id"))));
                LOGGER.info("订单未购提醒，params={}", json);
                orderNoBuy.setOpenId(patient.getOpenId());
                // templateNoticeService.notice(patient.getAgencyId(), orderNoBuy);
                String orderNoBuyPath = ConfigKeyUtil.getString("wachat.miniprogram.path.orderPath");
                String orderNoBuyId =   StringUtils.isNotBlank(jsonObject.getString("orderSn"))?jsonObject.getString("orderSn"):jsonObject.getString("id");
                String caseNoBugAllPath =  orderNoBuyPath +"&orderId="+ orderNoBuyId;
                templateNoticeService.miniTemplate(patient.getAgencyId(), orderNoBuy, appId, caseNoBugAllPath);
                break;
            case MessageConstant.DOCTOR_DETAIL:
                DoctorDetail doctorDetail = DoctorDetail.builder()
                        .patientId(jsonObject.getString("patientId"))
                        .doctorId(jsonObject.getString("doctorId"))
                        .time(time)
                        .hospitalName(jsonObject.getString("hospitalName"))
                        .userName(jsonObject.getString("userName"))
                        .build();
                doctorDetail.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.DOCTOR_DETAIL.encodeWxParamStr(jsonObject.getString("doctorId"))));
                LOGGER.info("医生信息修改提醒，params={}", json);
                doctorDetail.setOpenId(patient.getOpenId());;
                //templateNoticeService.notice(patient.getAgencyId(), doctorDetail);
                String myDoctorPath = ConfigKeyUtil.getString("wachat.miniprogram.path.myDoctorPath");
                doctorId = jsonObject.getLong("doctorId");
                String myDoctorAllPath =  myDoctorPath +"&doctorId="+ doctorId+"&agencyId="+patient.getAgencyId()
                        +"&doctorUserId="+jsonObject.getString("doctorUserId");
                LOGGER.info("医生信息修改跳转小程序，params={}", myDoctorAllPath);
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorDetail, appId, myDoctorAllPath);
                break;
            case MessageConstant.TEMPLATEID_RESERVE_SUCCESS:
                LOGGER.info(json);
                ReserveSuccessMsg reserveSuccessMsg = ReserveSuccessMsg.builder()
                        .reserveId(jsonObject.getString("reserveId"))
                        .mobile(jsonObject.getString("mobile"))
                        .reserveDate(jsonObject.getString("reserveDate"))
                        .reserveStatus(jsonObject.getString("reserveStatus"))
                        .build();
                reserveSuccessMsg.setOpenId(patient.getOpenId());
                //todo 现在暂时无跳转路径
              /*  reserveSuccessMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(jsonObject.getString("recomId"))));*/
                LOGGER.info("服务包功能检查预约预约成功，params={}", json);
                templateNoticeService.notice(patient.getAgencyId(), reserveSuccessMsg);
                LOGGER.info("服务包功能检查预约预约成功通知结束");
                break;
            case MessageConstant.ORDER_OTHERS_PAYMENT_SUCCESS:
                LOGGER.info("他人代付模板消息参数：{}",json);
                String path;
                OthersPaymentSuccessMsg paymentSuccessMsg = OthersPaymentSuccessMsg.builder()
                        .payUserName(jsonObject.getString("payUserName"))
                        .amount(jsonObject.getString("amount") + "元")
                        .payTime(jsonObject.getString("payTime"))
                        .build();
                paymentSuccessMsg.setOpenId(patient.getOpenId());
                // 订单类型 1-商品订单 2-问诊订单
                String orderType = jsonObject.getString("orderType");
                if (Integer.valueOf(orderType) == order){
                    paymentSuccessMsg.setServiceType("商品订单");
                     path = ConfigKeyUtil.getString("wachat.miniprogram.path.orderListPath");
                }else {
                    paymentSuccessMsg.setServiceType("问诊订单");
                    path = ConfigKeyUtil.getString("wachat.miniprogram.path.cure");
                }
                templateNoticeService.miniTemplate(patient.getAgencyId(), paymentSuccessMsg, appId, path);
                break;
            case MessageConstant.APPOINTMENT_CANCELLATION:
                LOGGER.info("取消预约模板消息参数：{}",json);
                //拼接预约单详情页面
                String reservePath = ConfigKeyUtil.getString("wachat.miniprogram.path.reservePath");
                reservePath = reservePath + "&reserveId=" + medicationRecomDTO.getReserveId();
                AppointmentCancellationMsg appointmentCancellationMsg = AppointmentCancellationMsg.builder()
                        .doctorName(jsonObject.getString("doctorName"))
                        .reserveDate(jsonObject.getString("reserveDate"))
                        .cancelReason(jsonObject.getString("cancelReason"))
                        .build();
                appointmentCancellationMsg.setOpenId(patient.getOpenId());
                templateNoticeService.miniTemplate(patient.getAgencyId(), appointmentCancellationMsg, appId, reservePath);
                break;

            case MessageConstant.CHECKLIST:
                LOGGER.info("检查单参数：{}",json);
                String checkPath = ConfigKeyUtil.getString("wachat.miniprogram.path.checklist");
                String checkPathAll =  checkPath +"&checklistId="+jsonObject.getString("checklistId")+"&groupId="+jsonObject.getString("groupId");
                ChecklistMsg checklistMsg = ChecklistMsg.builder()
                        .doctorName(jsonObject.getString("doctorName"))
                        .checklistId(Long.valueOf(jsonObject.getString("checklistId")))
                        .build();
                checklistMsg.setOpenId(patient.getOpenId());
                templateNoticeService.miniTemplate(patient.getAgencyId(), checklistMsg, appId, checkPathAll);
                break;

            case MessageConstant.ORDER_POSTSALE:
                OrderPostsale orderPostsale = OrderPostsale.builder()
                        .orderSn(jsonObject.getString("orderSn"))
                        .salesSn(jsonObject.getString("salesSn"))
                        .salesStatusStr(jsonObject.getString("salesStatusStr"))
                        .salesTime(time)
                        .build();
                orderPostsale.setOpenId(patient.getOpenId());
                LOGGER.info("售后通知提醒，params={}", json);
                String orderPostsalePath = ConfigKeyUtil.getString("wachat.miniprogram.path.orderPostsalePath");
                String orderPostaleSn = jsonObject.getString("orderSn");
                String caseOrderPostsaleAllPath =  orderPostsalePath +"&orderSn="+ orderPostaleSn;
                templateNoticeService.miniTemplate(patient.getAgencyId(), orderPostsale, appId, caseOrderPostsaleAllPath);
                break;
            case MessageConstant.ORDER_REFUND:
                OrderRefund orderRefund = OrderRefund.builder()
                        .orderSn(jsonObject.getString("orderSn"))
                        .refundPrice(jsonObject.getString("refundPrice"))
                        .refundTime(time)
                        .build();
                orderRefund.setOpenId(patient.getOpenId());
                LOGGER.info("退款到账提醒，params={}", json);
                String orderRefundPath = ConfigKeyUtil.getString("wachat.miniprogram.path.orderPostsalePath");
                String orderRefundSn = jsonObject.getString("orderSn");
                String caseOrderRefundAllPath =  orderRefundPath +"&orderSn="+ orderRefundSn;
                templateNoticeService.miniTemplate(patient.getAgencyId(), orderRefund, appId, caseOrderRefundAllPath);
                break;
            case MessageConstant.RESERVE_NOTICE:
                ReserveNotice reserveNotice = new ReserveNotice();
                reserveNotice.setOpenId(patient.getOpenId());
                reserveNotice.setContent(jsonObject.getString("content"));
                reserveNotice.setReserveDate(jsonObject.getString("reserveDate"));
                reserveNotice.setDoctorName(jsonObject.getString("doctorName"));
                reserveNotice.setTargetPage(jsonObject.getString("targetPage"));
                templateNoticeService.miniTemplate(patient.getAgencyId(), reserveNotice, appId, reserveNotice.getTargetPage());
                break;
            case MessageConstant.RESERVATION_CANCELLATION:
                ReservationCancellation reservationCancellation = new ReservationCancellation();
                reservationCancellation.setOpenId(patient.getOpenId());
                reservationCancellation.setContent(jsonObject.getString("content"));
                if (AgencyIdEnum.TONG_LU.getCode().equals(patient.getAgencyId())) {
                    reservationCancellation.setReserveDate(jsonObject.getString("reserveDate"));
                } else {
                    reservationCancellation.setReserveDate(jsonObject.getString("currentDate"));
                }
                reservationCancellation.setTargetPage(jsonObject.getString("targetPage"));
                templateNoticeService.miniTemplate(patient.getAgencyId(), reservationCancellation, appId, reservationCancellation.getTargetPage());
                break;
            case MessageConstant.APPLICATION_RESULT:
                ApplicationResult applicationResult = new ApplicationResult();
                applicationResult.setOpenId(patient.getOpenId());
                applicationResult.setContent(jsonObject.getString("content"));
                applicationResult.setReserveDate(jsonObject.getString("currentDate"));
                applicationResult.setTargetPage(jsonObject.getString("targetPage"));
                templateNoticeService.miniTemplate(patient.getAgencyId(), applicationResult, appId, applicationResult.getTargetPage());
                break;
            case MessageConstant.RESERVATION_SUCCESSFUL:
                ReservationSuccessful reservationSuccessful = new ReservationSuccessful();
                reservationSuccessful.setOpenId(patient.getOpenId());
                reservationSuccessful.setContent(jsonObject.getString("content"));
                reservationSuccessful.setReserveDate(jsonObject.getString("reserveDate"));
                reservationSuccessful.setReserveId(jsonObject.getString("reserveId"));
                reservationSuccessful.setTargetPage(jsonObject.getString("targetPage"));
                templateNoticeService.miniTemplate(patient.getAgencyId(), reservationSuccessful, appId, reservationSuccessful.getTargetPage());
                break;
            case MessageConstant.FOLLOW_UP_REMINDER:
                FollowUpReminder followUpReminder = new FollowUpReminder();
                followUpReminder.setOpenId(patient.getOpenId());
                followUpReminder.setContent(jsonObject.getString("reserveDate"));
                followUpReminder.setDoctorName(jsonObject.getString("doctorName"));
                followUpReminder.setTargetPage(jsonObject.getString("targetPage"));
                LOGGER.info("复诊提醒公众号消息，params={}", JSONUtil.toJsonStr(followUpReminder));
                templateNoticeService.miniTemplate(patient.getAgencyId(), followUpReminder, appId, followUpReminder.getTargetPage());
                break;
            case MessageConstant.SCALE_NOT_FILL_REMINDER:
                ScaleNotFillReminder scaleNotFillReminder = new ScaleNotFillReminder();
                scaleNotFillReminder.setOpenId(patient.getOpenId());
                scaleNotFillReminder.setDoctorName(jsonObject.getString("doctorName"));
                scaleNotFillReminder.setTargetPage(jsonObject.getString("targetPage"));
                scaleNotFillReminder.setContent(jsonObject.getString("content"));
                LOGGER.info("量表未填提醒消息,params={}", JSONUtil.toJsonStr(scaleNotFillReminder));
                templateNoticeService.miniTemplate(patient.getAgencyId(), scaleNotFillReminder, appId, scaleNotFillReminder.getTargetPage());
                break;
            default:
                break;
        }
        return status;
    }



    @Override
    public Integer sendTemplateMessage(String json, Integer msgType) {

        LOGGER.info("sendTemplateMessage： json:{}, msgType:{}", json, msgType);

        int status = ExceptionCodes.SUCCESS;
        JSONObject jsonObject = JSONObject.parseObject(json);
        Long patientId = jsonObject.getLong("patientId");

        String doctorName = jsonObject.getString("doctorName");

        String patientName = jsonObject.getString("patientName");
        String department = jsonObject.getString("department");
        String recomTimeStr = jsonObject.getString("recomTime");
        String recomTime = DateUtil.formatDate(new Date(), DateUtil.DATE_TIME);
        if (StringUtils.isNotEmpty(recomTimeStr)){
            Long aLong = Long.valueOf(recomTimeStr);
            recomTime = DateUtil.formatDate(new Date(aLong), DateUtil.DATE_TIME);
        }
        String hospital = jsonObject.getString("hospital");
        String doctorId = jsonObject.getString("doctorId");

        Doctor doctor = new Doctor();
        if (Objects.nonNull(doctorId)) {
            doctor = doctorDao.getDoctorById(Long.valueOf(doctorId));
        }

        String formSendId = jsonObject.getString("formSendId");
        String formRecordId = jsonObject.getString("formRecordId");
        Integer sendType = jsonObject.getInteger("sendType");

        Patient patient = patientService.getPatient(patientId);
        if (patient == null) {
            return status;
        }

        String openId = patient.getOpenId();

        String appId = ConfigKeyUtil.getString("wachat.miniprogram.path.appid");
        String index = ConfigKeyUtil.getString("wachat.miniprogram.path.indexPath");

        switch (msgType) {
            case OfflineMessageConstant.COMMON:
            case OfflineMessageConstant.ILLNESS_CONSULTING:
                OutlineMsg outlineMsg = OutlineMsg.builder()
                        .patientName(patientName)
                        .doctorName(doctorName)
                        .hospitalName(hospital)
                        .consultMsg(doctorName + "医生给您发送了一条消息，点击可查看并回复")
                        .build();
                String fromType = jsonObject.getString("fromType");
                String consultMsg = jsonObject.getString("consultMsg");
                if (Integer.valueOf(fromType).equals(UserTypeEnum.ASSISTANT.getValue())
                        || Integer.valueOf(fromType).equals(UserTypeEnum.DOCTOR_ASSISTANT.getValue())){
                    outlineMsg.setConsultMsg(consultMsg);
                }
                outlineMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), outlineMsg, appId, index);
                break;
            case OfflineMessageConstant.ONLINE_EMR:
                CaseInfoMsg caseInfoMsg = CaseInfoMsg.builder().build();
                caseInfoMsg.setDoctorName(doctorName);
                caseInfoMsg.setOpenId(openId);

                //拼接病历跳转页参数
                String casePagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.caseDetailPath");

                String caseId = jsonObject.getString("medicalRecordId");
                String casePath =  casePagePath +"&id="+ caseId;

                templateNoticeService.miniTemplate(patient.getAgencyId(), caseInfoMsg, appId, casePath);
                break;
            case OfflineMessageConstant.CHINESE_RECOMMEND:
            case OfflineMessageConstant.WESTERN_RECOMMEND:

                //拼接处方跳转页参数
                String prescriptionPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.prescriptionDetailPath");

                String recommendId = jsonObject.getString("recommendId");
                String prescriptionPath = prescriptionPagePath +"&recommendId="+ Long.valueOf(recommendId) +"&doctorId="+ doctorId;

                RecomInfoMsg recomInfoMsg = RecomInfoMsg.builder()
                        .patientName(patientName)
                        .department(department)
                        .hospital(hospital)
                        .recomTime(recomTime).build();
                recomInfoMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), recomInfoMsg, appId, prescriptionPath);
                break;
            case OfflineMessageConstant.HEALTH_RECOMMEND:
                //拼接健康辅助方跳转页参数
                String healthId = jsonObject.getString("healthId");
                String healthPrescriptionSn = jsonObject.getString("parentInstanceSn");
                String healthPath;
                if (StrUtil.isNotBlank(healthPrescriptionSn)) {
                    String healthPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newHealthDetailPath");
                    healthPath = healthPagePath + "&prescriptionSn=" + healthPrescriptionSn;
                } else {
                    String healthPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.healthDetailPath");
                    healthPath = healthPagePath + "&id=" + healthId + "&doctorId=" + doctorId;
                }
                RecomInfoMsg healthInfoMsg = RecomInfoMsg.builder()
                        .patientName(patientName)
                        .department(department)
                        .hospital(hospital)
                        .recomTime(recomTime).build();
                healthInfoMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), healthInfoMsg, appId, healthPath);
                break;

            case OfflineMessageConstant.REMAIN_RECOMMEND_FAILED:
                String processStatus = jsonObject.getString("processStatus");
                String processTime = jsonObject.getString("processTime");
                String processRemark = jsonObject.getString("processRemark");
                RequireReplyMsg requireReplyMsg = RequireReplyMsg.builder()
                        .doctorName(doctorName)
                        .processStaus(processStatus)
                        .processTime(processTime)
                        .processRemark(processRemark).build();
                requireReplyMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), requireReplyMsg, appId, index);
                break;
            case OfflineMessageConstant.DOCTOR_SURVEY:
            case OfflineMessageConstant.HEALTH_ASSISTANT_SURVEY:
            case OfflineMessageConstant.DOCTOR_ASSISTANT_SURVEY:
                String surveyPath =null;
                String survey = null;
                if (sendType == 4) {
                    surveyPath = ConfigKeyUtil.getString("wachat.miniprogram.path.newsurveyPath");
                    survey = surveyPath + "&surveyId=" + formRecordId + "&resultId=" + formSendId;
                }else {
                    surveyPath = ConfigKeyUtil.getString("wachat.miniprogram.path.surveyPath");
                    survey = surveyPath + "&formSendId=" + formSendId  + "&formRecordId="+ formRecordId;
                }
//                Revisit revisit = new Revisit(openId, doctorName);
                SurveyMessage revisit = new SurveyMessage(openId, doctorName);
                templateNoticeService.miniTemplate(patient.getAgencyId(), revisit, appId, survey);
                break;
            case OfflineMessageConstant.DOCTOR_GUIDANCE:
                String content = jsonObject.getString("content");
                String guidePath = ConfigKeyUtil.getString("wachat.miniprogram.path.guidePath");
                String guide = guidePath + "&formSendId=" + formSendId  + "&formRecordId="+ formRecordId;
                GuideMessage guideMessage = GuideMessage.builder()
                        .doctorName(doctorName)
                        .content(content)
                        .build();
                guideMessage.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), guideMessage, appId, guide);
                break;
            case OfflineMessageConstant.PAYMENT_NOTICE:
                String consultId = jsonObject.getString("consultId");
                String price = jsonObject.getString("price");
                String paymentNoticePath = ConfigKeyUtil.getString("wachat.miniprogram.path.paymentNotice");
                String paymentNotice = paymentNoticePath + "&consultId=" + consultId;

                UnPaidMsg unPaidMsg = UnPaidMsg.builder()
                        .doctorName(doctorName)
                        .consultPrice(price)
                        .build();
                unPaidMsg.setOpenId(openId);

                templateNoticeService.miniTemplate(patient.getAgencyId(), unPaidMsg, appId, paymentNotice);
                break;
            case OfflineMessageConstant.RECOMMEND_INVALID:
                String serialNumber = jsonObject.getString("serialNumber");
                String recomPrice = jsonObject.getString("price");
                String recomId = jsonObject.getString("recomId");
                String remark = jsonObject.getString("remark");
                String prescriptionSn = jsonObject.getString("prescriptionSn");

                //拼接处方跳转页参数,这里的serialNumber是父处方编号
                String recomPath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");
                String prescription = recomPath + "&prescriptionSn=" + serialNumber;

                // FIXME 这里的recomPrice和remark业务中没有传过来，这里为空会导致后面的校验过不去，但是模板消息内容展示的是退费金额，处方没购买展示退费金额也不太对劲，另外这个模板好像也不支持自定义消息内容，暂时无法处理
                RecomInvalidMsg recomInvalidMsg = RecomInvalidMsg.builder()
                        .serialNumber(serialNumber)
                        .price(recomPrice)
                        .doctorName(doctorName)
                        .remark(remark)
                        .build();
                recomInvalidMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), recomInvalidMsg, appId, prescription);
                break;

            case OfflineMessageConstant.PATIENT_START_CONSULT_1H_NOT_PAY:
                OutlineMsg patientStartConsultNoPay = buildOutlineMsg(patientName, doctorName, hospital, openId);
                patientStartConsultNoPay.setConsultMsg("您有一笔待支付图文问诊，请及时支付哦~");
                templateNoticeService.miniTemplate(patient.getAgencyId(), patientStartConsultNoPay, appId, index);
                break;

            case OfflineMessageConstant.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY:
                OutlineMsg patientStartConsultTimeoutNoPay = buildOutlineMsg(patientName, doctorName, hospital, openId);
                patientStartConsultTimeoutNoPay.setConsultMsg("您的待支付图文问诊订单已失效~");
                templateNoticeService.miniTemplate(patient.getAgencyId(), patientStartConsultTimeoutNoPay, appId, index);
                break;

            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT_TIMEOUT:
            case OfflineMessageConstant.DOCTOR_REJECT_CONSULT:
                OutlineMsg doctorAcceptConsultTimeout = buildOutlineMsg(patientName, doctorName, hospital, openId);
                doctorAcceptConsultTimeout.setConsultMsg("您购买的"+doctorName+"医生的图文问诊由于医生未接诊，问诊费将会退还至您账户。");
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAcceptConsultTimeout, appId, index);
                break;

            case OfflineMessageConstant.DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT:
            case OfflineMessageConstant.DOCTOR_REJECT_FREE_CONSULT:
                OutlineMsg doctorAcceptFreeConsultTimeout = buildOutlineMsg(patientName, doctorName, hospital, openId);
                doctorAcceptFreeConsultTimeout.setConsultMsg("您向"+doctorName+"医生发起的图文问诊由于医生未接诊，本次问诊已结束。");
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAcceptFreeConsultTimeout, appId, index);
                break;

            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT:
                OutlineMsg doctorAcceptConsult = buildOutlineMsg(patientName, doctorName, hospital, openId);
                doctorAcceptConsult.setConsultMsg(doctorName+"医生已接诊，请前往施强健康平台向医生描述您的病情吧~");
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAcceptConsult, appId, index);
                break;

            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY:
                OutlineMsg doctorAcceptConsultBuyNotReply = buildOutlineMsg(patientName, doctorName, hospital, openId);
                doctorAcceptConsultBuyNotReply.setConsultMsg("您购买的"+doctorName+"医生的图文问诊服务由于医生24小时未回复，本次问诊已结束，问诊费将会退还至您账户。如需问诊，您可再次选择合适的医生，谢谢~");
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAcceptConsultBuyNotReply, appId, index);
                break;

            case OfflineMessageConstant.DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY:
                OutlineMsg doctorAcceptFreeConsultBuyNotReply = buildOutlineMsg(patientName, doctorName, hospital, openId);
                doctorAcceptFreeConsultBuyNotReply.setConsultMsg("您发起的免费问诊，由于医生未回复，问诊已结束");
                templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAcceptFreeConsultBuyNotReply, appId, index);
                break;

            case OfflineMessageConstant.CONSULT_END:
                OutlineMsg consultEnd = buildOutlineMsg(patientName, doctorName, hospital, openId);
                consultEnd.setConsultMsg("您向"+doctorName+"医生发起的问诊已经完成，感谢您的问诊~");
                templateNoticeService.miniTemplate(patient.getAgencyId(), consultEnd, appId, index);
                break;

            case OfflineMessageConstant.RE_CONSULT_REMIND_TO_PATIENT:
                ReConsultRemindSurveyMsg reConsultRemindSurveyMsg = new ReConsultRemindSurveyMsg();
                reConsultRemindSurveyMsg.setDoctorName(doctorName);
                reConsultRemindSurveyMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), reConsultRemindSurveyMsg, appId, index);
                break;
            case OfflineMessageConstant.CONSULT_REMIND_CONTENT:
                String myDoctorListPath = ConfigKeyUtil.getString("wachat.miniprogram.path.myDoctorList");

                // 获取提醒时间
                String remindTime = jsonObject.getString("remindTime");

                ConsultRemindContentMsg contentMsg = new ConsultRemindContentMsg();
                contentMsg.setDoctorName(doctorName);
                contentMsg.setRemindTime(remindTime);
                contentMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), contentMsg, appId, myDoctorListPath);
                break;

            case OfflineMessageConstant.PRESCRIPTION_INSTANCE:
                //拼接处方跳转页参数
                String unionPrescriptionPagePath = ConfigKeyUtil.getString("wachat.miniprogram.path.newPrescriptionDetailPath");

                String parentInstanceSn = jsonObject.getString("parentInstanceSn");
                String prePath = unionPrescriptionPagePath +"&prescriptionSn="+ parentInstanceSn +"&doctorId="+ doctorId;

                RecomInfoMsg preInfoMsg = RecomInfoMsg.builder()
                        .patientName(patientName)
                        .department(department)
                        .hospital(hospital)
                        .recomTime(recomTime).build();
                preInfoMsg.setOpenId(openId);
                templateNoticeService.miniTemplate(patient.getAgencyId(), preInfoMsg, appId, prePath);
                break;

//            case MessageConstant.CHECKLIST:
//                LOGGER.info("检查单参数：{}",json);
//                String checkPath = ConfigKeyUtil.getString("wachat.miniprogram.path.checklist");
//                ChecklistMsg checklistMsg = ChecklistMsg.builder()
//                        .doctorName(doctor.getName())
//                        .build();
//                checklistMsg.setOpenId(patient.getOpenId());
//                templateNoticeService.miniTemplate(patient.getAgencyId(), checklistMsg, appId, checkPath);
//                break;

            default:
                break;
        }

        // 记录患者收到离线模板消息，统计患者消息回复率和处方支付率
        patientClientStatisticsService.recordPatientReceiveWeChatOfflineTemplateMsg(patientId, msgType);

        return status;
    }

    private OutlineMsg buildOutlineMsg(String patientName,String doctorName,String hospital,String openId) {
        OutlineMsg outlineMsg = OutlineMsg.builder()
                .patientName(patientName)
                .doctorName(doctorName)
                .hospitalName(hospital)
                .build();
        outlineMsg.setOpenId(openId);
        return outlineMsg;
    }

}
