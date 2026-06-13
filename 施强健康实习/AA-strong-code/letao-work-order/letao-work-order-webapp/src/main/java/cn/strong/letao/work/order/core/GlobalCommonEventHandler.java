package cn.strong.letao.work.order.core;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.component.UpdateAgencyEvent;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.IsCommunicateEnum;
import cn.strong.letao.work.order.constants.health.IsDoingInvalidEnum;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.consts.RedisKeys;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.health.AllocateOneWorkOrderRequest;
import cn.strong.letao.work.order.model.request.health.HaveWorkRecordRequest;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.spring.transaction.ActionExecuteState;
import cn.strong.spring.transaction.PostActionTransactionSynchronizationHandler;
import cn.strong.springboot.redis.utils.CacheLettuceUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.WorkOrderBusinessType.*;

@Api("全局公用事件处理器")
@Component
@Slf4j
public class GlobalCommonEventHandler {

    @Resource
    TaskInfoDao taskInfoDao;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    protected ApplicationEventPublisher applicationEventPublisher;
    @Resource
    protected WorkorderProcessService workorderProcessService;
    @Resource
    RocketMQTemplate rocketMQTemplate;

    @Autowired
    private PostActionTransactionSynchronizationHandler postActionTransactionSynchronizationHandler;

    @Resource
    HealthDoctorAssistantClient healthDoctorAssistantClient;

    @Resource
    private RedissonClient redissonClient;

    /**
     * 缓存时间(s)-幂等校验缓存时间
     */
    private static final Integer TIMEOUT_CACHE_SECONDS = 1800;

    public static final String NULL_JSON = "{}";

    private static final List<Integer> COMMUNICATE_BUSINESS_TYPES = Arrays.asList(
            RENEWAL_APPLICATION.getCode(), OPEN_RESERVATION.getCode(), TOMORROW_CLINIC.getCode(), RESERVE_NOT_COMPLETED.getCode());
    // 自动完成标签
    private static final List<Integer> COMPLETE_STATUS_TAG_LIST = Arrays.asList(StateTagEnum.AUTO_COMPLETE.getCode(),
            StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode(), StateTagEnum.DA_COMPLETE.getCode());
    // 自动失效标签
    private static final List<Integer> INVALID_STATUS_TAG_LIST = Arrays.asList(StateTagEnum.INVALID_BEFORE.getCode(), StateTagEnum.INVALID_AFTER.getCode());

    /**
     * 幂等校验--校验是否通过
     */
    public boolean requestOnlyCheck(Long requestId){
        //消息消费幂等性判断
        String requestKey = RedisKeys.EVENT_ONLY_REQUEST_CHECK_KEY + requestId;
        Long timeMillis = CacheLettuceUtils.get(requestKey);
        if(timeMillis!=null){
            log.warn("消息已经处理过了，不再处理，requestId={}", requestId);
            return false;
        }
        CacheLettuceUtils.set(requestKey, TIMEOUT_CACHE_SECONDS, System.currentTimeMillis());
        return true;
    }

    /**
     * 工单失效批量处理
     * @param workorderInfoList 工单列表
     * @param secondState 失效子状态
     */
    public void invalidWorkOrderBatch(List<WorkorderInfo> workorderInfoList,Integer secondState,WorkOrderEventType eventType){
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        //批量更新工单信息
        updateWorkorderInfoBatch(workorderInfoList,secondState,eventType);
        //批量保存工单过程
        //批量消息发送-完成
        saveWorkOrderProcessBatch(workorderInfoList,secondState,eventType);
        sendMessageUpdateStatusBatch(workorderInfoList, MsgStatusEnum.FINISHED.getCode());
    }

    public void invalidWorkOrderBatchWithExtraInfo(List<WorkorderInfo> workorderInfoList, Integer secondState, WorkOrderEventType eventType) {
        if (CollectionUtils.isEmpty(workorderInfoList)) {
            return;
        }
        //批量更新工单信息
        updateWorkorderInfoBatchWithExtraInfo(workorderInfoList, secondState);
        //批量保存工单过程
        saveWorkOrderProcessBatch(workorderInfoList, secondState, eventType);
        //批量消息发送-完成
        sendMessageUpdateStatusBatch(workorderInfoList, MsgStatusEnum.FINISHED.getCode());
    }

    private void saveWorkOrderProcessBatch(List<WorkorderInfo> workorderInfoList, Integer secondState,WorkOrderEventType eventType) {
        WorkOrderContent content = getInvalidWorkOrderContent(secondState);
        List<WorkorderProcess> workOrderProcessList = new ArrayList<>();
        workorderInfoList.forEach(info -> {
            setContentIfAutoCompleteForDaFollow(content, info, info.getState());
            WorkorderProcess workorderProcess = createWorkOrderProcess(info, content, eventType, WorkOrderState.INVALID.getCode(), secondState);
            workorderProcess.setProcessTitle(getInvalidProcessTitle(info, secondState, eventType.getCode()));
            workOrderProcessList.add(workorderProcess);
        });
        workorderProcessService.saveBatch(workOrderProcessList);
    }

