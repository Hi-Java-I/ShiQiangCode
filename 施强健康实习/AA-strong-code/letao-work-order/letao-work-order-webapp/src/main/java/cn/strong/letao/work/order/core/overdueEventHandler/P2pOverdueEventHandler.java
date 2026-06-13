package cn.strong.letao.work.order.core.overdueEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.org.center.model.response.OrgRoleResponse;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import com.github.f4b6a3.ulid.UlidCreator;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Api("点对点工单过期事件")
@Component
@Slf4j
public class P2pOverdueEventHandler implements WorkOrderEventHandler<OverdueEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public OverdueEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, OverdueEventReq.class);
    }

    /**
     * 1、查询过期工单列表
     * 2、修改工单子状态为“已过期”
     * 3、保存工单流程信息
     * 4、消息处理
     * @param event
     */
    @Override
    @Transactional
    public void handle(WorkOrderEvent<OverdueEventReq, Object> event) {
        checkParams(event);

        // 1、查询过期工单列表
        List<WorkorderInfo> overdueWorkOrderList = queryOverdueList(event.request().getTenantId());
        if (CollectionUtils.isEmpty(overdueWorkOrderList)) {
            return;
        }

        List<Long> belongUserIds = overdueWorkOrderList.stream()
                .map(WorkorderInfo::getBelongUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(belongUserIds);

        // 2、修改工单状态-子状态已过期
        updateWorkOrderState(overdueWorkOrderList);
        // 3、保存工单流程信息
        saveWorkOrderProcess(overdueWorkOrderList);
        // 4、工单超时时，接收人的待办消息要变为“延期”，给创建人发送超时待办消息
        processMessage(overdueWorkOrderList, orgUserMap);
    }

    private void processMessage(List<WorkorderInfo> overdueWorkOrderList, Map<Long, OrgUserResponse> orgUserMap) {
        overdueWorkOrderList.forEach(info -> {
            Long belongUserId = info.getBelongUserId();
            if (Objects.isNull(belongUserId)) {
                return;
            }
            // 给创建人发送超时待办消息
            OrgUserResponse orgUserResp = orgUserMap.get(belongUserId);
            sendMessageToSourceUser(orgUserResp, info);

            // 更新接收人待办消息为“延期”
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), belongUserId, WorkOrderState.PENDING.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.sendMessageUpdateStatus(msgKey, info, MsgStatusEnum.EXPIRED.getCode(), belongUserId);
            }
        });
    }

    // 给创建人发送超时待办消息
    private void sendMessageToSourceUser(OrgUserResponse orgUserResp, WorkorderInfo info) {
        log.info("点对点工单超时给创建人发送待办消息, workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), info.getBelongUserId());

        Params params = Params.create();
        String userName = null;
        if (Objects.isNull(orgUserResp)) {
            params.setUsername("无");
            params.setJobName("无");
        } else {
            params.setUsername(orgUserResp.getUserName());
            userName = orgUserResp.getUserName();
            List<OrgRoleResponse> roleList = orgUserResp.getRoleList();
            if (CollectionUtils.isNotEmpty(roleList)) {
                params.setJobName(roleList.get(0).getRoleName());
            } else {
                params.setJobName("无");
            }
        }
        params.setTitle(info.getTitle());
        params.setToUserType(ToUserTypeEnum.CREATED_BY.getCode());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.P2P.getCode())
                .setMsgKey(UlidCreator.getUlid().toString())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getCreatedBy())
                .setSourceName(userName)
                .setStateName(WorkOrderState.EXPIRED.getName())
                .setStateCode(WorkOrderState.EXPIRED.getCode())
                .setParams(params.getParamMap());

        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

    private List<WorkorderInfo> queryOverdueList(Integer tenantId) {
        return workorderInfoService.queryOverdueList(tenantId, null, WorkOrderBusinessType.CUSTOM.getCode());
    }

    private void saveWorkOrderProcess(List<WorkorderInfo> overdueWorkOrderList) {
        List<WorkorderProcess> processList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        overdueWorkOrderList.forEach(info -> {
            WorkorderProcess process = globalCommonEventHandler.packageWorkOrderProcess(info,
                    null, WorkOrderEventType.P2P_OVERDUE_EVENT.getCode(), info.getState(), info.getSubState());
            process.setProcessTitle(ProcessTitleConstant.P2P_OVERDUE);
            process.setTenantId(TenantIdEnum.STRONG_INNER.getCode());
            process.setModifiedOn(now);
            processList.add(process);
        });
        workorderProcessService.saveBatch(processList);
    }

    private void updateWorkOrderState(List<WorkorderInfo> overdueWorkOrderList) {
        List<WorkorderInfo> updateList = new ArrayList<>();
        overdueWorkOrderList.forEach(workOrderInfo -> {
            String subState = workOrderInfo.getSubState();
            SubStateBo subStateBo = JsonUtils.parseObject(subState, SubStateBo.class);
            if (Objects.isNull(subStateBo)) {
                subStateBo = new SubStateBo();
            }
            subStateBo.setSecondState(SecondStateEnum.EXPIRED.getCode());
            workOrderInfo.setSubState(JsonUtils.toJSONString(subStateBo));

            WorkorderInfo updateInfo = new WorkorderInfo();
            updateInfo.setId(workOrderInfo.getId());
            updateInfo.setSubState(workOrderInfo.getSubState());
            updateList.add(updateInfo);
        });
        workorderInfoService.updateBatchById(updateList);
    }

    private void checkParams(WorkOrderEvent<OverdueEventReq, Object> event) {
        Asserts.notNull(event.request(), "事件参数不能为空");
        Asserts.notEmpty(event.request().getEventName(), "事件名称不能为空");
        Asserts.notNull(event.request().getTenantId(), "租户id不能为空");
    }

}
