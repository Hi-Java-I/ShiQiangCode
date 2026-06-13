package cn.strong.letao.work.order.core.completeEventHandler;

import cn.hutool.core.lang.Assert;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.PrescriptionRecomDeniedCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;

/**
 * @author Mars
 * @date 2023/9/9 10:26
 */
@Api("推荐处方审核未通过工单完成")
@Component
public class PrescriptionRecomDeniedCompleteEventHandler extends BaseCompleteEventHandler<PrescriptionRecomDeniedCompleteEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public PrescriptionRecomDeniedCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, PrescriptionRecomDeniedCompleteEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PrescriptionRecomDeniedCompleteEventReq, Object> event) {
        checkParam(event);
        PrescriptionRecomDeniedCompleteEventReq request = event.request();

        WorkorderInfo workorderInfo = getPrescriptionRecomDeniedWorkOrder(request.getUcDoctorId(), request.getPrescriptionRecomSn());
        Asserts.notNull(workorderInfo, "找不到对应的推荐处方审核未通过工单，无法完成");

        // 更新工单信息
        updateWorkOrderInfo(workorderInfo);

        // 保存工单流程
        saveWorkOrderProcess(workorderInfo, request);

        // 完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, event.request().getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    public WorkorderInfo getPrescriptionRecomDeniedWorkOrder(Long ucDoctorId, String prescriptionRecomSn) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.PRESCRIPTION_RECOM_DENIED.getCode());
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.in("state", globalCommonEventHandler.getPendingState());
        queryWrapper.eq("type", WorkOrderType.BD_REPLY.getCode());
        queryWrapper.eq("extra_info->'$.prescriptionRecomSn'", prescriptionRecomSn);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, PrescriptionRecomDeniedCompleteEventReq request) {
        String processTitle = StringUtils.defaultString(request.getProcessTitle(), ProcessTitleConstant.BD_OTHER_COMPLETE);
        WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT, WorkOrderState.FINISHED, processTitle);
    }

    public void checkParam(WorkOrderEvent<PrescriptionRecomDeniedCompleteEventReq, Object> event) {
        Asserts.notNull(event);
        PrescriptionRecomDeniedCompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getRequestId(), "事件请求id不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Assert.notNull(request.getPrescriptionRecomSn(), "推荐处方编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

}
