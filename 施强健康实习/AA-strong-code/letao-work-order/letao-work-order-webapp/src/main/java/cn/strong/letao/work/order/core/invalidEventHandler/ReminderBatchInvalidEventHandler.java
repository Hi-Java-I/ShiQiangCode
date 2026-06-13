package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventBatchObjectReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventBatchReq;
import cn.strong.letao.work.order.service.EventRecordService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.core.GlobalCommonEventHandler.NULL_JSON;

/**
 * @author yaofeng
 */
@Api("定时任务复诊提醒批量失效处理器")
@Component
@Slf4j
public class ReminderBatchInvalidEventHandler extends InvalidCommonEventHandler<ReminderInvalidEventBatchObjectReq,Object>{

    @Resource
    private EventRecordService eventRecordService;

    @Override
    public ReminderInvalidEventBatchObjectReq parseRequest(String request) {
        return JsonUtils.parseObject(request,ReminderInvalidEventBatchObjectReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<ReminderInvalidEventBatchObjectReq, Object> event) {
        checkParam(event);
        List<ReminderInvalidEventBatchReq> data = event.request().getReminderInvalidEventBatchReqs();
        //构建工单更新参数
        Map<Long, ReminderInvalidEventBatchReq> dataMap = data.stream().collect(Collectors.toMap(ReminderInvalidEventBatchReq::getWorkOrderId, Function.identity()));
        List<WorkorderInfo> updateList  = buildWorkOrderData(data,dataMap);
        if (CollectionUtils.isEmpty(updateList)){
            log.info("定时任务复诊提醒批量失效处理器 没有需要更新的工单={}",data);
            return;
        }
        workorderInfoService.updateBatchById(updateList);
        //记录日志
        List<WorkorderProcess> processList = buildProcessData(dataMap,updateList);
        if (CollectionUtils.isEmpty(processList)){
            log.info("定时任务复诊提醒批量失效处理器 没有需要插入的工单日志={}",data);
            return;
        }
        workorderProcessService.saveBatch(processList);
        //埋点接入
        eventRecordService.saveBatchEventRecord(updateList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT,"定时任务批量失效复诊提醒工单事件");
    }

    private List<WorkorderProcess> buildProcessData(Map<Long, ReminderInvalidEventBatchReq> dataMap,List<WorkorderInfo> updateList) {
        List<WorkorderProcess> processList = new ArrayList<>();
        for (WorkorderInfo info:updateList) {
            if (Objects.isNull(dataMap.get(info.getId()))){
                continue;
            }
            ReminderInvalidEventBatchReq batchReq = dataMap.get(info.getId());
            WorkorderProcess process = new WorkorderProcess();
            process.setWorkorderId(info.getId());
            process.setWorkorderType(info.getType());
            process.setProcessEventType(WorkOrderEventType.REMINDER_INVALID_BATCH_EVENT.getCode());
            process.setProcessState(info.getState());
            setContent(process, batchReq.getContent());
            process.setSubState("{}");
            process.setProcessTitle(batchReq.getProcessTitle());
            processList.add(process);
        }
        return processList;
    }

    private List<WorkorderInfo> buildWorkOrderData(List<ReminderInvalidEventBatchReq> data,Map<Long, ReminderInvalidEventBatchReq> dataMap) {
        List<Long> ids = data.stream().map(ReminderInvalidEventBatchReq::getWorkOrderId).collect(Collectors.toList());
        List<WorkorderInfo> workorderInfoList = workorderInfoService.getByIds(ids);
        for (WorkorderInfo info:workorderInfoList) {
            if (Objects.isNull(dataMap.get(info.getId()))){
                continue;
            }
            ReminderInvalidEventBatchReq eventBatchReq = dataMap.get(info.getId());
            info.setStateTag(eventBatchReq.getStateTag());
            if (Objects.equals(info.getState(), WorkOrderState.DOING.getCode())){
                info.setStateTag(StateTagEnum.INVALID_AFTER.getCode());
            }else {
                //如果不是处理中 主状态失效
                info.setState(WorkOrderState.INVALID.getCode());
                info.setCompleteTime(LocalDateTime.now());
            }
        }
        return workorderInfoList;
    }

    private void checkParam(WorkOrderEvent<ReminderInvalidEventBatchObjectReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ReminderInvalidEventBatchObjectReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notEmpty(request.getReminderInvalidEventBatchReqs(),"请求参数不能为空");
        Asserts.notNull(request.getReminderInvalidEventBatchReqs().stream().anyMatch(item-> Objects.isNull(item.getWorkOrderId())),"工单id不能为空");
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
}
