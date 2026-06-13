package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.consts.WorkOrderConst;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.CreatePrivateChatWorkOrderReq;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 间隔5分钟后又发了消息，且无人回复
 * 产生健管-跟进工单
 * @author wangjie
 */
@Api("私聊多次未回复事件处理器")
@Component
@Slf4j
public class PrivateManyTimesNoReplyEventHandler extends CreateEventHandler<CreatePrivateChatWorkOrderReq, Object> {

    @Override
    public CreatePrivateChatWorkOrderReq parseRequest(String request) {
        return JsonUtils.parseObject(request, CreatePrivateChatWorkOrderReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<CreatePrivateChatWorkOrderReq, Object> event) {
        Asserts.notNull(event);
        CreatePrivateChatWorkOrderReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getExtraInfo(),"扩展信息不能为空");
        //获取当前医生-患者 存在处理中所有类型的工单
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者信息不能为空");
        Asserts.notNull(request.getSource(), "工单来源不能为空");
        //校验
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
        //针对医患+工单类型增加幂等
        String key = WorkOrderEventConst.PRIVATE_MANY_TIMES_NO_REPLY_EVENT  + StrUtil.UNDERLINE
                + request.getExtraInfo().getUcDoctorId() + StrUtil.UNDERLINE
                + request.getExtraInfo().getUcPatientId() + StrUtil.UNDERLINE
                + WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode();
        RLock rLock = globalCommonEventHandler.idempotentOnlyCheck(key, WorkOrderConst.LOCK_WAIT_SECONDS, WorkOrderConst.LOCK_LEASE_SECONDS);
        Asserts.isTrue(globalCommonEventHandler.idempotentCheck(key,WorkOrderConst.PRIVATGROUP_LOCK_TIME), "医患已经在处理了");
        try {
            dealPrivateManyNoReply(request,event);
        } finally {
            globalCommonEventHandler.unLockKey(rLock);
        }
    }

    public void dealPrivateManyNoReply(CreatePrivateChatWorkOrderReq request, WorkOrderEvent<CreatePrivateChatWorkOrderReq, Object> event) {

        //存在处理中则不生成新的工单
//        Set<Integer> stateSet = new HashSet<>();
//        stateSet.add(WorkOrderState.DOING.getCode());
//        long count = workorderInfoService.getWorkOrderCountByUserId(request.getExtraInfo().getUcDoctorId(),
//                request.getExtraInfo().getUcPatientId(), stateSet, null,WorkOrderType.DA_FOLLOW.getCode());
        Set<Integer> stateSet = globalCommonEventHandler.getNoCompleteState();
        long count = workorderInfoService.getWorkOrderCountByUserId(request.getExtraInfo().getUcDoctorId(),
                request.getExtraInfo().getUcPatientId(), stateSet, WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), null);

        if (count > 0) {
//            log.info("存在处理中所有类型的工单,不需要生成新工单，医生id:{},患者id：{}", request.getExtraInfo().getUcDoctorId(), request.getExtraInfo().getUcPatientId());
            log.info("存在 待分配/待处理/处理中的私聊工单，不需要生成新工单，医生id:{},患者id：{}", request.getExtraInfo().getUcDoctorId(), request.getExtraInfo().getUcPatientId());
            return;
        }
        //生成工单
        WorkorderInfo workorderInfo=createHealthWorkOrder(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.PRIVATE_MANY_TIMES_NO_REPLY_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
        event.response(workorderInfo.getId());
    }
}
