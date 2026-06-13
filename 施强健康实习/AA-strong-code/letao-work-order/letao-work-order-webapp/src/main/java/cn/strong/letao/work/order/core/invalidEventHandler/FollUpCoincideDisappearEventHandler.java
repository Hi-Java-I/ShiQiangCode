package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.FollUpCoincideDisappearEventReq;
import io.swagger.annotations.Api;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/20 9:39
 */
@Api("随访计划重合消失事件处理器")
@Component
public class FollUpCoincideDisappearEventHandler extends InvalidCommonEventHandler<FollUpCoincideDisappearEventReq, Object> {

    @Override
    public FollUpCoincideDisappearEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, FollUpCoincideDisappearEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<FollUpCoincideDisappearEventReq, Object> event) {
        Asserts.notNull(event);
        FollUpCoincideDisappearEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getUcPatientId(),"患者id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");

        //查询工单类型-随访确认，状态为待分配，待处理,处理中
        List<WorkorderInfo> workOrderInfos = workorderInfoService.getWorkOrderByUcPatientId(request.getUcPatientId(),
                globalCommonEventHandler.getNoCompleteState(), WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode());
        if(CollectionUtils.isEmpty(workOrderInfos)){
            return;
        }
        //患者-随访确认工单只有一个
        WorkorderInfo workorderInfo=workOrderInfos.get(0);
        //处理中失效
        if(WorkOrderState.DOING.getCode().equals(workorderInfo.getState())){
            globalCommonEventHandler.dealDoingInvalidBatch(Collections.singletonList(workorderInfo));
            return;
        }
        Integer beforeState = workorderInfo.getState();
        //失效
        updateWorkOrderInfo(workorderInfo,SecondStateEnum.CONDITION_INVALID.getCode());
        saveInvalidWorkOrderProcess(workorderInfo,WorkOrderEventType.FOLL_UP_COINCIDE_DISAPPEAR_EVENT.getCode(), beforeState);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, request.getReason());
    }

}

