package com.drstrong.health.assistant.service.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderProcessReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderProcessResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.constants.SatisfactionEvaluationConstant;
import com.drstrong.health.assistant.entity.DaEvaluationWorkOrder;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.drstrong.health.assistant.dao.DaSatisfactionEvaluationMapper;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.enums.EvaluateResultEnum;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.request.SatisfactionEvaluationRequest;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationVO;
import com.drstrong.health.assistant.model.response.excel.SatisfactionEvaluationExcel;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.performance.workorder.BackWorkOrderPerformance;
import com.drstrong.health.assistant.service.DaEvaluationWorkOrderService;
import com.drstrong.health.assistant.service.IDaSatisfactionEvaluationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.assistant.util.JacksonUtils;
import com.drstrong.health.common.constant.WorkOrderCompleteWayConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.SatisfactionEvaluationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.EvaluationPushMqMsg;
import com.drstrong.health.common.mq.SatisfactionEvaluationInvalidCheckMqMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.enums.InterfaceTypeEnum;
import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
import com.drstrong.health.finance.model.request.calculate.CalculateTriggerRequest;
import com.drstrong.health.finance.remote.api.CalculateApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * <p>
 * 满意度评价 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-02-08
 */
@Service
@Slf4j
public class DaSatisfactionEvaluationServiceImpl extends ServiceImpl<DaSatisfactionEvaluationMapper, DaSatisfactionEvaluation> implements IDaSatisfactionEvaluationService {

    @Autowired
    private IDaSatisfactionEvaluationService evaluationService;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private IEffectiveWorkService effectiveWorkService;


    @Resource
    private DaEvaluationWorkOrderService daEvaluationWorkOrderService;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    @Value("${pushEvaluationCard.lock.time:1}")
    private Long pushEvaluationCardLockTime;

    @Value("${pushEvaluationCard.select.day:30}")
    private Long pushEvaluationCardSelectDay;

    @Value("${permission.userIds}")
    private String userIds;

    @Value("${findAssociatedWorkOrderList.max.count:100}")
    private Integer maxCount;

    @Resource
    private ImFeignPro imFeignPro;

    @Resource
    private BackWorkOrderPerformance backWorkOrderPerformance;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private CalculateApi calculateApi;

