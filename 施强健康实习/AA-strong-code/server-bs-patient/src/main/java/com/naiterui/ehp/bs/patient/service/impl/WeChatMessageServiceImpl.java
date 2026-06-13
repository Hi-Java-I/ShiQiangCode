package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.ConsultCureWriteOffConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ConsultCureWriteOffMqMsg;
import com.drstrong.health.common.mq.InvitePreOffLineMqMsg;
import com.drstrong.health.common.mq.SendHealthInfoMqMsg;
import com.drstrong.health.common.mq.wechat.*;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.beans.XmlMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.bo.notice.RegisterParamBO;
import com.naiterui.ehp.bs.patient.bo.notice.ReminderTemplateMsg;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.dto.bind.DrPatientBindDTO;
import com.naiterui.ehp.bs.patient.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.patient.feign.EmrFeginClient;
import com.naiterui.ehp.bs.patient.mq.handler.MqMessageHandler;
import com.naiterui.ehp.bs.patient.plus.CureFeignClientPlus;
import com.naiterui.ehp.bs.patient.plus.DoctorFeignClientPlus;
import com.naiterui.ehp.bs.patient.plus.PatientUserFeignPlus;
import com.naiterui.ehp.bs.patient.service.*;
import com.naiterui.ehp.bs.patient.service.cache.DrTeamPatientCacheManager;
import com.naiterui.ehp.bs.patient.service.message.wechat.IWeChatSendMessageService;
import com.naiterui.ehp.bs.patient.service.message.wechat.properties.WeChatMessageProperties;
import com.naiterui.ehp.bs.patient.service.remote.UcUserFacadePlus;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorVO;
import com.naiterui.ehp.bs.wechat.constants.WeChatCache;
import com.naiterui.ehp.bs.wechat.constants.WeChatConstant;
import com.naiterui.ehp.bs.wechat.param.EventSubscribe;
import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.IWeChatUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zhoupeipei
 * @date 2019-06-28 14:39
 * @since 1.0.0
 */
@Service
@Slf4j
public class WeChatMessageServiceImpl implements IWeChatMessageService {
    private static Logger LOGGER = LoggerFactory.getLogger(WeChatMessageServiceImpl.class);

    private static final String INVALID_QR_CODE_TIPS = "二维码已失效，请联系医生更新二维码并重新扫码";

    private static final String SOURCE_REPLACE = "-";


    /**
     * 公众号消息内容(您好，欢迎加入%s，我是团队医生助手。为了我们更好的服务于您，请%s)
     */
    @Value("${wechat.reply.join-team.message}")
    private String replyJoinTeamMsg;

    /**
     * 加入团队，完善信息跳转path
     */
    @Value("${wechat.reply.mini-program.join-team.path}")
    private String joinTeamPath;

    @Autowired
    private IWeChatUserService weChatUserService;
    @Autowired
    private IPatientService patientService;
    @Autowired
    private IPatientDoctorService patientDoctorService;
    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private UcUserSourceFacade ucUserSourceFacade;
    @Resource
    private IDrRecordRelationService drRecordRelationService;
    @Resource
    private ICustomMsgApiService customMsgApiService;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private DrTeamPatientCacheManager drTeamPatientCacheManager;

    @Resource
    private DoctorFeignClientPlus doctorFeignClientPlus;

    @Resource
    private PatientUserFeignPlus patientUserFeignPlus;

    @Resource
    private IWeChatSendMessageService weChatSendMessageService;

    @Resource
    private WeChatMessageProperties weChatMessageProperties;

    @Resource
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Resource
    private EmrFeginClient emrFeginClient;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private CureFeignClientPlus cureFeignClientPlus;

    @Value(value = "${bs.patient.rocketmq.topic.cure.write.off}")
    private String cureWriteOffTopic;

    @Value(value = "${bs.patient.scan.jump.result.new:true}")
    private Boolean jumpResultNew;

    @Autowired
    private ITemplateNoticeService templateNoticeService;

