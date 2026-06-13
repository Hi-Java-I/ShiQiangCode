package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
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
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import cn.strong.letao.work.order.model.request.complete.P2pCompleteEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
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
public class P2pCompleteEventHandler extends BaseCompleteEventHandler<P2pCompleteEventReq, Long> {

    @Resource
    private WorkorderInfoService workorderInfoService;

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
    public P2pCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pCompleteEventReq.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<P2pCompleteEventReq, Long> event) {
        checkParams(event);

        handleComplete(event);
    }

    private void checkParams(WorkOrderEvent<P2pCompleteEventReq, Long> event) {
        Asserts.notNull(event);
        Asserts.notNull(event.request());
        Asserts.notNull(event.request().getBaseUserInfo(), "登录用户不能为空");
        Long workOrderId = event.request().getWorkOrderId();
        Asserts.notNull(workOrderId, "工单id不能为空");

        CustomExtraInfo extraInfo = event.request().getContent();
        if (Objects.nonNull(extraInfo)) {
            List<CustomExtraInfo.Message> messages = extraInfo.getMessages();
            if (Objects.nonNull(messages) && messages.size() > 9) {
                throw new ParamValiateException("最多支持9份附件");
            }
        }
    }

    /**
     * 1、前置状态校验
     * 2、更新工单状态为“已完成”
     * 3、保存工单流程信息
     * 4、消息处理
     * @param event
     */
    public void handleComplete(WorkOrderEvent<P2pCompleteEventReq, Long> event) {
        P2pCompleteEventReq request = event.request();
        Long workOrderId = request.getWorkOrderId();
        Long userId = request.getBaseUserInfo().getUserId();

        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        // 1、前置状态校验
        preCheck(request, userId, workorderInfo);

        // 2、更新工单状态为“已完成”
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workOrderId);
        update.setState(WorkOrderState.FINISHED.getCode());
        update.setCompleteTime(LocalDateTime.now());
        if (update.getCompleteTime().isBefore(workorderInfo.getStartTime())) {
            update.setDuration(0L);
        } else {
            update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
        }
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
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, content, WorkOrderEventType.P2P_COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);

        // 4、工单完成时，接收人的待办消息要删除，创建人的待办消息也要删除
        processMessage(workorderInfo);

        event.response(workOrderId);
    }

    private void preCheck(P2pCompleteEventReq request, Long userId, WorkorderInfo workorderInfo) {
        // 校验工单是否存在
        Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);

        // 校验当前处理人是否为工单接收人
        if (!Objects.equals(workorderInfo.getBelongUserId(), userId)) {
            throw new ForbiddenException();
        }

        // 校验工单完成时工单状态是否为“处理中”
        Asserts.isTrue(Objects.equals(WorkOrderState.DOING.getCode(), workorderInfo.getState()), CustomErrorMsg.WORK_ORDER_NOT_DEAL);

        // 如果需要上传凭证，则校验用户是否上传凭证和填写备注
        if (needVoucher(workorderInfo)) {
            CustomExtraInfo content = request.getContent();
            Asserts.notNull(content, CustomErrorMsg.WORK_ORDER_NEED_VOUCHER);
            Asserts.notBlank(content.getRemark(), CustomErrorMsg.WORK_ORDER_NEED_VOUCHER);
            Asserts.notEmpty(content.getMessages(), CustomErrorMsg.WORK_ORDER_NEED_VOUCHER);
        }
    }

    private boolean needVoucher(WorkorderInfo workorderInfo) {
        String extraInfo = workorderInfo.getExtraInfo();
        CustomExtraInfo customExtraInfo = JsonUtils.parseObject(extraInfo, CustomExtraInfo.class);
        if (Objects.isNull(customExtraInfo)) {
            return false;
        }
        return Boolean.TRUE.equals(customExtraInfo.getNeedVoucher());
    }

    public void processMessage(WorkorderInfo info) {
        // 工单完成时，创建人的超时待办消息需要删除
        Long createdBy = info.getCreatedBy();
        if (Objects.nonNull(createdBy)) {
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), createdBy, WorkOrderState.EXPIRED.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, createdBy, WorkOrderState.EXPIRED.getCode());
            }
        }

        Long belongUserId = info.getBelongUserId();
        if (Objects.nonNull(belongUserId)) {
            // 工单完成时，接收人的待办消息需要改为“已完成”
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), belongUserId, WorkOrderState.PENDING.getCode());

            if (Objects.nonNull(msgKey)) {
                // 完成的msgKey需要保存在工单记录表中，用于后续工单删除时删除完成消息
                saveMsgKeyAtFinished(info, msgKey);

                globalCommonEventHandler.setMessageFinishStatus(msgKey, info, belongUserId, WorkOrderState.PENDING.getCode());
            }
        }
    }

    private void saveMsgKeyAtFinished(WorkorderInfo info, Object msgKey) {
        WorkorderInfo updateInfo = new WorkorderInfo();
        updateInfo.setId(info.getId());
        String extraInfo = info.getExtraInfo();
        Map<String, Object> extraMap = JsonUtils.parse(extraInfo);
        if (Objects.isNull(extraMap)) {
            extraMap = Maps.newHashMap();
        }
        extraMap.put("msgKey", msgKey);
        updateInfo.setExtraInfo(JsonUtils.toJSONString(extraMap));
        workorderInfoService.updateById(updateInfo);
    }

    private String getProcessTitle(UserInfoBO userBO) {
        String userName = userBO.getUserName();
        String jobName = userBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_COMPLETE, userName, jobName);
    }

}
