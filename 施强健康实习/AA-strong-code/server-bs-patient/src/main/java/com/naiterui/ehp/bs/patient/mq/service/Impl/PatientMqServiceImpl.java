package com.naiterui.ehp.bs.patient.mq.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.SupplementConsultRecordMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.mq.patient.PatientSynSimpleEntity;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.mq.wechat.TextDetailMessageDTO;
import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.BatchGroupIdsDTO;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.dto.PatientDoctorGroupIdDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.uaa.api.SessionFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.redis.template.IRedisBaseTemplate;
import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.domain.City;
import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.bo.notice.OfflineCase;
import com.naiterui.ehp.bs.patient.bo.notice.ReminderTemplateMsg;
import com.naiterui.ehp.bs.patient.bo.notice.ReserveDoctorAdviceRemindMsg;
import com.naiterui.ehp.bs.patient.constants.RecommendTypeEnum;
import com.naiterui.ehp.bs.patient.controller.usercenter.util.PatientUtil;
import com.naiterui.ehp.bs.patient.dao.ICityDao;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.dao.impl.DepartmentDao;
import com.naiterui.ehp.bs.patient.domain.PatientProfile;
import com.naiterui.ehp.bs.patient.enums.WechatTextMessageTypeEnum;
import com.naiterui.ehp.bs.patient.feign.AssistantFeign;
import com.naiterui.ehp.bs.patient.feign.CureFeignClient;
import com.naiterui.ehp.bs.patient.feign.DoctorAssistantFeignClient;
import com.naiterui.ehp.bs.patient.feign.EmrFeginClient;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.patient.mapper.InnerMapper;
import com.naiterui.ehp.bs.patient.mq.handler.MqMessageHandler;
import com.naiterui.ehp.bs.patient.mq.service.PatientMqService;
import com.naiterui.ehp.bs.patient.plus.ImServicePlus;
import com.naiterui.ehp.bs.patient.plus.PatientUserFeignPlus;
import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import com.naiterui.ehp.bs.patient.service.IPatientProfileService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.patient.service.backLog.BackLogBusinessStrategyFactory;
import com.naiterui.ehp.bs.patient.service.notice.NoticeRecordGenerateStrategy;
import com.naiterui.ehp.bs.patient.service.notice.NoticeRecordGenerateStrategyFactory;
import com.naiterui.ehp.bs.patient.service.message.IMessageSendService;
import com.naiterui.ehp.bs.patient.service.message.wechat.IWeChatSendMessageService;
import com.naiterui.ehp.bs.patient.service.message.wechat.cache.WeChatMessageCacheManager;
import com.naiterui.ehp.bs.patient.service.message.wechat.properties.WeChatMessageProperties;
import com.naiterui.ehp.bs.patient.service.remote.UcUserFacadePlus;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.MqSendUtil;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.message.OfflineMessageConstant;
import com.naiterui.ehp.bs.patient.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.patient.vo.dto.MedicationRecomDTO;
import com.naiterui.ehp.bs.patient.vo.message.OfflineTemplateMessage;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Service
public class PatientMqServiceImpl implements PatientMqService {

    int PATIENT_PUSH_PLATFORMID = 2;

    @Autowired
    private IMessageSendService messageSendService;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private DepartmentDao departmentDao;

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private MqSendUtil mqSendUtil;

    @Autowired
    private SessionFacade sessionFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private ImServicePlus imServicePlus;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private EmrFeginClient emrFeginClient;

    @Autowired
    private InnerMapper innerMapper;

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Resource
    AssistantFeign assistantFeign;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private CureFeignClient cureFeignClient;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private WeChatMessageCacheManager weChatMessageCacheManager;

    @Resource
    private IWeChatSendMessageService weChatSendMessageService;

    @Resource
    private PatientUserFeignPlus patientUserFeignPlus;

    @Resource
    private WeChatMessageProperties weChatMessageProperties;

    @Resource
    private BackLogBusinessStrategyFactory backLogBusinessStrategyFactory;

    @Autowired
    private NoticeRecordGenerateStrategyFactory strategyFactory;

    @Autowired
    private ITemplateNoticeService templateNoticeService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private IPatientProfileService patientProfileService;

    @Autowired
    private ICityDao cityDao;

    @Value("${healthInfo.3h-check.message:您好，我是%s医生，请在方便的时候点击完善信息，方便我们后续联系。}")
    private String healthInfo3hCheckMessage;

    @Value("${healthInfo.secondDay-check.message:您好，我是%s医生，昨天提醒的线下就诊信息看您还未完善，请点击进行填写，方便为您提供全病程的诊疗服务！}")
    private String healthInfoSecondDayCheckMessage;

    @Value(value = "${send.reserve.card.interval:-7}")
    private Integer sendReserveCardInterval;

    /**
     * 第二天10点延迟消息默认值【测试使用，计算时间为负时取此值 】
     */
    @Value(value = "${bs.patient.rocketmq.delay-seconds.health-info-secondDay-check:10800}")
    private Long healthInfoSecondDayCheckSeconds;

    /**
     * 第二天18点延迟消息默认值【测试使用，计算时间为负时取此值 】
     */
    @Value(value = "${bs.patient.rocketmq.delay-seconds.health-info-BDWorkOder-check:10800}")
    private Long healthInfoSecondDayBDWorkOderCheckSeconds;

    /**
     * 三小时建档校验延时消息触发日（第二日10点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-day.health-info-secondDay-check:1}")
    private Integer healthInfoSecondDayCheckDay;
    /**
     * 三小时建档校验延时消息触发时（第二日10点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-hour.health-info-secondDay-check:10}")
    private Integer healthInfoSecondDayCheckHour;
    /**
     * 三小时建档校验延时消息触发分（第二日10点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-minute.health-info-secondDay-check:0}")
    private Integer healthInfoSecondDayCheckMinute;


    /**
     * 第二日十点钟建档校验延时消息触发日（第二日18点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-day.health-info-BDWorkOder-check:0}")
    private Integer healthInfoSecondDayBDWorkOderCheckDay;
    /**
     * 第二日十点钟建档校验延时消息触发时（第二日18点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-hour.health-info-BDWorkOder-check:18}")
    private Integer healthInfoSecondDayBDWorkOderCheckHour;
    /**
     * 第二日十点钟建档校验延时消息触发时（第二日18点钟）
     */
    @Value(value = "${bs.patient.rocketmq.delay-minute.health-info-BDWorkOder-check:0}")
    private Integer healthInfoSecondDayBDWorkOderCheckMinute;


    @Value(value = "${bs.patient.rocketmq.topic.create-fill-health-info-work-order}")
    private String createFillHealthInfoWorkOrderTopic;

    @Value(value = "${bs.patient.rocketmq.tag.tagId_fill_health_info_work_order}")
    private String fillHealthInfoWorkOrderTag;