    @Override
    public String handleEventMessage(Integer agencyId, String openId, String xmlBody) {
        LOGGER.info("关注、取关、扫码事件：{},用户：{}", xmlBody, openId);
        if (StringUtils.isBlank(openId) || StringUtils.isBlank(xmlBody)) {
            LOGGER.error("参数错误");
            return "";
        }
        // 事件消息
        EventSubscribe eventSubscribe = XmlMapper.fromXml(xmlBody, EventSubscribe.class);

        String event = Optional.ofNullable(eventSubscribe).map(EventSubscribe::getEvent).orElse("");
        String eventKey = Optional.ofNullable(eventSubscribe).map(EventSubscribe::getEventKey).orElse("");
        String scene = eventSubscribe.getEventKey();
        
        if(WeChatConstant.XmlMsgType.CLICK.equals(event) && "click_apply_inquiry".equals(eventKey)){
            try {
                patientDoctorService.applyInquiry(openId);
                return "";
            } catch (BusinessException e) {
                LOGGER.error("发起问诊失败：e:{}",e);
            }
        }
        
        UserInfo user = weChatUserService.userInfo(agencyId, openId);
        //微信性别字段 1-男 2-女
        if (user.getGender() == 2){
            user.setGender(0);
        }

        boolean haveScene = StringUtils.isNotBlank(scene);
        // 注册来源
        int source = 0;
        if (haveScene) {
            source = RegisterParamBO.AD_INVITE_SOURCE;
        } else {
            source = RegisterParamBO.ME_REG_SOURCE;
        }
        RegisterParamBO registerParamBO = new RegisterParamBO(source);
        BeanUtil.copyProperties(user, registerParamBO);


        switch (event) {
            case WeChatConstant.EventType.SUBSCRIBE:
            case WeChatConstant.EventType.SCAN:
                //解析参数
                BindDoctorVO bindDoctorVO = parseScene(scene);
                log.info("扫码获取bindDoctorVO：{}", bindDoctorVO);

                if (Boolean.TRUE.equals(checkTeamSpreadCode(bindDoctorVO))) {
                    dealTeamSpreadCode(user, bindDoctorVO, agencyId);
                    break;
                }

                if (WeChatConstant.EventType.SUBSCRIBE.equals(event) && source == RegisterParamBO.ME_REG_SOURCE) {

                    try {
                        //更新token
                        String unionId = user.getUnionId();
                        LOGGER.info("获取微信unionId：{}", unionId);
                        //判断患者是否注册过
                        LOGGER.info("根据unionId获取用户中心id  unionId：{}", unionId);
                        Result<Long> result = ucUserFacade.getUcUserIdByUnionId(unionId, AccountTypeEnum.PATIENT.getValue());
                        LOGGER.info("获取用户中心id resultCode:{}, msg:{}, date:{}", result.getCode(), result.getMsg(), result.getData());
                        Long existUcUserId = result.getData();
                        if (existUcUserId != null) {
                            LOGGER.info("自助注册 事件 关注公众号更新openId, ucUserId:{}, openId:{}, agency:{}", existUcUserId, openId, agencyId);
                            if (StringUtils.isNotEmpty(openId)) {
                                patientService.updateOpenId(existUcUserId, openId, agencyId);
                            }
                        } else {
                            LOGGER.info("自助注册 事件 用户关注公众号失败");
                        }
                    } catch (Exception e) {
                        log.info("自主注册 更新失败", e);
                    }

                    dealFirstSubscribeMessage(user, agencyId);
                    break;
                }

                if (Objects.nonNull(bindDoctorVO) && !checkInvalid(bindDoctorVO.getDoctorId(), openId, agencyId)) {
                    break;
                }

                //更新用户活跃失效
                RedisUtil.valueOps().setString(CommonConstant.CONSULT_PATIENT_ACTIVE + openId, openId, 48 * 60 * 60);
                //删除客服发送消息20条限制
                RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_CUSTOM_NUMBER + openId);
                //关注公众号，搜索关注、扫码关注
                Long ucUserId = checkUcUser(user, agencyId, openId, scene, event);

                if (Objects.nonNull(bindDoctorVO)) {
                    // 新患者扫码设置缓存
                    if (null == ucUserId) {
                        String effectiveScanKey = PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN + user.getUnionId();
                        RedisUtil.valueOps().set(effectiveScanKey, PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN_VALUE, PatientCacheUtil.getEffectiveScanDurarion());
                        log.info("新用户ucUserId设置扫码缓存:{}", user.getUnionId());
                    }
                    bindDoctorVO.setIsScanCallbackFlag(Boolean.TRUE);
                }

                log.info("获取用户ucUserId:{}", ucUserId);
                DrPatientBindDTO drPatientBindDTO = new DrPatientBindDTO();
                if (null != bindDoctorVO) {
                    drPatientBindDTO.setDoctorId(bindDoctorVO.getDoctorId());
                    Doctor doctor = doctorDao.get(bindDoctorVO.getDoctorId());
                    drPatientBindDTO.setUcDoctorId(doctor.getUcUserId());
                    drPatientBindDTO.setDoctorName(doctor.getName());
                }

                if (Objects.nonNull(ucUserId)){
                    LOGGER.info("患者扫码绑定医生：scanUcUserId:{}, scene：{}, unionId:{}", ucUserId, scene, user.getUnionId());
                    //扫码关注处理扫码逻辑
                    if (haveScene) {
                        if(Objects.nonNull(bindDoctorVO)){
                            bindDoctorVO.setAgencyId(agencyId);
                            bindDoctorVO.setUcUserId(ucUserId);
                            bindDoctorVO.setUnionId(user.getUnionId());
                            bindDoctorVO.setOpenId(openId);
                            try {
                                drPatientBindDTO = patientService.scanBindWithValue(bindDoctorVO);
                            } catch (BusinessException e) {
                                LOGGER.error("患者扫码异常 build：{}", bindDoctorVO, e);
                            }
                        }
                    }
                }

                try {
                    dealScanMessage(user, drPatientBindDTO, agencyId, ucUserId);
                } catch (Exception e) {
                    log.error("发送公众号消息失败", e);
                }
                break;
            case WeChatConstant.EventType.UNSUBSCRIBE:
                //取消关注
                try {
                    patientService.cancelAttend(openId);
                } catch (Exception e) {
                    LOGGER.error("用户取消关注异常", e);
                }
                break;
            default:
                break;
        }

