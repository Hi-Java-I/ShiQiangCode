package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 定时任务实现
 *
 */
public interface IWorkOrderTaskService {

    void createToBeReceivedCreateEvent();

    /**
     * @title 复诊预约优化迭代
     * @description 开通预约工单定时任务
     * @author liping
     * @create 2023/8/25
     * @version 1.0
     */
    void createOpenReservationCreateEvent();

    /**
     * @title 复诊预约优化迭代
     * @description 明日就诊工单定时任务
     * @author liping
     * @create 2023/8/28
     * @version 1.0
     */
    void createTomorrowClinicCreateEvent();

    /**
     * @title 复诊预约优化迭代
     * @description 预约未完成工单定时任务
     * @author liping
     * @create 2023/8/29
     * @version 1.0
     */
    void createReserveNotCompletedCreateEvent();

    /**
     * 定时任务：分配工单
     */
    void allotDaWorkOrder();


    /**
     * @title 定时任务：预警消息提醒
     * @description
     * @author liping
     * @create 2023/11/2
     * @version 1.0
     */
    void daWarningTip();

    void daWarningNotAllotDeal();

    /**
     * 定时任务-复诊日期未确认工单
     */
    void followupDateUnConfirmCreateEvent(LocalDate localDate);

    /**
     * 定时任务-复诊跟踪工单
     */
    void followupTrackCreateEvent(LocalDate localDate, List<Long> ucDoctorIds);

    /**
     * 定时任务-疗效判定工单
     */
    void effectivenessEvalCreateEvent();

    /**
     * 定时任务-有效扫码工单
     * 上午9点
     */
    void effectiveScanCodeCreateEvent(LocalDate localDate);

    void invalidWorkOrder();

    void supplementMedicalRecordCreateEvent(LocalDate localDate);

    void timelyAllotDaWorkOrder(String workOrderId, List<String> erpSnList);

    void allotTip(WorkOrderInfoResp workOrderInfoResp, Long belongUserId, Map<String, String> extraInfo);

    void allotWorkOrder(WorkOrderInfoResp workOrderInfoResp, DaDoctorAssistantVO daDoctorAssistantVO, Map<String, String> extraInfo);

}
