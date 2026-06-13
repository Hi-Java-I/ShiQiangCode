package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

@Api("待接诊工单创建")
@Component
@Slf4j
public class WaitReceiveCreateEventHandler extends CreateEventHandler<DaFollowCreateEventReq, Object> {

    @Override
    public DaFollowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        checkParam(event);

//        DaFollowCreateEventReq request = event.request();
//        HealthExtraInfo extraInfo = request.getExtraInfo();
//        distributedLockUtil.run(() -> doHandle(request), WorkOrderEventConst.WAIT_RECEIVE_CREATE_EVENT + ":" + extraInfo.getUcPatientId() + "-" + extraInfo.getUcDoctorId());
        doHandle(event.request());
    }

    private void doHandle(DaFollowCreateEventReq request) {
//        HealthExtraInfo extraInfo = request.getExtraInfo();
//        WorkorderInfo effectivenessEvalWorkOrder = getWaitReceiveWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId());
//        if(Objects.nonNull(effectivenessEvalWorkOrder)) {
//            log.warn("待接诊工单已存在, 不再生成工单");
//            return;
//        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            //生成工单
            WorkorderInfo workOrderInfo = createHealthWorkOrder(WorkOrderBusinessType.WAIT_RECEIVE.getCode(), request.getSource(), request.getTitle(),
                    request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
            // 保存工单流程
            saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(request.getContent()),
                    WorkOrderEventType.TO_BE_RECEIVED_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
            // 触发埋点事件
            savePointEvent(workOrderInfo, request.getReason());
        });
    }

    @Override
    WorkorderInfo createHealthWorkOrder(Integer businessType, Integer source, String title, Integer priority, String remark,
                                        HealthExtraInfo healthExtraInfo,Long requestId) {
        Long bdWorkOrderId = getBdWorkOrderId(healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), healthExtraInfo.getConsultId());
        log.info("待接诊工单创建，bdWorkOrderId={}", bdWorkOrderId);
        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(bdWorkOrderId, WorkOrderType.DA_FOLLOW.getCode(), source, businessType);
        if (Strings.isNotEmpty(title)) {
            workorderInfo.setTitle(title);
        } else {
            setTitle(healthExtraInfo, workorderInfo);
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, priority);
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(0L);
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setRemark(remark==null ? "" : remark);
        if (requestId!=null) {
            healthExtraInfo.setRequestId(requestId);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }

    private void setTitle(HealthExtraInfo extraInfo, WorkorderInfo workOrderInfo) {
        // 设置工单标题
        String ucPatientName = WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName());
        if(StringUtils.isNotBlank(ucPatientName)) {
            String titleTemplate = workOrderProperties.getContentTemplate().getFollowTitleTemplate();
            workOrderInfo.setTitle(String.format(titleTemplate, WorkOrderUtils.renamePatientName(ucPatientName)));
        }else {
            workOrderInfo.setTitle(workOrderProperties.getContentTemplate().getNoNameFollowTitleTemplate());
        }
    }

    public Long getBdWorkOrderId(Long ucPatientId, Long ucDoctorId, Long consultId) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        queryWrapper.eq("type", WorkOrderType.BD_REPLY.getCode());
        queryWrapper.eq("extra_info->'$.consultId'", consultId);
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        WorkorderInfo bdWorkorder = workorderInfoService.getOne(queryWrapper);
        return bdWorkorder==null ? null : bdWorkorder.getId();
    }

    private void checkParam(WorkOrderEvent<DaFollowCreateEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowCreateEventReq request = event.request();
        Asserts.notNull(event.request(), "待接诊工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getConsultId(), "问诊id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "待接诊工单创建已经处理过了");
    }
}
