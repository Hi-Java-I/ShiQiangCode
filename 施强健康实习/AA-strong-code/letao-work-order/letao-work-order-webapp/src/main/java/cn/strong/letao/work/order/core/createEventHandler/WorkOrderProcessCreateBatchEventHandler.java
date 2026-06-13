package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventObjectReq;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yaofeng
 * @date 2024/8/28 10:41
 */
@Api("工单日志批量创建事件处理器")
@Component
@Slf4j
public class WorkOrderProcessCreateBatchEventHandler implements WorkOrderEventHandler<WorkOrderProcessCreateEventObjectReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Override
    public WorkOrderProcessCreateEventObjectReq parseRequest(String request) {
        return JsonUtils.parseObject(request, WorkOrderProcessCreateEventObjectReq.class);
    }

    private void checkBatchParam(WorkOrderEvent<WorkOrderProcessCreateEventObjectReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        WorkOrderProcessCreateEventObjectReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notEmpty(request.getWorkOrderProcessCreateEventReqs(), "请求参数不能为空");
        Optional<WorkOrderProcessCreateEventReq> titleFirst = request.getWorkOrderProcessCreateEventReqs().stream().filter(item -> StringUtils.isEmpty(item.getProcessTitle())).findFirst();
        if (titleFirst.isPresent()){
            Asserts.notNull("工单流程日志不能为空");
        }
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<WorkOrderProcessCreateEventObjectReq, Object> event) {
        this.checkBatchParam(event);
        List<WorkOrderProcessCreateEventReq> request = event.request().getWorkOrderProcessCreateEventReqs();
        //批量查询工单
        List<WorkorderInfo> infoRespDtoList =  queryWorkOrderBatch(request);
        if (CollectionUtils.isEmpty(infoRespDtoList)){
            log.info("未查询到需要添加日志的工单集合={}",request);
            return;
        }
        //参数封装
        List<WorkorderProcess> insetList = getWorkorderProcesses(infoRespDtoList,request);
        if (CollectionUtils.isEmpty(insetList)){
            return;
        }
        workorderProcessService.saveBatch(insetList);
    }


    private List<WorkorderProcess> getWorkorderProcesses(List<WorkorderInfo> infoRespDtoList,List<WorkOrderProcessCreateEventReq> request) {
        List<WorkorderProcess> insetList = new ArrayList<>();
        Map<Long, WorkorderInfo> idOrderMap = infoRespDtoList.stream().collect(Collectors.toMap(WorkorderInfo::getId, Function.identity()));
        for (WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq : request) {
            WorkorderInfo workorderInfo = idOrderMap.get(workOrderProcessCreateEventReq.getWorkOrderId());
            WorkorderInfo info = Objects.nonNull(workorderInfo) ? workorderInfo : new WorkorderInfo();
            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(Objects.nonNull(workorderInfo) ? workorderInfo : new WorkorderInfo(), workOrderProcessCreateEventReq.getContent(), WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_BATCH_EVENT.getCode(), info.getState(), info.getSubState());
            workorderProcess.setProcessTitle(workOrderProcessCreateEventReq.getProcessTitle());
            insetList.add(workorderProcess);
        }
        return insetList;
    }

    private List<WorkorderInfo> queryWorkOrderBatch(List<WorkOrderProcessCreateEventReq> request) {
        List<Long> orderIds = request.stream().map(WorkOrderProcessCreateEventReq::getWorkOrderId).collect(Collectors.toList());
        List<WorkorderInfo> infoRespDtoList = workorderInfoService.getByIds(orderIds);
        return infoRespDtoList;
    }
}
