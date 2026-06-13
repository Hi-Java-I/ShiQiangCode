package cn.strong.letao.work.order.core.privatechat.handler;

import cn.strong.common.enums.CommonErrorCode;
import cn.strong.common.enums.ErrorCode;
import cn.strong.common.exception.UnauthorizedException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.PrivateChatWorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.privatechat.Event;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.prviatechat.BdManagerFinishWorkOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 6. BD管理员完成【BD管理抄送工单】 事件处理器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/15 14:04.
 */
@Component
@Slf4j
public class BdManagerFinishWorkOrderEventHandler extends CommonEventHandler<BdManagerFinishWorkOrderRequest, Object> {
    @Override
    public PrivateChatWorkOrderEventType getEventType() {
        return PrivateChatWorkOrderEventType.BD_MANAGER_FINISH_WORK_ORDER;
    }

    @Override
    public BdManagerFinishWorkOrderRequest parseRequest(String request) {
        return JsonUtils.parseObject(request, BdManagerFinishWorkOrderRequest.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Event<BdManagerFinishWorkOrderRequest, Object> event) {
        Asserts.notNull(event);
        BdManagerFinishWorkOrderRequest request = event.request();
        Asserts.notNull(request);

        Asserts.isTrue(CollectionUtils.isNotEmpty(request.getWorkOrderIds()), "工单ID不能为空");
        Asserts.notNull(request.getUserId(), "用户ID不能为空");
        log.info("BD管理员完成【BD管理抄送工单】事件，request={}", JsonUtils.toJSONString(request));

        List<WorkorderInfo> infos = workorderInfoService.listByIds(request.getWorkOrderIds());
        Asserts.notNull(infos, "工单不存在"+request.getWorkOrderIds());
        long notBelongCurrentUser = infos.stream().filter(i -> !request.getUserId().equals(i.getBelongUserId())).count();
        if (notBelongCurrentUser > 0) {
            throw new UnauthorizedException(ErrorCode.of(CommonErrorCode.UNAUTHORIZED.getCode(), "工单不属于当前用户"));
        }
        LocalDateTime finishTime = LocalDateTime.now();

        List<Long> ids = new ArrayList<>();
        List<WorkorderInfo> toUpdates = infos.stream().filter(i -> i.getState().equals(WorkOrderState.PENDING.getCode())).map(i -> {
            WorkorderInfo toUpdate = new WorkorderInfo();
            toUpdate.setId(i.getId());
            ids.add(i.getId());
            toUpdate.setState(WorkOrderState.FINISHED.getCode());
            toUpdate.setCompleteTime(finishTime);
            toUpdate.setCompleteUserId(request.getUserId());
            toUpdate.setDuration(Duration.between(i.getStartTime(), finishTime).getSeconds());
            return toUpdate;
        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(toUpdates)) {
            return;
        }
        log.info("准备更新工单状态为已完成，workOrderIds={}", JsonUtils.toJSONString(ids));
        workorderInfoService.updateBatchById(toUpdates);

        for (WorkorderInfo info : infos) {
            //更新消息代办状态为已处理
            sendMessageSetTodoFinish(info);
        }

    }
}