    @Value("${DaSatisfactionEvaluationServiceImpl.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;

    @Value("${satisfaction.evaluation.invalid.check.delay.seconds:259200}")
    private Long satisfactionEvaluationInvalidCheckDelaySeconds;

    @Value("${rocketmq.doctor.assistant.satisfaction.evaluation.invalid.check.topic}")
    private String satisfactionEvaluationInvalidCheckTopic;


    private static final String EVALUATED = "已评价";
    private static final String NOT_EVALUATED = "待评价";

    /**
     * @deprecated 绩效三期 修改掉了这个逻辑 用createEvaluationNew
     */
    @Override
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    public DaSatisfactionEvaluation createEvaluation(Long ucPatientId, Date start, Date end, List<Long> effWorkIds) {
        // 保存满意度评价主表数据
        DaSatisfactionEvaluation evaluation = saveDaSatisfactionEvaluation(ucPatientId, start, end, 0);
        //更新有效工单满意度id
        effectiveWorkService.update(Wrappers.<EffectiveWork>lambdaUpdate().in(EffectiveWork::getId, effWorkIds)
                .set(EffectiveWork::getEvaluationId, evaluation.getId())
                .set(EffectiveWork::getChangedAt, DateUtil.getCurrentDate()));
        return evaluation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DaSatisfactionEvaluation createEvaluationNew(Long ucPatientId, Date start, Date end, List<WorkOrderInfoRespDto> workOrderInfoRespDtos, Integer pushType) {
        // 保存满意度评价主表数据
        DaSatisfactionEvaluation evaluation = saveDaSatisfactionEvaluation(ucPatientId, start, end, pushType);
        // 保存关联表
        daEvaluationWorkOrderService.saveDaEvaluationWorkOrderByWorkOrderInfoRespDtoListAndDaSatisfactionEvaluation(workOrderInfoRespDtos, evaluation);
        return evaluation;
    }


    @Override
    public void pushEvaluationCard(EvaluationPushMqMsg mqMsg) {
        // 获取当前工单
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(mqMsg.getWorkOrderId());
        HealthExtraInfo info = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
        if (info == null || info.getUcPatientId() == null){
            return;
        }
        String redisKey = String.format("EVALUATION:CARD:PUSH:PATIENT:KEY:%d",info.getUcPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, mqMsg, pushEvaluationCardLockTime, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.warn("重复推送计算 EvaluationPushMqMsg:{}", JSONObject.toJSONString(mqMsg));
            return;
        }
        try {
            // 如果当前工单没有被处理过则直接返回
            if (Objects.isNull(info.getFirstDealTime())){
                log.warn("当前工单未被处理:{}",JSONObject.toJSONString(mqMsg));
                return;
            }
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = new ArrayList<>();
            boolean isPush = true;
            // 查询关联工单，需要兼容历史数据，没有关联标志的按原来逻辑进行查询 2024-08-24
            if (Objects.isNull(workOrderInfoRespDto.getRelationSign()) && Objects.equals(workOrderInfoRespDto.getRelationSign(), 0L)) {
                workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(buildWorkOrderInfoQueryReq(workOrderInfoRespDto.getBusinessType(), info.getUcPatientId(), info.getUcDoctorId()));
                isPush = false;
            } else {
                workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(buildRelationWorkOrderQueryReq(workOrderInfoRespDto.getRelationSign()));
            }
            setTime(workOrderInfoRespDtos);
            if (CollectionUtils.isEmpty(workOrderInfoRespDtos)){
                log.warn("当前工单超出时效:{}",JSONObject.toJSONString(mqMsg));
                return;
            }
            // 获取关联工单
            List<WorkOrderInfoRespDto> needPush = new ArrayList<>();
            if (isPush){
                needPush = findAssociatedWorkOrderList(workOrderInfoRespDtos);
            } else {
                needPush = findAssociatedWorkOrderList(workOrderInfoRespDtos, workOrderInfoRespDtos.stream().filter(i -> Objects.equals(workOrderInfoRespDto.getId(), i.getId())).collect(Collectors.toList()).get(0));
                // 如果当前工单处于完成状态，则算入推送卡片 （如果是回滚工单触发 则此工单是不推送的）
                needPush = needPush.stream().filter(i -> Objects.equals(i.getState(), WorkOrderState.FINISHED.getCode())).collect(Collectors.toList());
            }
            if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(needPush)) {
                log.info("当前工单完成操作，没有找出需要关联的关联工单");
                return;
            }
            //再去除掉已经绑定的工单
            needPush = removeHadBindWorkOrder(needPush);
            if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(needPush)) {
                log.info("当前查询到的关联工单已经全部有了绑定的满意度评价了");
                return;
            }
            //如果此期间患者没讲话则不推送
            Boolean isPatientChat = isPatientChat(needPush,workOrderInfoRespDto);
            if (Objects.equals(Boolean.FALSE,isPatientChat)){
                log.info("当前患者没在群内聊天 workOrderInfoRespDto:{}",JSONObject.toJSONString(workOrderInfoRespDtos));
                return;
            }
            //持久化卡片
            DaSatisfactionEvaluation evaluation = evaluationService.createEvaluationNew(info.getUcPatientId(),
                    cn.hutool.core.date.DateUtil.date(getMinTime(needPush).atZone(ZoneId.systemDefault()).toInstant()),
                    cn.hutool.core.date.DateUtil.date(getMaxTime(needPush).atZone(ZoneId.systemDefault()).toInstant()),
                    needPush, mqMsg.getEvaluationPushType());
            //获取群聊id
            PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            //推送卡片逻辑
            sendSatisfactionEvaluationMsg(
                    (Objects.equals(workOrderInfoRespDto.getBusinessType(), WorkOrderBusinessType.GUIDE_CONSULT.getCode())
                            || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfoRespDto.getBusinessType())) ? dto.getGuideConsultGroupId() : dto.getPrivateGroupId(),
                    info.getUcPatientId(),
                    evaluation
            );
        } catch (Exception e) {
            e.printStackTrace();
            log.error("满意度卡片推送逻辑错误 mqMsg:{}",JSONObject.toJSONString(mqMsg));
            throw new BusinessException("满意度卡片推送逻辑错误");
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    private Boolean isPatientChat(List<WorkOrderInfoRespDto> needPush,WorkOrderInfoRespDto workOrderInfoRespDto) {
        Date from =  cn.hutool.core.date.DateUtil.date(getMinTime(needPush).atZone(ZoneId.systemDefault()).toInstant());
        Date to = cn.hutool.core.date.DateUtil.date(getMaxTime(needPush).atZone(ZoneId.systemDefault()).toInstant());
        List<ChatRecordDTO> chatRecordDTOS  = getChatHistoryByWorkOrderBetween(from,to,workOrderInfoRespDto);
        return CollectionUtils.isNotEmpty(chatRecordDTOS);
    }


    public List<ChatRecordDTO> getChatHistoryByWorkOrderBetween(Date from, Date to, WorkOrderInfoRespDto workOrderInfoRespDto) {
        ImChatRecordRequest request = new ImChatRecordRequest();
        request.setStartTime(from.getTime());
        request.setEndTime(to.getTime());
        request.setUserType(AccountTypeEnum.PATIENT.getValue());
        request.setNotMsgTypeList(notMsgTypeList);
        request.setMsgTypeList(null);
        HealthExtraInfo info = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
        request.setUcUserId(info.getUcPatientId());
        if (Objects.equals(workOrderInfoRespDto.getBusinessType(),WorkOrderBusinessType.GUIDE_CONSULT.getCode())
                || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfoRespDto.getBusinessType())){
            String guideConsultGroupId = info.getGuideConsultGroupId();
            request.setGroupIds(Stream.of(guideConsultGroupId).filter(Objects::nonNull).collect(Collectors.toList()));
        }else {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            String privateGroupId = groupInfo.getPrivateGroupId();
            String doctorPatientGroupId = groupInfo.getGroupId();
            request.setGroupIds(Stream.of(privateGroupId, doctorPatientGroupId).filter(Objects::nonNull).collect(Collectors.toList()));
        }
        return imFeignPro.whetherUsersChatInGroupsInfosV2(request);
    }