        return "";
    }


    private boolean judgeSurveyStatus(DrPatientBindDTO drPatientBindDTO) {
        if (null != drPatientBindDTO && null != drPatientBindDTO.getDoctorId()) {
            return doctorFeignClient.checkDoctorSurveyByDoctorId(drPatientBindDTO.getDoctorId());
        } else {
            return false;
        }
    }

    private void dealScanMessage(UserInfo user, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Long ucUserId) {
        Boolean isSurvey = judgeSurveyStatus(drPatientBindDTO);

        if (null == ucUserId) {
            log.info("扫码当ucUserId为空新用户时");
            sendImproveInformationMsg(user, drPatientBindDTO, agencyId, isSurvey);
            return;
        }

        // 处理完善信息
        dealImproveInformationMsg(user, drPatientBindDTO, agencyId, ucUserId, isSurvey);
    }

    private void dealReserveMsg(String openId, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Long ucUserId) {
        if (null == ucUserId || null == drPatientBindDTO) {
            return;
        }

//        Long reserveId = cureFeignClientPlus.getUnFinishIdByUcPatientIdAndUcDoctorId(ucUserId, drPatientBindDTO.getUcDoctorId());
//
//        if (null != reserveId) {
//            // 发送文字消息
//            TextMessageDTO textMessageDTO = new TextMessageDTO();
//            textMessageDTO.setTouser(openId);
//            TextDetailMessageDTO textDetailMessageDTO = new TextDetailMessageDTO();
//            textDetailMessageDTO.setContent(String.format(weChatMessageProperties.getReserveTextMsg(), drPatientBindDTO.getDoctorName()));
//            textMessageDTO.setText(textDetailMessageDTO);
//            textMessageDTO.setLinkMsg(weChatMessageProperties.getReserveLinkMsg());
//            textMessageDTO.setPagePath(String.format(weChatMessageProperties.getReservePage(), reserveId));
//            weChatSendMessageService.sendTextCustomMessage(textMessageDTO, agencyId);
//
//            // 设置缓存
//            cureFeignClientPlus.setScanCache(reserveId);
//        }
        //复诊日当天扫码，核销复诊预约单
        ConsultCureWriteOffMqMsg msg = new ConsultCureWriteOffMqMsg();
        msg.setUcPatientId(ucUserId);
        msg.setUcDoctorId(drPatientBindDTO.getUcDoctorId());
        msg.setUcUserId(ucUserId);
        msg.setRole(AccountTypeEnum.PATIENT.getValue());
        String date = DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT);
        msg.setCancelReserveDate(date);
        msg.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_SCAN);
        msg.setSourceBusinessId(DateUtil.formatDate(new Date(), DateUtil.DAY_TIME_FORMAT) + "_" + ucUserId.toString() + "_" + drPatientBindDTO.getUcDoctorId().toString());
        log.info("扫码核销复诊日期：{}", msg);
        mqMessageHandler.sendMsg(cureWriteOffTopic, null, msg);

        Long cureReserveId = cureFeignClientPlus.getCureReserveId(ucUserId, drPatientBindDTO.getUcDoctorId());
        if (cureReserveId != null) {

            ReminderTemplateMsg reminderTemplateMsg = ReminderTemplateMsg.builder()
                    .doctorName(drPatientBindDTO.getDoctorName())
                    .content(weChatMessageProperties.getFollowupAppointmentCancelledTextMsg())
                    .build();
            reminderTemplateMsg.setOpenId(openId);
            log.info("复诊预约单核销提醒发送模板消息回调：{}", reminderTemplateMsg);
            templateNoticeService.miniTemplate(agencyId, reminderTemplateMsg, weChatMessageProperties.getMiniProgramAppId(), String.format(weChatMessageProperties.getFollowupAppointmentCancelledPath(), cureReserveId));
        }
    }

    private void dealImproveInformationMsg(UserInfo user, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Long ucUserId, Boolean isSurvey) {
        Boolean isImprovedInformation = patientUserFeignPlus.isImprovedInformation(ucUserId);
        log.info("dealImproveInformationMsg[]扫码处理完善信息user：{} drPatientBindDTO：{} agencyId：{} ucUserId：{} isSurvey:{} isImprovedInformation:{}", user, drPatientBindDTO, agencyId, ucUserId, isSurvey, isImprovedInformation);
        if (Boolean.FALSE.equals(isImprovedInformation)) {
            // 每次扫码医生完善个人信息-（未完善）
            log.info("dealImproveInformationMsg[]每次扫码医生完善个人信息-（未完善）");
            sendImproveInformationMsg(user, drPatientBindDTO, agencyId, isSurvey);

            if (null != drPatientBindDTO && Boolean.TRUE.equals(drPatientBindDTO.isBind())) {
                // 30 分钟后延迟消息

                WechatTextMessage improveInformationMessage = buildDefaultWechatTextMessage(agencyId, ucUserId, drPatientBindDTO);
                TextMessageDTO improveInformationMessageDTO = new TextMessageDTO();
                improveInformationMessageDTO.setTouser(user.getOpenId());
                TextDetailMessageDTO improveInformationTextDetailMessageDTO = new TextDetailMessageDTO();
                improveInformationTextDetailMessageDTO.setContent(weChatMessageProperties.getImproveInformationTextMsg());
                improveInformationMessageDTO.setText(improveInformationTextDetailMessageDTO);
                improveInformationMessageDTO.setLinkMsg(weChatMessageProperties.getImproveInformationLinkMsg());
                improveInformationMessageDTO.setPagePath(buildImproveInformationPagePath(drPatientBindDTO, agencyId, isSurvey));
                improveInformationMessage.setMessage(improveInformationMessageDTO);

                log.info("dealImproveInformationMsg[]未完善个人信息 患者：{}, doctorId:{} ，延时时间：{}, Message:{}", improveInformationMessage.getUcPatientId(), drPatientBindDTO.getDoctorId(), weChatMessageProperties.getImproveInformationDelayTopic(), improveInformationMessage);
                mqMessageHandler.sendSelfDefineDelayMsg(weChatMessageProperties.getImproveInformationDelayTopic(), "", weChatMessageProperties.getImproveInformationDelaySeconds(), improveInformationMessage);
            }
        } else {
            // 已完善信息且已绑定医生
            log.info("dealImproveInformationMsg[]已完善信息且已绑定医生drPatientBindDTO:{}", drPatientBindDTO);
            if (null != drPatientBindDTO) {
                // 绑定医生
//                String doctorPage = Boolean.TRUE.equals(isSurvey) && Boolean.TRUE.equals(drPatientBindDTO.isBind()) ? String.format(weChatMessageProperties.getChatRoomPage(), drPatientBindDTO.getDoctorName() + "云工作室", drPatientBindDTO.getDoctorName() + "云工作室", drPatientBindDTO.getGroupId()) :
//                        String.format(weChatMessageProperties.getDoctorPage(), drPatientBindDTO.getUcDoctorId(), drPatientBindDTO.getDoctorId(), agencyId, "");
                String doctorPage = String.format(weChatMessageProperties.getAccountRoomPage(), drPatientBindDTO.getUcDoctorId());
                if (!jumpResultNew){
                    doctorPage = String.format(weChatMessageProperties.getChatRoomPage(), UserUtil.getEmUserId(ucUserId, UserTypeEnum.PATIENT), drPatientBindDTO.getDoctorName() + "云工作室", drPatientBindDTO.getGroupId());
                }

                log.info("dealImproveInformationMsg[]sendCustomMsg[]openId:{} title:{} doctorPage:{} agencyId:{} thumbMediaId:{}",
                        user.getOpenId(),
                        String.format(weChatMessageProperties.getDoctorPageMsg(), drPatientBindDTO.getDoctorName()),
                        doctorPage,
                        agencyId,
                        weChatMessageProperties.getDoctorPageThumbMediaId(agencyId));
                sendCustomMsg(user.getOpenId(),
                        String.format(weChatMessageProperties.getDoctorPageMsg(), drPatientBindDTO.getDoctorName()),
                        doctorPage,
                        agencyId,
                        weChatMessageProperties.getDoctorPageThumbMediaId(agencyId));
            }
        }
    }

    private WechatTextMessage buildDefaultWechatTextMessage(Integer agencyId, Long ucUserId, DrPatientBindDTO drPatientBindDTO) {
        WechatTextMessage wechatTextMessage = new WechatTextMessage();
        wechatTextMessage.setAgencyId(agencyId);
        wechatTextMessage.setUcPatientId(ucUserId);
        wechatTextMessage.setUcDoctorId(drPatientBindDTO.getUcDoctorId());
        return wechatTextMessage;
    }

    private void sendImproveInformationMsg(UserInfo user, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Boolean isSurvey) {
        sendCustomMsg(user.getOpenId(), String.format(weChatMessageProperties.getImproveInformationMsg(), Optional.ofNullable(drPatientBindDTO).map(DrPatientBindDTO::getDoctorName).orElse(""))
                , buildImproveInformationPagePath(drPatientBindDTO, agencyId, isSurvey)
                , agencyId
                , weChatMessageProperties.getImproveInformationThumbMediaId(agencyId));
    }

    private String buildImproveInformationPagePath(DrPatientBindDTO drPatientBindDTO, Integer agencyId, Boolean isSurvey) {
        return String.format(weChatMessageProperties.getImproveInformationPage(), isSurvey ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue(), drPatientBindDTO.isBind() ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue(), Optional.ofNullable(drPatientBindDTO).map(DrPatientBindDTO::getUcDoctorId).orElse(0L), Optional.ofNullable(drPatientBindDTO).map(DrPatientBindDTO::getDoctorName).orElse(""), Optional.ofNullable(drPatientBindDTO).map(DrPatientBindDTO::getDoctorId).orElse(0L), agencyId, "");
    }

    private CustomMessageDTO buildCustomMessageDTO(String openId, String title, String pagePath, String thumbMediaId) {
        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setTouser(openId);
        MiniProgramCustomMessageDTO miniProgramCustomMessageDTO = new MiniProgramCustomMessageDTO();
        miniProgramCustomMessageDTO.setTitle(title);
        miniProgramCustomMessageDTO.setPagepath(pagePath);
        miniProgramCustomMessageDTO.setThumb_media_id(thumbMediaId);
        customMessageDTO.setMiniprogrampage(miniProgramCustomMessageDTO);
        return customMessageDTO;
    }

    private void sendCustomMsg(String openId, String title, String pagePath, Integer agencyId, String thumbMediaId) {
        CustomMessageDTO customMessageDTO = buildCustomMessageDTO(openId, title, pagePath, thumbMediaId);
        weChatSendMessageService.sendMiniPageCustomMessage(customMessageDTO, agencyId);
    }

    private void dealFirstSubscribeMessage(UserInfo user, Integer agencyId) {
        try {
            sendCustomMsg(user.getOpenId(), weChatMessageProperties.getFirstSubscribeMsg(), weChatMessageProperties.getHomepagePath(), agencyId, weChatMessageProperties.getFirstSubscribeThumbMediaId(agencyId));
        } catch (Exception e) {
            log.error("发送首次关注消息异常", e);
        }
    }

    private void dealTeamSpreadCode(UserInfo user, BindDoctorVO bindDoctorVO, Integer agencyId) {
        try {
            Long ucUserId = ucUserFacadePlus.getUcUserIdByUnionId(user.getUnionId(), AccountTypeEnum.PATIENT.getValue());
            if (ucUserId != null){
                doctorFeignClientPlus.patientJoinDoctorTeam(ucUserId, bindDoctorVO.getTeamId());
            } else {
                // 新用户记录缓存
                recordPatientSource(user.getUnionId(), bindDoctorVO.getBindSource());

                // 记录扫码团队信息
                recordDrTeam(user.getUnionId(), bindDoctorVO.getTeamId());
            }

            //加入团队发消息提醒患者跳转小程序完善信息
            LOGGER.info("扫码团队发送微信消息：agencyId：{}, openId:{}", agencyId, user.getOpenId());
            customMsgApiService.sendSystemMsg(agencyId, user.getOpenId(), buildJoinTeamContent(bindDoctorVO.getTeamId()));
        } catch (Exception e) {
            LOGGER.error("处理医生团队码回调逻辑异常", e);
        }
    }

    private String buildJoinTeamContent(Long teamId){
        String pathUrl = String.format(joinTeamPath, teamId);
        String content = String.format(replyJoinTeamMsg, doctorFeignClientPlus.getTeamNameById(teamId), pathUrl);
        LOGGER.info("加入团队发送消息:{}", content);
        return content;
    }

    private boolean checkTeamSpreadCode(BindDoctorVO bindDoctorVO) {
        return Objects.nonNull(bindDoctorVO) && Objects.nonNull(bindDoctorVO.getTeamId());
    }

    private void recordPatientSource(String unionId, Integer source) {
        try {
            //记录患者来源
            LOGGER.info("医生团队调用用户中心记录患者来源：unionId:{}", unionId);
            UcUserSourceInfoDTO ucUserSourceInfoDTO = new UcUserSourceInfoDTO();
            ucUserSourceInfoDTO.setDoctorId(0L);
            ucUserSourceInfoDTO.setUnionId(unionId);
            ucUserSourceInfoDTO.setSource(source);
            ucUserSourceFacade.recordSourceInfo(ucUserSourceInfoDTO);
        } catch (Exception e) {
            //记录患者来源
            LOGGER.error("医生团队调用用户中心记录患者来源异常：unionId:{} ", unionId, e);
        }
    }

    private void recordDrTeam(String unionId, Long teamId) {
        drTeamPatientCacheManager.setDrTeamNewUserCache(unionId, teamId);
    }

    private BindDoctorVO parseScene(String scene){
        BindDoctorVO bindDoctorVO = new BindDoctorVO();
        LOGGER.info("解析二维码参数：{}", scene);
        if (StringUtils.isBlank(scene)){
            LOGGER.info("解析二维码参数为空无需处理");
            return null;
        }
        if (scene.startsWith("qrscene_")){
            scene = scene.replace("qrscene_", "");
        }
        if (scene.contains(PaQrCodeEnum.INVITE.getValue())){
            String doctorIdAndSource = scene.replace(PaQrCodeEnum.INVITE.getValue(), "");
            //无绑定来源
            if (!doctorIdAndSource.contains(SOURCE_REPLACE)){
                bindDoctorVO.setDoctorId(Long.valueOf(doctorIdAndSource));
                //取医生
                bindDoctorVO.setBindSource(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue());
                return bindDoctorVO;
            }
            //有绑定来源 解析 invite_1001099-3  invite_doctorId_bindSource
            int index = doctorIdAndSource.indexOf(SOURCE_REPLACE);
            bindDoctorVO.setDoctorId(Long.valueOf(doctorIdAndSource.substring(0, index)));
            bindDoctorVO.setBindSource(Integer.valueOf(doctorIdAndSource.substring(index + 1)));
            return bindDoctorVO;
        } else if (scene.contains(PaQrCodeEnum.DR_TEAM.getValue())) {
            List<String> teamIdAndSource = CharSequenceUtil.split(scene.replace(PaQrCodeEnum.DR_TEAM.getValue(), ""), SOURCE_REPLACE);
            bindDoctorVO.setTeamId(Long.valueOf(teamIdAndSource.get(0)));
            bindDoctorVO.setBindSource(Integer.valueOf(teamIdAndSource.get(1)));
            return bindDoctorVO;
        }
        LOGGER.error("二维码参数异常：{}", scene);
        return null;
    }


    private boolean checkInvalid(Long doctorId, String openId, Integer agencyId) {
        if (Objects.nonNull(doctorId)){
            Integer agencyIdInDB = drRecordRelationService.selectAgencyIdByDoctorId(doctorId);
            if (!agencyIdInDB.equals(agencyId)) {
                LOGGER.info("医生二维码所属机构和医生所属机构不同，已失效，doctorId:{}， 二维码agencyId:{}, agencyId:{}", doctorId, agencyId, agencyIdInDB);
                customMsgApiService.sendSystemMsg(agencyId, openId, INVALID_QR_CODE_TIPS);
            }
            return agencyIdInDB.equals(agencyId);
        } else {
            return true;
        }
    }


    public Long checkUcUser(UserInfo user, Integer agencyId, String openId, String scene, String action) {
        //获取unionId
        String unionId = user.getUnionId();
        LOGGER.info("获取微信unionId：{}", unionId);
        //判断患者是否注册过
        LOGGER.info("根据unionId获取用户中心id  unionId：{}", unionId);
        Result<Long> result = ucUserFacade.getUcUserIdByUnionId(unionId, AccountTypeEnum.PATIENT.getValue());
        LOGGER.info("获取用户中心id resultCode:{}, msg:{}, date:{}", result.getCode(), result.getMsg(), result.getData());
        Long ucUserId = result.getData();
        if (ucUserId != null){
            if (Objects.equals(action, WeChatConstant.EventType.SUBSCRIBE)){
                LOGGER.info("老用户关注公众号更新openId, ucUserId:{}, openId:{}, agency:{}", ucUserId, openId, agencyId);
                if (StringUtils.isNotEmpty(openId)){
                    patientService.updateOpenId(ucUserId, openId, agencyId);
                }
            }

            Long doctorId = 0L;
            if (StringUtils.isNotEmpty(scene)) {
                BindDoctorVO bindDoctorVO = parseScene(scene);
                doctorId = bindDoctorVO.getDoctorId();
                LOGGER.info("【老用户{}】获取二维码医生参数doctorId:{}, agencyId:{}", ucUserId, doctorId, agencyId.toString());
            }

            try {
                //记录患者来源
                LOGGER.info("【老用户{}】调用用户中心记录患者来源：oldDoctorId:{}, unionId:{}", ucUserId, doctorId, unionId);
                UcUserSourceInfoDTO ucUserSourceInfoDTO = new UcUserSourceInfoDTO();
                Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build());
                Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult.getData().getUcDoctorId()).orElse(0L);
                LOGGER.info("【老用户{}】调用用户中心记录患者来源：newDoctorId:{}, unionId:{}", ucUserId, ucDoctorId, unionId);
                ucUserSourceInfoDTO.setDoctorId(ucDoctorId);
                ucUserSourceInfoDTO.setUnionId(unionId);
                ucUserSourceInfoDTO.setSource(parseScene(scene).getBindSource());
                ucUserSourceFacade.recordSourceInfo(ucUserSourceInfoDTO);
            } catch (Exception e) {
                //记录患者来源
                LOGGER.error("【老用户{}】调用用户中心记录患者来源异常：doctorId:{}, unionId:{} ", ucUserId, doctorId, unionId, e);
                e.printStackTrace();
            }
            return ucUserId;
        }else {

            LOGGER.info("患者未注册用户中心,记录缓存，发送认证消息，小程序跳转消息，openId:{}, unionId:{}, scene:{}, agencyId:{}", openId, unionId, scene, agencyId);
            //直接搜索关注公众号，无法获取doctorId，赋默认值
            Long doctorId = 0L;
            if (StringUtils.isNotEmpty(scene)){
                BindDoctorVO bindDoctorVO = parseScene(scene);
                doctorId = bindDoctorVO.getDoctorId();
                LOGGER.info("获取二维码医生参数doctorId:{}, agencyId:{}", doctorId, agencyId.toString());
            }

            try {
                //记录患者来源
                LOGGER.info("调用用户中心记录患者来源：oldDoctorId:{}, unionId:{}", doctorId, unionId);
                UcUserSourceInfoDTO ucUserSourceInfoDTO = new UcUserSourceInfoDTO();
                Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build());
                Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult.getData().getUcDoctorId()).orElse(0L);
                LOGGER.info("调用用户中心记录患者来源：newDoctorId:{}, unionId:{}", ucDoctorId, unionId);
                ucUserSourceInfoDTO.setDoctorId(ucDoctorId);
                ucUserSourceInfoDTO.setUnionId(unionId);
                ucUserSourceInfoDTO.setSource(parseScene(scene).getBindSource());
                ucUserSourceFacade.recordSourceInfo(ucUserSourceInfoDTO);
            } catch (Exception e) {
                //记录患者来源
                LOGGER.error("调用用户中心记录患者来源异常：doctorId:{}, unionId:{} ", doctorId, unionId, e);
                e.printStackTrace();
            }

            String doctorIdStr = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + user.getUnionId());
            String agencyIdStr = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_AGENCY_ID + user.getUnionId());
            String openIdStr = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_OPEN_ID + user.getUnionId());
            if (StringUtils.isEmpty(doctorIdStr) && doctorId != 0L){
                RedisUtil.valueOps().set(PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + user.getUnionId(), scene, WeChatCache.BIND_DOCTOR_CACHE_TIME);
            }
            if (StringUtils.isEmpty(agencyIdStr)){
                RedisUtil.valueOps().set(PatientCacheUtil.PATIENT_REGISTER_AGENCY_ID + user.getUnionId(), agencyId.toString(), WeChatCache.BIND_DOCTOR_CACHE_TIME);
            }
            if (StringUtils.isEmpty(openIdStr)){
                RedisUtil.valueOps().set(PatientCacheUtil.PATIENT_REGISTER_OPEN_ID + user.getUnionId(), openId, WeChatCache.BIND_DOCTOR_CACHE_TIME);
            }

            //发消息提醒患者跳转小程序注册
            LOGGER.info("发送微信消息：agencyId：{}, openId:{}", agencyId, openId);
            patientService.sendMessageByUserCenter(ucUserId, agencyId, openId, StringUtils.EMPTY);
            Doctor doctor = patientService.getDoctor(doctorId);
            patientService.sendAuthenticationMessage(doctor, agencyId, openId);
            return null;
        }
    }

    //获取二维码参数中的医生id与注册来源