    public void setContentIfAutoCompleteForDaFollow(WorkOrderContent content, WorkorderInfo info, Integer beforeState) {
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())) {
            return;
        }

        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        content.setOperateTime(new Date());
        content.setOperateAccount("系统");
        if (WorkOrderState.DOING.getCode().equals(beforeState)) {
            content.setOperateAction(OperateActionEnum.DOING_AUTO_COMPLETE.getCode());
            content.setProcessorName(healthExtraInfo.getAcceptorName());
            content.setDetail("BD或系统完成工单");
        } else {
            setContent(content, info, beforeState);
        }
    }

    private void setContent(WorkOrderContent content, WorkorderInfo info, Integer beforeState) {
        if (info.getAllocatedNum() > 0) {  // 已分配
            WorkorderInfo workorderInfo = workorderInfoService.getById(info.getId());
            Integer stateTag = workorderInfo.getStateTag();

            if (WorkOrderState.TO_BE_ALLOCATE.getCode().equals(beforeState)) {
                // 工单待分配（回滚过）
                content.setOperateAction(OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE_WITH_ROLLBACK.getCode());
                content.setProcessorName("--");
                if (StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode().equals(stateTag)) {
                    content.setDetail("工单回滚达成自动完成条件，健管工作有痕迹");
                } else {
                    content.setDetail("工单回滚达成自动完成条件，健管工作无痕迹");
                }
            } else if (info.getAllocatedNum() > 1 || hasRollback(info.getId())) {
                // 工单待处理/处理中（回滚过）
                content.setOperateAction(OperateActionEnum.PENDING_AUTO_COMPLETE_WITH_ROLLBACK.getCode());
                content.setProcessorName("--");
                if (StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode().equals(stateTag)) {
                    content.setDetail("工单回滚达成自动完成条件，健管工作有痕迹");
                } else {
                    content.setDetail("工单回滚达成自动完成条件，健管工作无痕迹");
                }
            } else {
                content.setOperateAction(OperateActionEnum.ALLOCATED_AUTO_COMPLETE.getCode());
                HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
                content.setProcessorName(healthExtraInfo.getAcceptorName());
                content.setDetail("BD或系统完成工单");
            }
        } else {
            content.setOperateAction(OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE.getCode());
            content.setProcessorName("--");
            content.setDetail("未分配工单自动完成");
        }
    }

    private boolean hasRollback(Long id) {
        // 判断是否发生工单回滚
        return workorderProcessService.lambdaQuery()
                .eq(WorkorderProcess::getWorkorderId, id)
                .eq(WorkorderProcess::getProcessEventType, WorkOrderEventType.DISTRIBUTE_ROLLBACK_EVENT.getCode())
                .select(WorkorderProcess::getId)
                .oneOpt().isPresent();
    }

    /**
     * 获取失效工单流程标题
     * @param info 工单信息
     * @param secondState 子状态
     * @return 流程标题
     */
    public String getInvalidProcessTitle(WorkorderInfo info, Integer secondState,Integer eventType) {
        if(WorkOrderEventType.SALE_CHANGE_EVENT.getCode().equals(eventType)){
            if (TO_BE_PAY.getCode().equals(info.getBusinessType())) {
                return ProcessTitleConstant.BD_CHANGE_BINDING_TO_BE_PAY_INVALID;
            }
            return ProcessTitleConstant.BD_CHANGE_BINDING_INVALID;
        }
        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class);
        if(WorkOrderType.BD_REPLY.getCode().equals(info.getType()) && SecondStateEnum.CONDITION_INVALID.getCode().equals(secondState)){
            if (WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode().equals(info.getBusinessType())) {
                return ProcessTitleConstant.FOLLOWUP_REMINDER_BD_CONDITION_INVALID;
            }
            return ProcessTitleConstant.BD_CONDITION_INVALID;
        }
        if (WorkOrderType.AGENT.getCode().equals(info.getType())) {
            if (SecondStateEnum.CONDITION_INVALID.getCode().equals(secondState)) {
                return ProcessTitleConstant.TO_BE_PAY_BD_CONDITION_INVALID;
            } else if (SecondStateEnum.OVERTIME_INVALID.getCode().equals(secondState)) {
                return ProcessTitleConstant.TO_BE_PAY_BD_OVERDUE_INVALID;
            }
        }
        if(WorkOrderType.BD_REPLY.getCode().equals(info.getType()) && SecondStateEnum.OVERTIME_INVALID.getCode().equals(secondState)){
            if (WorkOrderBusinessType.OPEN_RESERVATION.getCode().equals(info.getBusinessType())) {
                return ProcessTitleConstant.BD_WEEK_OVERDUE_INVALID;
            }
//            return String.format(ProcessTitleConstant.BD_OVERDUE_INVALID,healthExtraInfo.getUcBDName());
            return ProcessTitleConstant.BD_OVERDUE_INVALID;
        }

        if(WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && SecondStateEnum.CONDITION_INVALID.getCode().equals(secondState)){
            if(healthExtraInfo.getUcBDName()==null){
                return ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID;
            }
            return String.format(ProcessTitleConstant.ASSISTANT_CONDITION_INVALID,healthExtraInfo.getUcBDName());
        }
        if(WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && SecondStateEnum.OVERTIME_INVALID.getCode().equals(secondState)){
            return ProcessTitleConstant.ASSISTANT_OVERDUE_INVALID;
        }
        return ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID;

    }

    public WorkOrderContent getInvalidWorkOrderContent(Integer secondState) {
        WorkOrderContent content=new WorkOrderContent();
        content.setOperateTime(new Date());
        content.setProcessorName("-");
        if(SecondStateEnum.CONDITION_INVALID.getCode().equals(secondState)){
            content.setDetail("工单条件失效");
        }
        if(SecondStateEnum.OVERTIME_INVALID.getCode().equals(secondState)){
            content.setDetail("工单超时失效");
        }
        content.setOperateAction(OperateActionEnum.INVALID.getCode());
        content.setOperateAccount("系统");
        return content;
    }

    public WorkOrderContent getAutoCompleteWorkOrderContent(WorkorderInfo workorderInfo) {
        WorkOrderContent content = new WorkOrderContent();
        if (workorderInfo.getAllocatedNum() > 0) {
            content.setDetail("BD或系统完成工单");
            content.setOperateAction(OperateActionEnum.ALLOCATED_AUTO_COMPLETE.getCode());
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            content.setProcessorName(healthExtraInfo.getAcceptorName());
        } else { // 未分配自动完成工单
            content.setDetail("未分配工单自动完成");
            content.setOperateAction(OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE.getCode());
            content.setProcessorName("-");
        }

        content.setOperateTime(new Date());
        content.setOperateAccount("系统");
        return content;
    }

    public WorkorderProcess createWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                           WorkOrderEventType eventType,Integer state,Integer secondState){

        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(state);
        if(Objects.nonNull(content)){
            process.setProcessTitle("");
            WorkOrderContent.User user = content.getUser();
            process.setUserInfo(user==null?"{}":JsonUtils.toJSONString(user));
            process.setContent(JsonUtils.toJSONString(content));
        }else {
            process.setProcessTitle("");
            process.setUserInfo(NULL_JSON);
            process.setContent(NULL_JSON);
        }
        process.setSubState(getSubStateJson(secondState));
        return process;
    }

    /**
     * 批量发送代办状态更新消息   --还可以优化,数量多的话可以通过mq处理
     * @param workorderInfoList 工单信息
     */
    public void sendMessageUpdateStatusBatch(List<WorkorderInfo> workorderInfoList,Integer msgStatus) {
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workorderInfoList){
            //跟进工单 不需要发送代办消息
            if(WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())){
                continue;
            }
            sendMessageUpdateStatus(workorderInfo,msgStatus);
        }
    }

    /**
     * 工单失效数据组装
     * @param info 工单信息
     * @param completeTime 完成事件
     * @return 更新后的数据
     */
    private WorkorderInfo invalidWorkorderInfo(WorkorderInfo info,
                                               LocalDateTime completeTime,Integer secondState) {
        WorkorderInfo toUpdate = new WorkorderInfo();
        toUpdate.setId(info.getId());
        toUpdate.setState(WorkOrderState.INVALID.getCode());
        toUpdate.setSubState(getSubStateJson(secondState));
        toUpdate.setCompleteUserId(0L);
        toUpdate.setCompleteTime(completeTime);
        toUpdate.setDuration(Duration.between(info.getStartTime(), completeTime).getSeconds());
        setStateTagIfAutoCompleteForDa(toUpdate, info);

        return toUpdate;
    }

    /**
     * 工单失效数据组装
     * @param info 工单信息
     * @param eventType 事件类型
     * @return 更新后的数据
     */
    private WorkorderInfo invalidWorkorderInfo(WorkorderInfo info,Integer secondState,WorkOrderEventType eventType) {
        WorkorderInfo toUpdate = new WorkorderInfo();
        toUpdate.setId(info.getId());
        toUpdate.setState(WorkOrderState.INVALID.getCode());
        toUpdate.setSubState(getSubStateJson(secondState));
        toUpdate.setCompleteUserId(0L);
        toUpdate.setCompleteTime(LocalDateTime.now());
        toUpdate.setDuration(Duration.between(info.getStartTime(), LocalDateTime.now()).getSeconds());
        setStateTagIfAutoCompleteForDa(toUpdate, info,eventType);
        return toUpdate;
    }


    public String getSubStateJson(Integer secondState) {
        SubStateBo subStateBo=new SubStateBo();
        subStateBo.setSecondState(secondState);
        return JsonUtils.toJSONString(subStateBo);
    }

    /**
     * 工单失效--批量更新
     * @param workorderInfoList 工单列表
     */
    public void updateWorkorderInfoBatch(List<WorkorderInfo> workorderInfoList, Integer secondState,WorkOrderEventType eventType) {
        List<WorkorderInfo> updateWorkorderInfoList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workorderInfoList) {
            updateWorkorderInfoList.add(invalidWorkorderInfo(workorderInfo,  secondState,eventType));
        }

        workorderInfoService.updateBatchById(updateWorkorderInfoList);

    }

    public void updateWorkorderInfoBatchWithExtraInfo(List<WorkorderInfo> workorderInfoList, Integer secondState) {
        List<WorkorderInfo> updateWorkorderInfoList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workorderInfoList) {

            WorkorderInfo updateWorkOrderInfo = invalidWorkorderInfo(workorderInfo, LocalDateTime.now(), secondState);
            setExtraInfo(workorderInfo, updateWorkOrderInfo);

            updateWorkorderInfoList.add(updateWorkOrderInfo);

            workorderInfo.setState(WorkOrderState.INVALID.getCode());
        }
        workorderInfoService.updateBatchById(updateWorkorderInfoList);
    }

    private void setExtraInfo(WorkorderInfo workorderInfo, WorkorderInfo updateWorkOrderInfo) {
        // 处理中的BD工单，某些工单类型的工单在失效时，需要设置为已沟通
        if (WorkOrderState.DOING.getCode().equals(workorderInfo.getState())
                && WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())
                && COMMUNICATE_BUSINESS_TYPES.contains(workorderInfo.getBusinessType())) {
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            healthExtraInfo.setIsCommunicate(IsCommunicateEnum.COMMUNICATE.getCode());
            updateWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
    }

    /**
     * 更新消息代办状态
     *
     * @param info 工单信息
     */
    public void sendMessageUpdateStatus(WorkorderInfo info,Integer msgStatus) {
        //跟进工单不产生消息代办
        if(WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())){
            return;
        }
        log.info("准备更新workOrderId={},type={},userId={}的消息代办状态", info.getId(), info.getType(), info.getBelongUserId());
        UpdateAgencyEvent updateAgencyEvent = new UpdateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setUserIds(info.getBelongUserId())
                .setStatus(msgStatus)
                .setWorkOrderId(info.getId());
        applicationEventPublisher.publishEvent(updateAgencyEvent);
    }

    public void sendMessageUpdateStatus(List<WorkorderInfo> infos, Integer msgStatus) {
        infos.forEach(info -> sendMessageUpdateStatus(info, msgStatus));
    }

    public void sendMessageUpdateStatus(Object msgKey, WorkorderInfo info, Integer msgStatus, Long userId) {
        log.info("准备更新workOrderId={},type={},userId={}的消息代办状态", info.getId(), info.getType(), userId);
        UpdateAgencyEvent updateAgencyEvent = new UpdateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setUserIds(userId)
                .setStatus(msgStatus)
                .setWorkOrderId(info.getId())
                .setMsgKey(Objects.toString(msgKey));
        applicationEventPublisher.publishEvent(updateAgencyEvent);
    }

    public void setMessageFinishStatus(Object msgKey, WorkorderInfo info, Long userId, Integer stateCode) {
        log.info("准备更新workOrderId={},type={},userId={}的消息代办状态", info.getId(), info.getType(), userId);
        UpdateAgencyEvent updateAgencyEvent = new UpdateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setUserIds(userId)
                .setStatus(MsgStatusEnum.FINISHED.getCode())
                .setWorkOrderId(info.getId())
                .setStateCode(stateCode)
                .setMsgKey(Objects.toString(msgKey));
        applicationEventPublisher.publishEvent(updateAgencyEvent);
    }

    public void setMessageDeleteStatus(Object msgKey, WorkorderInfo info, Long userId, Integer stateCode) {
        log.info("准备更新workOrderId={},type={},userId={}的消息代办状态", info.getId(), info.getType(), userId);
        UpdateAgencyEvent updateAgencyEvent = new UpdateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setUserIds(userId)
                .setStatus(MsgStatusEnum.DELETED.getCode())
                .setStateCode(stateCode)
                .setWorkOrderId(info.getId())
                .setMsgKey(Objects.toString(msgKey));
        applicationEventPublisher.publishEvent(updateAgencyEvent);
    }

    public void setMessageDeleteStatusBatch(Collection<Object> msgKeys, WorkorderInfo info, Long userId, Integer stateCode) {
        msgKeys.forEach(msgKey -> setMessageDeleteStatus(msgKey, info, userId, stateCode));
    }

    public WorkorderProcess saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                 WorkOrderEventType eventType, WorkOrderState eventState,String title) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        setContent(process,content);
        process.setSubState(info.getSubState());
        process.setProcessTitle(title);
        workorderProcessService.save(process);
        return process;
    }

    public WorkorderProcess saveWorkOrderProcess(WorkorderInfo info, String content, WorkOrderEventType eventType, WorkOrderState eventState, String title) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        if(StringUtils.isNotBlank(content)){
            process.setContent(content);
        }else {
            process.setContent(NULL_JSON);
        }
        process.setUserInfo(NULL_JSON);
        process.setSubState(info.getSubState());
        process.setProcessTitle(title);
        process.setTenantId(info.getTenantId());
        process.setCreatedBy(info.getModifiedBy());
        process.setModifiedBy(info.getModifiedBy());
        workorderProcessService.save(process);
        return process;
    }

    public WorkorderProcess saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                 Integer eventType,String title) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType);
        process.setProcessState(info.getState());
        setContent(process,content);
        process.setSubState(info.getSubState());
        process.setProcessTitle(title);
        process.setTenantId(info.getTenantId());
        workorderProcessService.save(process);
        return process;
    }

    private void setContent(WorkorderProcess process, WorkOrderContent content) {
        if(Objects.nonNull(content)){
            WorkOrderContent.User user = content.getUser();
            process.setUserInfo(user==null?"{}":JsonUtils.toJSONString(user));
            process.setContent(JsonUtils.toJSONString(content));
        }else {
            process.setUserInfo(NULL_JSON);
            process.setContent(NULL_JSON);
        }
    }


    public WorkorderProcess packageWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                    Integer eventType, Integer eventState,String subState){
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessTitle("");
        process.setProcessEventType(eventType);
        process.setProcessState(eventState);
        setContent(process,content);
        process.setSubState(subState==null?"{}":subState);
        return process;
    }

    /**
     * 待处理、处理中状态
     */
    public Set<Integer> getPendingState(){
        Set<Integer> stateList=new HashSet<>();
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        return stateList;
    }

    /**
     * 待分配，待处理 --健管
     */
    public Set<Integer> getAllocatePendingState(){
        Set<Integer> stateList=new HashSet<>();
        stateList.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateList.add(WorkOrderState.PENDING.getCode());
        return stateList;
    }

    /**
     * 待分配,待处理，处理中
     */
    public Set<Integer> getNoCompleteState(){
        Set<Integer> stateList=new HashSet<>();
        stateList.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        return stateList;
    }

    /**
     * 待分配,待处理，处理中,已完成
     */
    public Set<Integer> getNoInvalidState() {
        Set<Integer> stateList = new HashSet<>();
        stateList.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        stateList.add(WorkOrderState.FINISHED.getCode());
        return stateList;
    }
    /**
     * 健康所有状态
     */
    public Set<Integer> getHealthAllState(){
        Set<Integer> stateList=new HashSet<>();
        stateList.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        stateList.add(WorkOrderState.FINISHED.getCode());
        stateList.add(WorkOrderState.INVALID.getCode());
        return stateList;
    }

    /**
     * 处理中失效-只增加处理中失效 标识
     */
    public void dealDoingInvalidBatch(List<WorkorderInfo> workorderInfoList){
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        List<WorkorderInfo> updateList=new ArrayList<>();

        workorderInfoList.forEach(info->{
            WorkorderInfo workorderInfo=new WorkorderInfo();
            workorderInfo.setId(info.getId());
            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class);
            if(healthExtraInfo!=null){
                healthExtraInfo.setIsDoingInvalid(IsDoingInvalidEnum.DOING_INVALID.getCode());
            }
            if (WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())) {
                asyncSetStateTagWithHasWorkRecord(info.getId());
//                workorderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
//                setStateTagWithHasWorkRecord(workorderInfo);
            }
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
            updateList.add(workorderInfo);
        });
        workorderInfoService.updateBatchById(updateList);

        // 批量保存工单处理过程
        batchSaveProcessForDoingAutoComplete(workorderInfoList);
    }

    /**
     * 处理中失效-只增加处理中失效 标识
     */
    public void dealDoingInvalidBatch(List<WorkorderInfo> workorderInfoList,WorkOrderEventType workOrderEventType){
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        List<WorkorderInfo> updateList=new ArrayList<>();

        workorderInfoList.forEach(info->{
            WorkorderInfo workorderInfo=new WorkorderInfo();
            workorderInfo.setId(info.getId());
            workorderInfo.setDealTime(info.getDealTime());
            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class);
            if(healthExtraInfo!=null){
                healthExtraInfo.setIsDoingInvalid(IsDoingInvalidEnum.DOING_INVALID.getCode());
            }
            //设置状态标签
            setStateTag(workorderInfo,info.getType(),workOrderEventType.getCode());
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
            updateList.add(workorderInfo);
        });
        workorderInfoService.updateBatchById(updateList);

        // 批量保存工单处理过程
        batchSaveProcessForDoingAutoComplete(workorderInfoList);
    }

    private void setStateTag(WorkorderInfo workorderInfo,Integer type, Integer workOrderEventType) {
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(type)) {
            return;
        }
        //处理中标签有两种：自动完成、已失效(处理前/后)
        //已失效标签：预约单取消，售后单取消
        if(invalidEventType().contains(workOrderEventType)){
            workorderInfo.setStateTag(StateTagEnum.INVALID_BEFORE.getCode());
            if(!DateUtil.defaultTime(workorderInfo.getDealTime())){
                workorderInfo.setStateTag(StateTagEnum.INVALID_AFTER.getCode());
            }
            return;
        }
        //其他事件类型处理中-- 自动完成(有痕迹)/(无痕迹)
        asyncSetStateTagWithHasWorkRecord(workorderInfo.getId());