    @Value(value = "${rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value(value = "${bs.patient.rocketmq.tag.reserve-medical-record}")
    private String reserveMedicalRecordTag;

    @Value(value = "${healthInfo.cure.reserve.generate.medicalrecord.workorder-seconds:86400}")
    private Integer cureReserveGenerateMedicalrecordWorkorderSeconds;

    @Value(value = "${bs.patient.check.send.upLocad.flag}")
    private Boolean checkUpLoad;

    @Value("${new.income.version:false}")
    private Boolean newVersion;

    @Value("${mq.message.healthInfoDelaySeconds:10800}")
    private long healthInfoDelaySeconds;

    @Value("${send.Upload.info.switch:false}")
    private Boolean sendUpLoadInfoSwitch;

    @Value("${wechat.template.mini-program.illness.path:/pages/center/illness/my-illness?doctorId=%s&fromWechat=1}")
    private String path;

    @Value(value = "${bs.patient.expire:604800}")
    private Integer expires;

    private static final String BD_WORK_ORDER_KEY = "PATIENT:WORK:ORDER:%s_%s";

    private static final String THREE_HOUR_KEY = "PATIENT:THREE:HOUR_:%s_%s";

    private static final String SECOND_DAY_KEY = "PATIENT:SECOND:DAY:%s_%s";

    @Value(value = "${patient.profile.sameUcPatientId.switch:1}")
    private Integer useSameUcPatientIdSwitch;

    @Resource
    IPatientMybatisService patientMybatisService;

    @Override
    public void weChatMessage(WeChatMqMsg weChatMqMsg) {
        OfflineTemplateMessage messageVo = OfflineTemplateMessage.builder().build();

        Long patientUserId = weChatMqMsg.getToId();
        Long fromId = weChatMqMsg.getFromId();

        log.info("MQ消费离线消息： weChatMqMsg:{}", weChatMqMsg);

        Map<String, Object> weChatMqMsgData = weChatMqMsg.getData();

        Doctor doctor = new Doctor();
        if (Objects.equals(weChatMqMsg.getFromType(), UserTypeEnum.DOCTOR.getValue())) {
            log.info("医生消息根据fromId查询医生：fromId:{}", fromId);
            doctor = doctorDao.getDoctorUserCenter(fromId);
        }

        log.info("调用用户中心获取业务id: patientUserId:{}", patientUserId);
        Result<List<SimplePatientVO>> listResult = ucUserFacade.ucId2Patient(patientUserId);
        log.info("调用用户中心获取业务id: result  code:{}, msg:{}, data:{}", listResult.getCode(), listResult.getMsg(), listResult.getData());
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(listResult.getData());

        Long patientId = latestPatient.getPatientId();
        Patient patient = patientDao.getPatient(patientId);

        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者");
        String department = "";
        String hospital = "";
        String doctorName = "";
        if (!Objects.isNull(doctor)) {

            doctorName = doctor.getName();

            // 科室
            if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
                // 医生有科室，先从缓存查询科室信息
                DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
                if (departmentVO != null) {
                    department = departmentVO.getName();
                } else {
                    // 缓存中没有则去读库查询
                    Department departmentEntity = this.departmentDao.get(doctor.getDepartmentId());
                    if (departmentEntity != null) {
                        // 设置患者科室
                        department = departmentEntity.getName();
                    }
                }
            } else {
                department = doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment();
            }

            // 医院名称
            String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
            if (StringUtils.isEmpty(hpName)) {
                hospital = doctor.getHospitalName() == null ? "" : doctor.getHospitalName();
            } else {
                hospital = hpName;
            }
        }

        MedicationRecomDTO medicationRecomDTO = new MedicationRecomDTO();
        if (weChatMqMsgData != null) {
            if (weChatMqMsgData.get("recommandId") != null) {
                String recommendId = weChatMqMsgData.get("recommandId").toString();
                medicationRecomDTO = recomFeginClient.getRecomInfo(Long.valueOf(recommendId), RecommendTypeEnum.RECOM.getValue());
                medicationRecomDTO.setRecomId(Long.valueOf(recommendId));
            } else if (weChatMqMsgData.get("prescriptionId") != null) {
                String prescriptionId = weChatMqMsgData.get("prescriptionId").toString();
                medicationRecomDTO = recomFeginClient.getRecomInfo(Long.valueOf(prescriptionId), RecommendTypeEnum.HEALTH.getValue());
                medicationRecomDTO.setRecomId(Long.valueOf(prescriptionId));
            } else if (weChatMqMsgData.get("parentInstanceSn") != null) {
                String parentInstanceSn = StrUtil.toString(weChatMqMsgData.get("parentInstanceSn"));
                medicationRecomDTO = recomFeginClient.getUnitePrescriptionDetail(parentInstanceSn);
                medicationRecomDTO.setParentInstanceSn(parentInstanceSn);
            }
        }

        Integer msgType = weChatMqMsg.getMsgType();
        if (msgType.equals(OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT)) {
            JSONObject json = JSONObject.parseObject(weChatMqMsgData.get("ext").toString());
            doctor.setName(json.get("doctorName").toString());
        }
        if (Objects.equals(weChatMqMsg.getFromType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())) {
            doctor.setType(UserTypeEnum.DOCTOR_ASSISTANT.getValue());
        }

        log.info("调用用户中心获取小程序openId 参数: patientUserId:{}", patientUserId);
        Result<String> miniProgramOpenIdResult = sessionFacade.getSessionValueById(AccountTypeEnum.PATIENT.getValue(), SessionConstants.CURRENT_OPEN_ID, patientUserId);
        String openId = miniProgramOpenIdResult.getData();
        if (CharSequenceUtil.isEmpty(openId)) {
            openId = ucUserFacadePlus.openId(patientUserId, AccountTypeEnum.PATIENT.getValue(), PlatformTypeEnum.WECHAT_APPLET.getValue());
        }

        log.info("调用消息中心发送订阅消息，患者：{}，openId:{}，模板类型：{}", patient.getUcUserId(), openId, msgType);
        if (newVersion && Objects.nonNull(weChatMqMsg.getMsgType()) && OfflineMessageConstant.HEALTH_RECOMMEND == weChatMqMsg.getMsgType()) {
            Object parentInstanceSnObj = weChatMqMsgData.get("parentInstanceSn");
            if (Objects.nonNull(parentInstanceSnObj)) {
                String parentInstanceSn = StrUtil.toString(parentInstanceSnObj);
                MedicationRecomDTO unitePrescriptionDetail = recomFeginClient.getUnitePrescriptionDetail(parentInstanceSn);
                medicationRecomDTO.setParentInstanceSn(parentInstanceSn);
                medicationRecomDTO.setNewPrice(unitePrescriptionDetail.getPrice());
            }
        }
        //没有关注公众号，发送小程序订阅消息
        mqSendUtil.sendSubscribeMessage(msgType, openId, doctor, medicationRecomDTO);

        log.info("调用用户中心获取openId 参数: patientUserId:{}", patientUserId);
        Result<String> openIdResult = ucUserFacade.getOpenId(patientUserId, AccountTypeEnum.PATIENT.getValue(), PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_TONGLU.getValue());
        log.info("调用用户中心获取openId result: code:{}, msg:{}, data:{}", openIdResult.getCode(), openIdResult.getMsg(), openIdResult.getData());
        if (Objects.isNull(openIdResult.getData())) {
            openIdResult = ucUserFacade.getOpenId(patientUserId, AccountTypeEnum.PATIENT.getValue(), PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_HAINAN.getValue());
            log.info("调用用户中心获取openId result: code:{}, msg:{}, data:{}", openIdResult.getCode(), openIdResult.getMsg(), openIdResult.getData());
            if (Objects.isNull(openIdResult.getData())) {
                //用户openId为空，无法推送公众号消息
                log.error("调用用户中心获取openId 为空 patientUserId:{}", patientUserId);
                return;
            }
        }

        Map param = new HashMap();
        param.put("openId", openIdResult.getData());
        param.put("patientId", patientId);
        param.put("doctorName", doctorName);
        messageVo.setPlatformId(PATIENT_PUSH_PLATFORMID);

        String agencyHospital = null;
        if (patient.getAgencyId() == 1) {
            agencyHospital = "海南施强互联网医院";
        } else {
            agencyHospital = "桐庐施强互联网医院";
        }

        switch (weChatMqMsg.getMsgType()) {
            case OfflineMessageConstant.COMMON:
                if (Objects.equals(weChatMqMsg.getFromType(), UserTypeEnum.ASSISTANT.getValue())) {
                    param.put("hospital", agencyHospital);
                    param.put("doctorName", "医生助手");
                    param.put("consultMsg", "医生助手给您发送了一条消息，点击可查看并回复");
                    param.put("fromType", UserTypeEnum.ASSISTANT.getValue());
                } else if (Objects.equals(weChatMqMsg.getFromType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())) {
                    param.put("hospital", agencyHospital);
                    param.put("doctorName", "医生助手");
                    param.put("consultMsg", "医生助手给您发送了一条消息，点击可查看并回复");
                    param.put("fromType", UserTypeEnum.DOCTOR_ASSISTANT.getValue());
                } else {
                    param.put("hospital", hospital);
                    param.put("fromType", UserTypeEnum.DOCTOR.getValue());
                }
                param.put("patientName", patientName);
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.COMMON);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.ONLINE_EMR:
                param.put("medicalRecordId", weChatMqMsgData.get("medicalRecordId"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.ONLINE_EMR);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.CHINESE_RECOMMEND:
            case OfflineMessageConstant.WESTERN_RECOMMEND:
            case OfflineMessageConstant.PRESCRIPTION_INSTANCE:
                param.put("patientName", patientName);
                param.put("department", department);
                param.put("hospital", hospital);
                param.put("recomTime", new Date());
                param.put("recommendId", weChatMqMsgData.get("recommandId"));
                param.put("doctorId", doctor.getId());
                param.put("parentInstanceSn", weChatMqMsgData.get("parentInstanceSn"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(weChatMqMsg.getMsgType());
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.HEALTH_RECOMMEND:
                param.put("patientName", patientName);
                param.put("department", department);
                param.put("hospital", hospital);
                param.put("recomTime", new Date());

                Object healthId = weChatMqMsgData.get("prescriptionId");
                param.put("healthId", healthId);
                param.put("parentInstanceSn", medicationRecomDTO.getParentInstanceSn());
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.HEALTH_RECOMMEND);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.ILLNESS_CONSULTING:
                param.put("patientName", patientName);
                param.put("hospital", hospital);
                param.put("consultMsg", doctorName + "医生给您发送了一条消息，点击可查看并回复");
                param.put("fromType", UserTypeEnum.DOCTOR.getValue());
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.ILLNESS_CONSULTING);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.REMAIN_RECOMMEND_FAILED:
                //IM 错词 processStaus
                Object processStatus = weChatMqMsgData.get("processStaus");
                Object processTime = weChatMqMsgData.get("processTime");
                Object processRemark = weChatMqMsgData.get("processRemark");

                param.put("processStatus", processStatus);
                param.put("processTime", processTime);
                param.put("processRemark", processRemark);
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.REMAIN_RECOMMEND_FAILED);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.DOCTOR_SURVEY:
                if (Objects.equals(weChatMqMsg.getFromType(), UserTypeEnum.ASSISTANT.getValue())) {
                    param.put("doctorName", "");
                }
                param.put("formSendId", weChatMqMsgData.get("formSendId"));
                param.put("formRecordId", weChatMqMsgData.get("formRecordId"));
                param.put("sendType", weChatMqMsgData.get("sendType"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.DOCTOR_SURVEY);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.HEALTH_ASSISTANT_SURVEY:
                param.put("doctorName", "健康管家");
                param.put("formSendId", weChatMqMsgData.get("formSendId"));
                param.put("formRecordId", weChatMqMsgData.get("formRecordId"));
                param.put("sendType", weChatMqMsgData.get("sendType"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.HEALTH_ASSISTANT_SURVEY);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.DOCTOR_ASSISTANT_SURVEY:
                param.put("doctorName", "医生助手");
                param.put("formSendId", weChatMqMsgData.get("formSendId"));
                param.put("formRecordId", weChatMqMsgData.get("formRecordId"));
                param.put("sendType", weChatMqMsgData.get("sendType"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.DOCTOR_ASSISTANT_SURVEY);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.DOCTOR_GUIDANCE:
                Object content = weChatMqMsgData.get("content");
                param.put("content", content);
                param.put("formSendId", weChatMqMsgData.get("surveySendId"));
                param.put("formRecordId", weChatMqMsgData.get("surveyRecordId"));
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.DOCTOR_GUIDANCE);
                messageSendService.sendOfflineMessage(messageVo);
                break;

            case OfflineMessageConstant.PAYMENT_NOTICE:
                Object consultId = weChatMqMsgData.get("consultId");
                Object doctorId = weChatMqMsgData.get("doctorId");
                Object doctorName1 = weChatMqMsgData.get("doctorName");
                Object price = weChatMqMsgData.get("price");

                Long value = Long.valueOf(price.toString()) / 100L;
                BigDecimal bd = new BigDecimal(value);
                bd = bd.setScale(2, RoundingMode.HALF_UP);


                param.put("consultId", consultId);
                param.put("doctorId", doctorId);
                param.put("doctorName", doctorName1);
                param.put("price", bd);
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.PAYMENT_NOTICE);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.RECOMMEND_INVALID:
                Object serialNumber = weChatMqMsgData.get("serialNumber");
                Object recomPrice = weChatMqMsgData.get("price");
                Object recomId = weChatMqMsgData.get("recomId");
                Object recomDctorName = weChatMqMsgData.get("doctorName");
                Object recompatientId = weChatMqMsgData.get("patientId");
                Object remark = weChatMqMsgData.get("remark");

                param.put("serialNumber", serialNumber);
                param.put("price", recomPrice);
                param.put("recomId", recomId);
                param.put("doctorName", recomDctorName);
                param.put("patientId", recompatientId);
                param.put("remark", remark);
                param.put("doctorId", fromId);

                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.RECOMMEND_INVALID);
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.RE_CONSULT_REMIND_TO_PATIENT:
                param.put("doctorName", doctorName);
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(OfflineMessageConstant.RE_CONSULT_REMIND_TO_PATIENT);
                messageSendService.sendOfflineMessage(messageVo);
                break;


            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT:
            case OfflineMessageConstant.PATIENT_START_CONSULT_1H_NOT_PAY:
            case OfflineMessageConstant.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY:
            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT_TIMEOUT:
            case OfflineMessageConstant.DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT:
            case OfflineMessageConstant.DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY:
            case OfflineMessageConstant.DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY:
            case OfflineMessageConstant.DOCTOR_REJECT_FREE_CONSULT:
            case OfflineMessageConstant.DOCTOR_REJECT_CONSULT:
                JSONObject json = JSONObject.parseObject(weChatMqMsgData.get("ext").toString());
                param.put("patientName", patientName);
                param.put("hospital", json.get("hospital"));
                param.put("doctorName", json.get("doctorName"));
                param.put("fromType", UserTypeEnum.DOCTOR.getValue());
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(weChatMqMsg.getMsgType());
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.CONSULT_END:
                param.put("patientName", patientName);
                param.put("hospital", hospital);
                param.put("doctorName", doctorName);
                param.put("fromType", UserTypeEnum.DOCTOR.getValue());
                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(weChatMqMsg.getMsgType());
                messageSendService.sendOfflineMessage(messageVo);
                break;
            case OfflineMessageConstant.CONSULT_REMIND_CONTENT:
                param.put("doctorName", doctorName);
                param.put("fromType", UserTypeEnum.DOCTOR.getValue());
                // 获取提醒时间
                JSONObject jsonObject = JSONObject.parseObject(weChatMqMsgData.get("ext").toString());
                param.put("remindTime", jsonObject.getString("remindTime"));

                messageVo.setParamData(JSON.toJSONString(param));
                messageVo.setMsgType(weChatMqMsg.getMsgType());
                messageSendService.sendOfflineMessage(messageVo);
                break;
            default:
                break;
        }
    }

    @Override
    public void createFillHealthInfoMessage(FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        Long ucPatientId = fillHealthInfoMqMsg.getUcPatientId();
        Long patientId = fillHealthInfoMqMsg.getPatientId();
        Long doctorId = fillHealthInfoMqMsg.getDoctorId();
        Result<DoctorVO> doctorResult = doctorFacade.selectById(doctorId);
        DoctorVO doctorVO = doctorResult.getData();
        if (null == doctorVO) {
            log.info("医生不存在，doctorId:{}", doctorId);
            return;
        }

        Patient patient = patientDao.getPatient(fillHealthInfoMqMsg.getPatientId());
        Integer isPatientDiseaseArchive = emrFeginClient.getIsPatientDiseaseArchiveByDoctorPatientId(fillHealthInfoMqMsg.getDoctorId(), fillHealthInfoMqMsg.getPatientId());
        boolean result = recomFeginClient.getIfExistRecomByPatientId(fillHealthInfoMqMsg.getPatientId(), doctorId);
        if (!result && isPatientDiseaseArchive == 0) {
            BsUserInfoVO bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoByUserCenter(doctorId);
            if (null == bsUserInfoVO || null == patient) {
                log.info("建档工单用户为空,doctor:{},bsUser:{}", doctorResult.getData(), bsUserInfoVO);
                return;
            }
            CommonResponse<PatientGroupChatIdDTO> patientGroupResp = imServiceApi.getPatientGroupChatId(ucPatientId, doctorResult.getData().getUcUserId());
            BuildRecordMqMsg buildRecordMqMsg = new BuildRecordMqMsg();
            buildRecordMqMsg.setUcPatientId(ucPatientId);
            buildRecordMqMsg.setPatientId(patientId);
            buildRecordMqMsg.setUcDoctorId(doctorResult.getData().getUcUserId());
            buildRecordMqMsg.setDoctorId(doctorId);
            buildRecordMqMsg.setBdUserId(bsUserInfoVO.getUcUserId());
            buildRecordMqMsg.setPatientName(!StringUtils.isEmpty(patient.getName()) ? patient.getName() : patient.getNickName());
            buildRecordMqMsg.setDoctorName(Optional.ofNullable(doctorResult.getData()).map(d -> d.getName()).orElse(StringUtils.EMPTY));
            buildRecordMqMsg.setBdName(bsUserInfoVO.getMName());
            buildRecordMqMsg.setGroupId(patientGroupResp.getData().getGroupId());
            buildRecordMqMsg.setPrivateGroupId(patientGroupResp.getData().getPrivateGroupId());
            buildRecordMqMsg.setPatientHeadUrl(patient.getHeadUrl());
            buildRecordMqMsg.setErpId(bsUserInfoVO.getErpId());
            buildRecordMqMsg.setBdUcId(bsUserInfoVO.getUcUserId());
            WorkOrderEventRequest workOrderEventRequest = new WorkOrderEventRequest();
            workOrderEventRequest.setEventName(WorkOrderEventConstant.BUILD_RECORD_CREAT_EVENT);
            workOrderEventRequest.setRequest(buildRecordMqMsg);
            doctorAssistantFeignClient.sendEventHandle(workOrderEventRequest);
        }
    }

    @Override
    public void sendHealthInfo(SendHealthInfoMqMsg sendHealthInfoMqMsg) {
        if (Objects.isNull(sendHealthInfoMqMsg.getGroupId()) || Objects.isNull(sendHealthInfoMqMsg.getUcPatientId()) || Objects.isNull(sendHealthInfoMqMsg.getUcDoctorId())) {
            log.error("发送健康信息消息参数为空,sendHealthInfoMqMsg:{}", sendHealthInfoMqMsg);
            return;
        }
        patientService.sendHealthInfo(sendHealthInfoMqMsg.getUcPatientId(), sendHealthInfoMqMsg.getUcDoctorId(), sendHealthInfoMqMsg.getGroupId());
    }

    @Override
    public void sendUpLoadInfo(WechatTextMessage wechatTextMessage) {
        if (Boolean.FALSE.equals(sendUpLoadInfoSwitch)) {
            return;
        }

        log.info("发送上传门诊病历入参msg:{}", wechatTextMessage);
        if (Objects.isNull(wechatTextMessage) || Objects.isNull(wechatTextMessage.getUcDoctorId()) || Objects.isNull(wechatTextMessage.getUcPatientId())) {
            log.warn("发送上传门诊病历参数缺省msg：{}", wechatTextMessage);
            return;
        }

        String key = PatientCacheUtil.OLD_PATIENT_SEND_UPLOAD + wechatTextMessage.getUcDoctorId().toString() + wechatTextMessage.getUcPatientId().toString();
        log.info("发送上传门诊病历checkUpLoad：{}，wechatTextMessage：{} key:{}", checkUpLoad, wechatTextMessage, key);
        //获取今日是否发放过该消息
        String value = RedisUtil.valueOps().getString(key);
        if (Objects.nonNull(value)) {
            log.info("老患者当天已发送过上传门诊病历key:{}", key);
            return;
        }

        //未补充诊疗记录或开方，推送卡片
        if (Boolean.TRUE.equals(checkUpLoad)) {
            PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
            Date startTime = wechatTextMessage.getBusinessTime();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(startTime);
            calendar.add(Calendar.SECOND, (int) healthInfoDelaySeconds);
            Date endTime = calendar.getTime();
            patientDiseaseRequest.setCreateAtFrom(startTime);
            patientDiseaseRequest.setCreateAtTo(endTime);
            patientDiseaseRequest.setUcPatientId(wechatTextMessage.getUcPatientId());
            patientDiseaseRequest.setUcDoctorId(wechatTextMessage.getUcDoctorId());
            //诊疗记录
            log.info("上传门诊病历查询诊疗记录wechatTextMessage：{} patientDiseaseRequest：{}", wechatTextMessage, patientDiseaseRequest);
            ResponseVO<PatientDiseaseDTO> result = emrFeginClient.selectByPatientDiseaseRequest(patientDiseaseRequest);
            log.info("上传门诊病历诊疗记录返回result：{}", result);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                log.warn("上传门诊病历存在诊疗记录result：{}", result);
                return;
            }

            //开方
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            log.info("上传门诊病历查询开方wechatTextMessage：{} startTime：{} endTime：{}", wechatTextMessage, simpleDateFormat.format(startTime), simpleDateFormat.format(endTime));
            List<MedicationRecommendDTO> recommendData = recomFeginClient.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(wechatTextMessage.getUcDoctorId(), wechatTextMessage.getUcPatientId(), simpleDateFormat.format(startTime), simpleDateFormat.format(endTime));
            log.info("上传门诊病历开方数据返回recommendData:{}", recommendData);
            if (CollUtil.isNotEmpty(recommendData)) {
                log.warn("上传门诊病历存在开方recommendData：{}", recommendData);
                return;
            }

        }

        // 21点之前
        if (validateTime()) {
            log.info("上传门诊病历消息发送wechatTextMessage：{}", wechatTextMessage);
            weChatSendMessageService.sendTextCustomMessage(wechatTextMessage.getMessage(), wechatTextMessage.getAgencyId());
            //增加当天剩余时间的缓存
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
            long secondsLeft = Duration.between(now, endOfDay).getSeconds();
            RedisUtil.valueOps().set(key, key, (int) secondsLeft);
        } else {
            // 21点之后
            log.info("上传门诊病历消息另外时段发送wechatTextMessage：{}", wechatTextMessage);
            weChatMessageCacheManager.lPushReserveMsg(wechatTextMessage, WechatTextMessageTypeEnum.UP_LOAD_INFO.getValue());
        }
    }

    @Override
    public void healthInfo3hCheck(HealthInfoCheckMqMsg mqMsg) {
        String key = getThreeHourKey(mqMsg.getUcPatientId(), mqMsg.getUcDoctorId());
        if (RedisUtil.keyOps().existsKey(key)) {
            log.info("3h建档校验 患者：{}, doctorId:{} 已校验，不再处理", mqMsg.getPatientId(), mqMsg.getDoctorId());
            return;
        }
        RedisUtil.valueOps().set(key, 1, expires);
        if (checkHealthInfo(mqMsg, healthInfo3hCheckMessage)) {
            log.info("3h建档校验 患者：{}, doctorId:{} 已建档", mqMsg.getPatientId(), mqMsg.getDoctorId());
            return;
        }

        // 患者扫码流程优化迭代 2023-08-08 by liping
        // 此处改为直接生成工单
        log.info("患者：{}, doctorId:{} 未建档，生成BD工单", mqMsg.getPatientId(), mqMsg.getDoctorId());
        String workOrderkey = getBdWorkOrderKey(mqMsg.getPatientId(), mqMsg.getDoctorId());
        if (RedisUtil.keyOps().existsKey(workOrderkey)) {
            log.info("患者：{}, doctorId:{} 已生成BD工单，不再处理", mqMsg.getPatientId(), mqMsg.getDoctorId());
            return;
        }
        RedisUtil.valueOps().set(workOrderkey, 1, expires);
        FillHealthInfoMqMsg fillHealthInfoMsg = FillHealthInfoMqMsg.builder().ucPatientId(mqMsg.getUcPatientId()).patientId(mqMsg.getPatientId()).doctorId(mqMsg.getDoctorId()).build();
        createFillHealthInfoMessage(fillHealthInfoMsg);
    }

    @Override
    public void healthInfoSecondDayCheck(HealthInfoCheckMqMsg mqMsg) {
        String key = getSecondDayKey(mqMsg.getPatientId(), mqMsg.getDoctorId());
        if (RedisUtil.keyOps().existsKey(key)) {
            log.info("第二日建档校验 患者：{}, doctorId:{} 已校验，不再处理", mqMsg.getPatientId(), mqMsg.getDoctorId());
            return;
        }
        RedisUtil.valueOps().set(key, 1, expires);
        if (checkHealthInfo(mqMsg, healthInfoSecondDayCheckMessage)) {
            log.info("第二日建档校验 患者：{}, doctorId:{} 已建档", mqMsg.getPatientId(), mqMsg.getDoctorId());
            return;
        }
    }

    /**
     * @param mqMsg
     * @return true-已建档 false-未建档
     */
    private Boolean checkHealthInfo(HealthInfoCheckMqMsg mqMsg, String messageTemplate) {
        Long doctorId = mqMsg.getDoctorId();
        Map<String, Long> map = recomFeginClient.batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(doctorId, Sets.newHashSet(mqMsg.getPatientId()));
        if (MapUtil.isNotEmpty(map)) {
            log.info("建档校验 患者：{}, doctorId:{} 已建档", mqMsg.getPatientId(), doctorId);
            return Boolean.TRUE;
        }
        log.info("建档校验 患者：{}, doctorId:{} 未建档，发送提示消息", mqMsg.getPatientId(), doctorId);
        String message = String.format(messageTemplate, mqMsg.getDoctorName());
        Patient patient = patientDao.getPatient(mqMsg.getPatientId());
        sendGzhOfflineMsg(mqMsg.getDoctorName(), mqMsg.getUcDoctorId(), patient.getAgencyId(), patient.getOpenId(), message);
        return Boolean.FALSE;
    }

    @Override
    public void healthInfoBDWorkOrderCheck(FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        Map<String, Long> map = recomFeginClient.batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(fillHealthInfoMqMsg.getDoctorId(), Sets.newHashSet(fillHealthInfoMqMsg.getPatientId()));
        if (MapUtil.isNotEmpty(map)) {
            log.info("第二日18点建档校验 患者：{}, doctorId:{} 已建档", fillHealthInfoMqMsg.getPatientId(), fillHealthInfoMqMsg.getDoctorId());
            return;
        }
        log.info("第二日18点建档校验 患者：{}, doctorId:{} 未建档，生成BD工单", fillHealthInfoMqMsg.getPatientId(), fillHealthInfoMqMsg.getDoctorId());
        String key = getBdWorkOrderKey(fillHealthInfoMqMsg.getPatientId(), fillHealthInfoMqMsg.getDoctorId());
        if (RedisUtil.keyOps().existsKey(key)) {
            log.info("第二日18点建档校验 患者：{}, doctorId:{} 已生成BD工单，不再处理", fillHealthInfoMqMsg.getPatientId(), fillHealthInfoMqMsg.getDoctorId());
            return;
        }
        RedisUtil.valueOps().set(key, 1, expires);
        createFillHealthInfoMessage(fillHealthInfoMqMsg);
    }

    public static String getBdWorkOrderKey(Long patientId, Long doctorId) {
        return String.format(BD_WORK_ORDER_KEY, patientId, doctorId);
    }

    public static String getThreeHourKey(Long patientId, Long doctorId) {
        return String.format(THREE_HOUR_KEY, patientId, doctorId);
    }

    public static String getSecondDayKey(Long patientId, Long doctorId) {
        return String.format(SECOND_DAY_KEY, patientId, doctorId);
    }

    public void sendGzhOfflineMsg(String doctorName, Long ucDoctorId, Integer agencyId, String openId, String content) {
        String doctorPath = String.format(path, ucDoctorId);
        log.info("发送线下病历模板消息路径agencyId:{}, authPath:{}", agencyId, doctorPath);
        String appId = ConfigKeyUtil.getString("wachat.miniprogram.path.appid");
        OfflineCase offlineCase = OfflineCase.builder()
                .doctorName(doctorName)
                .content(content)
                .build();
        offlineCase.setOpenId(openId);
    }

    @Override
    public void dealHealthInfoMsg(WechatTextMessage wechatTextMessage) {
        if (null == wechatTextMessage || null == wechatTextMessage.getMessage()) {
            log.warn("处理病历消息参数有误 param：{}", wechatTextMessage);
            return;
        }

        if (YesNoEnum.isYes(emrFeginClient.getSimplePreOfflineCaseDetail(wechatTextMessage.getUcDoctorId(), wechatTextMessage.getUcPatientId()))) {
            log.warn("处理病历消息患者已上传预病历 param：{}", wechatTextMessage);
            return;
        }

        if (YesNoEnum.isYes(emrFeginClient.checkPatientIsArchive(wechatTextMessage.getUcDoctorId(), wechatTextMessage.getUcPatientId()))) {
            log.warn("处理病历消息患者已建档 param：{}", wechatTextMessage);
            return;
        }

        // 21点之前
        if (validateTime()) {
            sendPreOfflineMsg(wechatTextMessage);
        } else {
            // 21点之后
            weChatMessageCacheManager.lPushReserveMsg(wechatTextMessage, WechatTextMessageTypeEnum.PRE_HEALTH_INFO.getValue());
        }
    }

    public boolean sendPreOfflineMsg(WechatTextMessage wechatTextMessage) {
        if (null == wechatTextMessage || null == wechatTextMessage.getMessage()) {
            return false;
        }
        TextMessageDTO message = wechatTextMessage.getMessage();

        if (null == message) {
            return false;
        }

        try {
            Doctor doctor = doctorDao.getDoctorUserCenter(wechatTextMessage.getUcDoctorId());
            String doctorName = Optional.ofNullable(doctor).map(Doctor::getName).orElse(CharSequenceUtil.EMPTY);

            log.info("发送预线下病历模板消息路径agencyId:{}, authPath:{}", wechatTextMessage.getAgencyId(), message.getPagePath());
            OfflineCase offlineCase = OfflineCase.builder()
                    .doctorName(doctorName)
                    .content(Optional.of(message).map(TextMessageDTO::getText).map(TextDetailMessageDTO::getContent).orElse(CharSequenceUtil.EMPTY))
                    .build();
            offlineCase.setOpenId(message.getTouser());
            templateNoticeService.miniTemplate(wechatTextMessage.getAgencyId(), offlineCase, weChatMessageProperties.getMiniProgramAppId(), message.getPagePath());
        } catch (Exception e) {
            log.error("发送公众号消息失败", e);
            return false;
        }
        return true;
    }

    @Override
    public void dealImproveInformationMsg(WechatTextMessage wechatTextMessage) {
        if (null == wechatTextMessage || null == wechatTextMessage.getMessage()) {
            return;
        }

        if (Boolean.TRUE.equals(weChatMessageCacheManager.existImproveInformation(wechatTextMessage.getMessage().getTouser()))) {
            return;
        }

        if (Boolean.TRUE.equals(patientUserFeignPlus.isImprovedInformation(wechatTextMessage.getUcPatientId()))) {
            return;
        }

        if (validateTime()) {
            boolean result = sendPreOfflineMsg(wechatTextMessage);
            if (Boolean.TRUE.equals(result)) {
                weChatMessageCacheManager.setImproveInformation(wechatTextMessage.getMessage().getTouser(), wechatTextMessage);
            }
        } else {
            // 21点之后
            weChatMessageCacheManager.lPushReserveMsg(wechatTextMessage, WechatTextMessageTypeEnum.IMPROVE_INFORMATION.getValue());
        }
    }

    @Override
    public void dealReserveDoctorAdviceRemindMsg(WechatTextMessage wechatTextMessage) {
        if (null == wechatTextMessage || null == wechatTextMessage.getMessage()) {
            log.warn("处理消息参数有误 param：{}", wechatTextMessage);
            return;
        }

        if (YesNoEnum.isYes(emrFeginClient.checkPatientIsArchiveByBusinessTime(wechatTextMessage.getUcDoctorId(), wechatTextMessage.getUcPatientId(), wechatTextMessage.getBusinessTime().getTime()))) {
            log.warn("处理消息患者已建档 param：{}", wechatTextMessage);
            return;
        }

        if (validateTime()) {
            sendReserveDoctorAdviceRemindMsg(wechatTextMessage);
        } else {
            // 21点之后
            weChatMessageCacheManager.lPushReserveMsg(wechatTextMessage, WechatTextMessageTypeEnum.RESERVE_DOCTOR_ADVICE_REMIND.getValue());
        }
    }

    @Override
    public void buildAndSendReserveDoctorAdviceRemindMsg(ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(reserveDoctorAdviceRemindMqMsg.getUcPatientId(), reserveDoctorAdviceRemindMqMsg.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        String privateGroupId = "";
        if (response.isSuccess() && response.getData() != null) {
            privateGroupId = response.getData().getPrivateGroupId();
        }
        WechatTextMessage wechatTextMessage = buildWechatTextMessageByRemindMsg(reserveDoctorAdviceRemindMqMsg, privateGroupId);
        dealReserveDoctorAdviceRemindMsg(wechatTextMessage);
        // 发送邀请患者上传预线下病历消息
        InvitePreOffLineMqMsg msg = InvitePreOffLineMqMsg.builder()
                .ucDoctorId(reserveDoctorAdviceRemindMqMsg.getUcDoctorId())
                .privateGroupId(privateGroupId)
                .build();
        this.invitePreOffLineMsg(msg);
    }

    private WechatTextMessage buildWechatTextMessageByRemindMsg(ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg, String privateGroupId) {
        WechatTextMessage wechatTextMessage = new WechatTextMessage();
        Patient patient = patientDao.getPatientByUcUserId(reserveDoctorAdviceRemindMqMsg.getUcPatientId());
        wechatTextMessage.setAgencyId(patient.getAgencyId());
        wechatTextMessage.setUcPatientId(reserveDoctorAdviceRemindMqMsg.getUcPatientId());
        wechatTextMessage.setUcDoctorId(reserveDoctorAdviceRemindMqMsg.getUcDoctorId());
        wechatTextMessage.setBusinessId(reserveDoctorAdviceRemindMqMsg.getCureReserveId());
        wechatTextMessage.setBusinessTime(reserveDoctorAdviceRemindMqMsg.getBusinessTime());

        TextMessageDTO textMessageDTO = new TextMessageDTO();
        textMessageDTO.setTouser(patient.getOpenId());

        TextDetailMessageDTO textDetailMessageDTO = new TextDetailMessageDTO();
        textDetailMessageDTO.setContent(weChatMessageProperties.getDoctorAdviceUploadOfflineEmrTextMsg());

        textMessageDTO.setText(textDetailMessageDTO);
        textMessageDTO.setPagePath(String.format(weChatMessageProperties.getOfflineEmrPage(), reserveDoctorAdviceRemindMqMsg.getUcDoctorId(), privateGroupId));
        wechatTextMessage.setMessage(textMessageDTO);
        return wechatTextMessage;
    }

    private void sendReserveDoctorAdviceRemindMsg(WechatTextMessage wechatTextMessage) {
        if (null == wechatTextMessage || null == wechatTextMessage.getMessage()) {
            return;
        }

        TextMessageDTO message = wechatTextMessage.getMessage();
        if (null == message) {
            return;
        }

        // 缓存请求key
        String lockKey = RedisKeyGenerator.genDoctorSendCureReverseAdviceKey(wechatTextMessage.getBusinessId());
        Long lockResult = RedisUtil.valueOps().setNx(lockKey, "1");
        if (lockResult == 0) {
            log.info("重复消息请求，不再处理，请求信息:{}", wechatTextMessage);
            return;
        }
        //设置缓存失效时间 5s
        RedisUtil.keyOps().expire(lockKey, 5);

        // 已经发送过医嘱提醒的预约单不再发送
        if (YesNoEnum.isYes(cureFeignClient.getCureReverseRemindFlagById(wechatTextMessage.getBusinessId()))) {
            log.info("预约单：{}已发送过医嘱提醒，不再发送", wechatTextMessage);
            return;
        }

        try {
            Doctor doctor = doctorDao.getDoctorUserCenter(wechatTextMessage.getUcDoctorId());
            String doctorName = Optional.ofNullable(doctor).map(Doctor::getName).orElse(CharSequenceUtil.EMPTY);

            log.info("发送医嘱提醒模板消息 agencyId:{}, authPath:{}", wechatTextMessage.getAgencyId(), message.getPagePath());
            ReserveDoctorAdviceRemindMsg msg = ReserveDoctorAdviceRemindMsg.builder()
                    .doctorName(doctorName)
                    .content(Optional.of(message).map(TextMessageDTO::getText).map(TextDetailMessageDTO::getContent).orElse(CharSequenceUtil.EMPTY))
                    .build();
            msg.setOpenId(message.getTouser());
            log.info("预约单变为待就诊状态发送医嘱提醒：{}", msg);
            templateNoticeService.miniTemplate(wechatTextMessage.getAgencyId(), msg, weChatMessageProperties.getMiniProgramAppId(), message.getPagePath());
            cureFeignClient.updateCureReverseRemindFlagById(wechatTextMessage.getBusinessId());
        } catch (Exception e) {
            log.error("发送模板消息失败", e);
        }
    }

    @Override
    public boolean validateTime() {
        return cn.hutool.core.date.DateUtil.date().isBefore(cn.hutool.core.date.DateUtil.offsetHour(cn.hutool.core.date.DateUtil.beginOfDay(cn.hutool.core.date.DateUtil.date()), weChatMessageProperties.getSendProhibitEndTime())) && cn.hutool.core.date.DateUtil.date().isAfter(cn.hutool.core.date.DateUtil.offsetHour(cn.hutool.core.date.DateUtil.beginOfDay(cn.hutool.core.date.DateUtil.date()), weChatMessageProperties.getSendProhibitStartTime()));
    }

    /**
     * 【全病程优化一期，上传预病例改为补充诊疗记录】
     */
    @Override
    public void invitePreOffLineMsg(InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        try {
            if (null != invitePreOffLineMqMsg.getUcPatientId()
                    && !checkPushPatientDiseaseMsg(invitePreOffLineMqMsg)) {
                log.info("不推送补充诊疗记录卡片消息");
                return;
            }
            //待发送数据
            SupplementConsultRecordMessage message = new SupplementConsultRecordMessage();
            message.setUcDoctorId(invitePreOffLineMqMsg.getUcDoctorId());
            Map map = JSON.parseObject(JSON.toJSONString(message), Map.class);
            log.info("invitePreOffLineMsg[]send[]groupId:{} msgType:{} msg:{}", invitePreOffLineMqMsg.getPrivateGroupId(), String.valueOf(String.valueOf(MsgTypeEnum.SUPPLEMENT_CONSULT_RECORD.getBusinessType())), map);
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageToGroupByAdmin(invitePreOffLineMqMsg.getPrivateGroupId(), String.valueOf(String.valueOf(MsgTypeEnum.SUPPLEMENT_CONSULT_RECORD.getBusinessType())), map);
            log.info("invitePreOffLineMsg[]send[]commonResponse:{}", commonResponse);
            // 生成【补充诊疗记录】患者待办
            patientBacklogHandler.sendCreateSupplementaryMedicalRecordBacklogMq(invitePreOffLineMqMsg.getUcPatientId(), invitePreOffLineMqMsg.getUcDoctorId());
        } catch (Exception e) {
            log.error("发送邀请患者补充诊疗记录消息异常", e);
        }
    }

    private boolean checkPushPatientDiseaseMsg(InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        Long ucDoctorId = invitePreOffLineMqMsg.getUcDoctorId();
        Long ucPatientId = invitePreOffLineMqMsg.getUcPatientId();
        Date from = Date.from(LocalDate.now().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        Date to = new Date();
        log.info("checkPushPatientDiseaseMsg param：ucDoctorId - {}，ucPatientId - {}，from - {}，to - {}", ucDoctorId, ucPatientId, from, to);

        if (Boolean.TRUE.equals(judgeIsSendReserveCard(invitePreOffLineMqMsg))) {
            log.info("近{}天内已推送过补充诊疗记录卡片，因此本次不推送", sendReserveCardInterval);
            return false;
        }

        if (todayExistCureReserveOrder(ucDoctorId, ucPatientId, from, to)) {
            log.info("同一医患当天内有复诊预约单，不需要推送补充诊疗记录的卡片");
            return false;
        }

        if (todayExistNotNeedReserveRecom(ucDoctorId, ucPatientId, from, to)) {
            log.info("同一医患当天内没有复诊预约单，有处方信息且无需复诊，不推送补充诊疗记录卡片");
            return false;
        }

        if (todayExistNotNeedReservePatientDisease(ucDoctorId, ucPatientId, from, to)) {
            log.info("同一医患当天内补充了诊疗记录，选择了无需复诊，不推送补充诊疗记录卡片");
            return false;
        }

        return true;
    }

    private boolean judgeIsSendReserveCard(InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        String groupId = getGroupId(invitePreOffLineMqMsg);

        List<String> groupIds = Lists.newArrayList();
        if (CharSequenceUtil.isNotEmpty(groupId)) {
            groupIds.add(groupId);
        }

        if (CharSequenceUtil.isNotEmpty(invitePreOffLineMqMsg.getPrivateGroupId())) {
            groupIds.add(invitePreOffLineMqMsg.getPrivateGroupId());
        }

        DateTime beginTime = cn.hutool.core.date.DateUtil.beginOfDay(cn.hutool.core.date.DateUtil.offsetDay(cn.hutool.core.date.DateUtil.date(), sendReserveCardInterval));
        ImChatRecordRequest imChatRecordRequest = new ImChatRecordRequest();
        imChatRecordRequest.setStartTime(beginTime.getTime());
        imChatRecordRequest.setEndTime(cn.hutool.core.date.DateUtil.date().getTime());
        imChatRecordRequest.setGroupIds(groupIds);
        imChatRecordRequest.setMsgTypeList(Arrays.asList(MsgTypeEnum.SUPPLEMENT_CONSULT_RECORD.getBusinessType(), MsgTypeEnum.CARD_MESSAGE.getBusinessType()));
        CommonResponse<List<ChatRecordDTO>> listCommonResponse = imChatRecordApi.whetherUsersChatInGroupsInfosV2(imChatRecordRequest);
        return null != listCommonResponse && CollUtil.isNotEmpty(listCommonResponse.getData());
    }

    private String getGroupId(InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        String groupId = StrUtil.EMPTY;
        BatchGroupIdsDTO batchGroupIdsDTO = new BatchGroupIdsDTO();
        batchGroupIdsDTO.setUcPatientId(invitePreOffLineMqMsg.getUcPatientId());
        batchGroupIdsDTO.setUcDoctorId(invitePreOffLineMqMsg.getUcDoctorId());
        List<PatientDoctorGroupIdDTO> patientDoctorGroupIdDTOS = imServicePlus.batchGroupIds(Collections.singletonList(batchGroupIdsDTO));
        if (CollUtil.isNotEmpty(patientDoctorGroupIdDTOS)) {
            List<String> groupIds = patientDoctorGroupIdDTOS.stream().map(PatientDoctorGroupIdDTO::getGroupId).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(groupIds)) {
                groupId = groupIds.get(0);
            }
        }
        return groupId;
    }

    private boolean todayExistNotNeedReservePatientDisease(Long ucDoctorId, Long ucPatientId, Date from, Date to) {
        PatientDiseaseRequest request = new PatientDiseaseRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        request.setCreateAtFrom(from);
        request.setCreateAtTo(to);
        log.info("selectByPatientDiseaseRequest param:{}", request);
        ResponseVO<PatientDiseaseDTO> result = emrFeginClient.selectByPatientDiseaseRequest(request);
        log.info("selectByPatientDiseaseRequest result:{}", result);
        if (result != null && Objects.equals(result.getCode(), 0) && CollUtil.isNotEmpty(result.getData())) {
            return CollUtil.isNotEmpty(result.getData().stream().filter(dto -> YesNoEnum.isYes(dto.getNotNeedReserve())).collect(Collectors.toList()));
        }
        return false;
    }

    private boolean todayExistNotNeedReserveRecom(Long ucDoctorId, Long ucPatientId, Date from, Date to) {
        log.info("getRecomDTOByUcDoctorIdAndUcPatientIdAndTime ucDoctorId-{}，ucPatientId-{}，from-{}，to-{}", ucDoctorId, ucPatientId, from, to);
        List<MedicationRecommendDTO> recomList = recomFeginClient.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, DateUtil.formatDate(from, DateUtil.DATE_TIME_FORMAT), DateUtil.formatDate(to, DateUtil.DATE_TIME_FORMAT));
        log.info("getRecomDTOByUcDoctorIdAndUcPatientIdAndTime recomList：{}", recomList);
        if (CollUtil.isNotEmpty(recomList)) {
            return CollUtil.isNotEmpty(recomList.stream().filter(dto -> YesNoEnum.isYes(dto.getNotNeedReserve())).collect(Collectors.toList()));
        }
        return false;
    }

    private boolean todayExistCureReserveOrder(Long ucDoctorId, Long ucPatientId, Date from, Date to) {
        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        request.setCreatedAtFrom(from);
        request.setCreatedAtTo(to);
        log.info("queryList param:{}", request);
        Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.queryList(request);
        log.info("queryList result:{}", result);
        if (!Objects.isNull(result) && result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
            return CollUtil.isNotEmpty(result.getData());
        }
        return false;
    }

    @Override
    public void sendReminderTemplateMsg(SendReminderTemplateMqMsg sendReminderTemplateMqMsg) {
        Patient patient = patientDao.getPatientByUcUserId(sendReminderTemplateMqMsg.getUcPatientId());
        CommonResponse<PatientGroupChatIdDTO> patientGroupChatIdByGroupType = imServiceApi.getPatientGroupChatIdByGroupType(sendReminderTemplateMqMsg.getUcPatientId(),
                sendReminderTemplateMqMsg.getUcDoctorId(), null);
        try {
            Doctor doctor = doctorDao.getDoctorUserCenter(sendReminderTemplateMqMsg.getUcDoctorId());
            String doctorName = Optional.ofNullable(doctor).map(Doctor::getName).orElse(CharSequenceUtil.EMPTY);

            String groupId = "";
            String privateGroupId = "";
            String pagePath = "";
            if (patientGroupChatIdByGroupType != null && patientGroupChatIdByGroupType.getData() != null) {
                groupId = patientGroupChatIdByGroupType.getData().getGroupId();
                privateGroupId = patientGroupChatIdByGroupType.getData().getPrivateGroupId();
            }
            GroupMembers bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoWithoutStatus(doctor.getId());
            if (bsUserInfoVO == null || StringUtils.isEmpty(privateGroupId)) {
                // 没有有效BD  或者私聊群为空时 跳到三方群
                pagePath = String.format(weChatMessageProperties.getChatRoomPage(), "p" + sendReminderTemplateMqMsg.getUcPatientId(), doctorName + "云工作室", groupId);
            } else {
                pagePath = String.format(weChatMessageProperties.getChatRoomPage(), "p" + sendReminderTemplateMqMsg.getUcPatientId(), doctorName + "医生的助手", privateGroupId);
            }

            log.info("发送医嘱提醒模板消息 agencyId:{}, authPath:{}, groupId={}, privateGroupId={}", patient.getAgencyId(), pagePath, groupId, privateGroupId);
            ReminderTemplateMsg msg = ReminderTemplateMsg.builder()
                    .doctorName(doctorName)
                    .content(weChatMessageProperties.getReminderTemplateTextMsg())
                    .build();
            msg.setOpenId(patient.getOpenId());
            log.info("复诊提醒发送模板消息回调：{}", msg);
            templateNoticeService.miniTemplate(patient.getAgencyId(), msg, weChatMessageProperties.getMiniProgramAppId(), pagePath);
        } catch (Exception e) {
            log.error("发送模板消息失败", e);
        }
    }

    @Override
    public void checkIsArchiveMsg(CheckIsArchiveMqMsg checkIsArchiveMqMsg) {
        try {
            if (YesNoEnum.isYes(emrFeginClient.checkPatientIsArchiveByBusinessTime(checkIsArchiveMqMsg.getUcDoctorId(), checkIsArchiveMqMsg.getUcPatientId(), checkIsArchiveMqMsg.getBusinessTime().getTime()))) {
                log.warn("患者已建档 param：{}", checkIsArchiveMqMsg);
                return;
            }
            // 缓存请求key 一份预约单只生成一条预约病历工单
            String lockKey = RedisKeyGenerator.genCureReserveGenerateMedicalrecordWorkorderKey(checkIsArchiveMqMsg.getCureReserveId());
            Long lockResult = RedisUtil.valueOps().setNx(lockKey, "1");
            if (lockResult == 0) {
                log.info("预约单状态变更重复消息生成预约病历工单:{}", checkIsArchiveMqMsg);
                return;
            }
            //设置缓存失效时间 apollo可配置，默认86400s
            RedisUtil.keyOps().expire(lockKey, cureReserveGenerateMedicalrecordWorkorderSeconds);

            ReserveMedicalRecordCreateEventMqMsg msg = new ReserveMedicalRecordCreateEventMqMsg();
            msg.setUcDoctorId(checkIsArchiveMqMsg.getUcDoctorId());
            msg.setUcPatientId(checkIsArchiveMqMsg.getUcPatientId());
            mqMessageHandler.sendMsg(workOrderEventTopic, reserveMedicalRecordTag, msg);
        } catch (Exception e) {
            log.error("校验患者是否建档失败", e);
        }
    }

    @Override
    public void handlePatientBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        backLogBusinessStrategyFactory.getBacklogBaseFacade(patientBacklogMqMsg.getBacklogType()).handleBacklog(patientBacklogMqMsg);
    }

    @Override
    public void handlePatientNoticeRecordSave(PatientNoticeRecordMqMsg msg) {
        try {
            // 1. 校验消息基础字段
            if (msg == null) {
                log.warn("MQ 消息为空，跳过处理");
                return;
            }
            if (msg.getPatientNoticeRecordType() == null) {
                log.error("MQ 消息缺少通知类型字段（patientNoticeRecordType），消息内容：{}", msg);
                return;
            }

            // 2. 根据通知类型获取策略
            Integer noticeType = msg.getPatientNoticeRecordType();
            NoticeRecordGenerateStrategy strategy = strategyFactory.getStrategy(noticeType)
                    .orElseThrow(() -> new IllegalArgumentException("不支持的通知类型，type: " + noticeType));

            // 策略类处理
            strategy.generate(msg);
        } catch (Exception e) {
            log.error("处理患者通知记录 MQ 消息失败，消息内容：{}", msg, e);
            throw new RuntimeException("处理通知记录失败", e);
        }
    }

    /**
     * 更新患者基础信息
     *
     * @param updatePatientBaseInfoMqMsg
     * @author liuqiuyi
     * @date 2025/8/17 21:51
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBaseInfo(UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg) {
        // 1.查询患者信息
        Patient patient = patientMybatisService.getById(updatePatientBaseInfoMqMsg.getPatientId());
        if (Objects.isNull(patient)) {
            log.error("未查询到患者信息,不处理,患者id为:{}", updatePatientBaseInfoMqMsg.getPatientId());
            return;
        }
        // 2.患者未实名认证,且 name 字段为空时才进行处理
        if (Objects.equals(patient.getStatus(), Patient.REAL_STATUS_SUCCESS) || StrUtil.isNotBlank(patient.getName()) || Objects.equals(patient.getInformationStatus(), Patient.REAL_STATUS_SUCCESS)) {
            return;
        }

        // 处理非本人就诊人  不更新患者信息
        if (updatePatientBaseInfoMqMsg.getPatientProfileId() != null && updatePatientBaseInfoMqMsg.getPatientProfileId() >0) {
            PatientProfile profile = patientProfileService.getById(updatePatientBaseInfoMqMsg.getPatientProfileId());
            if (profile != null && !profile.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())) {
                log.info("非本人就诊人,不更新患者信息,参数为:{}", JSONUtil.toJsonStr(updatePatientBaseInfoMqMsg));
                return;
            }
        }

        log.info("患者未实名认证完成,且name字段为空,更新患者基础信息,并同步更新陪诊预病历中的信息,参数为:{}", JSONUtil.toJsonStr(updatePatientBaseInfoMqMsg));
        // 3.更新患者信息
        Patient updatePatientBaseInfo = new Patient();
        updatePatientBaseInfo.setId(updatePatientBaseInfoMqMsg.getPatientId());
        updatePatientBaseInfo.setGender(Integer.valueOf(updatePatientBaseInfoMqMsg.getGender()));
        updatePatientBaseInfo.setAge(updatePatientBaseInfoMqMsg.getAge());
        updatePatientBaseInfo.setFullNamePinyin(PinyinUtil.getPinyin(updatePatientBaseInfoMqMsg.getPatientName()).replaceAll(" ", ""));
        updatePatientBaseInfo.setFirstNamePinyin(PinyinUtil.getFirstLetter(updatePatientBaseInfoMqMsg.getPatientName(), "").toUpperCase());
        updatePatientBaseInfo.setName(updatePatientBaseInfoMqMsg.getPatientName());
        patientMybatisService.updateBaseInfoById(updatePatientBaseInfo);

        // 处理更新就诊人
        patientProfileService.synPatientToProfileSelf(new PatientProfileCommonDTO().setUcPatientId(patient.getUcUserId())
                .setPatientProfileId(updatePatientBaseInfoMqMsg.getPatientProfileId()).setGender(updatePatientBaseInfo.getGender())
                .setAge(updatePatientBaseInfoMqMsg.getAge()).setPatientProfileName(updatePatientBaseInfo.getName()));

        // 4.同步更新预病历陪诊表中的患者信息
        Result<Void> voidResult = assistantFeign.updatePatientBaseInfoByUcId(updatePatientBaseInfoMqMsg);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("同步更新预病历陪诊表中的患者信息失败,入参为:{},错误信息为:{}", updatePatientBaseInfoMqMsg, JSONUtil.toJsonStr(voidResult));
            throw new RuntimeException("同步更新患者信息失败");
        }
        // 5.更新IM中的信息
        //调用im更新用户信息
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUserId(updatePatientBaseInfoMqMsg.getUcPatientId());
        emUserDTO.setUsername(updatePatientBaseInfoMqMsg.getPatientName());
        CommonResponse commonResponse = imServiceApi.updateEmUser(emUserDTO);
        if (Objects.isNull(commonResponse) || !commonResponse.isSuccess()) {
            log.error("更新IM中的患者信息失败,入参为:{},错误信息为:{}", updatePatientBaseInfoMqMsg, JSONUtil.toJsonStr(commonResponse));
            throw new RuntimeException("更新IM中的患者信息失败");
        }
    }

    @Override
    public void patientProfileSaveOrUpdate(PatientProfileSaveOrUpdateMqMsg msg) {

        // 查询患者信息
        if (CollectionUtil.isEmpty(msg.getUcPatientIds()) && msg.getPatientSynSimple() == null) {
            log.error("患者ID为空, 数据异常  直接return msg={}", msg);
            return;
        }

        List<Patient> patientList = getToHandlePatientInfo(msg);
        if (CollectionUtil.isEmpty(patientList)) {
            log.error("未查询到患者信息,不处理,患者ucPatientIds = {}", msg.getUcPatientIds());
            return;
        }

        // 查询患者就诊人信息是否存在
        List<PatientProfile> profileList = patientProfileService.getSelfProfiles(msg.getUcPatientIds());
        Map<Long, PatientProfile> profileMap = profileList.stream().collect(Collectors.toMap(PatientProfile::getUcPatientId, Function.identity(), (k1, k2) -> k1));
        Map<Long, List<Patient>> patientMap = patientList.stream().collect(Collectors.groupingBy(Patient::getUcUserId));

        List<PatientProfile> saveProfileInfos = new ArrayList<>();
        List<PatientProfile> updateProfileInfos = new ArrayList<>();
        for (Long ucPatientId : msg.getUcPatientIds()) {
            List<Patient> patients = patientMap.get(ucPatientId);
            if (CollectionUtil.isEmpty(patients)) {
                log.error("未查询到患者信息, 跳过不处理, 患者ucPatientId = {}", ucPatientId);
                continue;
            }
            // 如果有多个 优先获取桐庐的数据
            Patient patient = getPatientByAgencyPriority(patients);

            // 分批次处理
            PatientProfile profile = profileMap.get(ucPatientId);
            if (profile == null) {
                // 处理新增 患者就诊人
                PatientProfile patientProfile = initPatientProfile(patient);
                saveProfileInfos.add(patientProfile);
            } else {
                // 处理更新患者就诊人
                buildUpdateProfile(profile, patient);
                updateProfileInfos.add(profile);
            }
        }
        if (CollectionUtil.isNotEmpty(saveProfileInfos)) {
            patientProfileService.saveBatch(saveProfileInfos);
        }
        if (CollectionUtil.isNotEmpty(updateProfileInfos)) {
            patientProfileService.updateBatchById(updateProfileInfos);
        }
        List<Long> saveIds = saveProfileInfos.stream().map(PatientProfile::getId).distinct().collect(Collectors.toList());
        List<Long> updateIds = updateProfileInfos.stream().map(PatientProfile::getId).distinct().collect(Collectors.toList());
        log.info("patientProfileSaveOrUpdate 保存数量={}, 更新数量={}, 参数为:{}, saveIds={}, updateIds={}", 
                saveProfileInfos.size(), updateProfileInfos.size(), msg, saveIds, updateIds);
    }

    private List<Patient> getToHandlePatientInfo(PatientProfileSaveOrUpdateMqMsg msg) {
        if (msg.getPatientSynSimple() == null) {
            return patientMybatisService.queryPatientByIds(new HashSet<>(msg.getUcPatientIds()));
        }
        PatientSynSimpleEntity patientSynSimple = msg.getPatientSynSimple();
        Patient patient = BeanUtil.copyProperties(patientSynSimple, Patient.class);
        return Collections.singletonList(patient);
    }

    private Patient getPatientByAgencyPriority(List<Patient> patients) {
        if (CollectionUtil.isEmpty(patients)) {
            return null;
        }
        // patients排序 根据agencyId倒序
        patients.sort(Comparator.comparingInt(Patient::getAgencyId).reversed());
        return patients.get(0);
    }

    private void buildUpdateProfile(PatientProfile profile, Patient patient) {
        if (StrUtil.isNotEmpty(patient.getName()) && !profile.getPatientProfileName().equals(patient.getName())) {
            // 姓名有变更时 处理
            profile.setPatientProfileName(patient.getName());
            // 设置拼音字段（使用Hutool工具）
            profile.setFullNamePinyin(PinyinUtil.getPinyin(profile.getPatientProfileName()).replaceAll(" ", ""));
            profile.setFirstNamePinyin(PinyinUtil.getFirstLetter(profile.getPatientProfileName(), "").toUpperCase());
        }
        if (StrUtil.isEmpty(profile.getIdCard()) && StrUtil.isNotEmpty(patient.getIdCard()) && !profile.getIdCard().equals(patient.getIdCard())) {
            profile.setIdCard(patient.getIdCard());
            profile.setAge(patient.getAge());
            profile.setGender(patient.getGender() == null ? 2 : patient.getGender());
        }
        profile.setPhone(patient.getPhone());
        if ((profile.getCityId() == null || profile.getCityId() == 0) && patient.getCityId() != null && patient.getCityId() > 0) {
            profile.setCityId(patient.getCityId());
            City city = cityDao.get(patient.getCityId());
            if (city != null) {
                profile.setCityName(city.getName());
            }
        }
    }


    private PatientProfile initPatientProfile(Patient patient) {
        PatientProfile profile = new PatientProfile();

        // 特殊处理就诊人为本人的数据  id手动赋值为ucPatientId  可通过开关控制
        if (useSameUcPatientIdSwitch > 0) {
            profile.setId(patient.getUcUserId());
        }

        // 设置基本信息
        profile.setUcPatientId(patient.getUcUserId());
        profile.setPatientProfileName(patient.getName());
        if (StrUtil.isEmpty(profile.getPatientProfileName())) {
            profile.setPatientProfileName(patient.getNickName());
        }
        profile.setIdCard(patient.getIdCard());
        profile.setGender(patient.getGender() == null ? 2 : patient.getGender());
        profile.setAge(patient.getAge());
        profile.setPhone(patient.getPhone());
        profile.setCityId(patient.getCityId());
        if (patient.getCityId() != null && patient.getCityId() > 0) {
            City city = cityDao.get(patient.getCityId());
            if (city != null) {
                profile.setCityName(city.getName());
            }
        }
        // 不处理地区
//        profile.setRegion(patient.getRegion());

        // 设置关系为本人  本人就诊人设为默认  设置状态
        profile.setRelation(0);
        profile.setDefaultProfile(1);
        profile.setProfileStatus(0);

        // 设置拼音字段（使用Hutool工具）
        if (StrUtil.isNotEmpty(profile.getPatientProfileName())) {
            profile.setFullNamePinyin(PinyinUtil.getPinyin(profile.getPatientProfileName()).replaceAll(" ", ""));
            profile.setFirstNamePinyin(PinyinUtil.getFirstLetter(profile.getPatientProfileName(), "").toUpperCase());
        }

        // 设置操作信息  系统操作
        profile.setCreatedBy(0L);
        profile.setChangedBy(0L);
        return profile;
    }

    /**
     * 更新患者基础信息，带分布式锁的限制(2分钟内无需重复执行)
     *
     * @param updatePatientBaseInfoMqMsg
     * @author liuqiuyi
     * @date 2025/8/17 21:51
     */
    @Override
    public void updateBaseInfoAsLock(UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg) {
        String lockKey = RedisKeyGenerator.updatePatientBaseInfoCacheKey(updatePatientBaseInfoMqMsg.getBusinessId());
        Long lockResult = RedisUtil.valueOps().setNx(lockKey, "1");
        if (ObjectUtil.notEqual(lockResult, IRedisBaseTemplate.OPERATE_RESULT_TRUE)) {
            log.warn("更新患者基础信息,并同步更新陪诊预病历中的信息,当前业务id正在处理中，参数为{}", JSONUtil.toJsonStr(updatePatientBaseInfoMqMsg));
            return;
        }
        RedisUtil.keyOps().expire(lockKey, 120);

        SpringUtil.getBean(PatientMqService.class).updateBaseInfo(updatePatientBaseInfoMqMsg);
    }
}
