package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.WorkOrderProperties;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.FollUpCoincideEventReq;
import cn.strong.letao.work.order.service.WorkorderGroupService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Api("随访计划重合事件处理器")
@Component
@Slf4j
public class FollowUpCoincideEventHandler extends CreateEventHandler<FollUpCoincideEventReq,Object>{

    @Override
    public FollUpCoincideEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, FollUpCoincideEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<FollUpCoincideEventReq, Object> event) {
        Asserts.notNull(event);
        FollUpCoincideEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
        //根据患者，工单类型,状态
        long countNum=workorderInfoService.queryCountByPatientBusinessType(request.getExtraInfo().getUcPatientId(),
                WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode(),globalCommonEventHandler.getNoCompleteState());
        if(countNum>0){
            log.info("该患者存在待分配/待处理/处理中的随访工单,不生成工单。ucPatientId="+request.getExtraInfo().getUcPatientId());
            return;
        }
        //生成工单
        WorkorderInfo workorderInfo=createHealthWorkOrder(WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.FOLL_UP_COINCIDE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
    }

}
