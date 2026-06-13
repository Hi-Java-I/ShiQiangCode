package cn.strong.letao.work.order.core.dealEventHandler;

import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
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
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import cn.strong.letao.work.order.model.request.deal.P2pDenyEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import com.github.f4b6a3.ulid.UlidCreator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 点对点工单拒绝
 * 
 * @author Mars
 * @date 2022/11/28 9:13
 */
@Slf4j
@Component
public class P2pDenyEventHandler implements WorkOrderEventHandler<P2pDenyEventReq, Long> {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    /**
     * 入参类型需要定义
     *
     * @param request
     * @return
     */
    @Override
    public P2pDenyEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pDenyEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<P2pDenyEventReq, Long> event) {
        checkParams(event);

        handleDeal(event);
    }

    private void checkParams(WorkOrderEvent<P2pDenyEventReq, Long> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.notNull(event.request().getBaseUserInfo(), "登录用户不能为空");
        Long workOrderId = event.request().getWorkOrderId();
        Asserts.notNull(workOrderId, "工单id不能为空");
    }

    /**
     * 1、前置状态校验
     * 2、更新工单状态为“已拒绝”
     * 3、保存工单流程信息
     * 4、发送消息处理
     * @param event
     */
    public void handleDeal(WorkOrderEvent<P2pDenyEventReq, Long> event) {
        P2pDenyEventReq request = event.request();
        Long workOrderId = request.getWorkOrderId();
        Long userId = request.getBaseUserInfo().getUserId();

        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        // 1、前置状态校验
        preCheck(userId, workorderInfo);

        // 2、更新工单状态为“已拒绝”
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workOrderId);
        update.setState(WorkOrderState.DENY.getCode());
        update.setModifiedBy(userId);
        workorderInfoService.updateById(update);

        // 3、保存工单流程信息
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(userId);
        UserInfoBO belongUserBO = userSelectFacade.getUserInfo(orgUserMap.get(userId));
        String processTitle = getProcessTitle(belongUserBO);
        workorderInfo.setModifiedBy(userId);

        String content = null;
        CustomExtraInfo extraInfo = request.getContent();
        if (Objects.nonNull(extraInfo)) {
            content = JsonUtils.toJSONString(extraInfo);
        }
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, content, WorkOrderEventType.P2P_DENY_EVENT, WorkOrderState.DENY, processTitle);

        // 4、点对点工单拒绝时，先删除接收人的待办消息，然后给创建人发送拒绝待办消息
        processMessage(workorderInfo, belongUserBO);

        event.response(workOrderId);
    }

    private void preCheck(Long userId, WorkorderInfo workorderInfo) {
        // 校验工单是否存在
        Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);

        // 校验当前处理人是否为工单接收人
        if (!Objects.equals(workorderInfo.getBelongUserId(), userId)) {
            throw new ForbiddenException();
        }

        // 校验工单拒绝时工单状态是否为“待处理”
        Asserts.isTrue(Objects.equals(WorkOrderState.PENDING.getCode(), workorderInfo.getState()), CustomErrorMsg.WORK_ORDER_NOT_DEAL);
    }

    public void processMessage(WorkorderInfo info, UserInfoBO belongUserBO) {
        if (Objects.nonNull(belongUserBO.getUserId())) {
            // 工单拒绝时，接收人待办消息需要删除
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), belongUserBO.getUserId(), WorkOrderState.PENDING.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, belongUserBO.getUserId(), WorkOrderState.PENDING.getCode());
            }
        }

        log.info("点对点工单拒绝时给创建人发送待办消息, workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), belongUserBO.getUserId());
        Params params = Params.create();
        params.setUsername(belongUserBO.getUserName());
        params.setJobName(belongUserBO.getJobName());
        params.setTitle(info.getTitle());
        params.setToUserType(ToUserTypeEnum.CREATED_BY.getCode());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.P2P.getCode())
                .setMsgKey(UlidCreator.getUlid().toString())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getCreatedBy())
                .setSourceName(belongUserBO.getUserName())
                .setStateName(WorkOrderState.DENY.getName())
                .setStateCode(WorkOrderState.DENY.getCode())
                .setParams(params.getParamMap());
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

    private String getProcessTitle(UserInfoBO belongUserBO) {
        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_DENY, belongUserName, belongJobName);
    }

}
