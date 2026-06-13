package cn.strong.letao.work.order.core.handler.revoke;

import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.CustomErrorMsg;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.request.revoke.P2pRevokeEventReq;
import cn.strong.letao.work.order.service.WorkOrderDeptService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * 点对点工单撤回
 * 
 * @author Mars
 * @date 2022/11/28 9:46
 */
@Slf4j
@Component
public class P2pRevokeEventHandler implements WorkOrderEventHandler<P2pRevokeEventReq, Long> {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private WorkOrderDeptService workOrderDeptService;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    /**
     * 入参类型需要定义
     *
     * @param request
     * @return
     */
    @Override
    public P2pRevokeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pRevokeEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<P2pRevokeEventReq, Long> event) {
        checkParams(event);

        handleRevoke(event);
    }

    private void checkParams(WorkOrderEvent<P2pRevokeEventReq, Long> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.notNull(event.request().getBaseUserInfo(), "登录用户不能为空");
        Long workOrderId = event.request().getWorkOrderId();
        Asserts.notNull(workOrderId, "工单id不能为空");
    }

    /**
     * 1、前置状态校验
     * 2、更新工单状态为“已撤回”
     * 3、删除工单部门信息
     * 4、保存工单流程信息
     * 5、消息处理
     * @param event
     */
    public void handleRevoke(WorkOrderEvent<P2pRevokeEventReq, Long> event) {
        P2pRevokeEventReq request = event.request();
        Long workOrderId = request.getWorkOrderId();
        Long userId = request.getBaseUserInfo().getUserId();

        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        // 1、前置状态校验
        preCheck(userId, workorderInfo);

        // 2、更新工单状态为“已撤回”
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workOrderId);
        update.setState(WorkOrderState.REVOKE.getCode());
        update.setModifiedBy(userId);
        workorderInfoService.updateById(update);

        // 3、删除工单部门信息
        workOrderDeptService.removeByWorkOrderId(workOrderId);

        // 4、保存工单流程信息
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(userId);
        UserInfoBO userBO = userSelectFacade.getUserInfo(orgUserMap.get(userId));
        String processTitle = getProcessTitle(userBO);
        workorderInfo.setModifiedBy(userId);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, (String) null, WorkOrderEventType.P2P_REVOKE_EVENT, WorkOrderState.REVOKE, processTitle);

        // 5、点对点工单撤回时，接收人的待办消息要删除，创建人的待办消息也要删除
        processMessage(workorderInfo);

        event.response(workOrderId);
    }

    private void preCheck(Long userId, WorkorderInfo workorderInfo) {
        // 校验工单是否存在
        Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);

        // 校验当前处理人是否为工单创建人
        if (!Objects.equals(workorderInfo.getCreatedBy(), userId)) {
            throw new ForbiddenException();
        }

        // 校验工单撤回是工单状态是否为处理中
        Asserts.isTrue(Objects.equals(WorkOrderState.DOING.getCode(), workorderInfo.getState()), CustomErrorMsg.WORK_ORDER_NOT_DEAL);
    }

    public void processMessage(WorkorderInfo info) {
        // 工单撤回时，创建人的消息需要删除
        Long createdBy = info.getCreatedBy();
        if (Objects.nonNull(createdBy)) {
            Collection<Object> msgKeys = CustomWorkOrderUtil.getMsgKeys(info.getId(), createdBy);
            if (CollectionUtils.isNotEmpty(msgKeys)) {
                globalCommonEventHandler.setMessageDeleteStatusBatch(msgKeys, info, createdBy, null);
            }
        }

        // 工单撤回时，接收人的待办消息需要删除
        Long belongUserId = info.getBelongUserId();
        if (Objects.nonNull(belongUserId)) {
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), belongUserId, WorkOrderState.PENDING.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, belongUserId, WorkOrderState.PENDING.getCode());
            }
        }
    }

    private String getProcessTitle(UserInfoBO userBO) {
        String userName = userBO.getUserName();
        String jobName = userBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_REVOKE, userName, jobName);
    }

}
