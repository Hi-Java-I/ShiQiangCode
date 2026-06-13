package cn.strong.letao.work.order.core.handler.delete;

import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.exception.ParamValiateException;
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
import cn.strong.letao.work.order.model.request.delete.P2pDeleteEventReq;
import cn.strong.letao.work.order.service.WorkOrderDeptService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * 点对点工单删除
 * 
 * @author Mars
 * @date 2022/11/28 9:46
 */
@Slf4j
@Component
public class P2pDeleteEventHandler implements WorkOrderEventHandler<P2pDeleteEventReq, Boolean> {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private WorkOrderDeptService workOrderDeptService;

    /**
     * 入参类型需要定义
     *
     * @param request
     * @return
     */
    @Override
    public P2pDeleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pDeleteEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<P2pDeleteEventReq, Boolean> event) {
        checkParams(event);

        handleDelete(event);
    }

    private void checkParams(WorkOrderEvent<P2pDeleteEventReq, Boolean> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.notNull(event.request().getBaseUserInfo(), "登录用户不能为空");
        Long workOrderId = event.request().getWorkOrderId();
        Asserts.notNull(workOrderId, "工单id不能为空");
    }

    /**
     * 1、前置状态校验
     * 2、逻辑删除工单
     * 3、删除工单部门数据
     * 4、保存工单流程信息
     * 5、消息处理
     * @param event
     */
    public void handleDelete(WorkOrderEvent<P2pDeleteEventReq, Boolean> event) {
        P2pDeleteEventReq request = event.request();
        Long workOrderId = request.getWorkOrderId();
        Long userId = request.getBaseUserInfo().getUserId();

        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        // 1、前置状态校验
        preCheck(userId, workorderInfo);

        // 2、逻辑删除工单
        workorderInfoService.removeById(workOrderId);

        // 3、删除工单部门数据
        workOrderDeptService.removeByWorkOrderId(workOrderId);

        // 4、保存工单流程信息
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(userId);
        UserInfoBO userBO = userSelectFacade.getUserInfo(orgUserMap.get(userId));
        String processTitle = getProcessTitle(userBO);
        workorderInfo.setModifiedBy(userId);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, (String) null, WorkOrderEventType.P2P_DELETE_EVENT, WorkOrderState.DELETED, processTitle);

        // 5、点对点工单删除时，接收人的待办消息要删除，创建人的待办消息也要删除
        processMessage(workorderInfo);

        event.response(true);
    }

    private void preCheck(Long userId, WorkorderInfo workorderInfo) {
        Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);
        if (!Objects.equals(workorderInfo.getCreatedBy(), userId)) {
            throw new ForbiddenException();
        }

        if (!Arrays.asList(WorkOrderState.PENDING.getCode(), WorkOrderState.DENY.getCode(),
                WorkOrderState.REVOKE.getCode(), WorkOrderState.FINISHED.getCode()).contains(workorderInfo.getState())) {
            throw new ParamValiateException(CustomErrorMsg.WORK_ORDER_NOT_DEAL);
        }
    }

    public void processMessage(WorkorderInfo info) {
        // 工单删除时，创建人的消息需要删除
        Long createdBy = info.getCreatedBy();
        if (Objects.nonNull(createdBy)) {
            Collection<Object> msgKeys = CustomWorkOrderUtil.getMsgKeys(info.getId(), createdBy);
            if (CollectionUtils.isNotEmpty(msgKeys)) {
                globalCommonEventHandler.setMessageDeleteStatusBatch(msgKeys, info, createdBy, null);
            }
        }

        // 工单删除时，接收人的待办消息需要删除
        Long belongUserId = info.getBelongUserId();
        if (Objects.nonNull(belongUserId)) {
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), belongUserId, WorkOrderState.PENDING.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, belongUserId, WorkOrderState.PENDING.getCode());
            }

            // 工单完成时，删除完成消息
            deleteFinishMessageWhenFinished(info);
        }
    }

    private void deleteFinishMessageWhenFinished(WorkorderInfo info) {
        if (Objects.equals(WorkOrderState.FINISHED.getCode(), info.getState())) {
            String extraInfo = info.getExtraInfo();
            if (StringUtils.isEmpty(extraInfo)) {
                return;
            }
            Map<String, Object> extraMap = JsonUtils.parse(extraInfo);
            if (CollectionUtils.isEmpty(extraMap)) {
                return;
            }

            Object msgKey = extraMap.get("msgKey");
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, info.getBelongUserId(), WorkOrderState.PENDING.getCode());
            }
        }
    }

    private String getProcessTitle(UserInfoBO userBO) {
        String userName = userBO.getUserName();
        String jobName = userBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_DELETE, userName, jobName);
    }

}
