package com.naiterui.ehp.bs.patient.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.form.model.response.form.FormDetailResponse;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.ImAdminEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.enums.ImGroupTypeEnum;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bs.patient.config.CustomFormConfig;
import com.naiterui.ehp.bs.patient.config.ImMsgSettingConfig;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveyDao;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendDao;
import com.naiterui.ehp.bs.patient.domain.Survey;
import com.naiterui.ehp.bs.patient.domain.SurveySend;
import com.naiterui.ehp.bs.patient.mapper.SurveySendMapper;
import com.naiterui.ehp.bs.patient.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.patient.plus.ImServicePlus;
import com.naiterui.ehp.bs.patient.plus.UserFeignClientPlus;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.bo.notice.MedicalRecordMsg;
import com.naiterui.ehp.bs.patient.bo.notice.OutlineMsg;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.handler.data.PublishMsgData;
import com.naiterui.ehp.bs.patient.handler.data.PublishMsgEvent;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.wechat.param.custom.BaseCustomParam;
import com.naiterui.ehp.bs.wechat.param.custom.ImageMsgParam;
import com.naiterui.ehp.bs.wechat.param.custom.TextMsgParam;
import com.naiterui.ehp.bs.wechat.param.custom.VideoMsgParam;
import com.naiterui.ehp.bs.wechat.param.custom.VoiceMsgParam;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.IMediaApiService;
import com.naiterui.ehp.bs.wechat.service.impl.MediaApiServiceImpl;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 微信用户
 * 被动消息接收事件处理
 * （客服消息、模板消息）
 *
 * @author gaoliangliang
 * @date 2019-07-12 14:27
 * @since 1.0.0
 */
