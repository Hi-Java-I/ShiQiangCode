package com.naiterui.ehp.bs.patient.handler;

import com.drstrong.health.common.constant.AgencyIdConstant;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendBO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.bo.notice.UnPaidMsg;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.dao.IPatientPersonDoctorDao;
import com.naiterui.ehp.bs.patient.feign.ImFeginClient;
import com.naiterui.ehp.bs.patient.handler.data.WxMsgEvent;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.IMediaApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * 微信用户
 * 主动消息发送事件处理
 *
 * @author gaoliangliang
 * @date 2019-07-12 14:27
 * @since 1.0.0
 */
@Component
public class WxMsgHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(WxMsgHandler.class);

    private final ImFeginClient imFeginClient;
    private final IPatientDao patientDao;
    private final IDoctorDao doctorDao;
    private final IPatientPersonDoctorDao patientPersonDoctorDao;
    private final ICustomMsgApiService customMsgApiService;
    private final ITemplateNoticeService templateNoticeService;
    private final IMediaApiService mediaApiService;
    private final WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;

    public WxMsgHandler(ImFeginClient imFeginClient,
                        IPatientDao patientDao,
                        IDoctorDao doctorDao,
                        IPatientPersonDoctorDao patientPersonDoctorDao,
                        ICustomMsgApiService customMsgApiService,
                        ITemplateNoticeService templateNoticeService,
                        IMediaApiService mediaApiService, WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl) {
        this.imFeginClient = imFeginClient;
        this.patientDao = patientDao;
        this.doctorDao = doctorDao;
        this.patientPersonDoctorDao = patientPersonDoctorDao;
        this.customMsgApiService = customMsgApiService;
        this.templateNoticeService = templateNoticeService;
        this.mediaApiService = mediaApiService;
        this.webAuthorizeApiServiceImpl = webAuthorizeApiServiceImpl;
    }

    @Autowired
    private IPatientService patientService;

    @Async
    @EventListener(classes = WxMsgEvent.class, condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.TEXT)
    public void wxMsgSend4Text(WxMsgEvent wxMsgEvent) {
        LOGGER.debug("文本消息");
        String openId = wxMsgEvent.getEventData().getOpenId();

        this.doSend(openId, PatientMsgSendParamBO.builder()
                                                 .msgType(wxMsgEvent.getMsgType())
                                                 .content(wxMsgEvent.getEventData().getContent())
                                                 .build());
    }

    @Async
    @EventListener(classes = WxMsgEvent.class, condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.IMAGE)
    public void wxMsgSend4Media(WxMsgEvent wxMsgEvent) throws IOException {
        LOGGER.debug("图片消息");
        String openId = wxMsgEvent.getEventData().getOpenId();

        // 存储图片、音频文件
        byte[] fileByte = mediaApiService.downloadTempMedia(openId, wxMsgEvent.getEventData().getMediaId());
        String fileName = ConfigUtil.getString("im.image.root") + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_BY_DIAGONAL) + "/" + wxMsgEvent.getEventData().getMsgId() + ".jpg";
        File file = new File(fileName);
        FileUtils.forceMkdirParent(file);
        FileUtils.writeByteArrayToFile(file, fileByte);

        this.doSend(openId, PatientMsgSendParamBO.builder()
                                                 .msgType(wxMsgEvent.getMsgType())
                                                 .size(fileByte.length)
                                                 .path(fileName.replaceAll(ConfigUtil.getString("im.image.root"), ConfigUtil.getString("im.image.domain")))
                                                 .build());
    }

    @Async
    @EventListener(classes = WxMsgEvent.class, condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.VOICE)
    public void wxMsgSend4Voice(WxMsgEvent wxMsgEvent) throws IOException {
        LOGGER.debug("音频消息");
        String openId = wxMsgEvent.getEventData().getOpenId();

        // 存储音频文件
        byte[] fileByte = mediaApiService.downloadTempMedia(openId, wxMsgEvent.getEventData().getMediaId());
        String fileName = ConfigUtil.getString("im.radio.root") + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_BY_DIAGONAL) + "/" + wxMsgEvent.getEventData().getMsgId() + ".amr";
        File file = new File(fileName);
        FileUtils.forceMkdirParent(file);
        FileUtils.writeByteArrayToFile(file, fileByte);

        this.doSend(openId, PatientMsgSendParamBO.builder()
                                                 .msgType(wxMsgEvent.getMsgType())
                                                 .content(wxMsgEvent.getEventData().getContent())
                                                 .path(fileName.replaceAll(ConfigUtil.getString("im.radio.root"), ConfigUtil.getString("im.radio.domain")))
                                                 .size(fileByte.length)
                                                 //音视频长度，使用JAVE处理
                                                 .timeLength(10)
                                                 .build());
    }

    @Async
    @EventListener(classes = WxMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.VIDEO +
                    " || #root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.SHORTVIDEO)
    public void wxMsgSend4Video(WxMsgEvent wxMsgEvent) throws IOException {
        LOGGER.debug("视频、小视频消息");
        String openId = wxMsgEvent.getEventData().getOpenId();

        // 存储视频、小视频文件
        byte[] fileByte = mediaApiService.downloadTempMedia(openId, wxMsgEvent.getEventData().getMediaId());
        String fileName = ConfigUtil.getString("im.video.root") + DateUtil.getCurrentCustomizeFormatDate(DateUtil.DATE_FORMAT_BY_DIAGONAL) + "/" + wxMsgEvent.getEventData().getMsgId() + ".mp4";
        File file = new File(fileName);
        FileUtils.forceMkdirParent(file);
        FileUtils.writeByteArrayToFile(file, fileByte);

        this.doSend(openId, PatientMsgSendParamBO.builder()
                                                 .msgType(wxMsgEvent.getMsgType())
                                                 .content(wxMsgEvent.getEventData().getContent())
                                                 .path(fileName.replaceAll(ConfigUtil.getString("im.video.root"), ConfigUtil.getString("im.video.domain")))
                                                 .size(fileByte.length)
                                                 .build());
    }

    @Async
    @EventListener(classes = WxMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.PATIENTDISEASE +
                    " || #root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.MEDICALRECORD)
    public void wxMsgSendPateintDisease(WxMsgEvent wxMsgEvent) throws IOException {
        String openId = wxMsgEvent.getEventData().getOpenId();

        this.doSend(openId, PatientMsgSendParamBO.builder()
                                                 .msgType(wxMsgEvent.getMsgType())
                                                 .content(wxMsgEvent.getEventData().getContent())
                                                 .extId(wxMsgEvent.getEventData().getExtId())
                                                 .build());
    }


    //======================================================
    // 公共推送逻辑
    //======================================================
    private void doSend(String openId, PatientMsgSendParamBO msgSendParamBO) {
        String content = msgSendParamBO.getContent();
        LOGGER.info("微信公众号收到用户消息openId：{}, content：{}", openId, content);
        Patient patient = patientDao.getPatientByOpenId(openId);
        if(Objects.isNull(patient)){
            LOGGER.error("根据openId：{},未查询到患者信息！推送默认消息到桐庐公众号", openId);
            patientService.sendMessageByUserCenter(null, AgencyIdConstant.TONGLU_AGENCY, openId, content);
            return;
        }
        patientService.sendMessageByUserCenter(patient.getUcUserId(), patient.getAgencyId(), openId, content);

        /*RedisUtil.valueOps().setString(CommonConstant.CONSULT_PATIENT_ACTIVE + openId, openId, 48 * 60 * 60);
        //删除客服发送消息20条限制
        RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_CUSTOM_NUMBER + openId);
        Patient patient = patientDao.getPatientByOpenId(openId);
        // 客服电话
        if (patient == null || patient.getAccountStatus() != 0) {
            // 客服消息——>很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务");
            return;
        }

        *//* NOTE: 2.1.8修改：患者未实名认证依然可以发送消息
        if (Patient.REAL_STATUS_SUCCESS != patient.getStatus()) {
            //患者未认证：客服消息——>您还未完善个人信息，点击完善(个人信息认证链接)
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "感谢您信任并使用施强健康，线上问诊需实名认证，否则无法咨询医生，感谢您的配合。\n----------\n" +
                    webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), "点击完成认证"));
            return;
        }
        *//*

        Long doctorId;
        String doctorStr = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, patient.getId().toString());
        if (StringUtils.isNumeric(doctorStr)) {
            doctorId = Long.valueOf(doctorStr);
        } else {
            List<PatientPersonDoctor> patientDoctorList = patientPersonDoctorDao.getPersonPatientBindDoctor(patient.getId());
            if (patientDoctorList.size() <= 0) {
                // 无关联医生：客服消息——>抱歉，您的消息未能发送成功，请先扫描医生二维码吧。
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "抱歉，您的消息未能发送成功，请先扫描医生二维码吧。");
                return;
            } else if (patientDoctorList.size() > 1) {
                // 多个关联医生：客服消息——>请先选择您要咨询的医生(医生列表链接)
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "请先选择您要咨询的医生。" +
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.DOCTOR_LIST.encodeWxParamStr(), "医生列表"));
                return;
            } else {
                // 一个关联医生：修改患者指向医生为该医生
                doctorId = patientDoctorList.get(0).getPersonPK().getDoctorId();
            }
        }

        // 医生账户状态
        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            // 客服消息——>无法获取医生信息，请联系客服
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，无法获取医生信息，请联系客服");
            return;
        } else if (doctor.getAccountStatus() == 1) {
            // 客服消息——>你关注的XXX医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询！
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "您关注的" + doctor.getName() + "医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询!");
            return;
        }

        try {
            msgSendParamBO.setDoctorId(doctorId);
            msgSendParamBO.setPatientId(patient.getId());
            PatientMsgSendBO patientMsgSendBO = imFeginClient.wxMessageSend(msgSendParamBO);
            if (patientMsgSendBO.getResult()) {
                if (patientMsgSendBO.getFirst()) {
                    // isFirst当天首条信息，文字小于30、图片、音频：客服消息——>您的消息已发送给XXX医生，完整病历信息有助医生更好诊断，请继续描述您的不适症状，医生将利用空闲时间为您服务。医生信息(医生详情链接)
                    customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "消息已成功送达" + doctor.getName() + "医生。医生可能不能及时回复，请继续将症状和问题描述完整，便于医生分析诊断~\n----------\n" +
                            webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                    PatientJumperEnum.DOCTOR_DETAIL.encodeWxParamStr(doctorId.toString()), "医生信息"));
                }
            } else {
                if (!patientMsgSendBO.getDisclaimer()) {
                    if (patientMsgSendBO.getFirst()) {
                        //根据卫健委相关规定，需要医生为您补充线下就诊病历后，方可针对相同诊断进行线上复诊，请耐心等待医生完善您的病历信息。
                        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "根据卫健委相关规定，需要医生为您补充线下就诊病历后，才能针对相同诊断进行线上复诊，请耐心等待" + doctor.getName() + "医生完善您的病历信息。");
                    } else {
                        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(),
                                String.format(ConfigKeyUtil.getString("wachat.sysmsg.disclaimer"), doctor.getName(),
                                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                                PatientJumperEnum.PATIENT_MEDICAL_RECORD_LIST.encodeWxParamStr(doctorId.toString()), "点击选择病历或填写病情描述")));
                        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "温馨提醒：如果您未发送已有病历或者填写病情描述，医生将无法收到您的消息。");
                    }
                    return;
                }
                if (patientMsgSendBO.getClosed()) {
                    //endTime，结束会话：客服消息——>当前会话已经结束，请选择医生开启新会话！
                    customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "当前会话已经结束，请选择医生开启新会话！");
                    return;
                }
                if (StringUtils.isNumeric(patientMsgSendBO.getConsultPrice())) {
                    // 模板消息——>付费咨询 您好！{$dinfo['name']}医生已开通图文咨询付费服务，立即升级，即可发送图文、语音与{$dinfo['name']}医生咨询，不用去医院排队挂号即可咨询，答疑解惑更方便。
                    UnPaidMsg unPaidMsg = UnPaidMsg.builder().consultPrice(String.valueOf(Integer.parseInt(patientMsgSendBO.getConsultPrice()) / 100)).doctorName(doctor.getName()).build();
                    unPaidMsg.setOpenId(openId);
                    unPaidMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                            ConfigUtil.getString("wechat.redirect.common.url"),
                            PatientJumperEnum.PAY_CONSULT.encodeWxParamStr(doctorId.toString())));
                    templateNoticeService.notice(patient.getAgencyId(), unPaidMsg);
                    return;
                }
            }
        } catch (BusinessException e) {
            // 客服消息——>异常信息
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, e.getMessage());
        }*/
    }

}