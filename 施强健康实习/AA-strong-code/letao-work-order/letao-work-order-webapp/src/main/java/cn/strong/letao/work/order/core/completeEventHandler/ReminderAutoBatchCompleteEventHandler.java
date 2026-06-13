package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.invalid.ReminderAutoCompleteEventObjectReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderAutoCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Api("定时任务复诊提醒批量自动完成处理器")
@Component
@Slf4j
public class ReminderAutoBatchCompleteEventHandler extends BaseCompleteEventHandler<ReminderAutoCompleteEventObjectReq, Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public ReminderAutoCompleteEventObjectReq parseRequest(String request) {
        return JsonUtils.parseObject(request, ReminderAutoCompleteEventObjectReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<ReminderAutoCompleteEventObjectReq, Object> event) {
        this.checkParam(event);
        List<ReminderAutoCompleteEventReq> data = event.request().getReminderAutoCompleteEventReqs();
        List<Long> ids = data.stream().map(ReminderAutoCompleteEventReq::getWorkOrderId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)){
            log.info("批量复诊提醒工单自动完成没有需要完成的工单ids=null or empty");
            return;
        }
        //构建工单数据
        List<WorkorderInfo> workorderInfos = this.getWorkorderInfos(ids);
        workorderInfoService.updateBatchById(workorderInfos);
        //记录日志
        List<WorkorderProcess> processes = new ArrayList<>();
        this.buildProcessData(data, workorderInfos, processes);
        if (CollectionUtils.isNotEmpty(processes)){
            workorderProcessService.saveBatch(processes);
        }
        event.response(WorkOrderResp.builder().workOrderIds(new HashSet<>(ids)).build());
        //埋点接入
        eventRecordService.saveBatchEventRecord(workorderInfos, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT,"定时任务复诊提醒批量自动完成事件·");
    }

    @NotNull
    private List<WorkorderInfo> getWorkorderInfos(List<Long> ids) {
        log.info("需要自动完成的复诊提醒工单ids={}",ids);
        List<WorkorderInfo> workorderInfos = workorderInfoService.getByIds(ids);
        workorderInfos.stream().forEach(item->{
            if (WorkOrderType.BD_REPLY.getCode().equals(item.getType())) {
                item.setState(WorkOrderState.FINISHED.getCode());
                item.setCompleteTime(LocalDateTime.now());
            } else {
                if (!Objects.equals(item.getState(),WorkOrderState.DOING.getCode())){
                    item.setState(WorkOrderState.FINISHED.getCode());
                    item.setCompleteTime(LocalDateTime.now());
                }
            }
            //异步处理工单标签
            globalCommonEventHandler.asyncSetStateTagWithHasWorkRecord(item.getId());
//            item.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
//            globalCommonEventHandler.setStateTagWithHasWorkRecord(item);
        });
        return workorderInfos;
    }

    private void buildProcessData(List<ReminderAutoCompleteEventReq> data, List<WorkorderInfo> workorderInfos, List<WorkorderProcess> processes) {
        Map<Long, ReminderAutoCompleteEventReq> dataMap = data.stream().collect(Collectors.toMap(ReminderAutoCompleteEventReq::getWorkOrderId, Function.identity()));
        for (WorkorderInfo info: workorderInfos) {
            if (Objects.isNull(dataMap.get(info.getId()))){
                continue;
            }
            ReminderAutoCompleteEventReq req = dataMap.get(info.getId());
            WorkorderProcess workorderProcess = this.buildWorkOrderProcess(info, req.getContent(), WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getCode(), req.getProcessTitle());
            processes.add(workorderProcess);
        }
    }

    private void checkParam(WorkOrderEvent<ReminderAutoCompleteEventObjectReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ReminderAutoCompleteEventObjectReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getReminderAutoCompleteEventReqs().stream().anyMatch(item-> Objects.isNull(item.getWorkOrderId())),"工单id不能为空");
        Asserts.notEmpty(request.getReminderAutoCompleteEventReqs(),"请求参数不能为空");
    }

    private  WorkorderProcess buildWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                                              Integer eventType,String title) {
        WorkorderProcess process = new WorkorderProcess();
        WorkOrderContent.User user = content.getUser();
        process.setUserInfo(user==null?"{}":JsonUtils.toJSONString(user));
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType);
        process.setProcessState(info.getState());
        process.setContent(JsonUtils.toJSONString(content));
        process.setSubState(info.getSubState());
        process.setProcessTitle(title);
        process.setTenantId(info.getTenantId());
        return process;
    }
}
