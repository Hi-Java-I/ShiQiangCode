package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.consts.WorkOrderConst;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.AssistantCreateEventReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author wangjie
 */
@Api("健管工单创建事件--健管通用创建")
@Component
@Slf4j
public class AssistantCreateEventHandler extends CreateEventHandler<AssistantCreateEventReq,Object>{
    @Override
    public AssistantCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, AssistantCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<AssistantCreateEventReq, Object> event) {
        checkParam(event);
        AssistantCreateEventReq request = event.request();
        RLock rLock = null;
        if (WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode().equals(event.request().getWorkOrderBusinessType())) {
            //针对医患+工单类型增加幂等
            String key = WorkOrderEventConst.ASSISTANT_CREATE_EVENT  + StrUtil.UNDERLINE
                    + request.getExtraInfo().getUcDoctorId() + StrUtil.UNDERLINE
                    + request.getExtraInfo().getUcPatientId() + StrUtil.UNDERLINE
                    + WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode();
            rLock = globalCommonEventHandler.idempotentOnlyCheck(key, WorkOrderConst.LOCK_WAIT_SECONDS, WorkOrderConst.LOCK_LEASE_SECONDS);
            Asserts.isTrue(globalCommonEventHandler.idempotentCheck(key,WorkOrderConst.PRIVATGROUP_LOCK_TIME), "医患已经在处理了");
        }
        try {
            dealAssistantCreate(event);
        } finally {
            globalCommonEventHandler.unLockKey(rLock);
        }
    }

    private void dealAssistantCreate(WorkOrderEvent<AssistantCreateEventReq, Object> event) {
        //生成工单
        WorkorderInfo workorderInfo=createHealthWorkOrder(event.request());
        //工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(event.request().getContent()), WorkOrderEventType.ASSISTANT_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        event.response(workorderInfo.getId());
        // 触发埋点事件
        savePointEvent(workorderInfo, event.request().getReason());
    }

    private void checkParam(WorkOrderEvent<AssistantCreateEventReq, Object> event) {
        Asserts.notNull(event);
        AssistantCreateEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getRequestId(), "requestId不能为空");
        Asserts.notNull(request.getWorkOrderBusinessType(), "工单类型不能为空");
        Asserts.notNull(request.getExtraInfo(),"扩展信息不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientName(), "患者姓名不能为空");
        Asserts.notNull(request.getSource(), "工单来源不能为空");
        //校验
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
