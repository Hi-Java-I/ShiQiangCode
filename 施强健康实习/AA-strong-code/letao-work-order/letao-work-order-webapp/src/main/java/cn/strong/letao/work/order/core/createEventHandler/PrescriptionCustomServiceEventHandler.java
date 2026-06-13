package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PrescriptionCustomServiceEventReq;
import cn.strong.letao.work.order.model.request.create.PrescriptionNotPayEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * 处方AI服务转人工handler
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:56 2025/8/14
 * @description ：处方AI服务转人工handler
 */
@Component
@Slf4j
public class PrescriptionCustomServiceEventHandler extends CreateEventHandler<PrescriptionCustomServiceEventReq,Object>{

    @Resource
    private UserSelectFacade userSelectFacade;

    @Override
    public PrescriptionCustomServiceEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,PrescriptionCustomServiceEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PrescriptionCustomServiceEventReq, Object> event) {
        checkParam(event);
        PrescriptionCustomServiceEventReq requestDto = event.request();

        distributedLockUtil.run(() -> doHandle(event), WorkOrderEventConst.PRESCRIPTION_CUSTOM_SERVICE_EVENT + ":" + requestDto.getExtraInfo().getPrescriptionId());
    }

    private void doHandle(WorkOrderEvent<PrescriptionCustomServiceEventReq, Object> event) {
        PrescriptionCustomServiceEventReq request = event.request();
        HealthExtraInfo extraInfo = request.getExtraInfo();
        WorkorderInfo toBePayBdWorkOrder = getToBePayWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId(), extraInfo.getPrescriptionId());
        if(Objects.nonNull(toBePayBdWorkOrder)) {
            log.warn("待支付工单已存在, 不再生成工单");
            return;
        }
        //创建工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(0L, WorkOrderType.DA_FOLLOW.getCode(), request.getSource(), WorkOrderBusinessType.TO_BE_PAY.getCode());
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            saveWorkOrder(workorderInfo, request);
            //工单流程记录
            String processTitle = ProcessTitleConstant.ASSISTANT_TO_BE_PAY_CREATE;
            globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createAssistantWorkOrderLog(request.getContent()), WorkOrderEventType.PRESCRIPTION_CUSTOM_SERVICE_EVENT, WorkOrderState.TO_BE_ALLOCATE, processTitle);
            // 触发埋点事件
            savePointEvent(workorderInfo, request.getReason());
        });

        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());

    }

    private void saveWorkOrder(WorkorderInfo workorderInfo, PrescriptionCustomServiceEventReq request) {
        workorderInfo.setTitle(request.getTitle());
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setParentId(0L);
        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        request.getExtraInfo().setRequestId(request.getRequestId());
        request.getExtraInfo().setAcceptorId(null);
        request.getExtraInfo().setAcceptorName(null);
        request.getExtraInfo().setErpSn(null);
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        workorderInfoService.save(workorderInfo);
        log.info("AI服务转人工待支付工单创建成功，id={}", workorderInfo.getId());
    }

    public WorkorderInfo getToBePayWorkOrder(Long ucPatientId, Long ucDoctorId, Long prescriptionId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("extra_info_prescriptionId", prescriptionId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.TO_BE_PAY.getCode());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<PrescriptionCustomServiceEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        PrescriptionCustomServiceEventReq request = event.request();
        Asserts.notNull(request,"待支付事件不能为空");
        Asserts.notNull(request.getExtraInfo(),"待支付事件extraInfo不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生ucId不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者ucId信息不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"待支付工单创建已经处理过了");
    }
}
