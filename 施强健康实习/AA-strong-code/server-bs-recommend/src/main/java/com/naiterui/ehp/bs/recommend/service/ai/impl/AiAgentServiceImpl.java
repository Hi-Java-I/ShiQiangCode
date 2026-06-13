package com.naiterui.ehp.bs.recommend.service.ai.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.ReserveStateEnum;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.ai.SceneInfoRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.im.GroupSimpleInfoResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.ai.AiCheckPreVerificationBO;
import com.naiterui.ehp.bs.recommend.bo.ai.AiSmsLinkBuildBO;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.constant.AiSceneConstant;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dto.MedicationRecomDetailDTO;
import com.naiterui.ehp.bs.recommend.dto.ai.AiAgentTestCardDTO;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDetailService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.ai.AIAgentService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.aiTrack.AiTrackEvent;
import com.naiterui.ehp.bs.recommend.service.eventTrace.aiTrack.AiTrackEventRecordFactory;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.AiSmsLinkContext;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.smslink.IAiSmsLinkStrategy;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.AiPreVerificationContext;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.IAiPreVerificationStrategy;
import com.naiterui.ehp.bs.recommend.util.AiAgentUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class AiAgentServiceImpl implements AIAgentService {

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private IDrMedicationRecomDetailService recomDetailService;

    @Resource
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private AiPreVerificationContext aiPreVerificationContext;

    @Resource
    private RedisTemplate<String, String> stringRedisTemplate;


    @Resource
    private AiSmsLinkContext aiSmsLinkContext;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Override
    public void sendPrescriptionWaitBuyAiAgentMsg(ImMsgInfoMqMsg imMsgInfoMqMsg) {
        String emUserId = imMsgInfoMqMsg.getEmUserId();
        if (ObjectUtil.isNull(imMsgInfoMqMsg)) {
            return;
        }
        //未知类型群id，只处理三方和私聊群的
        String groupId = imMsgInfoMqMsg.getGroupId();
        Long ucPatientId = imMsgInfoMqMsg.getUcPatientId();
        GroupSimpleInfoResponse groupSimpleInfoResponse = getPrivateGroupSimpleInfoByGroupId(groupId);
        //只处理私聊群消息
        if (ObjectUtil.isNull(groupSimpleInfoResponse)) {
            return;
        }
        String privateGroupId = groupSimpleInfoResponse.getGroupId();
        if (ObjectUtil.isNull(ucPatientId) && StrUtil.startWith(emUserId, UserUtil.EM_PATIENT_PREFIX)) {
            // 去掉首字母
            ucPatientId = Long.valueOf(StrUtil.subSuf(emUserId, 1));
        }
        if (ObjectUtil.isNotNull(ucPatientId) && !StrUtil.equals(privateGroupId, groupId)) {
            //三方群患者消息AI无需回复
            return;
        }
        Long ucDoctorId = groupSimpleInfoResponse.getUcDoctorId();
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.warn("获取群聊对应的医生UC_ID失败,privateGroupId:{}", privateGroupId);
            return;
        }
        // 1. 检查AI权限
        if (!BooleanUtil.isTrue(aiAgentProperties.checkGroupId(privateGroupId))) {
            log.warn("群聊id未配置AI权限功能,privateGroupId:{}", privateGroupId);
            return;
        }

        // 查询场景，没有进行中的场景会走私聊，需要查询是否有健管工单，有未完成的患者私聊工单，智能体就不进行回复
        AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId).patientUserId(ucPatientId).sceneState(AiSceneStatusTypeEnum.PROCEED.getType()).build();
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);
        //场景校验，并查看私聊是否打开服务
        long currentTimeMillis = System.currentTimeMillis();
        long chatStartTime = getChatStartTimeByScopeSecondsMillis(currentTimeMillis, aiAgentProperties.getChatMsgTimeScopeSeconds());
        Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(Lists.newArrayList(privateGroupId), chatStartTime, currentTimeMillis);
        if (CollUtil.isEmpty(aiSceneResponses) && Objects.equals(aiAgentProperties.getAiAgentPrivateChatSwitch(), Boolean.TRUE)) {
            List<WorkOrderInfoResp> workOrderInfoResps = queryDaPatientWorkOrderList(ucDoctorId, ucPatientId);
            if (CollUtil.isNotEmpty(workOrderInfoResps) || whetherChat) {
                log.info("存在未完成的工单，不存在进行中的场景，不进行ai回复, ucDoctorId:{}, ucPatientId:{},whetherChat:{}", ucDoctorId, ucPatientId, whetherChat);
                return;
            }
        } else {
            // 有进行中的场景，检查AI智能体服务开关
            if (!BooleanUtil.isTrue(checkPreWaitBuyAiAgentServiceSwitch(privateGroupId))) {
                log.warn("群聊未开启智能体服务开关,privateGroupId:{}", privateGroupId);
                return;
            }
        }

