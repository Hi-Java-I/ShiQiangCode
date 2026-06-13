package com.naiterui.ehp.bs.doctor.service.notify.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.bo.data.remind.MedicationRemindNotifyBO;
import com.naiterui.ehp.bp.bo.data.remind.NotifyBO;
import com.naiterui.ehp.bp.bo.data.remind.PatientDrugBO;
import com.naiterui.ehp.bp.bo.recommend.param.RecomInfoParamBO;
import com.naiterui.ehp.bp.bo.serve.MsgParamBO;
import com.naiterui.ehp.bp.bo.serve.NoticeBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bp.utils.notice.AppPushUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrNotifyTemplateDao;
import com.naiterui.ehp.bs.doctor.dao.IMessagePushHistoryDao;
import com.naiterui.ehp.bs.doctor.domain.DrNotifyTemplate;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import com.naiterui.ehp.bs.doctor.enums.MessageTitleEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.remote.IRemoter;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IPAService;
import com.naiterui.ehp.bs.doctor.service.notify.INotifyService;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientIntelligentLabelUtil;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.SMSUtil;
import com.naiterui.ehp.bs.doctor.utils.SMSUtil.Template;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 医生通知相关业务实现
 *
 * @author Amber
 * @since 1.0.0
 */
@Service
public class NotifyServiceImpl implements INotifyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotifyServiceImpl.class);

    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IPAService paService;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IDrNotifyTemplateDao drNotifyTemplateDao;
    @Autowired
    private IMessagePushHistoryDao messagePushHistoryDao;

    @Override
    public void notifyRecordStatusChange(Long doctorId, Integer recordStatus, String failReason) throws BusinessException {

        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorService.get(doctorId);
        // 判断目标用户账号正常
        if (doctor == null || doctor.getAccountStatus() == 1) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ACCOUNT_ERROR);
        }

        // 系统消息类型
        Integer messageType = 0;
        Template smsTemplate = null;
        switch (recordStatus) {
            // 备案通过
            case Doctor.RECORD_STATUS_SUCCESS:
                messageType = PropertyValueConstants.TEMPLATE_TYPE_RECORD_SUCCESS;
                smsTemplate = Template.RECORD_SUCCESS;
                break;
            // 备案失败
            case Doctor.RECORD_STATUS_FAIL:
                messageType = PropertyValueConstants.TEMPLATE_TYPE_RECORD_FAIL;
                smsTemplate = Template.RECORD_FAIL;
                break;
            // 要求备案
            case Doctor.RECORD_STATUS_REQUIREMENT:
                messageType = PropertyValueConstants.TEMPLATE_TYPE_RECORD_REQUIRED;
                smsTemplate = Template.RECORD_REQUIRED;
                break;
            case Doctor.RECORD_STATUS_NO:
                messageType = PropertyValueConstants.TEMPLATE_TYPE_RECORD_STATUS_NO;
                smsTemplate = Template.RECORD_NO;
                break;
            case RecordUserInfo.STATUS_SUBMIT_INT:
                messageType = PropertyValueConstants.TEMPLATE_TYPE_RECORD_STATUS_SUBMIT;
                smsTemplate = Template.RECORD_SUBMIT;
                break;
            default:
                break;
        }

        // 系统消息对应push文案
        String pushMessage = PropertyValueConstants.RECORD_PUSH_MSG_MAP.get(messageType);

        // 系统消息对应notice文案
        String noticeMessage = PropertyValueConstants.RECORD_NOTICE_MSG_MAP.get(messageType);

        // 消息体为空,类型非法
        if (StringUtils.isBlank(pushMessage) || StringUtils.isBlank(noticeMessage) || messageType == 0 || smsTemplate == null) {
            return;
        }

        // 发短信
        SMSUtil.asyncSendSMS(doctor.getPhone(), smsTemplate, failReason);

        try {

            /** 组织备案状态Notice **/
            // 系统消息 notice图标路径，为适应不同环境，由业务系统获取当前环境图片地址
            String noticePath = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));

            // 构建notice
            AppNoticeUtil.DrDynamicInfo dynamicInfo = new AppNoticeUtil.DrDynamicInfo(noticeMessage, System.currentTimeMillis(),
                    AppJumpProtocol.DR_DYNAMIC.parse(), noticePath, null, recordStatus);

            // 保存系统消息到个人账户
            paService.savePaWithNotice(doctorId, failReason, messageType, dynamicInfo);

            // push
            AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, pushMessage, AppJumpProtocol.DR_HOME, "");
        } catch (Exception e) {
            LOGGER.error("备案状态变更通知失败，医生id：{},变更状态：{},系统通知类型：{},push文案：{},短信文案：{}", doctorId, recordStatus, messageType, pushMessage,
                    smsTemplate.getTemplateId(), e);
        }
    }

    @Override
    public void notifyAuthStatusChange(long doctorId, int newStatus, String failReason) {
        try {

            Doctor doctor = doctorMapper.selectById(doctorId);
//            Doctor doctor = doctorService.get(doctorId);
            // 判断目标用户账号正常
            if (doctor == null || doctor.getAccountStatus() == 1) {
                return;
            }

            Integer paType = null;
            String pushMessage = "";
            switch (newStatus) {
                // 认证通过
                case Doctor.AUTH_STATUS_SUCCESS:
                    paType = PropertyValueConstants.TEMPLATE_TYPE_AUTH_SUCCESS;
                    pushMessage = "恭喜您已通过医师身份认证";
                    break;
                // 认证失败
                case Doctor.AUTH_STATUS_REJECTED:
                    paType = PropertyValueConstants.TEMPLATE_TYPE_AUTH_FALD;
                    pushMessage = "抱歉，您的医师身份认证未通过，请及时查看";
                    break;
                // 首次提交认证、再次提交认证
                case Doctor.AUTH_STATUS_AGAIN:// 再次提交
                case Doctor.AUTH_STATUS_AUDITING:// 首次提交（且已上传资质）
                case Doctor.AUTH_STATUS_INCOMPLETE:// 首次提交（未上传资质）
                    paType = PropertyValueConstants.TEMPLATE_TYPE_AUTH_APPLY;
                    break;
                default:
                    break;
            }
            // 没匹配的系统消息类型，不处理
            if (null == paType) {
                return;
            }
            // 系统消息 notice图标路径，为适应不同环境，由业务系统获取当前环境图片地址
            String noticePath = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));

            // 系统Notice文案
            String noticeContent = paService.getContentByType(paType, failReason);

            // 构建notice
            AppNoticeUtil.DrDynamicInfo dynamicInfo = new AppNoticeUtil.DrDynamicInfo(noticeContent, System.currentTimeMillis(),
                    AppJumpProtocol.DR_DYNAMIC.parse(), noticePath, newStatus, null);

            // 发送push
            AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, pushMessage, AppJumpProtocol.DR_HOME, "");

            paService.savePaWithNotice(doctorId, failReason, paType, dynamicInfo);
        } catch (Exception e) {
            LOGGER.error("认证状态变更通知失败，医生id：{},最新状态：{}，失败原因:{}", doctorId, newStatus, failReason, e);

        }
    }


    /**
     * 发送购药通知 全购、取消没有有push消息，少购既有push消息也有系统通知
     *
     * @param recomBOList
     *
     * @Author heichou
     * @Date 2018年10月18日
     * @since 3.4.0
     * INotifyService.notifyRecomBuy()
     */
    @Override
    public void notifyRecomBuy(List<RecomInfoParamBO> recomBOList) {
        try {
            // 系统消息 notice图标路径，为适应不同环境，由业务系统获取当前环境图片地址
            String noticePath = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));
            // 根据推荐id获取处方笺患者信息
            for (RecomInfoParamBO recomInfoParamBO : recomBOList) {
                //状态 13:少购 14：全购  15：取消
                Integer paType = recomInfoParamBO.getType();
                Long doctorId = recomInfoParamBO.getDoctorId();
                String patientName = recomInfoParamBO.getPatientName();
                Long recommendId = recomInfoParamBO.getRecommendId();
                //状态是否正确
                Boolean typeBoolean = paType == null || !(PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_PARTBUY == paType || PropertyValueConstants
                        .TEMPLATE_TYPE_RECOMMEND_ALLBUY == paType || PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_CANCELBUY == paType);
                if (doctorId == null || recommendId == null || typeBoolean) {
                    continue;
                }
                LOGGER.info("INotifyService.notifyRecomBuy doctorId:{},recommendId:{},paType:{}", doctorId, recommendId, paType);
                Doctor doctor = doctorService.getDoctorById(doctorId);
                // 判断目标用户账号正常
                if (doctor == null || doctor.getAccountStatus() == 1) {
                    LOGGER.info("INotifyService.notifyRecomBuy 目标参数异常 doctorId:{},recommendId:{},paType:{}", doctorId, recommendId, paType);
                    continue;
                }
                String recomId = String.valueOf(recommendId);
                // 系统Notice文案
                String noticeContent = paService.getContentByType(paType, patientName);
                if (paType == PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_ALLBUY) {
                    noticeContent = PropertyValueConstants.RECORD_BUY_NOTICE_MSG_MAP.get(PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_ALLBUY);
                } else if (paType == PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_CANCELBUY) {
                    noticeContent = PropertyValueConstants.RECORD_BUY_NOTICE_MSG_MAP.get(PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_CANCELBUY);
                }
                // 构建notice
                AppNoticeUtil.DrDynamicInfo dynamicInfo;

                dynamicInfo = new AppNoticeUtil.DrDynamicInfo(noticeContent, System.currentTimeMillis(), AppJumpProtocol.DR_DYNAMIC.parse(recomId),
                        noticePath);
                paService.saveNoticeWithLinkParam(doctorId, patientName, recomId, paType, dynamicInfo);
                // 发送push消息
                if (paType == PropertyValueConstants.TEMPLATE_TYPE_RECOMMEND_PARTBUY) {
                    AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, noticeContent, AppJumpProtocol.DR_HOME, "");
                }
            }
        } catch (Exception e) {
            try {
                LOGGER.error("发送患者少购通知失败，recomBOList：{}", JacksonMapper.toJson(recomBOList), e);
            } catch (JsonProcessingException e1) {
            }
        }
    }

    /**
     * 根据提醒时间发通知
     * INotifyService.sendMedicationRemindNotify()
     *
     * @param startTime
     * @param endTime
     *
     * @Author YongYang
     * @Date 2018年3月27日
     * @since 1.0.0
     */
    @Override
    public void sendMedicationRemindNotify(Long startTime, Long endTime) throws BusinessException {

        int noticeType = PropertyValueConstants.TEMPLATE_TYPE_MEDICATION_REMIND;
        String noticeImg = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));
        String noticeContent = ConfigUtil.getString("doctor.remind.notify.msg");
        List<NotifyBO> result = new ArrayList<>();
        try {
            result = remoter.getNotifyBOList(startTime, endTime);
        } catch (BusinessException e1) {
            LOGGER.error("[data] NotifyServiceImpl sendMedicationRemindNotify startTime:{},endTime:{}", startTime, endTime);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        if (result == null) {
            LOGGER.error("[data] NotifyServiceImpl sendMedicationRemindNotify result:{}", result);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        // 记录当前发通知的数据
        for (NotifyBO notifyBO : result) {
            try {
                Long doctorId = notifyBO.getDoctorId();
                Doctor doctor = doctorService.getDoctorById(doctorId);
                // 判断目标用户账号正常
                if (doctor == null || doctor.getAccountStatus() == 1) {
                    continue;
                }
                String notifyId = notifyBO.getNotifyId();
                AppNoticeUtil.DrDynamicInfo dynamicInfo = new AppNoticeUtil.DrDynamicInfo(noticeContent, System.currentTimeMillis(),
                        AppJumpProtocol.DR_DYNAMIC.parse(notifyId), noticeImg);
                String patientNum = notifyBO.getPatientNum() + "";
                // 发通知，保存系统通知
                paService.saveNoticeWithLinkParam(doctorId, patientNum, notifyId, noticeType, dynamicInfo);
                // 发送push消息
                AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, noticeContent, AppJumpProtocol.DR_MEDICTION_REMIND,
                        notifyId + "");
            } catch (Exception e) {
                LOGGER.error("NotifyServiceImpl sendMedicationRemindNotify notifyBO:{}", notifyBO, e);
            }
        }
        this.putXDayNoMedicine(result);
    }

    /**
     * 设置智能标签 x天后无药
     *
     * @param result
     */
    private void putXDayNoMedicine(List<NotifyBO> result) {
        List<String> notifyIds = result.stream().map(NotifyBO::getNotifyId).collect(Collectors.toList());
        notifyIds.forEach(notifyId -> {
            try {
                MedicationRemindNotifyBO medicationRemindNotify = remoter.getPatientDrung(notifyId);
                Integer day = medicationRemindNotify.getAdvanceRemindDays();
                Long remindTime = medicationRemindNotify.getRemindTime();
                Date date = DateUtil.addDays(new Date(remindTime), day);
                Long doctorId = medicationRemindNotify.getDoctorId();
                List<PatientDrugBO> patientDrugs = medicationRemindNotify.getPatientDrugs();
                patientDrugs.forEach(patientDrugBO -> {
                    PatientIntelligentLabelUtil.putXDayNoMedicine(doctorId, patientDrugBO.getPatientId(), date);
                });
            } catch (Exception e) {
                LOGGER.error("设置X天无药标签失败,notifyId:{}", notifyId, e);
            }
        });
    }

    @Override
    public void sendReferralNotice(Long doctorId, Long patientId, String doctorName, String patientName) throws BusinessException {
        String noticeContent = String.format(ConfigUtil.getString("message.referralNoticeThatDay.todoc.text"), doctorName, patientName);
        String noticePath = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));
        // 构建notice
        AppNoticeUtil.DrDynamicInfo dynamicInfo;
        try {
            dynamicInfo = new AppNoticeUtil.DrDynamicInfo(noticeContent, System.currentTimeMillis(), AppJumpProtocol.DR_DYNAMIC.parse(), noticePath);
        } catch (JsonProcessingException e) {
            LOGGER.error("复诊提醒医生--通知消息封装异常");
            throw new BusinessException(ExceptionCodes.BUILD_REFFERALNOTICE_ERROR);
        }

        try {
            paService.saveNoticeWithLinkParam(doctorId, new String[]{ doctorName, patientName },
                    new String[]{ patientName, patientId.toString() },
                    PropertyValueConstants.TEMPLATE_TYPE_REFERRALNOTICE,
                    dynamicInfo);
        } catch (Exception e) {
            LOGGER.error("复诊提醒医生--发送通知异常");
            throw new BusinessException(ExceptionCodes.SEND_REFFERALNOTICE_ERROR);
        }

    }


    /**
     * 发送系统通知
     *
     * @param noticeBO
     */
    @Override
    public void send(NoticeBO noticeBO) throws BusinessException {

        LOGGER.info("INotifyService send NoticeBO:", noticeBO);

        Long doctorId = noticeBO.getDoctorId();
        Integer notifyType = noticeBO.getNotifyType();
        if (doctorId == null || notifyType == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        this.checkDoctorStatus(doctorId);

        Map<Integer, DrNotifyTemplate> notifyTemplateMap = this.getDrNotifyTemplate(notifyType);

        this.getMessage(noticeBO, notifyTemplateMap, doctorId, MsgParamBO.MSG_TYPE_PUSH);
        String noticeMessage = this.getMessage(noticeBO, notifyTemplateMap, doctorId, MsgParamBO.MSG_TYPE_NOTICE);
        String contentMessage = this.getMessage(noticeBO, notifyTemplateMap, doctorId, MsgParamBO.MSG_TYPE_CONTENT);

        if (StringUtils.isNotBlank(contentMessage)) {
            MessagePushHistory history = new MessagePushHistory();
            history.setNotice(noticeMessage);
            history.setContent(contentMessage);
            history.setTitle(MessageTitleEnum.getTitleByMessage(contentMessage));
            Date date = new Date();
            //前端比较精确到ms，数据库精确到s，大于500ms的时间数据库会四舍五入 短消息变长消息 若这次修改为返回的是短消息则不需要对时间做下面处理
            history.setCreatedAt(new Date(date.getTime() / 1000 * 1000));
            history.setDoctorId(doctorId);
            messagePushHistoryDao.save(history);
        }
    }

    String getMessage(NoticeBO noticeBO, Map<Integer, DrNotifyTemplate> notifyTemplateMap, Long doctorId, int templateType) {
        MsgParamBO msgParamBO = null;
        String message;
        DrNotifyTemplate drNotifyTemplate = notifyTemplateMap.get(templateType);
        if (drNotifyTemplate == null) {
            return null;
        }
        if (templateType == MsgParamBO.MSG_TYPE_CONTENT) {
            msgParamBO = noticeBO.getContentMsgParamBO();
        } else if (templateType == MsgParamBO.MSG_TYPE_NOTICE) {
            msgParamBO = noticeBO.getNoticeMsgParamBO();
        } else if (templateType == MsgParamBO.MSG_TYPE_PUSH) {
            msgParamBO = noticeBO.getPushMsgParamBO();
        }
        message = this.getMsg(drNotifyTemplate, msgParamBO);
        if (templateType == MsgParamBO.MSG_TYPE_NOTICE) {
            this.sendNotice(drNotifyTemplate, msgParamBO, doctorId, message);
        } else if (templateType == MsgParamBO.MSG_TYPE_PUSH) {
            this.sendPush(drNotifyTemplate, msgParamBO, doctorId, message);
        }
        return message;
    }

    private void sendNotice(DrNotifyTemplate drNotifyTemplate, MsgParamBO msgParamBO, Long doctorId, String message) {
        String jumpParam = this.getjumpParam(drNotifyTemplate, msgParamBO);
        String msgJump = drNotifyTemplate.getJump();
        AppJumpProtocol appJumpProtocol = this.getAppJumpProtocol(msgJump);
        if (appJumpProtocol == null) {
            appJumpProtocol = AppJumpProtocol.DR_DYNAMIC;
        }
        try {
            String noticeImg = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.dynamic"));
            AppNoticeUtil.DrDynamicInfo noticeInfo = new AppNoticeUtil.DrDynamicInfo(message, System.currentTimeMillis(),
                    appJumpProtocol.parse(jumpParam), noticeImg);
            this.sendDrNotice(doctorId, noticeInfo);
        } catch (Exception e) {
            LOGGER.warn("IDrNoticeService 发送系统内通知异常", e);
        }
    }

    private void sendPush(DrNotifyTemplate drNotifyTemplate, MsgParamBO msgParamBO, Long doctorId, String message) {
        String jumpParam = this.getjumpParam(drNotifyTemplate, msgParamBO);
        String msgJump = drNotifyTemplate.getJump();
        AppJumpProtocol appJumpProtocol = this.getAppJumpProtocol(msgJump);
        if (appJumpProtocol == null) {
            appJumpProtocol = AppJumpProtocol.DR_HOME;
        }
        try {
            AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, message, appJumpProtocol, jumpParam);
        } catch (Exception e) {
            LOGGER.warn("IDrNoticeService push异常", e);
        }
    }

    private void sendDrNotice(Long doctorId, AppNoticeUtil.DrDynamicInfo noticeInfo) {
        if (doctorId == null || noticeInfo == null) {
            LOGGER.error("Notice信息有误，Notice失败。医生id {}", doctorId);
            return;
        }
        // amp服务地址
        String ampHost = ConfigUtil.getString("amp.host.url");
        // 发送系统notice到客户端
        AppNoticeUtil.sendSingleNotice(ampHost, doctorId, AppNoticeUtil.NoticeType.DR_DYNAMIC_INFO, noticeInfo);
    }

    private String getMsg(DrNotifyTemplate drNotifyTemplate, MsgParamBO msgParamBO) {
        String message = drNotifyTemplate.getMessage();
        if (StringUtils.isBlank(message)) {
            return null;
        }
        String linkParam = null;
        String[] messageParamList = null;
        if (msgParamBO != null) {
            linkParam = msgParamBO.getLinkParam();
            messageParamList = msgParamBO.getMessageParamList();
        }
        message = String.format(message, messageParamList);
        String msgLinkJumpParam = drNotifyTemplate.getLinkJumpParam();
        linkParam = msgLinkJumpParam == null ? linkParam : msgLinkJumpParam;
        String contentMessageJump = drNotifyTemplate.getLinkJump();
        AppJumpProtocol appJumpProtocol = this.getAppJumpProtocol(contentMessageJump);
        String msgformat = drNotifyTemplate.getFormat();
        try {
            message = this.replaceUrl(appJumpProtocol, linkParam, message, msgformat);
        } catch (JsonProcessingException e) {
            LOGGER.warn("IDrNoticeService 拼接链接异常", e);
        }
        return message;
    }

    private String getjumpParam(DrNotifyTemplate drNotifyTemplate, MsgParamBO msgParamBO) {
        String jumpParam = null;
        if (msgParamBO != null) {
            jumpParam = msgParamBO.getJumpParam();
        }
        String msgJumpParam = drNotifyTemplate.getJumpParam();
        return msgJumpParam == null ? jumpParam : msgJumpParam;
    }

    /**
     * 拼接链接
     *
     * @param drNotifyJumpDic 封装
     * @param linkParam       链接中参数
     * @param message         消息
     * @param format          替换参数
     *
     * @return
     *
     * @throws JsonProcessingException
     */
    private String replaceUrl(AppJumpProtocol appJumpProtocol, String linkParam, String message, String format) throws JsonProcessingException {
        if (appJumpProtocol == null) {
            return message;
        }
        String authStr = "<a href='" + appJumpProtocol.parse(linkParam + "") + "'>" + format + "</a>";
        return message.replaceAll(format, authStr);
    }

    /**
     * 获取跳转枚举类没有返回null
     *
     * @param jump 枚举key
     *
     * @return
     */
    private AppJumpProtocol getAppJumpProtocol(String key) {
        for (AppJumpProtocol appJumpProtocol : AppJumpProtocol.values()) {
            if (StringUtils.equals(key, appJumpProtocol.getK())) {
                return appJumpProtocol;
            }
        }
        return null;
    }

    private Map<Integer, DrNotifyTemplate> getDrNotifyTemplate(Integer notifyType) throws BusinessException {
        Map<Integer, DrNotifyTemplate> map = new HashMap<>();
        List<DrNotifyTemplate> drNotifyTemplateList = drNotifyTemplateDao.getByNotifyType(notifyType);
        if (drNotifyTemplateList == null || drNotifyTemplateList.size() <= 0) {
            LOGGER.info("IDrNoticeService.send 目标参数异常,模板不存在  notifyType:{}", notifyType);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        for (DrNotifyTemplate drNotifyTemplate : drNotifyTemplateList) {
            Integer templateType = drNotifyTemplate.getTemplateType();
            map.put(templateType, drNotifyTemplate);
        }
        return map;
    }

    private void checkDoctorStatus(Long doctorId) throws BusinessException {
        Doctor doctor = doctorService.getDoctorById(doctorId);
        // 判断目标用户账号正常
        if (doctor == null || doctor.getAccountStatus() == 1) {
            LOGGER.info("IDrNoticeService.send 目标参数异常 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
    }

}
