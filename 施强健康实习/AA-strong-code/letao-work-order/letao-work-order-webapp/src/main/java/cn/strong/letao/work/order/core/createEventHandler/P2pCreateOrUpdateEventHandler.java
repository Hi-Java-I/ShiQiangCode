package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import cn.strong.letao.work.order.model.request.create.P2pCreateOrUpdateEventReq;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import com.alibaba.fastjson.JSON;
import com.github.f4b6a3.ulid.UlidCreator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.strong.letao.work.order.utils.WorkOrderUtils.NULL_JSON;

/**
 * 点对点工单新增或修改
 * 
 * @author Mars
 * @date 2022/11/28 9:12
 */
@Slf4j
@Component
public class P2pCreateOrUpdateEventHandler extends CreateEventHandler<P2pCreateOrUpdateEventReq, Long> {

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Value("${letao.work-order.p2p.limitDays:30}")
    private int limitDays;

    @Override
    public P2pCreateOrUpdateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, P2pCreateOrUpdateEventReq.class);
    }

    /**
     * 1、参数校验
     * 2、编辑工单是校验工单是否存在
     * 3、创建或编辑工单
     * 4、保存工单流程信息
     * 5、发送消息处理
     * @param event
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<P2pCreateOrUpdateEventReq, Long> event) {
        // 1、参数校验
        checkParams(event);

        // 2、编辑工单时校验工单是否存在，同时获取上面两个变量值
        P2pCreateOrUpdateEventReq requestDto = event.request();
        Long fromUserId = requestDto.getBaseUserInfo().getUserId();

        // 以下三个变量在后面的发送消息待办处理时需要使用
        // 旧接收人的待办消息要删除
        Long oldBelongUserId = null;
        // 修改之前的工单状态
        Integer oldState = null;
        // 工单超期时要更新创建人的待办消息为“已完成”
        boolean isTimeout = false;
        WorkorderInfo workorderInfo = null;
        if (Objects.isNull(requestDto.getWorkOrderId())) { // 工单新增
            workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.CUSTOM.getCode(), WorkOrderSource.USER.getCode(), WorkOrderBusinessType.CUSTOM.getCode());
            workorderInfo.setTenantId(TenantIdEnum.STRONG_INNER.getCode());
            workorderInfo.setCreatedBy(fromUserId);
            workorderInfo.setModifiedBy(fromUserId);
        } else { // 工单修改
            workorderInfo = workorderInfoService.getById(requestDto.getWorkOrderId());
            Asserts.notNull(workorderInfo, CustomErrorMsg.WORK_ORDER_NOT_EXIST);

            // 只有工单创建人才能修改该工单
            if (!Objects.equals(workorderInfo.getCreatedBy(), fromUserId)) {
                throw new ForbiddenException();
            }

            // 只有工单撤回、工单拒绝才能修改
            if (!Arrays.asList(WorkOrderState.REVOKE.getCode(), WorkOrderState.DENY.getCode(), WorkOrderState.PENDING.getCode()).contains(workorderInfo.getState())) {
                throw new ParamValiateException(CustomErrorMsg.WORK_ORDER_NOT_DEAL);
            }

            oldBelongUserId = workorderInfo.getBelongUserId(); // 旧接收人
            oldState = workorderInfo.getState();
            isTimeout = isTimeout(workorderInfo);
        }

        // 3、创建或编辑工单
        saveOrUpdateWorkOrder(workorderInfo, requestDto);

        // 4、保存工单流程信息
        Map<Long, OrgUserResponse> orgUserMap = userSelectFacade.getOrgUserMap(fromUserId, requestDto.getBelongUserId());
        UserInfoBO fromUserBO = userSelectFacade.getUserInfo(orgUserMap.get(fromUserId));
        UserInfoBO toUserBO = userSelectFacade.getUserInfo(orgUserMap.get(requestDto.getBelongUserId()));
        String processTitle = getProcessTitle(fromUserBO, toUserBO);

        String content = null;
        CustomExtraInfo extraInfo = requestDto.getExtraInfo();
        if (Objects.nonNull(extraInfo)) {
            extraInfo.setRemark(workorderInfo.getRemark());
            content = JsonUtils.toJSONString(extraInfo);
        }
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, content, WorkOrderEventType.P2P_CREATE_OR_UPDATE_EVENT, WorkOrderState.PENDING, processTitle);

        // 5、工单创建时，给接收人发送待办消息
        // 当工单超时或工单拒绝时，重新编辑时会将创建人的超时待办或拒绝待办变为“已完成”
        processMessage(workorderInfo, fromUserBO, isTimeout, oldBelongUserId, oldState);

        event.response(workorderInfo.getId());
    }

    private boolean isTimeout(WorkorderInfo workorderInfo) {
        String subState = workorderInfo.getSubState();
        if (StringUtils.isNotBlank(subState)) {
            SubStateBo subStateBo = JSON.parseObject(subState, SubStateBo.class);
            if (Objects.nonNull(subStateBo) && Objects.equals(SecondStateEnum.EXPIRED.getCode(), subStateBo.getSecondState())) {
                return true;
            }
        }
        return false;
    }

    private String getProcessTitle(UserInfoBO fromUserBO, UserInfoBO toUserBO) {
        String userName = fromUserBO.getUserName();
        String jobName = fromUserBO.getJobName();

        String belongUserName = toUserBO.getUserName();
        String belongJobName = toUserBO.getJobName();

        return String.format(ProcessTitleConstant.P2P_CREATE, userName, jobName, belongUserName, belongJobName);
    }

    /**
     * 消息代办发送--自定义工单
     *
     */
    public void processMessage(WorkorderInfo info, UserInfoBO fromUserBO, boolean isTimeout, Long oldBelongUserId, Integer oldState) {
        if (isTimeout) {
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), fromUserBO.getUserId(), WorkOrderState.EXPIRED.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageFinishStatus(msgKey, info, fromUserBO.getUserId(), WorkOrderState.EXPIRED.getCode());
            }
        }
        if (Objects.equals(WorkOrderState.DENY.getCode(), oldState)) { // 工单过期或者工单状态为“已拒绝”时，重新编辑工单时，创建人待办变为已完成
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), fromUserBO.getUserId(), WorkOrderState.DENY.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageFinishStatus(msgKey, info, fromUserBO.getUserId(), WorkOrderState.DENY.getCode());
            }
        }

        if (Objects.nonNull(oldBelongUserId)) {
            // 重新编辑时，原接收人待办消息需要删除，重新生成新的待办消息
            Object msgKey = CustomWorkOrderUtil.getMsgKey(info.getId(), oldBelongUserId, WorkOrderState.PENDING.getCode());
            if (Objects.nonNull(msgKey)) {
                globalCommonEventHandler.setMessageDeleteStatus(msgKey, info, oldBelongUserId, WorkOrderState.PENDING.getCode());
            }
        }

        log.info("点对点工单创建时给接收人发送待办消息, workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), info.getBelongUserId());
        Params params = Params.create();
        params.setUsername(fromUserBO.getUserName());
        params.setJobName(fromUserBO.getJobName());
        params.setTitle(info.getTitle());
        params.setToUserType(ToUserTypeEnum.BELONG_USER.getCode());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.P2P.getCode())
                .setMsgKey(UlidCreator.getUlid().toString())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setSourceName(fromUserBO.getUserName())
                .setStateCode(WorkOrderState.PENDING.getCode())
                .setParams(params.getParamMap());

        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

    private void checkParams(WorkOrderEvent<P2pCreateOrUpdateEventReq, Long> event) {
        Asserts.notNull(event, "事件不能为空");
        P2pCreateOrUpdateEventReq request = event.request();
        Asserts.notNull(request, "点对点工单编辑事件不能为空");
        Asserts.notNull(request.getBaseUserInfo(), "登录用户不能为空");
        Asserts.notBlank(request.getTitle(), "工单名称不能为空");
        Asserts.notNull(request.getPriority(), "优先级不能为空");
        Asserts.notNull(request.getBelongUserId(), "接收人不能为空");

        // 工单开始时间和结束时间合理性校验
        checkStartTimeAndTimeout(request);

        // 最多支持9份附件
        CustomExtraInfo extraInfo = request.getExtraInfo();
        if (Objects.nonNull(extraInfo)) {
            List<CustomExtraInfo.Message> messages = extraInfo.getMessages();
            if (Objects.nonNull(messages) && messages.size() > 9) {
                throw new ParamValiateException("最多支持9份附件");
            }
        }

        String remark = request.getRemark();
        if (Objects.nonNull(remark) && remark.length() > 100) {
            throw new ParamValiateException("工单信息最多支持100个字符");
        }
    }

    private void checkStartTimeAndTimeout(P2pCreateOrUpdateEventReq request) {
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime timeoutTime = request.getTimeoutTime();
        if (Objects.nonNull(timeoutTime)) {
            if (Objects.nonNull(startTime) && startTime.isAfter(timeoutTime)) {
                throw new ParamValiateException("工单开始时间不能超过结束时间");
            }
            if (timeoutTime.isBefore(LocalDateTime.now())) {
                throw new ParamValiateException("工单结束时间必须大于当前时间");
            }
            if (limitDays > 0 && timeoutTime.isAfter(LocalDateTime.now().plusDays(limitDays))) {
                // 结束时间不能超过当前时间30天（支持动态配置修改）
                throw new ParamValiateException("工单结束时间不能超过" + limitDays + "天后");
            }

            if (timeoutTime.isBefore(LocalDateTime.now().plusSeconds(60))) {
                throw new ParamValiateException("工单结束时间过短");
            }
        }
    }

    protected void saveOrUpdateWorkOrder(WorkorderInfo workorderInfo, P2pCreateOrUpdateEventReq request) {
        workorderInfo.setTitle(request.getTitle());
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(request.getBelongUserId());
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setSubState(NULL_JSON);
        if (Objects.nonNull(request.getStartTime())) {
            workorderInfo.setStartTime(request.getStartTime());
        }
        if (Objects.nonNull(request.getTimeoutTime())) {
            workorderInfo.setTimeoutTime(request.getTimeoutTime());
        }

        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        if (Objects.nonNull(request.getExtraInfo())) {
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        } else {
            workorderInfo.setExtraInfo(NULL_JSON);
        }
        workorderInfoService.saveOrUpdate(workorderInfo);

        //工单部门数据
        if (Objects.nonNull(request.getWorkOrderId())) {
            // 删除之前的工单部门数据
            workOrderDeptService.removeByWorkOrderId(request.getWorkOrderId());
        }
        saveWorkOrderDept(workorderInfo, WorkOrderBusinessType.CUSTOM, request.getBelongUserId());
        log.info("点对点工单创建成功，id={}", workorderInfo.getId());
    }
}