//        if (ObjectUtil.isNotNull(ucPatientId)) {
//            // 3.查询AI场景是否支持
//            AiSceneRequest aiSceneRequest = AiSceneRequest.builder().openState(1).doctorUserId(ucDoctorId).patientUserId(ucPatientId).sceneState(AiSceneStatusTypeEnum.PROCEED.getType()).build();
//            List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);
//            if (CollUtil.isEmpty(aiSceneResponses)) {
//                log.warn("用户在当前场景下无可用AI服务, ucDoctorId={}, ucPatientId={}", ucDoctorId, ucPatientId);
//                return;
//            }
//        }
        // 4.如果是bd或者健管消息，停止服务，一个小时后查看是否有聊天再唤起ai
        if (StrUtil.startWith(emUserId, UserUtil.EM_ASSISTANT_PREFIX) || StrUtil.startWith(emUserId, UserUtil.EM_DOCTOR_ASSISTANT_PREFIX)) {
            log.info("医助服务中断智能体,msgId:{}", imMsgInfoMqMsg.getMsgId());
            if (CollectionUtils.isEmpty(aiSceneResponses)){
                log.info("不存在进行中的智能体，医助服务中断智能体,msgId:{}", imMsgInfoMqMsg.getMsgId());
                return;
            }
            //关闭智能体开关
            preWaitBuyAiAgentServiceSwitch(privateGroupId, AiSceneConstant.CLOSE_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
            //发送1h mq,
            PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg = PreWaitBuyAiAgentServiceMqMsg.builder()
                    .ucPatientId(ObjectUtil.isNotNull(ucPatientId) ? ucPatientId : groupSimpleInfoResponse.getUcPatientId())
                    .ucDoctorId(ucDoctorId).assistantReplyInterrupt(Boolean.TRUE).times(AiSceneConstant.DEFAULT_TIMES)
                    .patientPrivateGroupId(privateGroupId).serviceRounds(AiSceneConstant.SECOND_ROUNDS)
                    .sceneCode(aiSceneResponses.get(0).getSceneCode())
                    .build();
            sendAiAgentDelayMq(aiAgentProperties.getAiAgentServicePostponeDelaySeconds(), agentServiceMqMsg);
            return;
        }
        //缓存患者最后一条消息
        String key = RedisKeyGenerator.genImGroupLastMsgCacheKey(imMsgInfoMqMsg.getGroupId());
        redisTemplate.opsForValue().set(key, imMsgInfoMqMsg.getMsgId(), 3, TimeUnit.MINUTES);

        // 5.AI回复
        sendAiAgentMsg(privateGroupId, ucPatientId, ucDoctorId, imMsgInfoMqMsg);
    }

    @Override
    public void startPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        if (ObjectUtil.isNull(agentServiceMqMsg)) {
            return;
        }
        //针对线上数据兼容，AI复诊后都有项目码
        if (Objects.isNull(agentServiceMqMsg.getSceneCode())) {
            agentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.TO_BE_PAY_ISSUANCE.getName());
        }

        //场景校验，智能体开关
        if (CollectionUtils.isNotEmpty(aiAgentProperties.getAiAgentScentNotCreateList()) && aiAgentProperties.getAiAgentScentNotCreateList().contains(agentServiceMqMsg.getSceneCode())) {
            log.info("场景开关关闭，该类型不服务：{}", aiAgentProperties.getAiAgentScentNotCreateList());
            return;
        }

        //判断是否满足智能体发放逻辑
        if (Boolean.FALSE.equals(checkFlagReturn(agentServiceMqMsg))) {
            log.info("不符合决策场景，不发放");
            return;
        }

        if (BooleanUtil.isTrue(agentServiceMqMsg.getAssistantReplyInterrupt())) {
            //处理处方代购智能体中断恢复场景
            handleAiAgentInterrupt(agentServiceMqMsg);
            return;
        }
        Date prePushTime = agentServiceMqMsg.getPrePushTime();
        Long ucPatientId = agentServiceMqMsg.getUcPatientId();
        Long ucDoctorId = agentServiceMqMsg.getUcDoctorId();
        Integer times = agentServiceMqMsg.getTimes();
        long currentTimeMillis = System.currentTimeMillis();

        //医患三方群、私聊群
        List<GroupBaseInfoVO> groupBaseInfoVOS = getPatientAndDoctorGroup(ucPatientId, ucDoctorId);
        if (ObjectUtil.isNull(groupBaseInfoVOS)) {
            log.error("处方待购智能体服务医患群聊信息不存在,{}", JSONUtil.toJsonStr(agentServiceMqMsg));
            return;
        }
        List<String> groupIds = groupBaseInfoVOS.stream().map(GroupBaseInfoVO::getGroupId).collect(Collectors.toList());

        List<GroupBaseInfoVO> collect = groupBaseInfoVOS.stream().filter(g -> ObjectUtil.equals(g.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())).collect(Collectors.toList());
        GroupBaseInfoVO groupBaseInfoVO = collect.get(0);
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            log.error("ai主动服务不存在患者医助私聊群,{}", JSONUtil.toJsonStr(agentServiceMqMsg));
            return;
        }
        String patientPrivateGroupId = groupBaseInfoVO.getGroupId();
        //前置条件校验
        IAiPreVerificationStrategy strategy = aiPreVerificationContext.getStrategy(agentServiceMqMsg.getSceneCode());
        Boolean checkBoolean = strategy.checkPreVerification(buildAiCheckPreVerification(ucPatientId, ucDoctorId));
        if (Objects.equals(Boolean.FALSE, checkBoolean)) {
            //终止服务
            log.info("失效终止智能体服务,parentSn:{}", agentServiceMqMsg.getParentSn());
            aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
            return;
        }
        if (BooleanUtil.isTrue(agentServiceMqMsg.getTerminatesAiAgent())) {
            log.info("智能体服务终止,parentSn:{}", agentServiceMqMsg.getParentSn());
            aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
            return;
        }
        if (ObjectUtil.isNull(agentServiceMqMsg.getServiceRounds())) {
            //补充诊疗：场景注册扫码立马注册，主动服务1h后，查询前半小时是否有聊天
            //确认复诊日期：预约单产生立马注册，主动服务1h后，查询前半小时是否有聊天
            //其他的都是对应场景立马注册，主动服务5分钟后，查询5分钟内是否有聊天
            Long chatStartTime = prePushTime.getTime();
            if (aiAgentProperties.getChatMsgTimeBySceneCode().contains(agentServiceMqMsg.getSceneCode())) {
                chatStartTime = getChatStartTimeByScopeSecondsMillis(currentTimeMillis, aiAgentProperties.getChatMsgTimeScopeSeconds());
            }
            Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(groupIds, chatStartTime, currentTimeMillis);
            log.info("首次判断智能体是否存在聊天记录,parentSn:{}, groupIds:{}, whetherChat:{}", agentServiceMqMsg.getParentSn(), groupIds, whetherChat);
            PreWaitBuyAiAgentServiceMqMsg mqMsg = buildPreWaitBuyAiAgentServiceMqMsg(agentServiceMqMsg);
            Long delayTime = 0L;
            if (BooleanUtil.isTrue(whetherChat)) {
                //存在聊天
                mqMsg.setServiceRounds(AiSceneConstant.FIRST_ROUNDS);
                //延迟半小时
                delayTime = aiAgentProperties.getAiAgentServicePostponeDelaySeconds();
            } else {
                //不存在医患聊天，AI主动触达，短信延迟1小时
                aiActiveTriggering(patientPrivateGroupId, ucDoctorId, ucPatientId, agentServiceMqMsg);
                //打开服务开关
                mqMsg.setServiceRounds(AiSceneConstant.SECOND_ROUNDS);
                mqMsg.setProactivelyReachingOut(Boolean.TRUE);
                preWaitBuyAiAgentServiceSwitch(patientPrivateGroupId, AiSceneConstant.OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
                delayTime = aiAgentProperties.getAiAgentServiceSmsDelaySeconds();
            }
            mqMsg.setTimes(AiSceneConstant.DEFAULT_TIMES);
            sendAiAgentDelayMq(delayTime, mqMsg);
            log.info("待购智能体首发轮次,serviceRounds:{}", agentServiceMqMsg.getServiceRounds());
        } else if (ObjectUtil.equals(agentServiceMqMsg.getServiceRounds(), AiSceneConstant.FIRST_ROUNDS)) {
            if (ObjectUtil.equals(agentServiceMqMsg.getTimes(), AiSceneConstant.DEFAULT_TIMES)) {
                //第一轮
                Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(groupIds, getChatStartTimeMillis(currentTimeMillis), currentTimeMillis);
                if (BooleanUtil.isTrue(whetherChat)) {
                    //存在沟通,30分钟后看记录
                    PreWaitBuyAiAgentServiceMqMsg mqMsg = buildPreWaitBuyAiAgentServiceMqMsg(agentServiceMqMsg);
                    sendAiAgentDelayMq(aiAgentProperties.getAiAgentServicePostponeDelaySeconds(), mqMsg);
                } else {
                    //主动触达后延迟5min检查是否已读
                    aiActiveTriggeringAndDelayCheckRead(patientPrivateGroupId, agentServiceMqMsg);
                    preWaitBuyAiAgentServiceSwitch(patientPrivateGroupId, AiSceneConstant.OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
                }
            } else {
                //发送短信
                sendSms(getSmsLinkBySceneCode(ucDoctorId, ucPatientId, agentServiceMqMsg.getSceneCode()));
                aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
            }
        } else if (ObjectUtil.equals(agentServiceMqMsg.getServiceRounds(), AiSceneConstant.SECOND_ROUNDS)) {
            if (BooleanUtil.isTrue(agentServiceMqMsg.getCheckPatientReadMsg())) {
                // 检查患者是否已读AI主动触达消息
                checkPatientReadAiMsg(patientPrivateGroupId, agentServiceMqMsg, ucPatientId);
            } else if (BooleanUtil.isTrue(agentServiceMqMsg.getAssistantReplyInterrupt())) {
                Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(groupIds, getChatStartTimeMillis(currentTimeMillis), currentTimeMillis);
                if (!BooleanUtil.isTrue(whetherChat)) {
                    preWaitBuyAiAgentServiceSwitch(patientPrivateGroupId, AiSceneConstant.OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
                    return;
                }
                //顺延半小时
                PreWaitBuyAiAgentServiceMqMsg mqMsg = buildPreWaitBuyAiAgentServiceMqMsg(agentServiceMqMsg);
                sendAiAgentDelayMq(aiAgentProperties.getAiAgentServicePostponeDelaySeconds(), mqMsg);
            } else if (ObjectUtil.equals(agentServiceMqMsg.getTimes(), AiSceneConstant.DEFAULT_TIMES)) {
                Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(groupIds, getChatStartTimeMillis(currentTimeMillis), currentTimeMillis);
                if (BooleanUtil.isTrue(whetherChat)) {
                    //终止ai服务
                    sendSms(getSmsLinkBySceneCode(ucDoctorId, ucPatientId, agentServiceMqMsg.getSceneCode()));
                    aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
                    return;
                }
                // 检查患者是否已读AI主动触达消息
                checkPatientReadAiMsg(patientPrivateGroupId, agentServiceMqMsg, ucPatientId);
            } else if (times > 3) {
                log.info("服务轮次超过3次直接终止智能体，parentS:{}", agentServiceMqMsg.getParentSn());
                aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
            }
        }
    }

    private void sendFollowupMq(Long ucDoctorId, Long ucPatientId, String patientPrivateGroupId, String sceneCode) {
        AiSceneCodeWorkOrderTypeEnum aiSceneCodeWorkOrderTypeEnum = AiSceneCodeWorkOrderTypeEnum.getBacklogTypeEnumByName(sceneCode);
        if (Objects.isNull(aiSceneCodeWorkOrderTypeEnum)) {
            log.error("场景不存在,sceneCode:{}", sceneCode);
            return;
        }
        switch (aiSceneCodeWorkOrderTypeEnum) {
            case FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE:
                //若患者未确认复诊时间，系统自动确认
                sendFollowupDateUnConfirmMq(ucDoctorId, ucPatientId, patientPrivateGroupId, sceneCode);
                break;
            case SUPPLEMENT_MEDICAL_RECORD_ISSUANCE:
                //补充默认14天后未复诊日且诊断为暂无
                sendSupplementMedicalRecordMq(ucDoctorId, ucPatientId, patientPrivateGroupId, sceneCode);
                break;
            default:
                break;
        }
    }

    private void sendSupplementMedicalRecordMq(Long ucDoctorId, Long ucPatientId, String patientPrivateGroupId, String sceneCode) {
        try {
            AutoSupplementMedicalRecordMsg msg = new AutoSupplementMedicalRecordMsg();
            msg.setUcDoctorId(ucDoctorId);
            msg.setUcPatientId(ucPatientId);
            msg.setSceneCode(sceneCode);
            msg.setGroupId(patientPrivateGroupId);
            mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getSupplementMedicalRecordTopic(), null, mqTopicConfig.getSupplementMedicalRecordDelaySeconds(), msg);
            log.info("发送诊疗记录自动补充MQ成功,msg:{}", msg);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendFollowupDateUnConfirmMq(Long ucDoctorId, Long ucPatientId, String patientPrivateGroupId, String sceneCode) {
        try {
            CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
            if (Objects.isNull(cureReserveInfoResponse)) {
                log.warn("未查询到患者最近一次复诊信息,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
                return;
            }

            AutoConfirmFollowupDateMsg msg = new AutoConfirmFollowupDateMsg();
            msg.setUcDoctorId(ucDoctorId);
            msg.setUcPatientId(ucPatientId);
            msg.setSceneCode(sceneCode);
            msg.setGroupId(patientPrivateGroupId);
            msg.setCureReserveId(cureReserveInfoResponse.getReserveId());
            mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getFollowupDateDelayTopic(), null, mqTopicConfig.getFollowupDateDelaySeconds(), msg);
            log.info("发送复诊日期自动确认MQ成功,msg:{}", msg);
        } catch (Exception e) {
            log.error("发送复诊日期自动确认MQ异常:", e);
        }

    }

    @Override
    public void stopPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        aiAgentAllTerminates(agentServiceMqMsg.getUcDoctorId(), agentServiceMqMsg.getUcPatientId(), agentServiceMqMsg.getPatientPrivateGroupId(), agentServiceMqMsg.getSceneCode());
    }

    @Override
    public void startPreWaitBuyAiAgentTestSendSms(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        sendSms(getSmsLinkBySceneCode(agentServiceMqMsg.getUcDoctorId(), agentServiceMqMsg.getUcPatientId(), agentServiceMqMsg.getSceneCode()));
    }

    @Override
    public void startPreWaitBuyAiAgentTestSendAiMsg(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        Long ucDoctorId = agentServiceMqMsg.getUcDoctorId();
        Long ucPatientId = agentServiceMqMsg.getUcPatientId();
        String patientPrivateGroupId = agentServiceMqMsg.getPatientPrivateGroupId();
        if (StrUtil.isEmpty(patientPrivateGroupId)) {
            GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            if (ObjectUtil.isNotNull(groupBaseInfoVO)) {
                patientPrivateGroupId = groupBaseInfoVO.getGroupId();
            }
        }
        AiSceneActiveTriggerTypeEnum activeType = AiSceneActiveTriggerTypeEnum.getTypeEnumByCode(agentServiceMqMsg.getSceneCode());
        if (Objects.isNull(activeType)) {
            log.error("ai主动触达消息，主动策略不存在,patientPrivateGroupId:{}", patientPrivateGroupId);
            return;
        }
        String aiMessage = aiAssistantFeignPlus.call(patientPrivateGroupId, ucPatientId, ucDoctorId, StrUtil.EMPTY, activeType.getTriggerService());
        if (StrUtil.isEmpty(aiMessage)) {
            log.error("ai主动触达消息为空,patientPrivateGroupId:{}", patientPrivateGroupId);
            return;
        }
        if (aiMessage.contains(AiSceneConstant.DRUG_INFORMATION_TAG)) {
            //查询医患未购药品信息
            Set<String> prescriptionSkuNames = getPrescriptionSkuName(ucDoctorId, ucPatientId);
            if (CollUtil.isNotEmpty(prescriptionSkuNames)) {
                if (prescriptionSkuNames.contains(AiSceneConstant.CHINESE_MEDICATION_PRESCRIPTION_STR)) {
                    aiMessage = aiMessage.replace(AiSceneConstant.DRUG_INFORMATION_TAG, AiSceneConstant.CHINESE_MEDICATION_PRESCRIPTION_STR);
                } else {
                    aiMessage = aiMessage.replace(AiSceneConstant.DRUG_INFORMATION_TAG, "(" + String.join("、", prescriptionSkuNames) + ")");
                }
            }
        }
        PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(aiMessage, ucPatientId, ucDoctorId, AiSceneConstant.ACTIVE_SERVICE);
        MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                ImAdminEnum.AI_ASSISTANT.getValue(),
                patientPrivateGroupId,
                MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                BeanUtil.beanToMap(message, false, false)
        );
        log.info("测试主动触达消息,msgId:{}", msgVO.getMsgId());
    }

    @Override
    public void sendAiAgentCommonService(PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg, AiSceneRequest request) {
        aiAgentUtil.sendAiAgentCommonService(aiAgentServiceMqMsg, request);
    }

    @Override
    public void sendAiCardTest(AiAgentTestCardDTO aiAgentTestCardDTO) {
        Long ucDoctorId = aiAgentTestCardDTO.getUcDoctorId();
        Long ucPatientId = aiAgentTestCardDTO.getUcPatientId();
        Integer cardType = aiAgentTestCardDTO.getCardType();
        String aiMessage = "";
        if (Objects.equals(cardType, AIAgentMsgClickEventEnum.SUPPLEMENTARY_MEDICAL_RECORDS.getType())) {
            aiMessage = "您好，如您已就诊请补充诊疗记录，如未就诊请忽略。[补充诊疗记录]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.CHANGE_FOLLOWUP_VISIT.getType())) {
            aiMessage = "您好，为了保障治疗周期及疗效，医生建议【2025年7月20日，线上复诊】，您看这个时间方便吗？如有特殊情况，我们可以帮您协调。[修改日期][确认日期]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.CHANGE_FOLLOWUP_OK.getType())) {
            aiMessage = "您好，为了保障治疗周期及疗效，医生建议【2025年7月20日，线上复诊】，您看这个时间方便吗？如有特殊情况，我们可以帮您协调。[修改日期][确认日期]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.APPOINTMENT_REGISTRATION.getType())) {
            aiMessage = "您好，为了保障治疗周期及疗效，医生建议【2025年7月20日，线上复诊】，您看这个时间方便吗？如有特殊情况，我们可以帮您协调。[去预约挂号]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.INQUIRE_DOCTOR.getType())) {
            aiMessage = "您好，您的复诊日已到，近期是否有时间复诊呢？[咨询医生]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.SUPPLEMENTARY_FOLLOWUP_DATE.getType())) {
            aiMessage = "您好，昨日您前往医院就诊了吗？如已就诊，请[填写下次复诊日期]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.GO_UNITE_DETAILS.getType())) {
            aiMessage = "为了不影响后续治疗效果，避免用药中断，可以提前办理续方哦！[去续方]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.CHANGE_ADDRESS.getType())) {
            aiMessage = "您可以点击按钮[修改收货地址]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.VIEW_ORDER.getType())) {
            aiMessage = "您可以点击按钮[查看订单]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.INVOICE.getType())) {
            aiMessage = "您可以点击按钮[开具发票]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.TRACK_SHIPMENT.getType())) {
            aiMessage = "您可以点击按钮[查看物流]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.RE_INVOICE.getType())) {
            aiMessage = "您可以点击按钮[重新开发票]";
        } else if (Objects.equals(cardType, AIAgentMsgClickEventEnum.FOLLOW_OFFICIAL_ACCOUNT.getType())) {
            aiMessage = "您可以点击按钮[关注公众号]";
        } else {
            aiMessage = "";
        }

        if (StringUtils.isBlank(aiMessage)) {
            return;
        }

        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(groupBaseInfoVO) || Objects.isNull(groupBaseInfoVO.getGroupId())) {
            return;
        }
        PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(aiMessage, ucPatientId, ucDoctorId, AiSceneConstant.PASSIVE_SERVICE);
        MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                ImAdminEnum.AI_ASSISTANT.getValue(),
                groupBaseInfoVO.getGroupId(),
                MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                BeanUtil.beanToMap(message, false, false)
        );
        return;
    }

    private GroupSimpleInfoResponse getPrivateGroupSimpleInfoByGroupId(String groupId) {
        if (StrUtil.isBlank(groupId)) {
            log.warn("getUcDoctorIdByGroupId: groupId is blank");
            return null;
        }
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByGroupId(groupId);
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            log.warn("Remote group info not found for groupId: {}", groupId);
            return null;
        }
        if (ObjectUtil.notEqual(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) && ObjectUtil.notEqual(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            log.warn("ai回复不处理该群聊类型,groupId:{},groupType:{}", groupBaseInfoVO.getGroupId(), groupBaseInfoVO.getGroupType());
            return null;
        }
        if (ObjectUtil.equals(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()), StrUtil.toString(groupBaseInfoVO.getOwner()), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        }
        Long ucDoctorId = extractUcDoctorId(groupBaseInfoVO);
        if (ucDoctorId == null || ucDoctorId <= 0) {
            log.warn("Invalid ucDoctorId extracted for groupId: {}, doctorId: {}", groupId, ucDoctorId);
            return null;
        }
        return GroupSimpleInfoResponse.builder()
                .groupId(groupBaseInfoVO.getGroupId())
                .groupType(groupBaseInfoVO.getGroupType())
                .ucPatientId(extractUcPatientId(groupBaseInfoVO))
                .ucDoctorId(ucDoctorId).build();
    }

    @Override
    public void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg dto) {
        log.info("保存并发放主动服务入参获取：{}", dto);
        if (Objects.isNull(dto) || Objects.isNull(dto.getSceneCode()) || Objects.isNull(dto.getUcDoctorId()) || Objects.isNull(dto.getUcPatientId())) {
            return;
        }

        AiSceneRequest request = new AiSceneRequest();
        request.setSceneCode(dto.getSceneCode());
        request.setPatientUserId(dto.getUcPatientId());
        request.setDoctorUserId(dto.getUcDoctorId());
        request.setOpenState(1);
        List<Integer> statesList = new ArrayList<>();
        statesList.add(AiSceneStatusTypeEnum.WAIT_START.getType());
        statesList.add(AiSceneStatusTypeEnum.START.getType());
        statesList.add(AiSceneStatusTypeEnum.PROCEED.getType());
        request.setSceneStates(statesList);
        List<AiSceneResponse> aiSceneList = aiAssistantFeignPlus.aiSceneList(request);
        if (CollectionUtils.isEmpty(aiSceneList)) {
            //发放主动服务
            PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
            preWaitBuyAiAgentServiceMqMsg.setCureReserveId(Objects.isNull(dto.getCureReserveId()) ? null : dto.getCureReserveId());
            preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(dto.getUcDoctorId());
            preWaitBuyAiAgentServiceMqMsg.setUcPatientId(dto.getUcPatientId());
            preWaitBuyAiAgentServiceMqMsg.setSceneCode(dto.getSceneCode());
            preWaitBuyAiAgentServiceMqMsg.setPrePushTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
            preWaitBuyAiAgentServiceMqMsg.setUnConfirmDateBuy(Objects.isNull(dto.getUnConfirmDateBuy()) ? null : dto.getUnConfirmDateBuy());
            preWaitBuyAiAgentServiceMqMsg.setUnConfirmDateDelaySeconds(Objects.isNull(dto.getUnConfirmDateDelaySeconds()) ? null : dto.getUnConfirmDateDelaySeconds());
            //场景注册
            SceneInfoRequest sceneInfoRequest = SceneInfoRequest.builder()
                    .businessType(AiSceneBusinessTypeEnum.CURE_RESERVE.getCode()).businessId(Objects.isNull(dto.getCureReserveId()) ? null : dto.getCureReserveId().toString())
                    .prePushTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate())
                    .groupId(Optional.ofNullable(imRemotePlus.getGroupBaseInfoByBusinessInfo(dto.getUcPatientId(), StrUtil.toString(dto.getUcDoctorId()), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())).map(GroupBaseInfoVO::getGroupId).orElse(null)).build();
            request.setSceneInfo(JSONUtil.toJsonStr(sceneInfoRequest));
            request.setOpenState(null);
            request.setBusinessId(Objects.isNull(dto.getCureReserveId()) ? null : dto.getCureReserveId().toString());

            //发放主动服务+场景注册，消费
            sendAiAgentCommonService(preWaitBuyAiAgentServiceMqMsg, request);
        }else {
            log.info("存在进行中的场景，不进行智能体创建：{}", dto);
        }
    }

    @Override
    public void startAiAgentSaveService(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg) {
        IAiPreVerificationStrategy strategy = aiPreVerificationContext.getStrategy(aiSaveAgentServiceMqMsg.getSceneCode());
        Boolean checkBoolean = strategy.checkPreVerification(buildAiCheckPreVerification(aiSaveAgentServiceMqMsg.getPatientUserId(), aiSaveAgentServiceMqMsg.getDoctorUserId()));
        if (Objects.equals(Boolean.FALSE, checkBoolean)){
            //前置校验不通过，也不注册场景
            log.info("startAiAgentSaveService前置校验不通过，不注册场景：{}",aiSaveAgentServiceMqMsg);
            return;
        }

        //查询是否存在智能体
        AiSceneRequest request = new AiSceneRequest();
        request.setSceneCode(aiSaveAgentServiceMqMsg.getSceneCode());
        request.setPatientUserId(aiSaveAgentServiceMqMsg.getPatientUserId());
        request.setDoctorUserId(aiSaveAgentServiceMqMsg.getDoctorUserId());
        request.setOpenState(1);
        List<Integer> statesList = new ArrayList<>();
        statesList.add(AiSceneStatusTypeEnum.WAIT_START.getType());
        statesList.add(AiSceneStatusTypeEnum.START.getType());
        statesList.add(AiSceneStatusTypeEnum.PROCEED.getType());
        request.setSceneStates(statesList);
        List<AiSceneResponse> aiSceneList = aiAssistantFeignPlus.aiSceneList(request);
        if (CollectionUtils.isNotEmpty(aiSceneList)){
            log.info("消费时发现存在进行中的场景，不进行智能体创建：{}", aiSaveAgentServiceMqMsg);
            return;
        }
        AiSceneRequest aiSceneRequest = BeanUtil.copyProperties(aiSaveAgentServiceMqMsg, AiSceneRequest.class);
        aiAssistantFeignPlus.aiSceneSave(aiSceneRequest);
    }

    @Override
    public void aiPostAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        if (Objects.isNull(agentServiceMqMsg) || Objects.isNull(agentServiceMqMsg.getUcPatientId()) || Objects.isNull(agentServiceMqMsg.getUcDoctorId()) || Objects.isNull(agentServiceMqMsg.getSceneCode())) {
            log.info("aiPostAgentService 参数缺失 agentServiceMqMsg:{}", agentServiceMqMsg);
            return;
        }
        //根据医患+场景获取参数填充
        AiSceneRequest request = new AiSceneRequest();
        request.setSceneCode(agentServiceMqMsg.getSceneCode());
        request.setPatientUserId(agentServiceMqMsg.getUcPatientId());
        request.setDoctorUserId(agentServiceMqMsg.getUcDoctorId());
        request.setSceneState(AiSceneStatusTypeEnum.START.getType());
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(request);
        if (CollectionUtils.isEmpty(aiSceneResponses)) {
            log.info("aiPostAgentService 不存在启用的场景:{}", agentServiceMqMsg);
            return;
        }
        AiSceneResponse aiSceneResponse = aiSceneResponses.get(0);
        if (Objects.equals(aiSceneResponse.getSceneCode(), AiSceneActiveTriggerTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getCode())
                || Objects.equals(aiSceneResponse.getSceneCode(), AiSceneActiveTriggerTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getCode())
                || Objects.equals(aiSceneResponse.getSceneCode(), AiSceneActiveTriggerTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getCode())) {
            if (StrUtil.isBlank(aiSceneResponse.getBusinessId())) {
                log.info("aiPostAgentService 不存在对应业务场景:{}", aiSceneResponse);
                return;
            }
            agentServiceMqMsg.setCureReserveId(Long.valueOf(aiSceneResponse.getBusinessId()));
        }

        if (StrUtil.isBlank(aiSceneResponse.getSceneInfo())) {
            agentServiceMqMsg.setPrePushTime(aiSceneResponse.getSceneStartTime());
        } else {
            SceneInfoRequest sceneInfoRequest = JSONObject.parseObject(aiSceneResponse.getSceneInfo(), SceneInfoRequest.class);
            if (Objects.isNull(sceneInfoRequest) || Objects.isNull(sceneInfoRequest.getPrePushTime())) {
                agentServiceMqMsg.setPrePushTime(aiSceneResponse.getSceneStartTime());
            } else {
                agentServiceMqMsg.setPrePushTime(sceneInfoRequest.getPrePushTime());
            }
        }
        startPreWaitBuyAiAgentService(agentServiceMqMsg);
    }

    private List<WorkOrderInfoResp> queryDaPatientWorkOrderList(Long ucDoctorId, Long ucPatientId) {
        QueryWorkOrderListReq request = new QueryWorkOrderListReq();
        request.setType(WorkOrderType.DA_FOLLOW.getCode());
        // request.setBusinessType(WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode());
        request.setStates(Stream.of(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode(), WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        return doctorAssistantRemotePlus.queryWorkOrderList(request);
    }

    // 提取医生ID逻辑
    private Long extractUcDoctorId(GroupBaseInfoVO groupBaseInfoVO) {
        Integer groupType = groupBaseInfoVO.getGroupType();
        if (ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(groupType)) {
            return groupBaseInfoVO.getOwner();
        } else if (ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(groupType)) {
            String businessId = groupBaseInfoVO.getGroupBusinessId();
            return StrUtil.isNotBlank(businessId) ? Long.valueOf(businessId) : null;
        }
        return null;
    }

    // 提取患者ID逻辑（可用于缓存完整信息）
    private Long extractUcPatientId(GroupBaseInfoVO groupBaseInfoVO) {
        Integer groupType = groupBaseInfoVO.getGroupType();
        if (ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(groupType)) {
            String businessId = groupBaseInfoVO.getGroupBusinessId();
            return StrUtil.isNotBlank(businessId) ? Long.valueOf(businessId) : null;
        } else if (ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(groupType)) {
            return groupBaseInfoVO.getOwner();
        }
        return null;
    }

    /**
     * 发送AI正在生成中的占位消息
     */
    private void sendAiGeneratingCmdMsg(String groupId) {
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo(groupId);
        cmdMessageDTO.setAction(MsgTypeEnum.AI_GENERATING_IN_PROGRESS_NOTICE.getBusinessType());
        Map<String, Object> data = new HashMap<>();
        DateTime dateTime = cn.hutool.core.date.DateUtil.offsetSecond(cn.hutool.core.date.DateUtil.date(), aiAgentProperties.getAiMsgInInputShowSeconds());
        data.put("expireTime", DateUtil.formatDate(dateTime, DateUtil.DATE_TIME_FORMAT));
        cmdMessageDTO.setData(data);
        try {
            MsgVO cmdMsg = imRemotePlus.sendCmdMessage(cmdMessageDTO);
            log.info("AI占位消息已发送, msgId={}, groupId={}", cmdMsg.getMsgId(), groupId);
        } catch (Exception e) {
            log.warn("发送AI占位消息失败, groupId={}", groupId, e);
        }
    }

    /**
     * 构建处方AI消息对象（含按钮事件处理）
     */
    private PrescriptionWaitBuyAiAgentMessage buildPrescriptionMessage(String aiMessage, Long ucPatientId, Long ucDoctorId, Integer serviceType) {
        PrescriptionWaitBuyAiAgentMessage message = new PrescriptionWaitBuyAiAgentMessage();
        message.setUcPatientId(ucPatientId);
        message.setUcDoctorId(ucDoctorId);
        List<PrescriptionWaitBuyAiAgentMessage.ClickEvent> events = new ArrayList<>();
        // 用 description 直接匹配关键字，无需额外字段或 if else
        for (AIAgentMsgClickEventEnum eventEnum : AIAgentMsgClickEventEnum.values()) {
            // 例如 "转人工"
            String eventName = eventEnum.getEventName();
            if (StringUtils.isBlank(eventName)) {
                continue;
            }
            // 对应 AiSceneConstant 中的标记，如 "[转人工]"
            String keyword = "[" + eventName + "]";
            if (aiMessage.contains(keyword)) {
                events.add(buildClickEvent(eventEnum));
                // 这里使用 replace 而不是 replaceAll，确保精确替换方括号内的标记
                aiMessage = aiMessage.replace(keyword, StrUtil.EMPTY);
            }
        }
        message.setTextContent(StrUtil.trim(aiMessage));
        message.setToPatientEvents(events);
        message.setAgentServiceType(serviceType);
        return message;
    }


    /**
     * 构建点击事件对象
     */
    private PrescriptionWaitBuyAiAgentMessage.ClickEvent buildClickEvent(AIAgentMsgClickEventEnum eventEnum) {
        return PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder()
                .eventName(eventEnum.getEventName())
                .type(eventEnum.getType())
                .value(eventEnum.getValue())
                .build();
    }

    private List<GroupBaseInfoVO> getPatientAndDoctorGroup(Long ucPatientId, Long ucDoctorId) {
        if (ObjectUtil.hasNull(ucPatientId, ucDoctorId)) {
            log.error("医患用户中心id不能为空");
            return Collections.emptyList();
        }
        GroupBaseInfoVO patientPrivateGroup = imRemotePlus.getGroupBaseInfoByBusinessInfo(
                ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        GroupBaseInfoVO doctorGroup = imRemotePlus.getGroupBaseInfoByBusinessInfo(
                ucDoctorId, StrUtil.toString(ucPatientId), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        return Stream.of(patientPrivateGroup, doctorGroup)
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
    }

    private void preWaitBuyAiAgentServiceSwitch(String groupId, Integer type) {
        log.warn("处方待购智能体服务开关控制,groupId:{},type:{}", groupId, type);
        String key = RedisKeyGenerator.genImGroupPreWaitBuyAiAgentSwitchKey(groupId);
        if (ObjectUtil.equals(AiSceneConstant.OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH, type)) {
            redisTemplate.opsForValue().set(key, 1, 2, TimeUnit.DAYS);
        } else if (ObjectUtil.equals(AiSceneConstant.CLOSE_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH, type)) {
            redisTemplate.delete(key);
        }
    }

    private Boolean checkPreWaitBuyAiAgentServiceSwitch(String groupId) {
        String key = RedisKeyGenerator.genImGroupPreWaitBuyAiAgentSwitchKey(groupId);
        return redisTemplate.hasKey(key);
    }

    private void aiAgentTerminatesService(Long ucDoctorId, Long ucPatientId, String groupId, String sceneCode) {
        log.info("关闭智能体服务场景，ucDoctorId:{}, ucPatientId:{}, groupId:{}", ucDoctorId, ucPatientId, groupId);
        if (Objects.equals(sceneCode, AiSceneCodeWorkOrderTypeEnum.TO_BE_PAY_ISSUANCE.getName())) {
            List<String> parentSn = instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(ucDoctorId, ucPatientId);
            if (CollUtil.isNotEmpty(parentSn) && parentSn.size() > 1) {
                log.info("存在多个未购处方不关闭智能体,parentSn:{}, ucDoctorId:{}, ucPatientId:{}", parentSn, ucDoctorId, ucPatientId);
                return;
            }
        }

        //关闭缓存开关
        preWaitBuyAiAgentServiceSwitch(groupId, AiSceneConstant.CLOSE_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
        AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId)
                .patientUserId(ucPatientId).sceneCode(sceneCode).openState(1).build();
        Boolean sceneClose = aiAssistantFeignPlus.aiSceneClose(aiSceneRequest);
        log.info("关闭智能体服务场景返回值,sceneClose:{}", sceneClose);

        //判断智能体场景如果是复诊跟踪的话需要去判断业务目标和生成工单，其他场景不考虑
        if (Objects.equals(sceneCode, AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName())) {
            createFollowUpWorkerOrder(ucPatientId, ucDoctorId, sceneCode, groupId);
            log.info("工单创建成功");
        }
        //复诊未确认和补充诊疗记录兜底
        sendFollowupMq(ucDoctorId, ucPatientId, groupId, sceneCode);
    }

    private void createFollowUpWorkerOrder(Long ucPatientId, Long ucDoctorId, String sceneCode, String groupId) {

        CureReserveInfoResponse cureReserveInfo = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
        if (Objects.isNull(cureReserveInfo)) {
            log.info("未查询到患者最新预约单,ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
            return;
        }
        if (!Objects.equals(cureReserveInfo.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())) {
            log.info("最新预约单状态不是待就诊,reserveId:{}, reserveState:{}",
                    cureReserveInfo.getReserveId(), cureReserveInfo.getReserveState());
            return;
        }
        // 检查预约日期是否小于当前时间
        Date reserveDate = cureReserveInfo.getReserveDate();
        if (Objects.isNull(reserveDate)) {
            log.warn("预约单预约日期为空,reserveId:{}", cureReserveInfo.getReserveId());
            return;
        }
        Date currentTime = new Date();
        if (reserveDate.before(currentTime)) {
            // 预约日期小于当前时间，调用方法生成工单
            log.info("预约日期已过期，生成复诊跟踪工单,reserveId:{}, reserveDate:{}, currentTime:{}", cureReserveInfo.getReserveId(), reserveDate, currentTime);
            sendFollowupTrackMq(ucDoctorId, ucPatientId, sceneCode);
        }
    }

    private void aiAgentAllTerminates(Long ucDoctorId, Long ucPatientId, String groupId, String sceneCode) {
        log.info("关闭全部对应智能体服务场景，sceneCode:{}, ucDoctorId:{}, ucPatientId:{}, groupId:{}", sceneCode, ucDoctorId, ucPatientId, groupId);
        //关闭缓存开关
        preWaitBuyAiAgentServiceSwitch(groupId, AiSceneConstant.CLOSE_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
        AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId)
                .patientUserId(ucPatientId).sceneCode(sceneCode).openState(1).build();
        Boolean sceneClose = aiAssistantFeignPlus.aiSceneClose(aiSceneRequest);
        log.info("关闭智能体服务场景返回值,sceneClose:{}", sceneClose);
    }

    private long getChatStartTimeMillis(Long currentTimeMillis) {
        return NumberUtil.sub(currentTimeMillis, NumberUtil.mul(NumberUtil.toBigDecimal(aiAgentProperties.getChatScopeSeconds()), 1000)).toBigInteger().longValue();
    }

    private long getChatStartTimeByScopeSecondsMillis(Long currentTimeMillis, Integer chatScopeSeconds) {
        return NumberUtil.sub(currentTimeMillis, NumberUtil.mul(NumberUtil.toBigDecimal(chatScopeSeconds), 1000)).toBigInteger().longValue();
    }

    private void sendAiAgentMsg(String groupId, Long ucPatientId, Long ucDoctorId, ImMsgInfoMqMsg imMsgInfoMqMsg) {
        Map<String, String> contextMap = MDC.getCopyOfContextMap(); // 拷贝父线程的MDC
        ThreadUtil.execAsync(() -> {
            try {
                if (contextMap != null) {
                    MDC.setContextMap(contextMap); // 设置到子线程
                }
                if (ObjectUtil.notEqual(imMsgInfoMqMsg.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
                    log.info("非文本消息，groupId:{},msgId:{},ucPatientId:{},ucDoctorId:{}", groupId, imMsgInfoMqMsg.getMsgId(), ucPatientId, ucDoctorId);
                    //非文本消息转人工
                    AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId)
                            .patientUserId(ucPatientId).toArtificialTriggerType(ToArtificialTriggerTypeEnum.CHAT.getType()).aiContent(StrUtil.EMPTY).msgType(imMsgInfoMqMsg.getMsgType()).build();
                    doctorAssistantRemotePlus.toArtificial(aiSceneRequest);
                    return;
                }
                if (StrUtil.isEmpty(imMsgInfoMqMsg.getMsgContent())) {
                    log.error("患者文本消息内容为空");
                    return;
                }
                if (ObjectUtil.equals(imMsgInfoMqMsg.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
                    //发送“AI生成中”占位消息
                    sendAiGeneratingCmdMsg(groupId);
                }
                String aiMessage = aiAssistantFeignPlus.call(groupId, ucPatientId, ucDoctorId, imMsgInfoMqMsg.getMsgContent(), AiSceneConstant.DECISION_MAKER);
                if (StrUtil.isEmpty(aiMessage)) {
                    log.error("AI被动服务返回内容为空，groupId:{}", groupId);
                    return;
                }
                String key = RedisKeyGenerator.genImGroupLastMsgCacheKey(groupId);
                Object object = redisTemplate.opsForValue().get(key);
                //非患者最后一条消息直接返回
                if (ObjectUtil.isNotNull(object) && !StrUtil.equals(imMsgInfoMqMsg.getMsgId(), (String) object)) {
                    log.info("当前消息非患者最后一条im消息,currentMsgId:{}, lastMsgId:{}", imMsgInfoMqMsg.getMsgId(), object);
                    return;
                }
                //处理AI消息：提取按钮事件并清理标记
                PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(aiMessage, ucPatientId, ucDoctorId, AiSceneConstant.PASSIVE_SERVICE);
                if (ObjectUtil.isNotNull(message) && StrUtil.isNotEmpty(message.getTextContent()) && message.getTextContent().contains(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL)) {
                    message.setTextContent(aiMessage.replace(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL, StrUtil.EMPTY));
                    log.info("患者发送转人工消息,imMsgInfoMqMsg:{}", JSONUtil.toJsonStr(imMsgInfoMqMsg));
                    Integer transferArtificialFlag = imMsgInfoMqMsg.getMsgContent().contains(AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getEventName()) ? 0 : 1;
                    AiSceneRequest aiSceneRequest = AiSceneRequest.builder()
                            .doctorUserId(ucDoctorId)
                            .patientUserId(ucPatientId)
                            .toArtificialTriggerType(ToArtificialTriggerTypeEnum.CHAT.getType())
                            .aiContent(message.getTextContent())
                            .transferArtificialFlag(transferArtificialFlag)
                            .build();
                    doctorAssistantRemotePlus.toArtificial(aiSceneRequest);
                    return;
                }
                //发送最终AI消息
                MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                        ImAdminEnum.AI_ASSISTANT.getValue(), groupId,
                        MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                        BeanUtil.beanToMap(message, false, false)
                );
                log.info("AI医助消息发送成功, msgId:{}, groupId:{}", msgVO.getMsgId(), groupId);
            } catch (Exception e) {
                log.info("AI医助消息发送异常", e);
            } finally {
                MDC.clear();
            }
        });
    }

    private Boolean getMsgRead(String groupId, Long ucPatientId, PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        log.info("查询消息是否已读，groupId:{},ucPatientId:{},mqMsg:{}", groupId, ucPatientId, JSONUtil.toJsonStr(mqMsg));
        Long firstMsgId = Optional.ofNullable(mqMsg.getActiveServiceMsgIds())
                .filter(list -> !list.isEmpty()).map(list -> list.get(0))
                .filter(StrUtil::isNotBlank).map(Long::valueOf).orElse(null);
        ImMsgReadRequest imMsgReadRequest = ImMsgReadRequest.builder()
                .groupId(groupId).from(ImAdminEnum.AI_ASSISTANT.getValue()).msgId(firstMsgId)
                .startTime(mqMsg.getPrePushTime().getTime()).endTime(System.currentTimeMillis())
                .readPerson(UserUtil.getEmUserId(ucPatientId, AccountTypeEnum.PATIENT.getValue()))
                .msgType(MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType())
                .msgBody(MapUtil.of("agentServiceType", StrUtil.toString(AiSceneConstant.ACTIVE_SERVICE))).build();
        Boolean msgHasItBeenRead = imRemotePlus.getMsgHasItBeenRead(imMsgReadRequest);
        log.info("消息是否已读结果:{}", msgHasItBeenRead);
        return msgHasItBeenRead;
    }

    private void sendSms(String smsLink) {
        log.info("提醒短信推送,smsLink:{}", smsLink);
        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(smsLink);
        baseMessage.setMessageId(IdWorker.get32UUID());
        mqMessageHandler.sendMsg(mqTopicConfig.getSmsSendTopic(), mqTopicConfig.getSmsSendTag(), baseMessage);
    }

    private String getSmsLinkBySceneCode(Long ucDoctorId, Long ucPatientId, String sceneCode) {
        IAiSmsLinkStrategy strategy = aiSmsLinkContext.getStrategy(sceneCode);
        if (Objects.isNull(strategy)) {
            return StrUtil.EMPTY;
        }
        AiSmsLinkBuildBO aiSmsLinkBuildBO = new AiSmsLinkBuildBO();
        aiSmsLinkBuildBO.setUcDoctorId(ucDoctorId);
        aiSmsLinkBuildBO.setUcPatientId(ucPatientId);
        try {
            if (StrUtil.isNotBlank(sceneCode)) {
                //ai轨迹埋点
                eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(sceneCode), new AiTrackEventRecordFactory(ucDoctorId, ucPatientId, sceneCode, aiAssistantFeignPlus, AITrackEnum.SYSTEM_PUSH_SMS.getDesc(), null));
            }
        } catch (Exception e) {
            log.error("ai处理轨迹埋点异常", e);
        }
        return strategy.buildSmsLink(aiSmsLinkBuildBO);
    }

    private void aiActiveTriggering(String groupId, Long ucDoctorId, Long ucPatientId, PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        log.info("ai主动触达,groupId:{},ucDoctorId:{},ucPatientId:{},parentSn:{}", groupId, ucDoctorId, ucPatientId, agentServiceMqMsg.getParentSn());
        //主动触前，校验目前场景下的服务方式，全不服务或者不可IM主动服务则不进行主动触达发送IM
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(AiSceneRequest.builder().doctorUserId(ucDoctorId).patientUserId(ucPatientId).businessId(agentServiceMqMsg.getParentSn()).sceneCode(agentServiceMqMsg.getSceneCode()).build());
        if (CollUtil.isNotEmpty(aiSceneResponses)) {
            String serviceWay = Optional.ofNullable(aiSceneResponses.get(0).getServiceWay()).orElse(StrUtil.EMPTY);
            if (serviceWay.contains(AiSceneConstant.NOT_IM_ACTIVE_SERVICE) || AiSceneConstant.ALL_NOT_SERVICE.equals(serviceWay)) {
                return;
            }
        }
        Map<String, String> contextMap = MDC.getCopyOfContextMap(); // 拷贝父线程的MDC
        ThreadUtil.execAsync(() -> {
            try {
                if (contextMap != null) {
                    MDC.setContextMap(contextMap); // 设置到子线程
                }
                AiSceneActiveTriggerTypeEnum activeType = AiSceneActiveTriggerTypeEnum.getTypeEnumByCode(agentServiceMqMsg.getSceneCode());
                if (Objects.isNull(activeType)) {
                    log.error("ai主动触达消息，主动策略不存在,groupId:{}", groupId);
                    return;
                }
                String aiMessage = aiAssistantFeignPlus.call(groupId, ucPatientId, ucDoctorId, StrUtil.EMPTY, activeType.getTriggerService());
                if (StrUtil.isEmpty(aiMessage)) {
                    log.error("ai主动触达消息为空,groupId:{}", groupId);
                    return;
                }
                if (aiMessage.contains(AiSceneConstant.DRUG_INFORMATION_TAG)) {
                    //查询医患未购药品信息
                    Set<String> prescriptionSkuNames = getPrescriptionSkuName(ucDoctorId, ucPatientId);
                    if (CollUtil.isNotEmpty(prescriptionSkuNames)) {
                        if (prescriptionSkuNames.contains(AiSceneConstant.CHINESE_MEDICATION_PRESCRIPTION_STR)) {
                            aiMessage = aiMessage.replace(AiSceneConstant.DRUG_INFORMATION_TAG, AiSceneConstant.CHINESE_MEDICATION_PRESCRIPTION_STR);
                        } else {
                            aiMessage = aiMessage.replace(AiSceneConstant.DRUG_INFORMATION_TAG, "(" + String.join("、", prescriptionSkuNames) + ")");
                        }
                    }
                }
                PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(aiMessage, ucPatientId, ucDoctorId, AiSceneConstant.ACTIVE_SERVICE);
                MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                        ImAdminEnum.AI_ASSISTANT.getValue(),
                        groupId,
                        MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                        BeanUtil.beanToMap(message, false, false)
                );
                //缓存主动触达消息id
                String msgCacheKey = RedisKeyGenerator.genAiAgentMsgKey(
                        agentServiceMqMsg.getUcDoctorId(),
                        agentServiceMqMsg.getUcPatientId(),
                        agentServiceMqMsg.getSceneCode(),
                        buildBusinessIdForMsgKey(agentServiceMqMsg));
                stringRedisTemplate.opsForValue().set(msgCacheKey, msgVO.getMsgId(), 2, TimeUnit.DAYS);

                // redisTemplate.opsForValue().set(String.format(AiSceneConstant.PRE_WAIT_BUY_AI_AGENT_TRIGGER_SERVICE_MSG_IDS_KEY, agentServiceMqMsg.getParentSn()), msgVO.getMsgId(), 2, TimeUnit.DAYS);
                log.info("智能体主动触达完成,groupId:{},msgId:{},parentSn:{}", groupId, msgVO.getMsgId(), agentServiceMqMsg.getParentSn());

                // 调用接口，将场景置为进行中
                AiSceneRequest aiSceneRequest = new AiSceneRequest();
                aiSceneRequest.setSceneCode(agentServiceMqMsg.getSceneCode());
                aiSceneRequest.setPatientUserId(ucPatientId);
                aiSceneRequest.setDoctorUserId(ucDoctorId);
                aiAssistantFeignPlus.inProgressAiScene(aiSceneRequest);
                //ai轨迹埋点
                aiMsgTrack(ucDoctorId, ucPatientId, agentServiceMqMsg.getSceneCode(), msgVO, message.getTextContent());
            } catch (Exception e) {
                log.error("智能体主动触达异常", e);
            } finally {
                MDC.clear();
            }
        });
    }

    private void aiMsgTrack(Long ucDoctorId, Long ucPatientId, String sceneCode, MsgVO msgVO, String textContent) {
        try {
            if (StrUtil.isNotBlank(sceneCode)) {
                //缓存主动触达消息id key包含msgVO.getMsgId() value是医生ucid，患者ucid，SceneCode
                String key = RedisKeyGenerator.genMsgToAiScene(ucPatientId, msgVO.getMsgId(), sceneCode);
                String value = ucDoctorId + ":" + ucPatientId + ":" + sceneCode;
                stringRedisTemplate.opsForValue().set(key, value, 2, TimeUnit.DAYS);
                //ai轨迹埋点
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("text", textContent);
                String jsonString = JSONObject.toJSONString(jsonMap);
                eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(sceneCode), new AiTrackEventRecordFactory(ucDoctorId, ucPatientId, sceneCode, aiAssistantFeignPlus, AITrackEnum.PUSH_TALKING.getDesc(), jsonString));
            }
        } catch (Exception e) {
            log.error("ai处理轨迹埋点异常", e);
        }
    }

    private void sendAiAgentDelayMq(Long delaySeconds, PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg) {
        PreWaitBuyAiAgentServiceMqMsg mqMsg = PreWaitBuyAiAgentServiceMqMsg.builder()
                .prePushTime(aiAgentServiceMqMsg.getPrePushTime())
                .times(aiAgentServiceMqMsg.getTimes()).serviceRounds(aiAgentServiceMqMsg.getServiceRounds())
                .ucPatientId(aiAgentServiceMqMsg.getUcPatientId())
                .ucDoctorId(aiAgentServiceMqMsg.getUcDoctorId())
                .checkPatientReadMsg(aiAgentServiceMqMsg.getCheckPatientReadMsg())
                .activeServiceMsgIds(aiAgentServiceMqMsg.getActiveServiceMsgIds())
                .terminatesAiAgent(aiAgentServiceMqMsg.getTerminatesAiAgent())
                .assistantReplyInterrupt(aiAgentServiceMqMsg.getAssistantReplyInterrupt())
                .patientPrivateGroupId(aiAgentServiceMqMsg.getPatientPrivateGroupId())
                .parentSn(aiAgentServiceMqMsg.getParentSn())
                .sceneCode(aiAgentServiceMqMsg.getSceneCode())
                .cureReserveId(aiAgentServiceMqMsg.getCureReserveId())
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(aiAgentProperties.getPreWaitBuyAiAgentServiceTopic(), null, delaySeconds, mqMsg);
    }

    private void checkPatientReadAiMsg(String patientPrivateGroupId, PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg, Long ucPatientId) {
        //检查患者是否已读
        Long ucDoctorId = agentServiceMqMsg.getUcDoctorId();
        Boolean msgRead = getMsgRead(patientPrivateGroupId, ucPatientId, agentServiceMqMsg);
        if (BooleanUtil.isTrue(msgRead)) {
            log.info("患者已读主动触达消息,parentSn:{} ucPatientId:{}", agentServiceMqMsg.getParentSn(), ucPatientId);
            Long msgId = null;
            //已读, 是否回复
            // Object msgIdCache = redisTemplate.opsForValue().get(String.format(AiSceneConstant.PRE_WAIT_BUY_AI_AGENT_TRIGGER_SERVICE_MSG_IDS_KEY, agentServiceMqMsg.getParentSn()));
            String key = RedisKeyGenerator.genAiAgentMsgKey(ucDoctorId, ucPatientId, agentServiceMqMsg.getSceneCode(), buildBusinessIdForMsgKey(agentServiceMqMsg));
            Object msgIdCache = redisTemplate.opsForValue().get(key);
            if (ObjectUtil.isNull(msgIdCache)) {
                log.error("缓存主动触达消息id为空,parentSn:{} ucPatientId:{}", agentServiceMqMsg.getParentSn(), ucPatientId);
                //查mongo
                ImChatRecordRequest request = new ImChatRecordRequest();
                request.setGroupIds(Collections.singletonList(patientPrivateGroupId));
                request.setStartTime(agentServiceMqMsg.getPrePushTime().getTime());//开方时间
                request.setEndTime(System.currentTimeMillis());//当前时间
                request.setMsgTypeList(Collections.singletonList(MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType()));
                List<ChatRecordDTO> chatRecordDTOS = imRemotePlus.whetherUsersChatInGroupsInfosV2(request);
                if (CollUtil.isNotEmpty(chatRecordDTOS)) {
                    msgId = chatRecordDTOS.stream().findFirst().get().getMsgId();
                }
            } else {
                msgId = Long.parseLong((String) msgIdCache);
            }
            log.info("主动触达消息id为,parentSn:{}, msgId:{} ucPatientId:{} ", agentServiceMqMsg.getParentSn(), msgId, ucPatientId);
            if (ObjectUtil.isNull(msgId)) {
                //终止服务
                log.error("未查询到主动触达消息,关闭智能体服务,parentSn:{} ucPatientId:{}", agentServiceMqMsg.getParentSn(), ucPatientId);
                aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
                return;
            }
            List<ImMsgRecordVO> chatRecordsByMsgIds = imRemotePlus.getChatRecordsByMsgIds(Collections.singletonList(msgId));
            if (CollUtil.isNotEmpty(chatRecordsByMsgIds)) {
                ImMsgRecordVO imMsgRecordVO = chatRecordsByMsgIds.stream().findFirst().get();
                Boolean reply = imRemotePlus.whetherUsersChatInGroups(Collections.singletonList(patientPrivateGroupId), ucPatientId, AccountTypeEnum.PATIENT.getValue(), imMsgRecordVO.getTimestamp(), System.currentTimeMillis(), null);
                log.info("消息是否回复reply:{}", reply);
                if (BooleanUtil.isTrue(reply)) {
                    log.info("AI主动触达消息患者已回复,AiMsgId:{}", agentServiceMqMsg.getActiveServiceMsgIds());
                    //30分钟后直接终止
                    PreWaitBuyAiAgentServiceMqMsg mqMsg = buildPreWaitBuyAiAgentServiceMqMsg(agentServiceMqMsg);
                    mqMsg.setTerminatesAiAgent(Boolean.TRUE);
                    sendAiAgentDelayMq(aiAgentProperties.getAiAgentServiceTerminateDelaySeconds(), mqMsg);
                } else {
                    //已读未回复，终止服务
                    aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
                }
            } else {
                log.warn("主动触达消息查询为空,msgId:{}", msgIdCache);
            }
        } else {
            log.info("AI主动触达消息患者未读,发送短信终止智能体");
            //发送提醒短信
            sendSms(getSmsLinkBySceneCode(ucDoctorId, ucPatientId, agentServiceMqMsg.getSceneCode()));
            //终止服务
            aiAgentTerminatesService(ucDoctorId, ucPatientId, patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
        }
    }

    private void aiActiveTriggeringAndDelayCheckRead(String patientPrivateGroupId, PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        log.info("主动触达后并延迟检查患者是否已读消息,patientPrivateGroupId:{}, agentServiceMqMsg:{}", patientPrivateGroupId, JSONUtil.toJsonStr(agentServiceMqMsg));
        //无沟通,主动触达
        aiActiveTriggering(patientPrivateGroupId, agentServiceMqMsg.getUcDoctorId(), agentServiceMqMsg.getUcPatientId(), agentServiceMqMsg);
        //延迟5分钟后查看是否已读
        agentServiceMqMsg.setServiceRounds(AiSceneConstant.SECOND_ROUNDS);
        agentServiceMqMsg.setTimes(Optional.of(agentServiceMqMsg).map(PreWaitBuyAiAgentServiceMqMsg::getTimes).orElse(0) + AiSceneConstant.DEFAULT_TIMES);
        agentServiceMqMsg.setCheckPatientReadMsg(Boolean.TRUE);
        agentServiceMqMsg.setProactivelyReachingOut(Boolean.TRUE);
        sendAiAgentDelayMq(aiAgentProperties.getAiAgentServiceFirstDelaySeconds(), agentServiceMqMsg);
    }

    private void handleAiAgentInterrupt(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        if (ObjectUtil.isNull(agentServiceMqMsg)) {
            return;
        }
        Long ucDoctorId = agentServiceMqMsg.getUcDoctorId();
        Long ucPatientId = agentServiceMqMsg.getUcPatientId();
        //医患三方群、私聊群
        List<GroupBaseInfoVO> groupBaseInfoVOS = getPatientAndDoctorGroup(ucPatientId, ucDoctorId);
        List<String> groupIds = groupBaseInfoVOS.stream().map(GroupBaseInfoVO::getGroupId).collect(Collectors.toList());
        String patientPrivateGroupId = agentServiceMqMsg.getPatientPrivateGroupId();
        if (StrUtil.isEmpty(patientPrivateGroupId)) {
            patientPrivateGroupId = groupBaseInfoVOS.stream()
                    .filter(g -> ObjectUtil.equals(g.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()))
                    .map(GroupBaseInfoVO::getGroupId).findFirst().orElse(StrUtil.EMPTY);
        }
        if (StrUtil.isEmpty(patientPrivateGroupId)) {
            log.error("患者私聊群id为空,param:{}", JSONUtil.toJsonStr(agentServiceMqMsg));
            return;
        }
        if (agentServiceMqMsg.getTimes() > 5) {
            log.info("智能体中断次数超过阈值,关闭智能体,ucDoctorId:{}, ucPatientId:{}", agentServiceMqMsg.getUcDoctorId(), agentServiceMqMsg.getUcPatientId());
            //中断次数阈值
            aiAgentTerminatesService(agentServiceMqMsg.getUcDoctorId(), agentServiceMqMsg.getUcPatientId(), patientPrivateGroupId, agentServiceMqMsg.getSceneCode());
            return;
        }
        long currentTimeMillis = System.currentTimeMillis();
        Boolean whetherChat = aiAgentUtil.checkAssistantPreWaitBuySceneWhetherChat(groupIds, getChatStartTimeMillis(currentTimeMillis), currentTimeMillis);
        if (BooleanUtil.isTrue(whetherChat)) {
            log.info("智能体中断半小时查询聊天记录,存在记录则顺延,groupId:{}", agentServiceMqMsg.getPatientPrivateGroupId());
            //存在聊天  顺延半小时
            PreWaitBuyAiAgentServiceMqMsg mqMsg = PreWaitBuyAiAgentServiceMqMsg.builder()
                    .times(agentServiceMqMsg.getTimes() + AiSceneConstant.DEFAULT_TIMES)
                    .ucDoctorId(ucDoctorId).ucPatientId(agentServiceMqMsg.getUcPatientId())
                    .patientPrivateGroupId(patientPrivateGroupId)
                    .assistantReplyInterrupt(Boolean.TRUE).serviceRounds(AiSceneConstant.SECOND_ROUNDS)
                    .build();
            sendAiAgentDelayMq(aiAgentProperties.getAiAgentServicePostponeDelaySeconds(), mqMsg);
            return;
        }
        //打开开关
        preWaitBuyAiAgentServiceSwitch(patientPrivateGroupId, AiSceneConstant.OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH);
    }

    private PreWaitBuyAiAgentServiceMqMsg buildPreWaitBuyAiAgentServiceMqMsg(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        return PreWaitBuyAiAgentServiceMqMsg.builder()
                .ucPatientId(mqMsg.getUcPatientId())
                .checkPatientReadMsg(mqMsg.getCheckPatientReadMsg())
                .serviceRounds(mqMsg.getServiceRounds())
                .patientPrivateGroupId(mqMsg.getPatientPrivateGroupId())
                .ucDoctorId(mqMsg.getUcDoctorId())
                .parentSn(mqMsg.getParentSn())
                .assistantReplyInterrupt(mqMsg.getAssistantReplyInterrupt())
                .prePushTime(mqMsg.getPrePushTime())
                .times(Optional.ofNullable(mqMsg).map(PreWaitBuyAiAgentServiceMqMsg::getTimes).orElse(0) + AiSceneConstant.DEFAULT_TIMES)
                .sceneCode(mqMsg.getSceneCode())
                .cureReserveId(mqMsg.getCureReserveId())
                .build();
    }

    private Set<String> getPrescriptionSkuName(Long ucDoctorId, Long ucPatientId) {
        // 查询待购买的处方 parentSn
        List<String> parentSnList = instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(ucPatientId, ucDoctorId);
        if (CollUtil.isEmpty(parentSnList)) {
            return new HashSet<>();
        }
        Set<String> skuNames = new HashSet<>();
        List<PrescriptionInstanceRelation> relations = instanceRelationService.listByParentSn(new HashSet<>(parentSnList));
        // 过滤出普通中药处方
        List<PrescriptionInstanceRelation> chineseOrdinaryList = relations.stream()
                .filter(r -> ObjectUtil.equals(r.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                        && ObjectUtil.equals(r.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.ORDINARY.getValue())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(chineseOrdinaryList)) {
            skuNames.add(AiSceneConstant.CHINESE_MEDICATION_PRESCRIPTION_STR);
            return skuNames;
        }
        for (PrescriptionInstanceRelation r : relations) {
            Integer instanceType = r.getInstanceType();
            Integer businessType = r.getInstanceBusinessType();
            if (ObjectUtil.equals(instanceType, PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                List<MedicationRecomDetailDTO> details = recomDetailService.listBySerialNumberAndType(r.getInstanceSn());
                skuNames.addAll(details.stream().map(MedicationRecomDetailDTO::getCommonName).collect(Collectors.toList()));
            } else if (ObjectUtil.equals(instanceType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                List<DrHealthPrescriptionDetail> details = healthPrescriptionDetailDao.findByPrescriptionId(r.getInstanceId());
                skuNames.addAll(details.stream().map(DrHealthPrescriptionDetail::getSkuName).collect(Collectors.toList()));
            } else if (ObjectUtil.equals(instanceType, PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                    && ObjectUtil.equals(businessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                MedicationRecom recom = medicationRecomService.getBySerialNumber(r.getInstanceSn());
                if (recom != null) {
                    skuNames.add(recom.getRecomName());
                }
            }
        }
        return skuNames;
    }

    private AiCheckPreVerificationBO buildAiCheckPreVerification(Long ucPatientId, Long ucDoctorId) {
        AiCheckPreVerificationBO aiCheckPreVerificationBO = new AiCheckPreVerificationBO();
        aiCheckPreVerificationBO.setUcDoctorId(ucDoctorId);
        aiCheckPreVerificationBO.setUcPatientId(ucPatientId);
        return aiCheckPreVerificationBO;
    }

    private String buildBusinessIdForMsgKey(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        String businessId = "0";
        if (Objects.equals(agentServiceMqMsg.getSceneCode(), AiSceneCodeWorkOrderTypeEnum.TO_BE_PAY_ISSUANCE.getName())) {
            if (Objects.nonNull(agentServiceMqMsg.getParentSn())) {
                businessId = agentServiceMqMsg.getParentSn();
            }
        } else if (Objects.nonNull(agentServiceMqMsg.getCureReserveId())) {
            businessId = agentServiceMqMsg.getCureReserveId().toString();
        }
        return businessId;
    }


    /**
     * 发送复诊跟踪延迟工单创建MQ
     *
     * @param ucDoctorId  医生UC用户ID
     * @param ucPatientId 患者UC用户ID
     * @param sceneCode   场景代码
     */
    private void sendFollowupTrackMq(Long ucDoctorId, Long ucPatientId, String sceneCode) {
        // 构建复诊跟踪工单创建消息
        FollowupCreateWorkOrderMqMsg followupWorkOrderMsg = new FollowupCreateWorkOrderMqMsg(ucPatientId, ucDoctorId);

        // 发送即使工单判断如果不符合创建工单
        mqMessageHandler.sendMsg(
                mqTopicConfig.getFollowupTrackDelayTopic(),
                mqTopicConfig.getFollowupTrackDelayTag(),
                followupWorkOrderMsg
        );
        log.info("发送复诊跟踪延迟工单创建MQ成功, ucDoctorId:{}, ucPatientId:{}, sceneCode:{}",
                ucDoctorId, ucPatientId, sceneCode);
    }

    private Boolean checkFlagReturn(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        //医患查询，没有进行中的场景，放行
        Boolean flag = Boolean.FALSE;
        AiSceneRequest request = new AiSceneRequest();
        request.setPatientUserId(agentServiceMqMsg.getUcPatientId());
        request.setDoctorUserId(agentServiceMqMsg.getUcDoctorId());
        request.setSceneState(AiSceneStatusTypeEnum.PROCEED.getType());
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(request);
        if (CollectionUtils.isEmpty(aiSceneResponses)) {
            log.info("医患查询，没有进行中的场景，放行");
            return Boolean.TRUE;
        }
        //医患+场景+进行中，有进行中放行；没有进行中return
        AiSceneRequest aiSceneRequest = new AiSceneRequest();
        aiSceneRequest.setPatientUserId(agentServiceMqMsg.getUcPatientId());
        aiSceneRequest.setDoctorUserId(agentServiceMqMsg.getUcDoctorId());
        aiSceneRequest.setSceneState(AiSceneStatusTypeEnum.PROCEED.getType());
        aiSceneRequest.setSceneCode(agentServiceMqMsg.getSceneCode());
        List<AiSceneResponse> sceneResponses = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);
        if (!CollectionUtils.isEmpty(sceneResponses)) {
            log.info("医患+场景+进行中，有进行中放行");
            return Boolean.TRUE;
        }
        return flag;
    }
}
