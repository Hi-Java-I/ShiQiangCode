package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.OvertimeInvalidReq;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangjie
 */
@Api("超时失效事件处理器")
@Component
public class OvertimeInvalidEventHandler extends InvalidCommonEventHandler<OvertimeInvalidReq,Object> {

    @Override
    public OvertimeInvalidReq parseRequest(String request) {
        return JsonUtils.parseObject(request,OvertimeInvalidReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<OvertimeInvalidReq,Object> event) {
        checkParam(event);
        //失效列表，子状态：过期失效
        List<WorkorderInfo> workorderInfoList=workorderInfoService.queryOvertimeInvalidList(event.request());
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        //去除处理中的医助工单
        List<WorkorderInfo> invalidInfoList=workorderInfoList.stream()
                .filter(info-> !(WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && WorkOrderState.DOING.getCode().equals(info.getState()))).collect(Collectors.toList());
        globalCommonEventHandler.invalidWorkOrderBatchWithExtraInfo(invalidInfoList, SecondStateEnum.OVERTIME_INVALID.getCode(), WorkOrderEventType.OVERTIME_INVALID_EVENT);
        globalCommonEventHandler.bdWorkOrderInvalidNoticeHealth(invalidInfoList);

        // 失效关联的待办任务
        invalidInfoList.stream()
                .filter(info -> Arrays.asList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.AGENT.getCode()).contains(info.getType()))
                .forEach(globalCommonEventHandler::invalidRelatedTodoTask);


        //处理中医助-失效
        List<WorkorderInfo> assistantDoingInvalidList=workorderInfoList.stream()
                .filter(info-> WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
        globalCommonEventHandler.dealDoingInvalidBatch(assistantDoingInvalidList);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workorderInfoList, event.request().getReason()));
    }

    private void checkParam(WorkOrderEvent<OvertimeInvalidReq, Object> event) {
        Asserts.notNull(event.request(),"事件参数不能为空");
        Asserts.notEmpty(event.request().getEventName(),"事件名称不能为空");
        Asserts.notNull(event.request().getInvalidTime(),"失效时间不能为空");
        Asserts.notNull(event.request().getTenantId(),"租户id不能为空");
    }
}
