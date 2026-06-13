package cn.strong.letao.work.order.core.createEventHandler.agreementprescription;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.CreateEventHandler;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.agreementprescription.AgreementApprovalCreateEventReq;
import cn.strong.letao.work.order.model.request.create.agreementprescription.AgreementDoctorFailCreateEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;

/**
 * 协定方医生审核不通过--工单创建--bd工单
 * @author wangjie
 */
@Api("协定方医生审核不通过--工单创建--bd工单")
@Component
@Slf4j
public class AgreementDoctorFailCreateEventHandler extends CreateEventHandler<AgreementDoctorFailCreateEventReq,Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public AgreementDoctorFailCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, AgreementDoctorFailCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<AgreementDoctorFailCreateEventReq, Object> event) {
        checkParam(event);
        AgreementDoctorFailCreateEventReq requestDto=event.request();
        //创建工单
        WorkorderInfo workorderInfo  =createWorkOrder(requestDto);
        //消息代办发送
        sendCreateBdWorkOrderTodo(workorderInfo);
        //异步通知-健康
        bdWorkOrderCreateNotice(requestDto.getBelongUserErpSn());
        // 触发埋点事件
        savePointEvent(workorderInfo, requestDto.getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    private void checkParam(WorkOrderEvent<AgreementDoctorFailCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        AgreementDoctorFailCreateEventReq request = event.request();
        Asserts.notNull(request,"协定方医生审核不通过请求参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生ucId不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorName(), "医生姓名不能为空");
        Asserts.notNull(request.getExtraInfo().getOrderSn(), "协定方编号不能为空");
        Asserts.notNull(request.getExtraInfo().getWorkOrderTask(), "workOrderTask不能为空");
        Asserts.notNull(request.getProcessTitle(), "流程标题不能为空");
        String erpSn = request.getBelongUserErpSn();
        Asserts.notNull(erpSn, "erpSn不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "协定方医生审核不通过创建已经处理过了");
    }

    private WorkorderInfo createWorkOrder(AgreementDoctorFailCreateEventReq requestDto) {
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(requestDto.getBelongUserErpSn());
        //生成 建档工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), requestDto.getSource(), WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL.getCode());
        saveWorkOrder(workorderInfo, requestDto, userInfo);
        //保存工单记录
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createWorkOrderLog(requestDto.getContent(),requestDto.getExtraInfo().getUcBDName()),
                WorkOrderEventType.AGREEMENT_DOCTOR_FAIL_CREATE_EVENT, WorkOrderState.PENDING,requestDto.getProcessTitle());
        return workorderInfo;
    }

    private void saveWorkOrder(WorkorderInfo workorderInfo, AgreementDoctorFailCreateEventReq request, CommonUserInfo userInfo){
        workorderInfo.setTitle("协定方医生审核不通过");
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setBelongUserId(userInfo.getUserId());
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setStartTime(LocalDateTime.now());
        workorderInfo.setParentId(0L);
        workorderInfo.setTimeoutTime(DateUtil.dateToLocalDateTime(DateUtil.addHours(DateUtil.tomorrowStartTime(),14)));

        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        if (request.getExtraInfo() != null) {
            request.getExtraInfo().setErpSn(request.getBelongUserErpSn());
            request.getExtraInfo().setRequestId(request.getRequestId());
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        }
        workorderInfoService.save(workorderInfo);
        //工单部门数据
        saveWorkOrderDept(workorderInfo,WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL,userInfo,request.getBelongUserErpSn());
        log.info("协定方医生审核不通过工单创建成功，id={}", workorderInfo.getId());
    }

    /**
     * 消息代办发送
     */
    public void sendCreateBdWorkOrderTodo(WorkorderInfo info) {
        HealthExtraInfo extraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        Params params = Params.create();
        params.setUsername(extraInfo.getUcDoctorName());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.AGREEMENT_DOCTOR_FAIL.getCode())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setParams(params.getParamMap());
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }
}