@Component
@Slf4j
public class PublishMsgHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(PublishMsgHandler.class);

    private final ICustomMsgApiService customMsgApiService;
    private final ITemplateNoticeService templateNoticeService;
    private final IMediaApiService mediaApiService;
    private final WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;
    private final IPatientDao patientDao;



    @Autowired
    IPatientDoctorService patientDoctorService;

    @Autowired
    private ImServiceApi imFeignClient;

    @Autowired
    private ISurveySendDao surveySendDao;

    @Resource
    private ISurveyDao surveyDao;

    @Resource
    private IDoctorDao doctorDao;

    @Resource
    private UcUserFacade ucUserFacade;

    @Autowired
    private SurveySendMapper surveySendMapper;

    @Autowired
    private DhDoctorHelperFacade dhDoctorHelperFacade;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Resource
    private UserFeignClientPlus userFeignClientPlus;

    @Value("#{'${bs.patient.send.scale.msg.template:35}'.split(',')}")
    private List<String> scaleMsgTemplateList;

    @Value("${bs.patient.send.scale.msg.limit.group.member:10}")
    private Long scaleMsgLimitGroupMemberNum;


    public PublishMsgHandler(ICustomMsgApiService customMsgApiService, ITemplateNoticeService templateNoticeService, IMediaApiService mediaApiService, WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl, IPatientDao patientDao) {
        this.customMsgApiService = customMsgApiService;
        this.templateNoticeService = templateNoticeService;
        this.mediaApiService = mediaApiService;
        this.webAuthorizeApiServiceImpl = webAuthorizeApiServiceImpl;
        this.patientDao = patientDao;
    }

    /**
     * 文本消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class, condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.TEXT)
    public void publishMsg4Text(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("文本消息");

        PublishMsgData msgData = publishMsgEvent.getEventData();
        BaseCustomParam customMsgParam = new TextMsgParam(msgData.getOpenId(), msgData.getDoctorName() + msgData.getContent());
        String msgView = msgData.getContent();

        this.doPublish(msgData, customMsgParam, msgView, null);

    }

    /**
     * 多媒体消息（图片、音频、视频、小视频）
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.IMAGE +
                    " || #root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.VOICE +
                    " || #root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.VIDEO +
                    " || #root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.SHORTVIDEO)
    public void publishMsg4Nomal(PublishMsgEvent publishMsgEvent) {

        PublishMsgData msgData = publishMsgEvent.getEventData();
        String mediaId;
        BaseCustomParam customMsgParam;
        String msgView;
        String msgSimple;

        switch (publishMsgEvent.getMsgType()) {
            case PatientMsgSendParamBO.MsgType.IMAGE:
                mediaId = mediaApiService.uploadTempMedia(msgData.getOpenId(), MediaApiServiceImpl.MEDIA_TYPE_IMAGE, msgData.getContent().replaceAll(ConfigUtil.getString("im.image.domain"), ConfigUtil.getString("im.image.root")));
                customMsgParam = new ImageMsgParam(msgData.getOpenId(), mediaId);
                msgView = "【图片】";
                if (msgData.getDoctorName().contains("健康管家")) {
                    msgSimple = msgData.getDoctorName() + "给您发送了一张图片";
                } else {
                    msgSimple = msgData.getDoctorName() + "医生给您发送了一张图片";

                }
                break;
            case PatientMsgSendParamBO.MsgType.VOICE:
                mediaId = mediaApiService.uploadTempMedia(msgData.getOpenId(), MediaApiServiceImpl.MEDIA_TYPE_VOICE, msgData.getContent().replaceAll(ConfigUtil.getString("im.radio.domain"), ConfigUtil.getString("im.radio.root")));
                customMsgParam = new VoiceMsgParam(msgData.getOpenId(), mediaId);
                msgView = "【语音】";
                if (msgData.getDoctorName().contains("健康管家")) {
                    msgSimple = msgData.getDoctorName() + "给您发送了一条语音";
                } else {
                    msgSimple = msgData.getDoctorName() + "医生给您发送了一条语音";

                }
                break;
            case PatientMsgSendParamBO.MsgType.VIDEO:
            case PatientMsgSendParamBO.MsgType.SHORTVIDEO:
                mediaId = mediaApiService.uploadTempMedia(msgData.getOpenId(), MediaApiServiceImpl.MEDIA_TYPE_IMAGE, msgData.getContent().replaceAll(ConfigUtil.getString("im.video.domain"), ConfigUtil.getString("im.video.root")));
                customMsgParam = new VideoMsgParam(msgData.getOpenId(), mediaId, "");
                msgView = "【视频】";
                if (msgData.getDoctorName().contains("健康管家")) {
                    msgSimple = msgData.getDoctorName() + "给您发送了一份视频";
                } else {
                    msgSimple = msgData.getDoctorName() + "医生给您发送了一份视频";

                }
                break;
            default:
                return;
        }

        this.doPublish(msgData, customMsgParam, msgView, msgSimple);
    }

    /**
     * 处方消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.RECOMMEND)
    public void publishMsg4Recom(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("处方消息");

        PublishMsgData msgData = publishMsgEvent.getEventData();
        Patient patient = patientDao.getPatientByOpenId(msgData.getOpenId());
        String msgContent = msgData.getDoctorName() + "医生根据您的症状描述建议您使用以下药品：\n\n" + msgData.getRecomMsg() +
                "\n处方当日有效，且只能购买一次，失效后请重新咨询医生\n----------\n" +
                webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(msgData.getRecomId().toString()),
                        "【查看处方】");
        BaseCustomParam customMsgParam = new TextMsgParam(msgData.getOpenId(), msgContent);
        String msgView = "【处方】";

        this.doPublish(msgData, customMsgParam, msgView, null);
    }


    /**
     * 辅助方消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.HEALTH_PRESCRIPTION)
    public void publishMsg4HealthRecom(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("辅助方消息");

        PublishMsgData msgData = publishMsgEvent.getEventData();
        Patient patient = patientDao.getPatientByOpenId(msgData.getOpenId());
        String msgContent = msgData.getDoctorName() + "医生根据您的症状描述为您推荐以下商品：\n\n" + msgData.getRecomMsg() +
                webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                        ConfigUtil.getString("wechat.redirect.common.url"),
                        PatientJumperEnum.HEALTH_RECOMMEND.encodeWxParamStr(msgData.getRecomId().toString()),
                        "【查看详情】");
        BaseCustomParam customMsgParam = new TextMsgParam(msgData.getOpenId(), msgContent);
        String msgView = "【健康辅助方】";

        this.doPublish(msgData, customMsgParam, msgView, null);
    }


    /**
     * 病历消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.MEDICALRECORD)
    public void publishMsg4MedicalRecord(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("病历消息");

        PublishMsgData msgData = publishMsgEvent.getEventData();
        MedicalRecordMsg medicalRecordMsg = MedicalRecordMsg.builder()
                .doctorName(msgData.getDoctorFullName())
                .content("我为你写了一份病历，点击就可以查看").build();
        medicalRecordMsg.setOpenId(msgData.getOpenId());
        Patient patient = patientDao.getPatientByOpenId(msgData.getOpenId());
        medicalRecordMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                ConfigUtil.getString("wechat.redirect.common.url"),
                PatientJumperEnum.MEDICAL_RECORD_DETAIL.encodeWxParamStr(msgData.getMedicalRecordId())));
        templateNoticeService.notice(patient.getAgencyId(), medicalRecordMsg);
    }

    /**
     * 随访问卷消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.SURVEY)
    public void publishMsg4Survey(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("随访问卷消息");
        PublishMsgData msgData = publishMsgEvent.getEventData();
        log.info("随访问卷数据:{}",JSON.toJSONString(msgData));

        doPublishMsg4Survey(msgData);
    }

    private void doPublishMsg4Survey(PublishMsgData msgData) {
        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(msgData.getPatientId(), msgData.getDoctorId(), msgData.getBusinessId()));
        Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);
        Long ucPatientId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(GlobalConstant.ADMIN);
        Long ucBusinessId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcBusinessId).orElse(GlobalConstant.ADMIN);
        long ucDoctorHelperId = 0L;
        if (Objects.nonNull(msgData.getSendPersonType()) && AccountTypeEnum.isDoctorHelper(msgData.getSendPersonType())) {
            Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = dhDoctorHelperFacade.queryById(msgData.getBusinessId());
            ucDoctorHelperId = Objects.nonNull(doctorHelperInfoVOResult) && Objects.nonNull(doctorHelperInfoVOResult.getData()) ? doctorHelperInfoVOResult.getData().getUcUserId() : 0L;
        }
        Map<String, Object> data = null;
        if (ObjectUtil.isNotNull(msgData.getSurveyRecordId()) && msgData.getSurveyRecordId().startsWith("scaleCenter@")) {
            // 新健康量表中心兼容发送逻辑
            data = buildWithScaleCenterSurvey(msgData, ucDoctorId, ucPatientId, ucBusinessId);
        } else if (Objects.nonNull(msgData.getSurveyRecordId()) && msgData.getSurveyRecordId().startsWith("custom@")) {
            data = buildWithNewSurvey(msgData, ucDoctorId, ucPatientId, ucBusinessId);
        }else {
            data = buildWithOldSurvey(msgData, ucDoctorId, ucPatientId, ucBusinessId);
        }

        if (msgData.getGroupId() != null) {
            // 如果存在groupId 则发送到对应的群组
            this.sendCustomMessageWithGroup(ucDoctorId, ucPatientId, ucBusinessId, ucDoctorHelperId, msgData, data, msgData.getGroupId());
        } else {
            // 如果不存在groupId 通过患者ID及医生ID 发送到对应的群聊
            this.sendCustomMessageWithPatientDoctor(ucDoctorId, ucPatientId, ucBusinessId, ucDoctorHelperId, msgData, data);
        }
    }



    public void sendCustomMessageWithGroup(Long ucDoctorId, Long ucPatientId, Long ucBusinessId, Long ucDoctorHelperId, PublishMsgData msgData, Map<String, Object> data, String groupId) {
        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        //组装往im发送的数据
        customMessageDTO.setTo(groupId);
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        //分辨是否健康管家businessId为健康管家id
        if (AccountTypeEnum.isDoctorHelper(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR_HELPER);
            customMessageDTO.setFrom(ucDoctorHelperId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isAssistant(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.ASSISTANT);
            customMessageDTO.setFrom(ucBusinessId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isDoctorAssistant(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            customMessageDTO.setFrom(msgData.getUcAssistantId().toString());
            customMessageDTO.setMsgType(MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isDoctor(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
            customMessageDTO.setFrom(ucDoctorId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.DOCTOR_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isSystem(msgData.getSendPersonType()) && !Objects.equals(YesNoEnum.YES.getValue(), msgData.getFollowUpSurvey())) {
            // 系统发送以医生的身份发送量表
            customMessageDTO.setFromType(UserTypeEnum.ASSISTANT);
            customMessageDTO.setFrom(null);
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isSystem(msgData.getSendPersonType()) && Objects.equals(YesNoEnum.YES.getValue(), msgData.getFollowUpSurvey())) {
            // 系统发送以医生的身份发送随访量表
            customMessageDTO.setFromType(UserTypeEnum.ASSISTANT);
            customMessageDTO.setFrom(null);
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_FOLLOW_UP_SURVEY.getBusinessType());
        }

        customMessageDTO.setData(data);
        try {
            //某类消息，做免打扰发送
            if ((AccountTypeEnum.isSystem(msgData.getSendPersonType())
                    &&Objects.nonNull(customMessageDTO.getData())
                    &&Objects.nonNull(customMessageDTO.getData().get("formRecordId"))
                    && CollectionUtils.isNotEmpty(scaleMsgTemplateList)
                    && scaleMsgTemplateList.contains(customMessageDTO.getData().get("formRecordId").toString()))
                ||(AccountTypeEnum.isSystem(msgData.getSendPersonType())
                    &&Objects.nonNull(msgData.getIfNoDisturb())
                    &&Boolean.TRUE.equals(msgData.getIfNoDisturb()))
            ) {
                sendScaleDirectedMessage(customMessageDTO);
                log.info("调用im新接口发送问卷免打扰发送成功，发送参数:{}", JSON.toJSONString(customMessageDTO));
            }else {
                Map<String, Object> settingBodyMap = buildSettingBodyMap();
                data.putAll(settingBodyMap);
                customMessageDTO.setData(data);
                customMessageDTO.setExtension(buildSettingExtMap());
                imFeignClient.sendCustomMessageAndExtWithGroup(customMessageDTO);
                log.info("调用im新接口发送问卷成功,发送参数:{}", JSON.toJSONString(customMessageDTO));
            }
        } catch (Exception e) {
            log.error("调用im新接口发送问卷失败,发送参数:{}", JSON.toJSONString(customMessageDTO));
        }
    }

    public void sendCustomMessageWithPatientDoctor(Long ucDoctorId, Long ucPatientId, Long ucBusinessId, Long ucDoctorHelperId, PublishMsgData msgData, Map<String, Object> data) {
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        //开始组装往im发送的数据
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setPatientId(ucPatientId);
        customMessageDTO.setDoctorId(ucDoctorId);
        //分辨是否健康管家businessId为健康管家id
        if (AccountTypeEnum.isDoctorHelper(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR_HELPER);
            customMessageDTO.setFrom(ucDoctorHelperId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isAssistant(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.ASSISTANT);
            customMessageDTO.setFrom(ucBusinessId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType());
        } else if (AccountTypeEnum.isDoctorAssistant(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            customMessageDTO.setFrom(msgData.getUcAssistantId().toString());
            customMessageDTO.setMsgType(MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType());
        }else if (AccountTypeEnum.isDoctor(msgData.getSendPersonType())) {
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
            customMessageDTO.setFrom(ucDoctorId.toString());
            customMessageDTO.setMsgType(MsgTypeEnum.DOCTOR_SURVEY.getBusinessType());
        }
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        data.putAll(settingBodyMap);
        customMessageDTO.setData(data);
        customMessageDTO.setExtension(buildSettingExtMap());
        try {
            imFeignClient.sendCustomMessageAndExtWithPatientDoctor(customMessageDTO);
            log.error("调用im新接口发送问卷成功,发送参数:{}", JSON.toJSONString(customMessageDTO));
            //imFeignClient.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        } catch (Exception e) {
            log.error("调用im新接口发送问卷失败,发送参数:{}", JSON.toJSONString(customMessageDTO));
        }
    }

    /**
     * 随访量表医生指导后通知消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.SURVEY_GUIDE)
    public void publishMsg4SurveyGuide(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("随访医生指导后通知消息");
        doPublishMsg4Survey(publishMsgEvent.getEventData());
    }

    /**
     * 付费成功消息
     *
     * @param publishMsgEvent
     */
    @Async
    @EventListener(classes = PublishMsgEvent.class,
            condition = "#root.args[0].msgType == " + PatientMsgSendParamBO.MsgType.PAIDCONSULT)
    public void publishMsg4PaidConsult(PublishMsgEvent publishMsgEvent) {
        LOGGER.debug("支付成功消息");

        PublishMsgData msgData = publishMsgEvent.getEventData();
        //支付成功，刷新客服消息
        RedisUtil.valueOps().setString(CommonConstant.CONSULT_PATIENT_ACTIVE + msgData.getOpenId(), msgData.getOpenId(), 48 * 60 * 60);
        //删除客服发送消息20条限制
        RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_CUSTOM_NUMBER + msgData.getOpenId());
        //支付成功，切换当前咨询医生至该医生
        RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM, msgData.getPatientId().toString(), msgData.getDoctorId().toString());
        RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM_NAME, msgData.getPatientId().toString(), msgData.getDoctorName());
        Patient patient = patientDao.getPatientByOpenId(msgData.getOpenId());
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), msgData.getOpenId(), msgData.getContent());
    }

    //====================================================
    // 普通消息公共推送逻辑
    //====================================================
    private void doPublish(PublishMsgData msgData, BaseCustomParam customMsgParam, String msgView, String msgSimple) {
        //客服消息激活
        Patient patient = patientDao.getPatientByOpenId(msgData.getOpenId());
        if (msgData.getOnActive()) {
            LOGGER.debug("active==>" + true);
            String endingMsg = "";
            String doctorInfo = webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.DOCTOR_DETAIL.encodeWxParamStr(msgData.getDoctorId().toString()), "点击这里可回复" + msgData.getDoctorName());

            String aimDoctor = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, msgData.getPatientId().toString());
            String aimDoctorName = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM_NAME, msgData.getPatientId().toString());
            Long aimDoctorId = StringUtils.isNumeric(aimDoctor) ? Long.valueOf(aimDoctor) : null;
            if (aimDoctorId == null) {
                endingMsg = "\n----------\n" + doctorInfo;
            } else if (!aimDoctorId.equals(msgData.getDoctorId())) {
                endingMsg = "\n----------\n您当前正咨询" + aimDoctorName + "医生，" + doctorInfo;
            }

            if (StringUtils.isNotBlank(msgSimple)) {
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), msgData.getOpenId(), msgSimple + endingMsg);
            }
            if (PatientMsgSendParamBO.MsgType.TEXT == msgData.getMsgType() || PatientMsgSendParamBO.MsgType.RECOMMEND == msgData.getMsgType()) {
                String msg = ((TextMsgParam) customMsgParam).getContent();
                ((TextMsgParam) customMsgParam).setContent(msg + endingMsg);
            }
            customMsgApiService.sendCustomMsg(patient.getAgencyId(), customMsgParam);
            return;
        }

        // 非客服消息激活状态，模板消息——>推送
        OutlineMsg outlineMsg = OutlineMsg.builder().doctorName(msgData.getDoctorName()).hospitalName(msgData.getHospitalName()).patientName(msgData.getPatientName()).consultMsg(msgView).build();
        outlineMsg.setOpenId(msgData.getOpenId());
        if (msgData.getMsgType() == PatientMsgSendParamBO.MsgType.RECOMMEND) {
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.RECOM_DETAIL.encodeWxParamStr(msgData.getRecomId().toString())));
        } else if (msgData.getMsgType() == PatientMsgSendParamBO.MsgType.HEALTH_PRESCRIPTION) {
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.HEALTH_RECOMMEND.encodeWxParamStr(msgData.getRecomId().toString())));
        } else {
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.CHAT_HISTORY.encodeWxParamStr(msgData.getDoctorId().toString())));
        }
        templateNoticeService.notice(patient.getAgencyId(), outlineMsg);
    }

    private Map<String, Object> buildWithOldSurvey (PublishMsgData msgData, Long ucDoctorId, Long ucPatientId, Long ucBusinessId) {
        Map<String, Object> data = new HashMap<>();
        //获取发送记录
        String surveyRecordId = msgData.getSurveyRecordId();
        log.info("随访记录id:{}",surveyRecordId);
        SurveySend surveySend=new SurveySend();
        if(StringUtils.isNotBlank(msgData.getContent())){
            log.info("发送记录:{}", msgData.getContent());
            surveySend = JSON.parseObject(msgData.getContent(), SurveySend.class);
        }
        msgData.setContent("您好！为了帮助了解您的病情变化，请您如实填写问卷~");
        //获取问卷调查
        Survey survey = surveyDao.get(surveySend.getSurveyId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 转换为 String
        String dateString = dateFormat.format(surveySend.getSendAt());
        //调用im新接口发送消息
        data.put("formRecordId", surveySend.getSurveyId());
        data.put("formSendId", surveySend.getId());
        data.put("formTime", dateString);
        data.put("formTitle", surveySend.getSurveyName());
        data.put("formUrl", survey.getUrl() + "?" + "x_field_1" + "=" + surveySend.getId());
        data.put("content","您好！为了帮助了解您的病情变化，请您如实填写问卷~");
        data.put("sendType", survey.getType() == 1 ? 3 : 2);
        data.put("doctorId", ucDoctorId);
        data.put("patientId", ucPatientId);
        data.put("businessId", ucBusinessId);
        data.put("doctorHelperId", ucBusinessId);
        data.put("pcAssistantId", msgData.getUcAssistantId());
        // 1是老随访量表
        data.put("surveyType", 1);
        return data;
    }

    private Map<String, Object> buildWithNewSurvey(PublishMsgData msgData, Long ucDoctorId, Long ucPatientId, Long ucBusinessId) {
        Map<String, Object> data = new HashMap<>();
        //获取动态表单发送记录
        String formFillId = msgData.getSurveyRecordId().replace("custom@","");
        log.info("动态表单填写记录id;{}", formFillId);
        ActivityRecordResponse activityRecordResponse = JSON.parseObject(Optional.ofNullable(msgData.getContent()).orElse("{}"), ActivityRecordResponse.class);
        log.info("动态表单填写记录:{}", JSON.toJSONString(activityRecordResponse));
        msgData.setContent("您好！医生建议您完善一份健康量表，能更好关注您的健康状况，请您及时填写。后续我们会定期为您发送量表，有需要随时联系我们。");
        //获取表单内容
        FormDetailResponse form = customFormFeignPlus.getFormById(activityRecordResponse.getScaleId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 转换为 String
        String dateString = dateFormat.format(activityRecordResponse.getCreatedAt());
        //调用im新接口发送信息
        data.put("formRecordId", form.getId());
        data.put("formSendId", activityRecordResponse.getScaleResultId());
        data.put("formTime", dateString);
        data.put("formTitle", form.getFormName());
        data.put("formUrl", String.format(customFormConfig.getCustomFormFillUrl(), form.getId(), activityRecordResponse.getScaleResultId()));
        data.put("content", "您好！医生建议您完善一份健康量表，能更好关注您的健康状况，请您及时填写。后续我们会定期为您发送量表，有需要随时联系我们。");
        // 用4标识是动态表单
        data.put("sendType", 4);
        data.put("doctorId", ucDoctorId);
        data.put("patientId", ucPatientId);
        data.put("businessId", ucBusinessId);
        data.put("doctorHelperId", ucBusinessId);
        data.put("pcAssistantId", msgData.getUcAssistantId());
        // 3是项目量表
        data.put("surveyType", 3);
        return data;
    }

    private Map<String, Object> buildWithScaleCenterSurvey(PublishMsgData msgData, Long ucDoctorId, Long ucPatientId, Long ucBusinessId) {
        Map<String, Object> data = new HashMap<>();
        String formFillId = msgData.getSurveyRecordId().replace("scaleCenter@","");
        log.info("动态表单填写记录id;{}", formFillId);
        ScaleCenterSendRecordVO scaleCenterSendRecordVO = JSON.parseObject(Optional.ofNullable(msgData.getContent()).orElse("{}"), ScaleCenterSendRecordVO.class);
        log.info("动态表单填写记录:{}", JSON.toJSONString(scaleCenterSendRecordVO));
        msgData.setContent(customFormConfig.getScaleCenterCustomFormFillContentText());
        // 获取表单内容
        Long scaleCenterId = scaleCenterSendRecordVO.getScaleCenterId();
        List<ScaleSimpleVO> scaleSimpleVOList = userFeignClientPlus.queryScaleSimpleListByIds(Collections.singletonList(scaleCenterId));
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            log.error("获取量表中心量表详情error, scaleCenterId:{}", scaleCenterId);
            return null;
        }
        FormDetailResponse form = customFormFeignPlus.getFormById(scaleSimpleVOList.get(0).getScaleId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 转换为 String
        String dateString = dateFormat.format(scaleCenterSendRecordVO.getCreatedAt());
        //调用im新接口发送信息
        data.put("formRecordId", form.getId());
        data.put("formSendId", scaleCenterSendRecordVO.getScaleResultId());
        data.put("formTime", dateString);
        data.put("formTitle", form.getFormName());
        data.put("formUrl", String.format(customFormConfig.getCustomFormFillUrl(), form.getId(), scaleCenterSendRecordVO.getScaleResultId()));
        data.put("content", customFormConfig.getScaleCenterCustomFormFillContentText());
        // 用4标识是动态表单
        data.put("sendType", 4);
        data.put("doctorId", ucDoctorId);
        data.put("patientId", ucPatientId);
        data.put("businessId", ucBusinessId);
        data.put("doctorHelperId", ucBusinessId);
        data.put("pcAssistantId", msgData.getUcAssistantId());
        // 2是新健康量表中心量表
        data.put("surveyType", 2);
        // 塞入健康量表中心ID
        data.put("scaleCenterId", scaleCenterId);
        return data;
    }

    private void sendScaleDirectedMessage(CustomMessageDTO customMessageDTO) {
        if (Objects.isNull(customMessageDTO) || Objects.isNull(customMessageDTO.getTo())) {
            log.warn("sendScaleDirectedMessage: 参数为空 customMessageDTO 或 customMessageDTO.getTo()");
            return;
        }
        log.info("sendScaleDirectedMessage: 开始处理消息，to={}, from={}, msgType={}", customMessageDTO.getTo(), customMessageDTO.getFrom(), customMessageDTO.getMsgType());

        PrivateGroupMemberInfoVO chatGroupMemberInfo = imServicePlus.getChatGroupMemberInfo(customMessageDTO.getTo());
        if (Objects.isNull(chatGroupMemberInfo) || Objects.isNull(chatGroupMemberInfo.getGroupId())) {
            log.warn("sendScaleDirectedMessage: 获取群成员信息失败或群ID为空, to={}", customMessageDTO.getTo());
            return;
        }
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        // 患者提醒，其他人不提醒，根据群获取群成员
        List<String> usersList = new ArrayList<>();
        List<String> fakeDirectUsersList = new ArrayList<>();

        GroupMemberInfoVO ownerInfo = chatGroupMemberInfo.getOwnerInfo();
        List<GroupMemberInfoVO> groupMembers = chatGroupMemberInfo.getGroupMembers();
        List<GroupMemberInfoVO> groupMemberList = new ArrayList<>(groupMembers);
        groupMemberList.add(ownerInfo);
        if (CollectionUtils.isEmpty(groupMemberList)){
            log.warn("sendScaleDirectedMessage: 群成员列表为空");
            return;
        }
        //获取各个身份人物信息，根据identityType
        Map<Integer, List<GroupMemberInfoVO>> memberMap = groupMemberList.stream().filter(Objects::nonNull).collect(Collectors.groupingBy(GroupMemberInfoVO::getIdentityType));
        if (memberMap.isEmpty()){
            log.warn("sendScaleDirectedMessage: 群成员身份信息为空");
            return;
        }

        List<String> patientUserIdList = getUserIdList(memberMap.get(GroupMemberContant.PATIENT), UserTypeEnum.PATIENT);
        List<String> doctorUserIdList = getUserIdList(memberMap.get(GroupMemberContant.DOCTOR), UserTypeEnum.DOCTOR);
        List<String> doctorAssistantUserIdList = getUserIdList(memberMap.get(GroupMemberContant.DOCTOR_ASSISTANT), UserTypeEnum.DOCTOR_ASSISTANT);
        List<String> assistantUserIdList = getUserIdList(memberMap.get(GroupMemberContant.ASSISTANT), UserTypeEnum.ASSISTANT);

        // 患者私聊群，接收人：患者，bd（bd默认可见）,健管（默认可见）。提醒人：患者提醒，其他人不提醒
        if (Objects.equals(chatGroupMemberInfo.getGroupType(), ImGroupTypeEnum.PATIENT_GROUP.getTypeCode())) {
            usersList.addAll(patientUserIdList);
            fakeDirectUsersList.addAll(doctorAssistantUserIdList);
            fakeDirectUsersList.addAll(assistantUserIdList);
            log.info("sendScaleDirectedMessage: 群类型 PATIENT_GROUP，患者={}, fakeDirect={}", usersList, fakeDirectUsersList);
        }
        // 三方群，接收人：患者、医生，bd（默认可见），健管（默认可见）。提醒人：患者提醒，其他人不提醒
        if (Objects.equals(chatGroupMemberInfo.getGroupType(), ImGroupTypeEnum.PATIENT_DOCTOR_GROUP.getTypeCode())) {
            usersList.addAll(patientUserIdList);
            usersList.addAll(doctorUserIdList);
            fakeDirectUsersList.addAll(doctorUserIdList);
            fakeDirectUsersList.addAll(doctorAssistantUserIdList);
            fakeDirectUsersList.addAll(assistantUserIdList);
            log.info("sendScaleDirectedMessage: 群类型 PATIENT_DOCTOR_GROUP，接收人={}, fakeDirect={}", usersList, fakeDirectUsersList);
        }

        List<String> limitedUsers = usersList.stream().distinct().limit(scaleMsgLimitGroupMemberNum).collect(Collectors.toList());
        List<String> limitedFakeDirectUsers = fakeDirectUsersList.stream().distinct().limit(scaleMsgLimitGroupMemberNum).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(limitedUsers)){
            log.warn("sendScaleDirectedMessage: 无可发送对象（usersList 为空）");
            return;
        }
        directedMessageDTO.setUsers(limitedUsers);
        if (CollectionUtils.isNotEmpty(limitedFakeDirectUsers)){
            directedMessageDTO.setFakeDirectUsers(limitedFakeDirectUsers);
        }

        directedMessageDTO.setFromType(customMessageDTO.getFromType());
        directedMessageDTO.setFrom(ImAdminEnum.EM_DOCTOR_ASSISTANT_ADMIN.getValue());
        directedMessageDTO.setTo(customMessageDTO.getTo());
        directedMessageDTO.setMsgType(customMessageDTO.getMsgType());
        Map<String, Object> data = customMessageDTO.getData();
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        data.putAll(settingBodyMap);
        Map<String, Object> dataString = new HashMap<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }

        directedMessageDTO.setData(dataString);
        directedMessageDTO.setImVisibleSetting(imMsgSettingConfig.getDoctorSendSurveyMsgVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(imMsgSettingConfig.getDoctorSendSurveyMsgRedDotReminderSetting());
        log.info("sendScaleDirectedMessage: 准备发送定向消息，DTO={}", directedMessageDTO);
        imServicePlus.sendDirectedMessage(directedMessageDTO);
    }

    private List<String> getUserIdList(List<GroupMemberInfoVO> members, UserTypeEnum userType) {
        if (CollectionUtils.isEmpty(members)){
            return Collections.emptyList();
        }
        return members.stream()
                .map(GroupMemberInfoVO::getUcUserId)
                .filter(Objects::nonNull)
                .distinct()
                .map(ucUserId -> UserUtil.getEmUserId(ucUserId, userType))
                .collect(Collectors.toList());
    }

    /**
     * 为了客户端展示
     */
    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of("VisibleSetting", imMsgSettingConfig.getDoctorSendSurveyMsgVisibleSetting()),
                Pair.of("RedDotReminderSetting", imMsgSettingConfig.getDoctorSendSurveyMsgRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    private Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("imVisibleSetting", imMsgSettingConfig.getDoctorSendSurveyMsgVisibleSetting());
        extMap.put("imRedDotReminderSetting", imMsgSettingConfig.getDoctorSendSurveyMsgRedDotReminderSetting());
        extMap.put("em_ignore_notification", Boolean.TRUE);
        return extMap;
    }
}
