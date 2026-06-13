package com.naiterui.ehp.bs.patient.service.message.impl;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.event.EventUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;
import com.naiterui.ehp.bs.patient.bo.notice.OutlineMsg;
import com.naiterui.ehp.bs.patient.bo.notice.RequireReplyMsg;
import com.naiterui.ehp.bs.patient.bo.notice.UnPaidMsg;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IHospitalDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.handler.data.PublishMsgData;
import com.naiterui.ehp.bs.patient.handler.data.PublishMsgEvent;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.patient.service.message.IMessageSendService;
import com.naiterui.ehp.bs.patient.service.message.wechat.IWeChatSendMessageService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.TitleUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.message.MessagePlateformFactory;
import com.naiterui.ehp.bs.patient.utils.message.MessageTemplate;
import com.naiterui.ehp.bs.patient.vo.message.MessageVo;
import com.naiterui.ehp.bs.patient.vo.message.OfflineTemplateMessage;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * @Date:2018/11/1
 * @Time:10:22
 * @Version:V1.0
 */
@Service
public class MessageSendServiceImpl implements IMessageSendService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageSendServiceImpl.class);

    private IDoctorDao doctorDao;
    private IPatientDao patientDao;
    private IHospitalDao hospitalDao;
    private ICustomMsgApiService customMsgApiService;
    private WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;
    @Autowired
    private ITemplateNoticeService templateNoticeService;

    @Autowired
    private IWeChatSendMessageService weChatSendMessageService;
    
    public MessageSendServiceImpl(IDoctorDao doctorDao, IPatientDao patientDao, IHospitalDao hospitalDao,ICustomMsgApiService customMsgApiService,WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl) {
        this.doctorDao = doctorDao;
        this.patientDao = patientDao;
        this.hospitalDao = hospitalDao;
        this.customMsgApiService = customMsgApiService;
        this.webAuthorizeApiServiceImpl = webAuthorizeApiServiceImpl;
    }

    @Override
    public Integer sendMessage(MessageVo messageVo) {
        int code = 0;
        MessageTemplate messageTemplate = MessagePlateformFactory.getMessage(messageVo.getPlatformId());
        String json = JSONObject.toJSONString(messageVo);
        String paramData = JSONObject.parseObject(json).getString("paramData");
        Integer templateId = Integer.valueOf(JSONObject.parseObject(json).getString("templateId"));
        code = messageTemplate.send(paramData, templateId);
        return code;
    }

    @Override
    public Integer sendOfflineMessage(OfflineTemplateMessage offlineTemplateMessage){
        int code = 0;
        LOGGER.info("sendOfflineMessage(), offlineTemplateMessage:{}", offlineTemplateMessage);
        MessageTemplate messageTemplate = MessagePlateformFactory.getMessage(offlineTemplateMessage.getPlatformId());
        String json = JSONObject.toJSONString(offlineTemplateMessage);
        String paramData = JSONObject.parseObject(json).getString("paramData");
        Integer msgType = Integer.valueOf(JSONObject.parseObject(json).getString("msgType"));
        code = messageTemplate.sendTemplateMessage(paramData, msgType);
        return code;
    }

    private Boolean isOnActive(Integer msgType, String openId){
        if (msgType == PatientMsgSendParamBO.MsgType.RECOMMEND || msgType == PatientMsgSendParamBO.MsgType.HEALTH_PRESCRIPTION){
            return false;
        }else {
            return PatientCacheUtil.isOnActive(openId);
        }
    }

    @Override
    public MsgPublishBO publishMessage(MsgPublishParamBO publishParamBO) {

        Doctor doctor = doctorDao.get(publishParamBO.getDoctorId());
        Patient patient = patientDao.get(publishParamBO.getPatientId());

        if (patient == null) {
            return MsgPublishBO.builder().success(false).build();
        }

        //客服消息是否激活，当给公众号发客服消息大于20条，且公众号患者未发给医生一条信息
//        Boolean onActive = PatientCacheUtil.isOnActive(patient.getOpenId());
        Boolean onActive = isOnActive(publishParamBO.getMsgType(), patient.getOpenId());

        //医生医院信息（客服消息不可使用，模板消息推送时使用）
        String hospitalName = "";
        String doctorFullName = "";
        if (Objects.nonNull(doctor)) {
            if (doctor.getHospitalId() != null) {
                Hospital hospital = hospitalDao.get(doctor.getHospitalId());
                doctor.getHospitalName();
                hospitalName = hospital != null ? hospital.getName() : doctor.getHospitalName();
            }
            doctorFullName = doctor.getName() +
                    (doctor.getTitleId() == null ? "" : "-" + TitleUtil.getTitle(doctor.getTitleId())) +
                    (StringUtils.isBlank(hospitalName) ? "" : "-" + hospitalName);
        }
        String patientName = patient.getName() == null ? patient.getNickName() == null ? "患者名称" : patient.getNickName() : patient.getName();
        PublishMsgData publishMsgData = PublishMsgData
                .builder()
                .content(publishParamBO.getContent())
                .hospitalName(StringUtils.defaultString(hospitalName, ""))
                .doctorFullName(doctorFullName)
                .patientName(patientName)
                .patientId(publishParamBO.getPatientId())
                .mediaUrl(publishParamBO.getMediaUrl())
                .msgId(publishParamBO.getMsgId())
                .msgType(publishParamBO.getMsgType())
                .onActive(onActive)
                .openId(patient.getOpenId())
                //免责协议是否确认
                .disclaimer(publishParamBO.getDisclaimer())
                //处方
                .recomId(publishParamBO.getRecomId())
                .recomMsg(publishParamBO.getRecomMsg())
                //病历
                .medicalRecordId(publishParamBO.getMedicalRecordId())
                .surveyRecordId(publishParamBO.getSurveyRecordId())
                .businessId(publishParamBO.getBusinessId())
                .ucAssistantId(publishParamBO.getUcAssistantId())
                .groupId(publishParamBO.getGroupId())
                .sendPersonType(publishParamBO.getSendPersonType())
                .followUpSurvey(Objects.isNull(publishParamBO.getFollowUpSurvey())? YesNoEnum.NO.getValue():publishParamBO.getFollowUpSurvey())
                .build();
        publishMsgData.setDoctorId(publishParamBO.getDoctorId());
        String doctorName = Optional.ofNullable(doctor).map(Doctor::getName).orElse("");
        if(publishParamBO.getAssistentId() != null){
            publishMsgData.setDoctorName(doctorName + "医生健康管家：");
        }else{
            publishMsgData.setDoctorName(doctorName + "医生：");
        }
        EventUtil.publishEvent(new PublishMsgEvent(publishParamBO, publishMsgData));

        return MsgPublishBO.builder().success(true).build();
    }

    @Override
    public MsgPublishBO publishAuditMessage(Long patientId) {
        Patient patient = this.patientDao.get(patientId);
        if (patient == null) {
            return MsgPublishBO.builder().success(false).build();
        }
        //统计医生发给患者多少次
        String customNumberKey = PatientCacheUtil.PATIENT_CUSTOM_NUMBER + patient.getOpenId();
        RedisUtil.keyOps().incr(customNumberKey);
        //患者未认证：客服消息——>您还未完善个人信息，点击完善(个人信息认证链接)
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "感谢您信任并使用施强健康，请完成实名认证，否则医生无法发送处方单，感谢您的配合。\n----------\n" +
                webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), "点击完成认证"));
        return MsgPublishBO.builder().success(true).build();
    }

    @Override
    public void sendPatientNeedPayMsg(Long patientId, Long doctorId,String doctorName,Integer consultPrice) {
        Patient patient = patientDao.getPatient(patientId);
        // 模板消息——>付费咨询 您好！{$dinfo['name']}医生已开通图文咨询付费服务，立即升级，即可发送图文、语音与{$dinfo['name']}医生咨询，不用去医院排队挂号即可咨询，答疑解惑更方便。
        UnPaidMsg unPaidMsg = UnPaidMsg.builder().consultPrice(String.valueOf(consultPrice / 100)).doctorName(doctorName).build();
        unPaidMsg.setOpenId(patient.getOpenId());
        unPaidMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                ConfigUtil.getString("wechat.redirect.common.url"),
                PatientJumperEnum.PAY_CONSULT.encodeWxParamStr(doctorId.toString())));
        templateNoticeService.notice(patient.getAgencyId(), unPaidMsg);
    }
    
    @Override
    public void sendPatientSendCondition(Long patientId, Long doctorId, String doctorName) {
        Patient patient = patientDao.getPatient(patientId);
        //客服消息是否激活校验
        boolean onActive = PatientCacheUtil.isOnActive(patient.getOpenId());
        if(onActive){
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(),
                    String.format(ConfigKeyUtil.getString("wachat.sysmsg.disclaimer.add"), doctorName,
                            webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                    PatientJumperEnum.PATIENT_MEDICAL_RECORD_ADD.encodeWxParamStr(doctorId.toString()), "点击填写病情描述")));
        }else{
            Doctor doctor = doctorDao.get(doctorId);
            String patientName = patient.getName();
            if(StringUtils.isEmpty(patientName)){
                patientName = patient.getNickName();
            }
            if(patientName == null){
                patientName = "未知";
            }
            String hospitalName = "未知";
            if (doctor.getHospitalId() != null) {
                Hospital hospital = hospitalDao.get(doctor.getHospitalId());
                hospitalName = hospital != null ? hospital.getName() : "未知";
            }
            String msgView = "【病情】";
            // 非客服消息激活状态，模板消息——>推送
            OutlineMsg outlineMsg = OutlineMsg.builder().doctorName(doctor.getName()).hospitalName(hospitalName).patientName(patientName).consultMsg(msgView).build();
            outlineMsg.setOpenId(patient.getOpenId());
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.PATIENT_MEDICAL_RECORD_ADD.encodeWxParamStr(String.valueOf(doctorId))));
            templateNoticeService.notice(patient.getAgencyId(), outlineMsg);
        }
    }

    @Override
    // todo 复诊预约优化【修改模板消息】
    public void sendReserve(RequireReplyTemplateMsgBO param) {
        RequireReplyMsg msg = RequireReplyMsg.builder().build();
        BeanUtil.copyProperties(param, msg);
        Patient patient = patientDao.get(param.getPatientId());
        msg.setOpenId(patient.getOpenId());
        msg.setProcessRemark(param.getProcessStaus());
        weChatSendMessageService.miniTemplate(msg, patient.getAgencyId());
    }

}
