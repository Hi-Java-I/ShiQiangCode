package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;

/**
 * @author Mars
 * @date 2023/9/9 10:28
 */
@Api("补充诊疗记录创建")
@Component
@Slf4j
public class SupplementMedicalRecordCreateEventHandler extends CreateEventHandler<SaleCreateEventReq, Object> {

    @Resource
    private UserSelectFacade userSelectFacade;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public SaleCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, SaleCreateEventReq.class);
    }

    private void checkParam(WorkOrderEvent<SaleCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        SaleCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "补充诊疗记录参数不能为空");
        Asserts.notNull(request.getRequestId(), "事件请求id不能为空");
        Asserts.notNull(request.getBelongUserErpSn(), "ERP档案号不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getProcessTitle(), "流程标题不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "补充诊疗记录工单创建已经处理过了");
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<SaleCreateEventReq, Object> event) {
        checkParam(event);

//        HealthExtraInfo extraInfo = event.request().getExtraInfo();

//        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT + ":" + extraInfo.getUcPatientId() + "-" + extraInfo.getUcDoctorId());
        doHandle(event);
    }

    private void doHandle(WorkOrderEvent<SaleCreateEventReq, Object> event) {
        SaleCreateEventReq req = event.request();
//        HealthExtraInfo extraInfo = req.getExtraInfo();
//
//        WorkorderInfo supplementMedicalRecordWorkOrder = getSupplementMedicalRecordWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId());
//        if (Objects.nonNull(supplementMedicalRecordWorkOrder)) {
//            log.warn("补充诊疗记录工单已存在, 不再生成工单");
//            return;
//        }

        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(req.getBelongUserErpSn());

        //生成补充诊疗记录工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), req.getSource(), WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            saveWorkOrder(workorderInfo, req, userInfo);

            String processTitle = req.getProcessTitle();
            globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createWorkOrderLog(req.getContent(), req.getExtraInfo().getUcBDName()),
                    WorkOrderEventType.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT, WorkOrderState.PENDING, processTitle);
            // 触发埋点事件
            savePointEvent(workorderInfo, req.getReason());
        });

        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());

        //消息代办发送
        sendCreateBdWorkOrderTodo(workorderInfo);

        //异步通知-健康
        bdWorkOrderCreateNotice(req.getBelongUserErpSn());
    }

    public WorkorderInfo getSupplementMedicalRecordWorkOrder(Long ucPatientId, Long ucDoctorId) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.BD_REPLY.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void saveWorkOrder(WorkorderInfo workorderInfo, SaleCreateEventReq request, CommonUserInfo userInfo) {
        workorderInfo.setTitle(getReplyTitle(request.getExtraInfo().getUcPatientName(), WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode()));
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setBelongUserId(userInfo.getUserId());
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setStartTime(LocalDateTime.now());
        workorderInfo.setTimeoutTime(DateUtil.tomorrowLocalDateStartTime().plusMinutes(1L));

        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        if (request.getExtraInfo() != null) {
            request.getExtraInfo().setErpSn(request.getBelongUserErpSn());
            request.getExtraInfo().setRequestId(request.getRequestId());
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        }
        workorderInfoService.save(workorderInfo);
        //工单部门数据
        saveWorkOrderDept(workorderInfo, WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD, userInfo, request.getBelongUserErpSn());
        log.info("补充诊疗记录工单创建成功，id={}", workorderInfo.getId());
    }

    public void sendCreateBdWorkOrderTodo(WorkorderInfo info) {
        log.info("准备工单消息代办，workOrderId={},businessType={},userId={}", info.getId(), info.getBusinessType(), info.getBelongUserId());
        HealthExtraInfo extraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        Params params = Params.create();
        params.setUsername(WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName()));

        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(WorkOrderAgencyContent.SUPPLEMENT_MEDICAL_RECORD.getCode())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setParams(params.getParamMap());
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

}