/*    private static CodeParamVO getCodeParam(String scene){
        String resource = StringUtils.substringAfter(scene, CodeActionInfo.registerResource);
        String doctorId = StringUtils.substringBefore(scene.replace(PaQrCodeEnum.INVITE.getValue(), ""), CodeActionInfo.registerResource);
        return CodeParamVO.builder().resource(resource).doctorId(doctorId).build();
    }*/

    //区分患者分享的码与医生APP的码
//    public static void main(String[] args) {
//        String scene ="invite_1001331" + "_resource_1";
//        String oldScene ="invite_1001331";
//
//        System.out.println("scene 来源：" +StringUtils.substringAfter(scene, CodeActionInfo.registerResource));
//        System.out.println("scene 医生：" +StringUtils.substringBefore(scene.replace(PaQrCodeEnum.INVITE.getValue(), ""), CodeActionInfo.registerResource));
//
//        System.out.println("oldScene 来源："+ StringUtils.substringAfter(oldScene, CodeActionInfo.registerResource));
//        System.out.println("oldScene 医生：" +StringUtils.substringBefore(oldScene.replace(PaQrCodeEnum.INVITE.getValue(), ""), CodeActionInfo.registerResource));
//
//
//        System.out.println("scene param" +getCodeParam(scene));
//        System.out.println("oldScene param" +getCodeParam(oldScene));
//        System.out.println(StringUtils.isEmpty(getCodeParam(oldScene).getResource()));
//    }

}
