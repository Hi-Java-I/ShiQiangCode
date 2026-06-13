package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.model.request.create.PrescriptionCustomServiceEventReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.entity.AiComplaintPushEntity;
import com.drstrong.health.assistant.enums.ShiftStatusEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.AiComplaintPushService;
import com.drstrong.health.assistant.service.eventTrace.aiTrack.AiTrackEvent;
import com.drstrong.health.assistant.service.eventTrace.aiTrack.AiTrackEventRecordFactory;
import com.drstrong.health.assistant.strategy.ai.chatSummery.AiChatSummeryContext;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.assistant.strategy.ai.workOrder.AiWorkOrderContext;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.drstrong.health.assistant.service.IAiAgentBusinessService;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@Slf4j
public class AiAgentBusinessServiceImpl implements IAiAgentBusinessService {
    @Resource
    private AiComplaintPushService aiComplaintPushService;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private ImFeignPro imFeignPro;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private AiWorkOrderContext aiWorkOrderContext;

    @Resource
    private AiChatSummeryContext aiChatSummeryContext;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Value("${to_artificial.wait.msg.content:正在为您转接人工医助，请您不要离开当前页面，感谢您的耐心等待！}")
    private String toArtificialWaitMsg;

    @Value("${no_noe.to_artificial.wait.msg.content:正在为您转接人工医助，请留意“施强健康”公众号消息。}")
    private String noOneToArtificialWaitMsg;


    //包含公众号点击事件
    @Value("${no_follow_public_account.to_artificial.wait.msg.content:正在为您转接人工医助，请留意“施强健康”公众号消息。可点击下方链接，快速关注公众号 [关注公众号]}")
    private String noFollowingPublicAccountMsg;

    //未取消关注公众号 1
    private static final Integer FOLLOW_PUBLIC_ACCOUNT = 1;

    @Override
    public void toArtificial(AiSceneRequest request) {
        log.info("转人工处理参数request:{}", JSONUtil.toJsonStr(request));
        Long ucDoctorId = request.getDoctorUserId();
        Long ucPatientId = request.getPatientUserId();
        String redisKey = String.format(AiSceneConstant.PATIENT_TO_ARTIFICIAL_KEY, ucDoctorId, ucPatientId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 15, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.warn("正在进行转人工操作,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            return;
        }

        String privateGroupId = StrUtil.EMPTY;
        String sceneCode = StrUtil.EMPTY;
        AiSceneResponse aiSceneResponse = null;
        try {
            GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            if (ObjectUtil.isNull(groupBaseInfoVO) || ObjectUtil.isNull(groupBaseInfoVO.getGroupId())) {
                log.error("未查询到患者私聊群id,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
                return;
            }
            privateGroupId = groupBaseInfoVO.getGroupId();
            AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId)
                    .patientUserId(ucPatientId).openState(1).sceneState(AiSceneStatusTypeEnum.PROCEED.getType()).build();
            List<AiSceneResponse> responseList = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);
            if (CollUtil.isEmpty(responseList)) {
                List<WorkOrderInfoResp> unfinishedWorkOrders = selectPrivateChatWorkOrderInfo(ucPatientId, ucDoctorId);
                if (CollUtil.isNotEmpty(unfinishedWorkOrders)) {
                    log.warn("当前医患存在未完成的工单，不生成私聊工单, ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
                    return;
                }
                log.warn("AI场景为空，转私聊工单创建，sceneCode=huihuiPrivateChat_issuance, ucDoctorId={}, ucPatientId={}", ucDoctorId, ucPatientId);
                sceneCode = AiSceneCodeWorkOrderTypeEnum.HUIHUI_PRIVATE_CHAT_ISSUANCE.getName();
            }else {
                aiSceneResponse = responseList.get(0);
                String serviceWay = Optional.ofNullable(aiSceneResponse.getServiceWay()).orElse(StrUtil.EMPTY);
                if (AiSceneConstant.ALL_NOT_SERVICE.equals(serviceWay)) {
                    log.warn("用户在当前场景下AI不可服务, scene:{}", responseList.get(0));
                    return;
                }
                sceneCode = aiSceneResponse.getSceneCode();
            }
            //ai轨迹
            dealAiTrack(request, sceneCode, ucDoctorId, ucPatientId);

//            if (ObjectUtil.equals(request.getToArtificialTriggerType(), ToArtificialTriggerTypeEnum.CLICK.getType())) {
//                //1.以患者身份发条转人工消息
//                imFeignPro.sendTextMessageToGroup(UserUtil.getEmUserId(ucPatientId, AccountTypeEnum.PATIENT.getValue()), privateGroupId, AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getEventName());
//            }
            //查询坐班中的医助
            List<DaDoctorAssistantVO> daDoctorAssistantVOS = daDoctorAssistantFeignPlus.selectByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue());

            //2.以AI身份发送等待消息
            PrescriptionWaitBuyAiAgentMessage message = selectMessage(daDoctorAssistantVOS, ucPatientId, ucDoctorId);
            imFeignPro.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                    ImAdminEnum.AI_ASSISTANT.getValue(), privateGroupId,
                    MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                    BeanUtil.beanToMap(message, false, false)
            );
        } catch (Exception e) {
            log.error("转人工异常,request:{}", JSONUtil.toJsonStr(request), e);
            aiTrack(sceneCode, ucDoctorId, ucPatientId, AITrackEnum.AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL.getDesc());
        }

