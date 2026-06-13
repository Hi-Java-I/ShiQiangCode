package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.PhoneConsultAssistantEventReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 电话问诊健管工单创建
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:40 2025/11/18
 * @description ：电话问诊健管工单创建
 */
@Component
@Slf4j
public class PhoneConsultAssistantEventHandler extends CreateEventHandler<PhoneConsultAssistantEventReq, Object> {
    @Override
    public PhoneConsultAssistantEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PhoneConsultAssistantEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PhoneConsultAssistantEventReq, Object> event) {
        this.checkParam(event);
        PhoneConsultAssistantEventReq request = event.request();
        HealthExtraInfo extraInfo = event.request().getExtraInfo();
        //生成工单
        WorkorderInfo workorderInfo = createHealthWorkOrder(WorkOrderBusinessType.PHONE_CONSULT.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.PHONE_CONSULT_ASSISTANT_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
        event.response(workorderInfo.getId());
    }

    private void checkParam(WorkOrderEvent<PhoneConsultAssistantEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PhoneConsultAssistantEventReq request = event.request();
        Asserts.notNull(request, "电话问诊健管请求不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "医生私聊群组id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "医生注册工单创建已经处理过了");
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
        process.setProcessTitle("患者向医生发起电话咨询申请，生成健管工单");
        workorderProcessService.save(process);
    }
}
