package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Api("BD协助工单创建")
@Component
@Slf4j
public class BdAssistantCreateEventHandler extends CreateEventHandler<DaFollowCreateEventReq, Object> {

    @Override
    public DaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        checkParam(event);

        DaFollowCreateEventReq request = event.request();

        //生成工单
        WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.BD_ASSISTANT.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
        // 保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.BD_ASSISTANT_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workOrderInfo, request.getReason());
    }

    private void checkParam(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "BD协助工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcBDId(), "BD的用户id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "BD协助群组id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "BD协助工单创建已经处理过了");
    }
}