    private void setTime(List<WorkOrderInfoRespDto> workOrderInfoRespDtos){
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)){
            return;
        }
        Map<Long,List<WorkOrderProcessResp>> dealMapList = dealMapList(workOrderInfoRespDtos);
        Map<Long,List<WorkOrderProcessResp>> rollBackMapList = rollBackMapList(workOrderInfoRespDtos);
        Map<Long,List<WorkOrderProcessResp>> transferMapList = transferMapList(workOrderInfoRespDtos);
        for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoRespDtos){
            List<WorkOrderProcessResp> thisList = dealMapList.get(workOrderInfoRespDto.getId());
            if (CollectionUtils.isEmpty(thisList)){
                continue;
            }
            // 筛选出operateAction为12的记录（没有维护常量），然后找出最早的operationTime
            Optional<LocalDateTime> earliestOperationTime = thisList.stream()
                    .filter(log -> log.getProcessEventType() != null && log.getProcessEventType().equals(cn.strong.letao.work.order.constants.WorkOrderEventType.DEAL_EVENT.getCode()))
                    .map(WorkOrderProcessResp::getCreatedOn)
                    .min(Comparator.naturalOrder());
            workOrderInfoRespDto.setDealTime(earliestOperationTime.orElse(workOrderInfoRespDto.getDealTime()));
        }
        setLastTime(workOrderInfoRespDtos,rollBackMapList);
        setLastTime(workOrderInfoRespDtos,transferMapList);
    }

    public void setLastTime(List<WorkOrderInfoRespDto> workOrderInfoRespDtos,Map<Long,List<WorkOrderProcessResp>> map){
        for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoRespDtos){
            List<WorkOrderProcessResp> thisList = map.get(workOrderInfoRespDto.getId());
            if (CollectionUtils.isEmpty(thisList)){
                continue;
            }
            if (Objects.equals(workOrderInfoRespDto,WorkOrderState.FINISHED.getCode())){
                continue;
            }
            Optional<LocalDateTime> earliestOperationTime = thisList.stream()
                    .map(WorkOrderProcessResp::getCreatedOn)
                    .max(Comparator.naturalOrder());
            workOrderInfoRespDto.setCompleteTime(
                    earliestOperationTime.orElse(workOrderInfoRespDto.getCompleteTime()).isAfter(workOrderInfoRespDto.getCompleteTime())?earliestOperationTime.orElse(workOrderInfoRespDto.getCompleteTime()):workOrderInfoRespDto.getCompleteTime()
            );
        }
    }

    private Map<Long,List<WorkOrderProcessResp>> dealMapList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos){
        QueryWorkOrderProcessReq queryReq = new QueryWorkOrderProcessReq();
        queryReq.setWorkorderIds(Optional.ofNullable(workOrderInfoRespDtos).orElse(Collections.emptyList()).stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toSet()));
        queryReq.setProcessEventType(cn.strong.letao.work.order.constants.WorkOrderEventType.DEAL_EVENT.getCode());
        queryReq.setWorkorderType(WorkOrderType.DA_FOLLOW.getCode());
        List<WorkOrderProcessResp> workOrderProcessingLogRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcess(queryReq);
        return workOrderProcessingLogRespDtoList.stream().collect(Collectors.groupingBy(WorkOrderProcessResp::getWorkorderId));
    }
    private Map<Long,List<WorkOrderProcessResp>> rollBackMapList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos){
        QueryWorkOrderProcessReq queryReq = new QueryWorkOrderProcessReq();
        queryReq.setWorkorderIds(Optional.ofNullable(workOrderInfoRespDtos).orElse(Collections.emptyList()).stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toSet()));
        queryReq.setProcessEventType(cn.strong.letao.work.order.constants.WorkOrderEventType.DISTRIBUTE_ROLLBACK_EVENT.getCode());
        queryReq.setWorkorderType(WorkOrderType.DA_FOLLOW.getCode());
        List<WorkOrderProcessResp> workOrderProcessingLogRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcess(queryReq);
        return workOrderProcessingLogRespDtoList.stream().collect(Collectors.groupingBy(WorkOrderProcessResp::getWorkorderId));
    }
    private Map<Long,List<WorkOrderProcessResp>> transferMapList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos){
        QueryWorkOrderProcessReq queryReq = new QueryWorkOrderProcessReq();
        queryReq.setWorkorderIds(Optional.ofNullable(workOrderInfoRespDtos).orElse(Collections.emptyList()).stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toSet()));
        queryReq.setProcessEventType(cn.strong.letao.work.order.constants.WorkOrderEventType.TRANSFER_EVENT.getCode());
        queryReq.setWorkorderType(WorkOrderType.DA_FOLLOW.getCode());
        List<WorkOrderProcessResp> workOrderProcessingLogRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcess(queryReq);
        return workOrderProcessingLogRespDtoList.stream().collect(Collectors.groupingBy(WorkOrderProcessResp::getWorkorderId));
    }

    /**
     * 除掉已经绑定的工单
     */
    private List<WorkOrderInfoRespDto> removeHadBindWorkOrder(List<WorkOrderInfoRespDto> needPush){
        List<DaEvaluationWorkOrder> list =  daEvaluationWorkOrderService.selectByWorkOrderIds(needPush.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList()));
        Set<Long> ids =  list.stream().map(DaEvaluationWorkOrder::getWorkOrderId).collect(Collectors.toSet());
        return needPush.stream().filter(i->!ids.contains(i.getId())).collect(Collectors.toList());
    }

    private void sendSatisfactionEvaluationMsg(String groupId,Long ucPatientId,DaSatisfactionEvaluation evaluation) {
        if ( Objects.isNull(groupId) ){
            log.warn("当前患者没有对应群聊不推满意度卡片 evaluation:{} ucPatientId:{}",evaluation,ucPatientId);
        }
        if (Objects.nonNull(evaluation.getId())) {
            SatisfactionEvaluationMessage message = new SatisfactionEvaluationMessage();
            message.setUcPatientId(ucPatientId);
            message.setPrivateGroupId(groupId);
            message.setId(evaluation.getId());
            message.setEvaluateResult(YesNoEnum.NO.getValue());
            log.info("当前患者不存在处理中工单，服务结束发送满意度评价消息，ucPatientId:{},groupId:{}",ucPatientId, groupId);
            CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.SATISFACTION_WAIT_EVALUATION.getBusinessType()), JacksonUtils.beanToMap(message));

            SatisfactionEvaluationInvalidCheckMqMsg mqMsg = new SatisfactionEvaluationInvalidCheckMqMsg();
            mqMsg.setMsgId(Long.valueOf(response.getData().getMsgId()));
            mqMsg.setDaSatisfactionEvaluationId(evaluation.getId());
            mqMessageHandler.sendSelfDefineDelayMsg(satisfactionEvaluationInvalidCheckTopic, null, satisfactionEvaluationInvalidCheckDelaySeconds, mqMsg);
        }
    }

    /**
     * 获取满意度评价应关联的工单
     */
    private List<WorkOrderInfoRespDto> findAssociatedWorkOrderList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos, WorkOrderInfoRespDto thisDto) {
        List<WorkOrderInfoRespDto> associatedPool = new ArrayList<>();
        List<WorkOrderInfoRespDto> doingList = workOrderInfoRespDtos.stream().filter(i -> Objects.equals(i.getState(), WorkOrderState.DOING.getCode())).collect(Collectors.toList());
        if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(doingList)) {
            log.info("存在处理中的工单");
            return associatedPool;
        }
        List<WorkOrderInfoRespDto> finishedPool = workOrderInfoRespDtos.stream()
                .filter(i->Objects.equals(0L, i.getRelationSign()))
                .filter(i -> Objects.equals(i.getState(), WorkOrderState.FINISHED.getCode()))
                // 只有手动完成的才推满意度评价
                .filter(i -> {
                    HealthExtraInfo extraInfo = JSON.parseObject(i.getExtraInfo(), HealthExtraInfo.class);
                    return Objects.equals(extraInfo.getCompleteWay(), WorkOrderCompleteWayConstant.COMPLETE_WAY_HANDLE);
                })
                .filter(i->!Objects.equals(i.getId(), thisDto.getId()))
                .collect(Collectors.toList());
        // 如果当前工单处于完成状态，则算入推送卡片 （如果是回滚工单触发 则此工单是不推送的）,这里的pool只是当前存在时空交集的工单池
        associatedPool = workOrderInfoRespDtos.stream().filter(i -> Objects.equals(i.getId(), thisDto.getId())).collect(Collectors.toList());
        int c = 0;
        while (c < maxCount) {
            try {
                Integer count = associatedPool.size();
                associatedPool.addAll(getWorkOrderInfoRespDtoByBetweenTime(finishedPool, getMinTime(associatedPool), getMaxTime(associatedPool)));
                if (Objects.equals(count, associatedPool.size())) {
                    break;
                }
            }catch (Exception e){
                e.printStackTrace();
            } finally {
                c++;
            }
        }
        return associatedPool;
    }

    /**
     * 获取满意度评价应关联的工单
     */
    private List<WorkOrderInfoRespDto> findAssociatedWorkOrderList(List<WorkOrderInfoRespDto> workOrderInfoRespDtos) {
        List<WorkOrderInfoRespDto> associatedPool = new ArrayList<>();

        List<Integer> notFinalStatusList = Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode());
        // 过滤符合条件的工单
        List<WorkOrderInfoRespDto> notFinalList = workOrderInfoRespDtos.stream().filter(i -> notFinalStatusList.contains(i.getState())).collect(Collectors.toList());
        if (cn.strong.common.utils.CollectionUtils.isNotEmpty(notFinalList)) {
            log.info("存在未完成的工单的工单");
            return associatedPool;
        }
        associatedPool = workOrderInfoRespDtos.stream().filter(this::isPush).collect(Collectors.toList());
        return associatedPool;
    }

    // 判断工单到达终态，并且处理过才会推送
    private boolean isPush(WorkOrderInfoRespDto workOrderInfoRespDto) {
        // 工单最终状态
        List<Integer> finalStatusList = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode());
        // 默认时间
        LocalDateTime defaultDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        if (finalStatusList.contains(workOrderInfoRespDto.getState()) && !Objects.equals(defaultDateTime, workOrderInfoRespDto.getDealTime())) {
            return true;
        }
        return false;
    }


    private WorkOrderInfoQueryReq buildWorkOrderInfoQueryReq(Integer businessTypeCode, Long ucPatientId, Long ucDoctorId) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();

        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setBusinessTypeList(Arrays.stream(WorkOrderBusinessType.values())
                .map(WorkOrderBusinessType::getCode)
                .filter(i -> !(Objects.equals(i, WorkOrderBusinessType.GUIDE_CONSULT.getCode())||Objects.equals(i,WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())))
                .collect(Collectors.toList()));

        if (Objects.equals(businessTypeCode, WorkOrderBusinessType.GUIDE_CONSULT.getCode())
                || Objects.equals(businessTypeCode,WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
            workOrderInfoQueryReq.setBusinessTypeList(Collections.singletonList(businessTypeCode));
            ucDoctorId = null; // 这里设置doctorId为null，因为这是特殊处理逻辑的一部分
        }

        workOrderInfoQueryReq.setUcPatientId(ucPatientId);
        workOrderInfoQueryReq.setUcDoctorId(ucDoctorId);
        workOrderInfoQueryReq.setCreateTimeStart(new Date(System.currentTimeMillis() - pushEvaluationCardSelectDay * 24 * 60 * 60 * 1000));
        workOrderInfoQueryReq.setCreateTimeEnd(new Date());
        return workOrderInfoQueryReq;
    }

    private WorkOrderInfoQueryReq buildRelationWorkOrderQueryReq(Long relationSign) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();

        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setBusinessTypeList(Arrays.stream(WorkOrderBusinessType.values())
                .map(WorkOrderBusinessType::getCode).collect(Collectors.toList()));

        workOrderInfoQueryReq.setRelationSign(relationSign);
        workOrderInfoQueryReq.setCreateTimeStart(new Date(System.currentTimeMillis() - pushEvaluationCardSelectDay * 24 * 60 * 60 * 1000));
        workOrderInfoQueryReq.setCreateTimeEnd(new Date());
        return workOrderInfoQueryReq;
    }


    private List<WorkOrderInfoRespDto> getWorkOrderInfoRespDtoByBetweenTime(List<WorkOrderInfoRespDto> workOrderList, LocalDateTime minTime, LocalDateTime maxTime) {
        List<WorkOrderInfoRespDto> list = new ArrayList<>();
        Iterator<WorkOrderInfoRespDto> iterator=  workOrderList.iterator();
        while (iterator.hasNext()) {
            WorkOrderInfoRespDto wo = iterator.next();
            if (Objects.nonNull(wo.getDealTime()) || Objects.nonNull(wo.getCompleteTime())) {
                if (
                        (wo.getDealTime() != null && wo.getDealTime().isAfter(minTime) && wo.getDealTime().isBefore(maxTime))
                                ||
                                (wo.getCompleteTime() != null && wo.getCompleteTime().isAfter(minTime) && wo.getCompleteTime().isBefore(maxTime))
                ) {
                    list.add(wo);
                    iterator.remove();
                }
            }
        }
        return list;
    }

    private LocalDateTime getMinTime(List<WorkOrderInfoRespDto> workOrderList) {
        return workOrderList.stream()
                .map(WorkOrderInfoRespDto::getDealTime)
                .filter(Objects::nonNull)
                .min(LocalDateTime::compareTo).orElse(null);
    }

    private LocalDateTime getMaxTime(List<WorkOrderInfoRespDto> workOrderList) {
        return workOrderList.stream()
                .map(WorkOrderInfoRespDto::getCompleteTime)
                .max(LocalDateTime::compareTo).orElse(null);
    }

    private DaSatisfactionEvaluation saveDaSatisfactionEvaluation(Long ucPatientId, Date start, Date end, Integer pushType) {
        DaSatisfactionEvaluation evaluation = new DaSatisfactionEvaluation();
        PatientVO patientVO = workOrderEventParent.getPatientInfoByUcId(ucPatientId);
        evaluation.setPatientName(workOrderEventParent.getPatientName(patientVO));
        evaluation.setUcPatientId(ucPatientId);
        evaluation.setBeginTime(start);
        evaluation.setEndTime(end);
        if (pushType != null) {
            evaluation.setPushType(pushType);
        }
        evaluationService.save(evaluation);
        log.info("生成满意度评价 evaluation:{}", JSONObject.toJSONString(evaluation));
        return evaluation;
    }

    @Override
    public PageResult<SatisfactionEvaluationVO> evaluationPageList(SatisfactionEvaluationRequest request) {
        Long ucUserId = UserUtil.getUserId(); //6025340l;
        //如果 当前用户不在配置文件中，查询全部
        if (!userIds.contains(ucUserId.toString())) {
            request.setUcDoctorAssistantId(ucUserId);
        }
        Page<SatisfactionEvaluationVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<SatisfactionEvaluationVO> evaluationPage = this.getBaseMapper().page(page, request);
        List<SatisfactionEvaluationVO> records = evaluationPage.getRecords();
        for (SatisfactionEvaluationVO evaluationVO : records) {
            List<String> workOrderIds = new ArrayList<>();
            if (!StringUtils.isEmpty(evaluationVO.getAssistantNames())) {
                evaluationVO.setAssistantNameList(Arrays.asList(evaluationVO.getAssistantNames().split(",")));
            }
            if (!StringUtils.isEmpty(evaluationVO.getWorkOrderIds())) {
                workOrderIds = Arrays.asList(evaluationVO.getWorkOrderIds().split(","));
            }
            if (CollectionUtils.isNotEmpty(workOrderIds)) {
                evaluationVO.setWorkOrderList(workOrderIds.stream().map(Long::valueOf).collect(Collectors.toList()));
            }
        }
        // 组装结果
        return new PageResult<>(records, (int) evaluationPage.getTotal(),
                (int) evaluationPage.getSize(), (int) evaluationPage.getCurrent());
    }

    @Override
    public List<SatisfactionEvaluationExcel> exportSatisfactionEvaluation(SatisfactionEvaluationRequest request) {
        Long ucUserId = UserUtil.getUserId(); //6025340l;
        //如果 当前用户不在配置文件中，查询全部
        if (!userIds.contains(ucUserId.toString())) {
            request.setUcDoctorAssistantId(ucUserId);
        }
        Page<SatisfactionEvaluationVO> page = new Page<>(1, -1);
        IPage<SatisfactionEvaluationVO> evaluationPage = this.getBaseMapper().page(page, request);
        List<SatisfactionEvaluationVO> records = evaluationPage.getRecords();
        List<SatisfactionEvaluationExcel> result = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(records)) {
            result = Lists.newArrayListWithCapacity(records.size());
            for (SatisfactionEvaluationVO vo : records) {
                SatisfactionEvaluationExcel evaluationExcel = BeanMapper.map(vo, SatisfactionEvaluationExcel.class);
                evaluationExcel.setEvaluateResult(EvaluateResultEnum.getDescriptionByValue(vo.getEvaluateResult()));
                evaluationExcel.setEvaluateStatus(Objects.equals(YesNoEnum.YES.getValue(), vo.getEvaluateStatus()) ? EVALUATED : NOT_EVALUATED);
                if(!Objects.equals(1, vo.getEvaluateStatus())){
                    evaluationExcel.setEvaluateTime(null);
                }
                result.add(evaluationExcel);
            }
        }
        return result;
    }

    @Override
    public Integer getEvaluationStatus(SatisfactionEvaluationRequest request) {
        Ensure.that(request.getId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Wrapper<DaSatisfactionEvaluation> queryWrapper = Wrappers.<DaSatisfactionEvaluation>lambdaQuery()
                .eq(DaSatisfactionEvaluation::getId, request.getId());
        DaSatisfactionEvaluation entity = this.getOne(queryWrapper);
        return entity.getEvaluateStatus();
    }

    @Override
    public List<SatisfactionEvaluationResp> listByWorkOrderId(Long workOrderId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        // 一个工单只会关联一个满意度评价
        List<DaEvaluationWorkOrder> daEvaluationWorkOrders = daEvaluationWorkOrderService.selectByWorkOrderIds(Collections.singletonList(workOrderId));
        if (cn.strong.common.utils.CollectionUtils.isEmpty(daEvaluationWorkOrders)) {
            return new ArrayList<>();
        }
        DaSatisfactionEvaluation daSatisfactionEvaluation = this.getById(daEvaluationWorkOrders.get(0).getEvaluationId());
        if (Objects.isNull(daSatisfactionEvaluation)) {
            return new ArrayList<>();
        }
        Wrapper<DaEvaluationWorkOrder> queryWrapper = Wrappers.<DaEvaluationWorkOrder>lambdaQuery()
                .eq(DaEvaluationWorkOrder::getEvaluationId, daSatisfactionEvaluation.getId());
        List<DaEvaluationWorkOrder> list = daEvaluationWorkOrderService.list(queryWrapper);
        if (cn.strong.common.utils.CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        ArrayList<SatisfactionEvaluationResp> satisfactionEvaluationResps = new ArrayList<>();
        for (DaEvaluationWorkOrder daEvaluationWorkOrder : list) {
            SatisfactionEvaluationResp resp = new SatisfactionEvaluationResp();
            resp.setId(daEvaluationWorkOrder.getId());
            resp.setUcDoctorAssistantId(daEvaluationWorkOrder.getUcDoctorAssistantId());
            resp.setAssistantName(daEvaluationWorkOrder.getAssistantName());
            resp.setPatientName(daSatisfactionEvaluation.getPatientName());
            resp.setUcPatientId(daSatisfactionEvaluation.getUcPatientId());
            resp.setWorkOrderId(daEvaluationWorkOrder.getWorkOrderId());
            resp.setEvaluationId(daSatisfactionEvaluation.getId());
            resp.setErpId(daEvaluationWorkOrder.getErpId());
            resp.setEvaluateTime(daSatisfactionEvaluation.getEvaluateTime());
            resp.setEvaluateStatus(daSatisfactionEvaluation.getEvaluateStatus());
            resp.setEvaluateResult(daSatisfactionEvaluation.getEvaluateResult());
            satisfactionEvaluationResps.add(resp);
        }
        return satisfactionEvaluationResps;
    }

    @Override
    public void evaluationCompensate(LocalDate startDate, LocalDate endDate) {
        DaEvaluationWorkOrderReq req = new DaEvaluationWorkOrderReq();
        req.setEvaluateTimeState(startDate);
        req.setEvaluateTimeEnd(endDate);
        req.setEvaluateStatus(SatisfactionEvaluationConstant.ALREADY_EVALUATION);
        List<SatisfactionEvaluationResp> list = daEvaluationWorkOrderService.list(req);
        Set<Long> workOrderIds = list.stream().map(SatisfactionEvaluationResp::getWorkOrderId).collect(Collectors.toSet());
        log.info("发起满意度结算工单，workOrderIds:{}", JSONObject.toJSONString(workOrderIds));
        ArrayList<CalculateTriggerRequest> calculateTriggerRequests = new ArrayList<>();
        for (Long workOrderId : workOrderIds) {
            CalculateTriggerRequest request = new CalculateTriggerRequest();
            request.setBusinessId(String.valueOf(workOrderId));
            request.setCalculateType(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setCalculateCode(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setCalculateTypeCode(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setInterfaceType(InterfaceTypeEnum.WORK_ORDER_PERFORMANCE.getInterfaceType());
            calculateTriggerRequests.add(request);
            CalculateTriggerRequest request2 = new CalculateTriggerRequest();
            request2.setBusinessId(String.valueOf(workOrderId));
            request2.setCalculateType(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setCalculateCode(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setCalculateTypeCode(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setInterfaceType(InterfaceTypeEnum.WORK_ORDER_PERFORMANCE.getInterfaceType());
            calculateTriggerRequests.add(request2);
        }
        log.info("调用结算中心，request:{}", JSONObject.toJSONString(calculateTriggerRequests));
        calculateApi.preBatchTrigger(calculateTriggerRequests);
    }
}