//        workorderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
//        setStateTagWithHasWorkRecord(workorderInfo);
    }

    private Set<Integer> invalidEventType(){
        Set<Integer> invalidSet=new HashSet<>();
        invalidSet.add(WorkOrderEventType.CURE_RESERVE_CANCEL.getCode());
        invalidSet.add(WorkOrderEventType.REFUND_INVALID_EVENT.getCode());
        return invalidSet;
    }

    private void batchSaveProcessForDoingAutoComplete(List<WorkorderInfo> workorderInfoList) {
        List<WorkorderProcess> workOrderProcessList = Lists.newArrayList();
        for (WorkorderInfo workorderInfo : workorderInfoList) {
            if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                continue;
            }

            WorkOrderContent content = new WorkOrderContent();
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            content.setOperateTime(new Date());
            content.setOperateAccount("系统");
            content.setOperateAction(OperateActionEnum.DOING_AUTO_COMPLETE.getCode());
            content.setProcessorName(healthExtraInfo.getAcceptorName());
            content.setDetail("BD或系统完成工单");

            WorkorderProcess workorderProcess = packageWorkOrderProcess(workorderInfo, content, WorkOrderEventType.DOING_AUTO_COMPLETE_EVENT.getCode(), WorkOrderState.DOING.getCode(), null);
            workOrderProcessList.add(workorderProcess);
        }
        if (CollectionUtils.isEmpty(workOrderProcessList)) {
            return;
        }
        workorderProcessService.saveBatch(workOrderProcessList);
    }

    /**
     *bd工单失效通知
     */
    public void bdWorkOrderInvalidNotice(List<WorkorderInfo> workOrderInfoList){
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        List<Long> idList=workOrderInfoList.stream().filter(info->WorkOrderType.BD_REPLY.getCode().equals(info.getType())).map(WorkorderInfo::getId).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(idList)){
            return;
        }
        //异步通知--投递到mq
        String destination= MqProperties.commonTopic +MqProperties.SEPARATOR+MqProperties.WORK_ORDER_INVALID_TAG;
        rocketMQTemplate.syncSend(destination,idList);
    }

    public void bdWorkOrderInvalidNoticeHealth(List<WorkorderInfo> workOrderInfoList) {
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }

        List<Long> idList = workOrderInfoList.stream()
                .filter(info -> WorkOrderType.BD_REPLY.getCode().equals(info.getType()))
                .filter(info -> !COMMUNICATE_BUSINESS_TYPES.contains(info.getBusinessType()))
                .map(WorkorderInfo::getId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(idList)) {
            return;
        }

        //异步通知--投递到mq
        String destination = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_INVALID_TAG;

        postActionTransactionSynchronizationHandler.addAction(() -> rocketMQTemplate.syncSend(destination, idList)
                , ActionExecuteState.WHEN_COMMITTED);
    }

    WorkOrderContent overdueWorkOrderLog(WorkOrderContent content, CommonUserInfo userInfo) {
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName(userInfo.getUsername());
        content.setOperateAction(OperateActionEnum.OVERDUE.getCode());
        content.setDetail("BD工单已过期");
        content.setOperateAccount("系统");
        return content;
    }

    public void setStateTagIfAutoCompleteForDa(WorkorderInfo updateInfo, WorkorderInfo info) {
        // 只有健管工单需要修改
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())) {
            return;
        }
        if (!WorkOrderState.DOING.getCode().equals(info.getState())) {
//            updateInfo.setState(WorkOrderState.FINISHED.getCode());
            updateInfo.setCompleteTime(LocalDateTime.now());
            updateInfo.setDuration(Duration.between(info.getStartTime(), LocalDateTime.now()).getSeconds());
            updateInfo.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
        } else {
            updateInfo.setState(null);
            updateInfo.setCompleteTime(null);
            updateInfo.setDuration(null);
        }
        //异步处理工单标签
        if (info.getAllocatedNum() > 0) {
            // 判断健管是否有工作痕迹，有则修改为健管完成
//            setStateTagWithHasWorkRecord(updateInfo);
            asyncSetStateTagWithHasWorkRecord(info.getId());
        }

        // 待处理自动完成时，给健康推送重新分配的消息
        allocateOneWorkOrderIfPendingAutoComplete(info);

        if (WorkOrderState.FINISHED.getCode().equals(updateInfo.getState())) {
            // 自动完成推送满意度卡片
            String destination = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_AUTOCOMPLETE_TAG;

            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                postActionTransactionSynchronizationHandler.addAction(() -> rocketMQTemplate.syncSend(destination, updateInfo.getId())
                        , ActionExecuteState.WHEN_COMMITTED);
            } else {
                rocketMQTemplate.syncSend(destination, updateInfo.getId());
            }
        }

    }


    private void setStateTagIfAutoCompleteForDa(WorkorderInfo updateInfo, WorkorderInfo info, WorkOrderEventType workOrderEventType) {
        // 只有健管工单需要修改
        if (!WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())) {
            return;
        }
        updateInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
        if (!WorkOrderState.DOING.getCode().equals(info.getState())) {
//            updateInfo.setState(WorkOrderState.FINISHED.getCode());
            updateInfo.setCompleteTime(LocalDateTime.now());
            updateInfo.setDuration(Duration.between(info.getStartTime(), LocalDateTime.now()).getSeconds());
            updateInfo.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
        } else {
            updateInfo.setState(null);
            updateInfo.setCompleteTime(null);
            updateInfo.setDuration(null);
        }
        if (info.getAllocatedNum() > 0) {
            // 判断健管是否有工作痕迹，有则修改为健管完成
//            setStateTagWithHasWorkRecord(updateInfo);
            asyncSetStateTagWithHasWorkRecord(info.getId());
        }
        //处理中标签有两种：自动完成、已失效(处理前/后)     已失效标签：预约单取消，售后单取消
        if(invalidEventType().contains(workOrderEventType.getCode())){
            updateInfo.setStateTag(StateTagEnum.INVALID_BEFORE.getCode());
            if(!DateUtil.defaultTime(info.getDealTime())){
                updateInfo.setStateTag(StateTagEnum.INVALID_AFTER.getCode());
            }
        }
        // 待处理自动完成时，给健康推送重新分配的消息
        allocateOneWorkOrderIfPendingAutoComplete(info);

        if (WorkOrderState.FINISHED.getCode().equals(updateInfo.getState())) {
            // 自动完成推送满意度卡片
            String destination = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_AUTOCOMPLETE_TAG;

            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                postActionTransactionSynchronizationHandler.addAction(() -> rocketMQTemplate.syncSend(destination, updateInfo.getId())
                        , ActionExecuteState.WHEN_COMMITTED);
            } else {
                rocketMQTemplate.syncSend(destination, updateInfo.getId());
            }
        }
    }

    private void allocateOneWorkOrderIfPendingAutoComplete(WorkorderInfo info) {
        if (isPendingWorkOrder(info)) {
            // 给健康推送重新分配的消息
            AllocateOneWorkOrderRequest request = new AllocateOneWorkOrderRequest();
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
            request.setErpId(healthExtraInfo.getErpSn());
            request.setUserName(healthExtraInfo.getAcceptorName());
            String destination = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_PENDING_AUTOCOMPLETE_TAG;

            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                postActionTransactionSynchronizationHandler.addAction(() -> rocketMQTemplate.syncSend(destination, request)
                        , ActionExecuteState.WHEN_COMMITTED);
            } else {
                rocketMQTemplate.syncSend(destination, request);
            }
        }
    }

    private boolean isPendingWorkOrder(WorkorderInfo info) {
        if (WorkOrderState.PENDING.getCode().equals(info.getState())) {
            return true;
        }
        WorkorderInfo workorderInfo = workorderInfoService.getById(info.getId());
        return WorkOrderState.PENDING.getCode().equals(workorderInfo.getState());
    }

    public void setStateTagWithHasWorkRecord(WorkorderInfo updateInfo) {
        HaveWorkRecordRequest request = new HaveWorkRecordRequest();
        request.setWorkOrderId(updateInfo.getId());

        JSONObject haveWorkRecordResp = healthDoctorAssistantClient.haveWorkRecord(request);
        log.info("healthDoctorAssistantClient haveWorkRecord, request:{}, haveWorkRecordResp:{}", JSON.toJSONString(request), haveWorkRecordResp);
        if (haveWorkRecordResp == null) {
            return;
        }
        Boolean haveWorkRecord = haveWorkRecordResp.getBoolean("data");
        if (BooleanUtil.isTrue(haveWorkRecord)) {
            updateInfo.setStateTag(StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode());
        }
    }

    /**
     * 异步更新--健管处理痕迹的标签
     * @param workOrderId 工单id
     */
    public void asyncSetStateTagWithHasWorkRecord(Long workOrderId){
        String destination = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_RECORD_ASYNC_DEAL_TAG;
        rocketMQTemplate.syncSend(destination, workOrderId);

    }

    public TaskInfo getRelatedTodoTask(WorkorderInfo workorderInfo) {
        return taskInfoDao.lambdaQuery()
                .eq(TaskInfo::getSystemId, SystemIdEnum.STRONG_HEALTH_BD_WORKBENCH.getCode())
                .eq(TaskInfo::getBizId, workorderInfo.getId() + "")
                .last("LIMIT 1")
                .one();
    }

    public void invalidRelatedTodoTask(WorkorderInfo workorderInfo) {
        TaskInfo todoTask = getRelatedTodoTask(workorderInfo);
        if (Objects.isNull(todoTask)) {
            return;
        }

        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(todoTask.getId());
        updateTask.setState(WorkOrderState.INVALID.getCode());
        updateTask.setCompleteTime(LocalDateTime.now());
        taskInfoDao.updateById(updateTask);
    }

    public void completeRelatedTodoTask(WorkorderInfo workorderInfo) {
        TaskInfo todoTask = getRelatedTodoTask(workorderInfo);
        if (Objects.isNull(todoTask)) {
            return;
        }

        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(todoTask.getId());
        updateTask.setState(WorkOrderState.FINISHED.getCode());
        updateTask.setCompleteTime(LocalDateTime.now());
        taskInfoDao.updateById(updateTask);
    }

    public boolean canBecomeInvalid(WorkorderInfo workorderInfo) {
        if (Objects.isNull(workorderInfo) || Objects.equals(0, workorderInfo.getStateTag())) {
            return true;
        }
        // 包含自动完成就不能失效
        return !COMPLETE_STATUS_TAG_LIST.contains(workorderInfo.getStateTag());
    }

    public boolean canBecomeComplete(WorkorderInfo workorderInfo) {
        if (Objects.isNull(workorderInfo) || Objects.equals(0, workorderInfo.getStateTag())) {
            return true;
        }
        // 包含自动完成就不能失效
        return !INVALID_STATUS_TAG_LIST.contains(workorderInfo.getStateTag());
    }

    /**
     * 幂等校验
     */
    public RLock idempotentOnlyCheck(String key, Long waitTime, Long leaseTime){
        String lockKey = RedisKeys.IDEMPOTENT_CHECK_KEY + key;
        RLock rLock = redissonClient.getLock(lockKey);
        if (Objects.isNull(rLock)) {
            throw new ParamValiateException("获取锁失败");
        }
        boolean tryLock;
        try {
            tryLock = rLock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new ParamValiateException("尝试获取锁失败");
        }
        if (!tryLock) {
            throw new ParamValiateException("系统资源占用，请稍候再试");
        }
        return rLock;
    }

    /**
     * 释放锁
     * @param rLock
     */
    public void unLockKey(RLock rLock) {
        if (Objects.nonNull(rLock) && rLock.isLocked() && rLock.isHeldByCurrentThread()) {
            rLock.unlock();
        }
    }

    /**
     * 幂等校验
     */
    public boolean idempotentCheck(String key, Integer seconds){
        //消息消费幂等性判断
        String requestKey = RedisKeys.IDEMPOTENT_REDIS_CHECK_KEY + key;
        Long timeMillis = CacheLettuceUtils.get(requestKey);
        if(timeMillis!=null){
            log.warn("消息已经处理过了，不再处理，key={}", key);
            return false;
        }
        CacheLettuceUtils.set(requestKey, seconds, System.currentTimeMillis());
        return true;
    }
}