        String finalPrivateGroupId = privateGroupId;
        String finalSceneCode = sceneCode;
        AiSceneResponse finalAiSceneResponse = aiSceneResponse;
        CompletableFuture.runAsync(() -> {
            Map<String, String> contextMap = MDC.getCopyOfContextMap();
            try {
                if (contextMap != null) {
                    MDC.setContextMap(contextMap);
                }
                String chatSummaryContent = StrUtil.EMPTY;
                boolean isClick = ObjectUtil.equals(request.getToArtificialTriggerType(), ToArtificialTriggerTypeEnum.CLICK.getType());
                boolean isChat = ObjectUtil.equals(request.getToArtificialTriggerType(), ToArtificialTriggerTypeEnum.CHAT.getType());
                if (isChat && StrUtil.isNotEmpty(request.getAiContent())) {
                    chatSummaryContent = request.getAiContent();
                } else if (isClick || (isChat && StrUtil.isEmpty(request.getAiContent()))) {
                    chatSummaryContent = aiAssistantFeignPlus.call(
                            finalPrivateGroupId, ucPatientId, ucDoctorId,
                            AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getEventName(),
                            AiSceneConstant.DECISION_MAKER
                    );
                }
                if (StrUtil.isNotEmpty(chatSummaryContent)) {
                    log.info("ai问诊小结内容,chatSummaryContent:{}", chatSummaryContent);
                    if (chatSummaryContent.contains(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL)) {
                        chatSummaryContent = chatSummaryContent.replace(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL, StrUtil.EMPTY);
                    }
                    // 3.发送AI问诊小结
                    IAiChatSummeryStrategy aiChatSummeryStrategy = aiChatSummeryContext.getStrategy(finalSceneCode);
                    String chatSummaryId = aiChatSummeryStrategy.createChatSummary(buildAiChatSummaryReq(chatSummaryContent,finalPrivateGroupId, ucPatientId, ucDoctorId));
                    //工单小结导航
                    redisTemplate.opsForValue().set(String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, chatSummaryId), 1, 3, TimeUnit.DAYS);
                    log.info("ai生成聊天小结,chatSummaryId:{}", chatSummaryId);
                    //4.创建及时工单
                    IAiWorkOrderStrategy aiWorkOrderStrategy = aiWorkOrderContext.getStrategy(finalSceneCode);
                    Set<Long> workOrderIds = aiWorkOrderStrategy.createWorkOrders(buildAiWorkOrderCreateReq(ucPatientId, ucDoctorId, chatSummaryId, request.getIsComplaint()));

                    if (CollUtil.isEmpty(workOrderIds)) {
                        log.error("转人工业务工单创建未获取到工单id，ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
                        return;
                    }
                    // === 投诉工单推送企微记录入库 ===
                    if(ObjectUtil.equals(request.getIsComplaint(),YesNoEnum.YES.getValue())) {
                        Long workOrderId = workOrderIds.iterator().next();
                        AiComplaintPushEntity pushEntity = new AiComplaintPushEntity();
                        pushEntity.setPatientUserId(ucPatientId);
                        pushEntity.setDoctorUserId(ucDoctorId);
                        pushEntity.setWorkOrderId(workOrderId);
                        //默认未推送
                        pushEntity.setPushStatus(0);
                        aiComplaintPushService.save(pushEntity);
                        log.info("ai投诉工单推送企微记录已入库, workOrderId={}, ucPatientId={}, ucDoctorId={}", workOrderId, ucPatientId, ucDoctorId);
                        List<DaDoctorAssistantVO> assistantList = daDoctorAssistantFeignPlus.selectByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue());
                        if (CollectionUtils.isEmpty(assistantList)) {
                            try {
                                aiComplaintPushService.pushAiComplaintByWorkOrderId(workOrderId, 2, null);
                            } catch (Exception e) {
                                log.error("投诉工单企微推送失败，不影响主流程, workOrderId={}", workOrderId, e);
                            }
                        }
                    }
                    //修改小结工单id
                    ChatSummaryUpdateVO updateVO = new ChatSummaryUpdateVO();
                    updateVO.setChatSummaryId(chatSummaryId);
                    updateVO.setWorkOrderIds(new ArrayList<>(workOrderIds));
                    imRemotePlus.updateChatSummaryWorkOrderIds(updateVO);

                    // 5.关闭ai智能体服务
                    if (Objects.nonNull(finalAiSceneResponse)){
                        PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg = PreWaitBuyAiAgentServiceMqMsg.builder().ucDoctorId(ucDoctorId).ucPatientId(ucPatientId).patientPrivateGroupId(finalPrivateGroupId).sceneCode(finalAiSceneResponse.getSceneCode()).build();
                        recomFeignPlus.stopPreWaitBuyAiAgentService(aiAgentServiceMqMsg);
                    }
                }
            } catch (Exception e) {
                log.error("处方待购及时工单分配异常", e);
            } finally {
                MDC.clear();
                redisTemplate.delete(redisKey);
            }
        });

    }

    private List<WorkOrderInfoResp> selectPrivateChatWorkOrderInfo(Long ucPatientId, Long ucDoctorId) {
        //查询当前医患是否有未完成的私聊工单，有的话就不生成新的私聊工单
        QueryWorkOrderListReq queryHandleReq = new QueryWorkOrderListReq();
        queryHandleReq.setLimit(1);
        queryHandleReq.setUcPatientId(ucPatientId);
        queryHandleReq.setUcDoctorId(ucDoctorId);
        queryHandleReq.setStates(Stream.of(WorkOrderStateTypeEnum.INIT.getCode(),WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode(),WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
        queryHandleReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        return workOrderCenterFeignPlus.queryWorkOrderList(queryHandleReq);
    }

    private PrescriptionWaitBuyAiAgentMessage selectMessage(List<DaDoctorAssistantVO> daDoctorAssistantVOS, Long ucPatientId, Long ucDoctorId) {

        if (CollUtil.isNotEmpty(daDoctorAssistantVOS)) {
            return buildPrescriptionMessage(toArtificialWaitMsg, ucPatientId, ucDoctorId);
        }
        //拿患者信息
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        Integer cancel = patientVO.getCancel();
        //患者未取消关注公众号
        if (ObjectUtil.equals(cancel, AiAgentBusinessServiceImpl.FOLLOW_PUBLIC_ACCOUNT)) {
            return buildPrescriptionMessage(noOneToArtificialWaitMsg, ucPatientId, ucDoctorId);
        }
        return buildPrescriptionMessagePublicAccount(noFollowingPublicAccountMsg, ucPatientId, ucDoctorId);

    }

    private void dealAiTrack(AiSceneRequest request, String sceneCode, Long ucDoctorId, Long ucPatientId) {
        String eventDesc = resolveEventDesc(request);
        aiTrack(sceneCode, ucDoctorId, ucPatientId, eventDesc);
    }

    private String resolveEventDesc(AiSceneRequest request) {
        if (Objects.nonNull(request.getTransferArtificialFlag())) {
            return request.getTransferArtificialFlag() == 0
                    ? AITrackEnum.PATIENT_INITIATE_TRANSFER_ARTIFICIAL.getDesc()
                    : AITrackEnum.AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL.getDesc();
        }

        Integer msgType = request.getMsgType();
        if (MsgTypeEnum.IMG.getBusinessType().equals(msgType)) {
            return AITrackEnum.AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL_IMAGE.getDesc();
        }
        if (MsgTypeEnum.AUDIO.getBusinessType().equals(msgType)) {
            return AITrackEnum.AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL_VOICE.getDesc();
        }
        return AITrackEnum.AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL.getDesc();
    }

    private void aiTrack(String finalSceneCode, Long ucDoctorId, Long ucPatientId, String eventDesc) {
        try {
            eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(finalSceneCode),
                    new AiTrackEventRecordFactory(
                            ucDoctorId,
                            ucPatientId,
                            finalSceneCode,
                            aiAssistantFeignPlus,
                            eventDesc));
        } catch (Exception e) {
            log.error("ai处理轨迹埋点异常", e);
        }
    }

    private AiChatSummeryCreateReq buildAiChatSummaryReq(String chatSummaryContent, String finalPrivateGroupId, Long ucPatientId, Long ucDoctorId) {
        AiChatSummeryCreateReq aiChatSummeryCreateReq = new AiChatSummeryCreateReq();
        aiChatSummeryCreateReq.setChatSummaryContent(chatSummaryContent);
        aiChatSummeryCreateReq.setFinalPrivateGroupId(finalPrivateGroupId);
        aiChatSummeryCreateReq.setUcPatientId(ucPatientId);
        aiChatSummeryCreateReq.setUcDoctorId(ucDoctorId);
        return aiChatSummeryCreateReq;
    }


    private AiWorkOrderCreateReq buildAiWorkOrderCreateReq(Long ucPatientId, Long ucDoctorId, String chatSummaryId, Integer isComplaint) {
        AiWorkOrderCreateReq aiWorkOrderCreateReq = new AiWorkOrderCreateReq();
        aiWorkOrderCreateReq.setUcDoctorId(ucDoctorId);
        aiWorkOrderCreateReq.setUcPatientId(ucPatientId);
        aiWorkOrderCreateReq.setChatSummaryId(chatSummaryId);
        aiWorkOrderCreateReq.setIsComplaint(isComplaint);
        return aiWorkOrderCreateReq;
    }

    private PrescriptionWaitBuyAiAgentMessage buildPrescriptionMessage(String content, Long ucPatientId, Long ucDoctorId) {
        PrescriptionWaitBuyAiAgentMessage message = new PrescriptionWaitBuyAiAgentMessage();
        message.setUcPatientId(ucPatientId);
        message.setUcDoctorId(ucDoctorId);
        message.setTextContent(content);
        message.setToPatientEvents(new ArrayList<>());
        return message;
    }

    private PrescriptionWaitBuyAiAgentMessage buildPrescriptionMessagePublicAccount(String content, Long ucPatientId, Long ucDoctorId) {
        PrescriptionWaitBuyAiAgentMessage message = new PrescriptionWaitBuyAiAgentMessage();
        List<PrescriptionWaitBuyAiAgentMessage.ClickEvent> event = new ArrayList<>();
        message.setUcPatientId(ucPatientId);
        message.setUcDoctorId(ucDoctorId);
        event.add(buildClickEvent(AIAgentMsgClickEventEnum.FOLLOW_OFFICIAL_ACCOUNT));
        String eventName = AIAgentMsgClickEventEnum.FOLLOW_OFFICIAL_ACCOUNT.getEventName();
        String keyword = "[" + eventName + "]";
        content = content.replace(keyword,StringUtils.EMPTY);
        message.setTextContent(content);
        message.setToPatientEvents(event);
        return message;
    }

    private PrescriptionWaitBuyAiAgentMessage.ClickEvent buildClickEvent(AIAgentMsgClickEventEnum eventEnum) {
        return PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder()
                .eventName(eventEnum.getEventName())
                .type(eventEnum.getType())
                .value(eventEnum.getValue())
                .build();
    }

    @Override
    public Boolean getChatSummaryNavigationStatus(String chatSummaryId) {
        String format = String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, chatSummaryId);
        return redisTemplate.hasKey(format);
    }
}
