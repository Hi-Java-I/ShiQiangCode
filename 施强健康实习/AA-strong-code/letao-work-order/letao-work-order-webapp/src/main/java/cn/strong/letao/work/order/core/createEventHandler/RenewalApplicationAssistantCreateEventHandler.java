package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.RenewalApplicationCreateEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;

/**
 * @InterfaceName: RenewalApplicationAssistantCreateEventHandler
 * @Author: yaofeng
 * @Description: 续方--监管创建事件
 * @create: 2024-07-23 10:55
 **/
@Slf4j
@Component
public class RenewalApplicationAssistantCreateEventHandler extends CreateEventHandler<RenewalApplicationCreateEventReq, Object> {

    @Resource
    UserSelectFacade userSelectFacade;
    @Resource
    ApplicationEventPublisher applicationEventPublisher;

    @Override
    public RenewalApplicationCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, RenewalApplicationCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<RenewalApplicationCreateEventReq, Object> event) {
        this.checkParam(event);

        RenewalApplicationCreateEventReq requestDto = event.request();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(requestDto.getBelongUserErpSn());
        //生成工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(requestDto.getExtraInfo().getParentWorkOrderId(), WorkOrderType.DA_FOLLOW.getCode(), requestDto.getSource(), WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        saveWorkOrder(workorderInfo, requestDto);

        String processTitle = getProcessTitle(requestDto.getExtraInfo());
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createAssistantWorkOrderLog(requestDto.getContent()),
                WorkOrderEventType.RENEWAL_APPLICATION_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE, processTitle);
        //消息代办发送
        sendCreateBdWorkOrderTodo(workorderInfo);
        //异步通知-健康
        bdWorkOrderCreateNotice(requestDto.getBelongUserErpSn());

        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
        // 触发埋点事件
        savePointEvent(workorderInfo, requestDto.getReason());
    }

    private String getProcessTitle(HealthExtraInfo extraInfo) {
        return ProcessTitleConstant.RENEWAL_APPLICATION_CREATE;
    }

    private void checkParam(WorkOrderEvent<RenewalApplicationCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        RenewalApplicationCreateEventReq request = event.request();
        Asserts.notNull(request, "参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生ucId不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者ucId信息不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getMedicationRequireId(), "续方申请id不能为空");
        String erpSn = request.getBelongUserErpSn();
        Asserts.notNull(erpSn, "erpSn不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "续方申请已处理过了");
    }
    private void saveWorkOrder(WorkorderInfo workorderInfo, RenewalApplicationCreateEventReq request) {
        workorderInfo.setTitle(getReplyTitle(request.getExtraInfo().getUcPatientName(), WorkOrderBusinessType.RENEWAL_APPLICATION.getCode()));
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setBelongUserId(0L);
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setStartTime(LocalDateTime.now());
        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        request.getExtraInfo().setErpSn(request.getBelongUserErpSn());
        request.getExtraInfo().setRequestId(request.getRequestId());
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());

    }

    /**
     * 消息代办发送
     */
    public void sendCreateBdWorkOrderTodo(WorkorderInfo info) {
        log.info("准备工单消息代办，workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), info.getBelongUserId());
        HealthExtraInfo extraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        Params params = Params.create();
        params.setUsername(WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName()));
        params.setDoctorId(extraInfo.getDoctorId().toString());
        params.setPatientId(extraInfo.getPatientId().toString());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.RENEWAL_APPLICATION.getCode())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setParams(params.getParamMap());
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }
}
