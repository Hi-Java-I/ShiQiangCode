package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.BooleanUtil;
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
import cn.strong.letao.work.order.model.request.create.BuildRecordCreateEventReq;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;


/**
 * @author wangjie
 */
@Slf4j
@Component
public class BuildRecordCreateEventHandler extends CreateEventHandler<BuildRecordCreateEventReq, Object>{

    @Resource
    UserSelectFacade userSelectFacade;

    @Resource
    ApplicationEventPublisher applicationEventPublisher;

    @Override
    public BuildRecordCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BuildRecordCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<BuildRecordCreateEventReq, Object> event) {
        if (BooleanUtil.isTrue(workOrderDelFlag)) {
            throw new UnsupportedOperationException("暂不支持建档工单创建");
        }
        checkBuildParam(event);
        BuildRecordCreateEventReq requestDto=event.request();
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(requestDto.getRequestId()),"建档工单创建已经处理过了");
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(requestDto.getBelongUserErpSn());
        //生成 建档工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), requestDto.getSource(), WorkOrderBusinessType.BUILD_RECORD.getCode());
        saveWorkOrder(workorderInfo, requestDto, userInfo);

        //储存聊天记录
        String processTitle=getProcessTitle(requestDto.getExtraInfo());
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createWorkOrderLog(requestDto.getContent(),requestDto.getExtraInfo().getUcBDName()),
                WorkOrderEventType.BUILD_RECORD_CREATE_EVENT, WorkOrderState.PENDING,processTitle);

        //消息代办发送
        sendCreateBdWorkOrderTodo(workorderInfo);
        //异步通知-健康
        bdWorkOrderCreateNotice(requestDto.getBelongUserErpSn());
        // 触发埋点事件
        savePointEvent(workorderInfo, requestDto.getReason());
    }

    private String getProcessTitle(HealthExtraInfo extraInfo) {
        String docName=extraInfo.getUcDoctorName();
        String patientName = WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName());
        return String.format(ProcessTitleConstant.BUILD_BD_CREATE,docName,patientName);
    }

    /**
     * 消息代办发送--建档工单
     */
    public void sendCreateBdWorkOrderTodo(WorkorderInfo info) {
        log.info("准备工单消息代办，workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), info.getBelongUserId());
        HealthExtraInfo extraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        Params params=Params.create();
        params.setUsername(WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName()));
        params.setDoctorId(extraInfo.getDoctorId().toString());
        params.setPatientId(extraInfo.getPatientId().toString());

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.BUILD_RECORD_REPLY.getCode())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setParams(params.getParamMap());
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

    private void checkBuildParam(WorkOrderEvent<BuildRecordCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        BuildRecordCreateEventReq request = event.request();
        Asserts.notNull(request,"建档事件不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生ucId不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者ucId信息不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        String erpSn = request.getBelongUserErpSn();
        Asserts.notNull(erpSn, "erpSn不能为空");
    }

    private void saveWorkOrder(WorkorderInfo workorderInfo, BuildRecordCreateEventReq request, CommonUserInfo userInfo){
        workorderInfo.setTitle(getReplyTitle(request.getExtraInfo().getUcPatientName(),WorkOrderBusinessType.BUILD_RECORD.getCode()));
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
        saveWorkOrderDept(workorderInfo,WorkOrderBusinessType.BUILD_RECORD,userInfo,request.getBelongUserErpSn());
        log.info("建档注册工单创建成功，id={}", workorderInfo.getId());
    }
}
