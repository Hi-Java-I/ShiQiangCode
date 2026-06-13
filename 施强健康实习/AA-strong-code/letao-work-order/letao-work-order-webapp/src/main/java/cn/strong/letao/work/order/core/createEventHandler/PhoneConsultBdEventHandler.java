package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.PhoneConsultBdCreateEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * 电话问诊BD工单创建
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:39 2025/11/18
 * @description ：电话问诊BD工单创建
 */
@Component
@Slf4j
public class PhoneConsultBdEventHandler extends CreateEventHandler<PhoneConsultBdCreateEventReq, Object> {

    @Resource
    private UserSelectFacade userSelectFacade;
    
    @Override
    public PhoneConsultBdCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PhoneConsultBdCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PhoneConsultBdCreateEventReq, Object> event) {
        this.checkParam(event);
        PhoneConsultBdCreateEventReq request = event.request();
        HealthExtraInfo extraInfo = event.request().getExtraInfo();
        //通过erpid查询bd的用户中心id
        CommonUserInfo commonUserInfo = userSelectFacade.selectUserInfoByErpStaffSn(extraInfo.getErpSn());
        if (Objects.isNull(commonUserInfo)){
            log.error("bd的erpsn={}未查询到相关用户信息",extraInfo.getErpSn());
        }
        WorkorderInfo workorderInfo = createHealthBDWorkOrder(WorkOrderBusinessType.PHONE_CONSULT.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId(), commonUserInfo.getUserId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, createWorkOrderLog(request.getContent(),request.getExtraInfo().getUcBDName()), WorkOrderEventType.PHONE_CONSULT_BD_CREATE_EVENT, WorkOrderState.PENDING);
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
    }

    private WorkorderInfo createHealthBDWorkOrder(Integer businessType, Integer source, String title, Integer priority, String remark,
                                          HealthExtraInfo healthExtraInfo, Long requestId, Long belongUserId) {
        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), source, businessType);
        workorderInfo.setTitle(getReplyTitle(healthExtraInfo.getUcDoctorName(), businessType));
        if (Strings.isNotEmpty(title)) {
            workorderInfo.setTitle(title);
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, priority);
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(belongUserId);
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setRemark(StringUtils.isEmpty(remark) ? "" : remark);
        workorderInfo.setSource(WorkOrderSource.USER.getCode());
        workorderInfo.setParentId(healthExtraInfo.getParentWorkOrderId());
        if (requestId != null) {
            healthExtraInfo.setRequestId(requestId);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }

    @Override
    public void saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                     WorkOrderEventType eventType, WorkOrderState eventState) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        process.setProcessTitle(info.getTitle());
        process.setUserInfo("{}");
        process.setContent(JsonUtils.toJSONString(content));
        process.setSubState(info.getSubState());
        process.setProcessTitle("患者向医生发起电话咨询申请，生成BD工单");
        workorderProcessService.save(process);
    }

    private void checkParam(WorkOrderEvent<PhoneConsultBdCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PhoneConsultBdCreateEventReq request = event.request();
        Asserts.notNull(request, "电话问诊BD工单请求不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "医生私聊群组id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.notEmpty(request.getExtraInfo().getErpSn(), "BDerpID不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "医生注册工单创建已经处理过了");
    }
}
