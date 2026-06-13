package cn.strong.letao.work.order.core.dealEventHandler;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.CustomErrorMsg;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.request.deal.P2pConfirmEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 点对点工单认领
 * 
 * @author Mars
 * @date 2022/11/28 9:13
 */
@Slf4j
@Component
public class P2pConfirmEventHandler implements WorkOrderEventHandler<P2pConfirmEventReq, Long> {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    /**
     * 入参类型需要定义
     *
     * @param request
     * @return
     */
    @Override
    public P2pConfirmEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pConfirmEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<P2pConfirmEventReq, Long> event) {
        checkParams(event);

        handleDeal(event);
    }

    private void checkParams(WorkOrderEvent<P2pConfirmEventReq, Long> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.notNull(event.request().getBaseUserInfo(), "登录用户不能为空");
        Long workOrderId = event.request().getWorkOrderId();
        Asserts.notNull(workOrderId, "工单id不能为空");
    }

    /**
     * 1、前置状态校验处理
     * 2、更新工单状态为“处理中”
     * 3、保存工单流程信息
     * @param event
     */
    public void handleDeal(WorkOrderEvent<P2pConfirmEventReq, Long> event) {
        P2pConfirmEventReq request = event.request();
        Long workOrderId = request.getWorkOrderId();
        Long userId = request.getBaseUserInfo().getUserId();

        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        // 1、前置状态校验处理
        preCheck(userId, workorderInfo);

        // 2、更新工单状态为“处理中”
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workOrderId);
        update.setState(WorkOrderState.DOING.getCode());
        update.setDealTime(LocalDateTime.now());
        update.setModifiedBy(userId);
        workorderInfoService.updateById(update);

        // 3、保存工单流程信息
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(userId);
        UserInfoBO belongUserBO = userSelectFacade.getUserInfo(orgUserMap.get(userId));
        String processTitle = getProcessTitle(belongUserBO);
        workorderInfo.setModifiedBy(userId);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, (String) null, WorkOrderEventType.P2P_CONFIRM_EVENT, WorkOrderState.DOING, processTitle);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_HANDLE, StrUtil.EMPTY);
        event.response(workOrderId);
    }

    private void preCheck(Long userId, WorkorderInfo workorderInfo) {
        // 校验工单是否存在
        Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);

        // 校验当前处理人是否为工单接收人
        if (!Objects.equals(workorderInfo.getBelongUserId(), userId)) {
            throw new ForbiddenException();
        }

        // 工单认领时，校验工单状态是否为“待处理”
        Asserts.isTrue(Objects.equals(WorkOrderState.PENDING.getCode(), workorderInfo.getState()), CustomErrorMsg.WORK_ORDER_NOT_DEAL);
    }

    private String getProcessTitle(UserInfoBO belongUserBO) {
        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_CONFIRM, belongUserName, belongJobName);
    }

}
