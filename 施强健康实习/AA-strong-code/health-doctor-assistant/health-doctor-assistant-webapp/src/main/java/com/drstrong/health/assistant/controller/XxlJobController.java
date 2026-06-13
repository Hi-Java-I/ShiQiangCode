package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.dto.FollowupTaskEventJobDTO;
import com.drstrong.health.assistant.job.*;
import com.drstrong.health.assistant.model.dto.*;
import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/9
 */
@RestController
@Slf4j
@RequestMapping("/inner/timedTask/doctorAssistant")
public class XxlJobController {

    @Autowired
    private AllotWorkOrderJob allotWorkOrderJob;

    @Autowired
    private PrivateRecordJob privateRecordJob;

    @Autowired
    private ClearPastScheduleUnReadCountJob unReadCountJob;

    @Autowired
    private ReminderCreateEventJob reminderCreateEventJob;

    @Autowired
    private ToBeReceivedCreateEventJob toBeReceivedCreateEventJob;

    @Autowired
    private CureReserveCreateEventJob cureReserveCreateEventJob;

    @Autowired
    private LeTaoScheduleCountMsgJob leTaoScheduleCountMsgJob;

    @Autowired
    private WorkerOrderJob workerOrderJob;

    @Autowired
    private OpenReservationCreateEventJob openReservationCreateEventJob;

    @Autowired
    private TomorrowClinicCreateEventJob tomorrowClinicCreateEventJob;

    @Autowired
    private ReserveNotCompletedCreateEventJob reserveNotCompletedCreateEventJob;

    @Autowired
    private FollowupDateUnConfirmCreateEventJob followupDateUnConfirmCreateEventJob;

    @Autowired
    private FollowupTrackCreateEventJob followupTrackCreateEventJob;

    @Autowired
    private EffectivenessEvalCreateEventJob effectivenessEvalCreateEventJob;

    @Autowired
    private InvalidWorkOrderJob invalidWorkOrderJob;

    @Autowired
    private SupplementMedicalRecordCreateEventJob supplementMedicalRecordCreateEventJob;

    @Autowired
    private NewFollowUpPlanCardSendEventJob newFollowUpPlanCardSendEventJob;
    @Autowired
    private WorkOrderStatisticsService workOrderStatisticsService;
    @Resource
    private IDataAnalyseService dataAnalyseService;

    @Resource
    private IWorkOrderService workOrderService;

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Resource
    private DoctorAssistantAutoRestJob doctorAssistantAutoRestJob;

    @Resource
    private WorkOrderRollBackInfoJob workOrderRollBackInfoJob;

    @Resource
    private RequireFollowCancelByCureReserveEventJob requireFollowCancelByCureReserveEventJob;

    @Resource
    private RequireFollowCreateGeneratedEventJob requireFollowCreateGeneratedEventJob;

    @Resource
    private RequireFollowPreGeneratedEventJob requireFollowPreGeneratedEventJob;

    @Resource
    private IHelpPatientService helpPatientService;

    @Resource
    private IBacklogService backlogService;

    @Resource
    private HospitalFollowupWorkOrderEventJob hospitalFollowupWorkOrderEventJob;


    @RequestMapping("/startAllotWorkOrder")
    public ReturnT<String> startAllotWorkOrder(String param) {
        return allotWorkOrderJob.startAllotWorkOrder(param);
    }

    @RequestMapping("/startPrivateChatRecord")
    public ReturnT<String> startPrivateChatRecord(String param) {
        return privateRecordJob.startPrivateChatRecord(param);
    }

    @RequestMapping("/startClearPastScheduleUnReadCount")
    public ReturnT<String> startClearPastScheduleUnReadCount(String param) {
        return unReadCountJob.startClearPastScheduleUnReadCount(param);
    }

    @RequestMapping("/startReminderCreateEventJob")
    public ReturnT<String> startReminderCreateEventJob(String param) {
        return reminderCreateEventJob.startReminderCreateEventJob(param);
    }

    @RequestMapping("/startToBeReceivedCreateEventJob")
    public ReturnT<String> startToBeReceivedCreateEventJob(String param) {
        return toBeReceivedCreateEventJob.startToBeReceivedCreateEventJob(param);
    }

    @RequestMapping("/startCureReserveCreateEventJob")
    public ReturnT<String> startCureReserveCreateEventJob() {
        return cureReserveCreateEventJob.startCureReserveCreateEventJob();
    }

    @RequestMapping("/startLeTaoScheduleCountMsgJob")
    public ReturnT<String> startLeTaoScheduleCountMsgJob(String param) {
        return leTaoScheduleCountMsgJob.startReminderCreateEventJob(param);
    }

    @RequestMapping("/startWorkerOrderStatusChangeJob")
    public ReturnT<String> startWorkerOrderStatusChangeJob(@RequestBody Integer param) {
        return workerOrderJob.startWorkerOrderStatusChangeJob(param);
    }

    @RequestMapping("/signWorkOrder")
    public ReturnT<String> signWorkOrder(@RequestParam(value = "timeFrom",required = false)    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8") Date timeFrom,
                                         @RequestParam(value = "timeTo",required = false)    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8") Date timeTo) {
        log.info("定时任务生成签收工单 timeFrom:{}  timeTo:{}",timeFrom,timeTo);
        workOrderService.createSignWorkOrder(timeFrom,timeTo);
        return ReturnT.SUCCESS;
    }

    @RequestMapping("/initDoctorAssistantDataAnalyse")
    public Result<Void> initDoctorAssistantDataAnalyse(@RequestParam(value =   "isFirst", defaultValue = "false") Boolean isFirst) {
        log.info("数据中心月统计 isFirst：{}", isFirst);
        dataAnalyseService.initDoctorAssistantDataAnalyse(isFirst);
        return Result.success();
    }

    @RequestMapping("/syncDataAnalyse")
    public Result<Void> syncDataAnalyse(@RequestBody(required = false) Long time) {
        log.info("医生助手信息检查:{}", time);
        dataAnalyseService.initCheck(time);
        log.info("开始更新医生助手坐班时长 time:{}", time);
        dataAnalyseService.syncWorkTime(time);
        log.info("开始更新有效工单 time:{}", time);
        dataAnalyseService.syncEffectiveWork(time);
        log.info("开始更新工单积分 time:{}", time);
        dataAnalyseService.syncWorkPoints(time);
        log.info("开始更新完成工单数量 time:{}", time);
        dataAnalyseService.syncFinishWork(time);
        log.info("数据中心数据统计完成! time:{}", time);
        dataAnalyseService.syncSatisfactionEvaluation(time);
        log.info("更新满意的评价完成! time:{}", time);
        return Result.success();
    }


    /**
     * @param workOrderBusinessType {@link cn.strong.letao.work.order.constants.WorkOrderBusinessType}
     * xxljob 根据不同的WorkOrderBusinessType来配置定时任务
     * 定时任务1：复诊提醒工单数据处理，每天12点30执行，传类型6 cn.strong.letao.work.order.constants.WorkOrderBusinessType#REMINDER
     *
     * @return
     */
    @RequestMapping("/workOrderDataPre")
    public Result<Void> workOrderDataPre(@RequestParam(value = "workOrderBusinessType", required = false) Integer workOrderBusinessType) {
        log.info("工单数据处理开始，工单类型：{}", workOrderBusinessType);
        if(null == workOrderBusinessType){
            log.info("工单类型为空！");
            return Result.success();
        }
        workOrderService.workOrderDataPre(workOrderBusinessType);
        log.info("工单数据处理完成，工单类型：{}", workOrderBusinessType);
        return Result.success();
    }


    /**
     * @param workOrderBusinessType {@link cn.strong.letao.work.order.constants.WorkOrderBusinessType}
     * xxljob 根据不同的WorkOrderBusinessType来配置定时任务
     * 定时任务1：复诊提醒工单数据处理，每天12点30执行，传类型6 cn.strong.letao.work.order.constants.WorkOrderBusinessType#REMINDER
     *
     * @return
     */
    @RequestMapping("/workOrderCreate")
    public Result<Void> workOrderCreate(@RequestParam(value = "workOrderBusinessType", required = false) Integer workOrderBusinessType) {
        log.info("工单创建，工单类型：{}", workOrderBusinessType);
        if(null == workOrderBusinessType){
            log.info("工单类型为空！");
            return Result.success();
        }
        workOrderService.workOrderCreate(workOrderBusinessType);
        log.info("工单创建完成，工单类型：{}", workOrderBusinessType);
        return Result.success();
    }

    @Deprecated
    @RequestMapping("/effectiveFollowing")
    public Result<Void> effectiveFollowing() {
        log.info("批量失效疗效跟踪（待推送）====== 开始");
        Integer count = workOrderService.effectiveFollowing();
        log.info("批量失效疗效跟踪（待推送）====== 结束 count:{}",count);
        return Result.success();
    }

    @RequestMapping("/startOpenReservationCreateEventJob")
    public ReturnT<String> startOpenReservationCreateEventJob(String param) {
        return openReservationCreateEventJob.startOpenReservationCreateEventJob(param);
    }

    @RequestMapping("/startTomorrowClinicCreateEventJob")
    public ReturnT<String> startTomorrowClinicCreateEventJob(String param) {
        return tomorrowClinicCreateEventJob.startTomorrowClinicCreateEventJob(param);
    }

    @RequestMapping("/startReserveNotCompletedCreateEventJob")
    public ReturnT<String> startReserveNotCompletedCreateEventJob(String param) {
        return reserveNotCompletedCreateEventJob.startReserveNotCompletedCreateEventJob(param);
    }

    @PostMapping("/startAllotDaWorkOrder")
    public ReturnT<String> startAllotDaWorkOrder(String param) {
        return allotWorkOrderJob.startAllotDaWorkOrder(param);
    }

    @PostMapping("/startTimelyAllotDaWorkOrder")
    public ReturnT<String> startTimelyAllotDaWorkOrder(@RequestParam(value = "workOrderId", required = false) String workOrderId, @RequestParam(value = "erpSnList", required = false) List<String> erpSnList) {
        return allotWorkOrderJob.startTimelyAllotDaWorkOrder(workOrderId, erpSnList);
    }

    @RequestMapping("/startDaWarningTip")
    public ReturnT<String> startDaWarningTip(String param) {
        return allotWorkOrderJob.startDaWarningTip(param);
    }

    @RequestMapping("/startDaWarningNotAllotDeal")
    public ReturnT<String> startDaWarningNotAllotDeal(String param) {
        return allotWorkOrderJob.startDaWarningNotAllotDeal(param);
    }

    @RequestMapping("/startFollowupDateUnConfirmCreateEventJob")
    public ReturnT<String> startFollowupDateUnConfirmCreateEventJob(String param) {
        return followupDateUnConfirmCreateEventJob.startFollowupDateUnConfirmCreateEventJob(param);
    }

    @PostMapping("/startFollowupTrackCreateEventJob")
    public ReturnT<String> startFollowupTrackCreateEventJob(@RequestBody FollowupTaskEventJobDTO dto) {
        return followupTrackCreateEventJob.startFollowupTrackCreateEventJob(dto);
    }

    @RequestMapping("/startAmFollowUpReminder")
    public ReturnT<String> startAmFollowUpReminder(String param) {
        return reminderCreateEventJob.startAmFollowUpReminderEventJob(param);
    }

    @RequestMapping("/startPmFollowUpReminder")
    public ReturnT<String> startPmFollowUpReminder(String param) {
        return reminderCreateEventJob.startPmFollowUpReminderEventJob(param);
    }

    @RequestMapping("/startEffectivenessEvalCreateEventJob")
    public ReturnT<String> startEffectivenessEvalCreateEventJob(String param) {
        return effectivenessEvalCreateEventJob.startEffectivenessEvalCreateEventJob(param);
    }

    @RequestMapping("/startInvalidWorkOrderJob")
    public ReturnT<String> startInvalidWorkOrderJob(String param) {
        return invalidWorkOrderJob.startInvalidWorkOrderJob(param);
    }

    /**
     * 强制回滚挂起工单
     *
     * @param param
     * @return
     */
    @RequestMapping("/startForceRollbackSuspendWorkOrder")
    public ReturnT<String> startForceRollbackSuspendWorkOrder(String param) {
        return workOrderService.startForceRollbackSuspendWorkOrder(param);
    }

    /**
     * 坐班状态全部改为休息中
     * 定时任务关闭  @Since 2024-08-20 产品要求关闭该定时任务  有其他方式处理回滚
     * @param param
     * @return
     */
    @Deprecated
    @RequestMapping("/startForceAllDaToRest")
    public ReturnT<String> startForceAllDaToRest(String param) {
        return workOrderService.startForceAllDaToRest(param);
    }

    /**
     * 工单失效事件V2：未回复
     *
     * @param param
     * @return
     */
    @RequestMapping("/startInvalidWorkOrders/noResponse")
    public ReturnT<String> startInvalidWorkOrdersNoResponse(String param) {
        String result = doctorAssistantMqService.startInvalidWorkOrdersNoResponse(param);
        return new ReturnT<>(result);
    }

    /**
     * 工单失效事件V2：复诊日期到期
     *
     * @param param
     * @return
     */
    @RequestMapping("/startInvalidWorkOrders/reserveOverTime")
    public ReturnT<String> startInvalidWorkOrdersReserveOverTime(String param) {
        String result = doctorAssistantMqService.startInvalidWorkOrdersReserveOverTime(param);
        return new ReturnT<>(result);
    }

    /**
     * 工单失效事件V2：中西药处方状态变为已失效、已作废
     * 目前一天大概500多数据生成
     * @param param
     * @return
     */
    @RequestMapping("/startInvalidWorkOrders/recomInvalid")
    public ReturnT<String> startInvalidWorkOrdersRecomInvalid(String param) {
        String result = doctorAssistantMqService.startInvalidWorkOrdersRecomInvalid(param);
        return new ReturnT<>(result);
    }

    /**
     * 强制回滚挂起工单 check
     *
     * @param param
     * @return
     */
    @RequestMapping("/startForceRollbackSuspendWorkOrder/check")
    public ReturnT<String> startForceRollbackSuspendWorkOrderCheck(String param) {
        return workOrderService.startForceRollbackSuspendWorkOrderCheck(param);
    }

    /**
     * 强制回滚挂起工单 check
     *
     * @param param
     * @return
     */
    @RequestMapping("/startSupplementMedicalRecordCreateEventJob")
    public ReturnT<String> startSupplementMedicalRecordCreateEventJob(String param) {
        return supplementMedicalRecordCreateEventJob.startSupplementMedicalRecordCreateEventJob(param);
    }


    /**
     * 复诊提醒AI智能体
     *
     * @param dto
     * @return
     */
    @PostMapping("/startAiFollowupReminderTomorrowJob")
    public ReturnT<String> startAiFollowupReminderTomorrow(@RequestBody NewFollowupReminderTomorrowDTO dto) {
        return reminderCreateEventJob.startAiFollowupReminderTomorrowEventJob(dto);
    }

    /**
     * 医生自动休息定时任务
     * @param param
     * @return
     */
    @PostMapping("/startDoctorAssistantAutoRestJob")
    public Result<Void> startDoctorAssistantAutoRestJob(String param) {
        doctorAssistantAutoRestJob.handleDoctorAssistantAutoRest();
        return Result.success();
    }

    /**
     * 工单回滚信息更新定时任务
     * @param param
     * @return
     */
    @PostMapping("/startWorkOrderRollBackInfoJob")
    public Result<Void> startWorkOrderRollBackInfoJob(String param) {
        workOrderRollBackInfoJob.handleWorkOrderRollBackInfo();
        return Result.success();
    }

    /**
     * 复诊提醒处理前失效
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping("/startFollowUpRemindDealBeforeNoEffect")
    public ReturnT<Void> startFollowUpRemindDealBeforeNoEffect(@RequestParam(value = "startTime",required = false) String startTime,@RequestParam(value = "endTime",required = false) String endTime) {
        workOrderService.startFollowUpRemindDealBeforeNoEffect(startTime,endTime);
        return new ReturnT<>();
    }

    /**
     *
     * @param ucDoctorIds
     * @return
     */
    @GetMapping("/startfollowUpRemindCreateDaOrder")
    public ReturnT<Void> startfollowUpRemindCreateDaOrder(@RequestParam(value = "ucDoctorIds",required = false) List<Long> ucDoctorIds) {
        workOrderService.startFollowUpRemindCreateDaOrder(ucDoctorIds);
        return new ReturnT<>(null);
    }

    /**
     * 疗效跟踪卡片定时任务发放
     * @param
     * @return
     */
    @PostMapping("/startNewFollowupPlanCardJob")
    public ReturnT<String> startNewFollowupPlanCardJob(@RequestBody NewFollowupPlanCardSendLimitDTO dto) {
        return newFollowUpPlanCardSendEventJob.startNewFollowupPlanCardJob(dto);
    }

    /**
     * 需求跟踪工单预生产，执行前一天的操作，凌晨执行00：01执行
     * @param
     * @return
     */
    @PostMapping("/preGeneratedRequireFollow")
    public ReturnT<String> preGeneratedRequireFollow(@RequestBody RequireFollowEventJobLimitDTO dto) {
        return requireFollowPreGeneratedEventJob.preGeneratedRequireFollow(dto);


    }

    /**
     * 预约单生成，取消推送需求跟踪数据定时任务，执行前一天数据，凌晨3点执行
     * @param
     * @return
     */
    @PostMapping("/cancelRequireFollowByCureReserve")
    public ReturnT<String> cancelRequireFollowAccordCureReserve(@RequestBody RequireFollowEventJobLimitDTO dto) {
        return requireFollowCancelByCureReserveEventJob.cancelRequireFollowByCureReserve(dto);
    }

    /**
     * 实际生成需求跟踪后续操作
     * @param
     * @return
     */
    @PostMapping("/createGeneratedRequireFollow")
    public ReturnT<String> createGeneratedRequireFollow(@RequestBody RequireFollowEventJobLimitDTO dto) {
        return requireFollowCreateGeneratedEventJob.createGeneratedRequireFollow(dto);
    }
    /**
     * 疗效反馈卡片定时任务发放
     * @param
     * @return
     */
    @PostMapping("/startFollowupFeedbackPlanCardJob")
    public Result<Void> startFollowupFeedbackPlanCardJob(@RequestBody FollowupFeedbackPlanSendDTO dto) {
        helpPatientService.sendFollowingFeedbackCard(dto);
        return Result.success();
    }

    /**
     * 失效医生待办任务
     * @param
     * @return
     */
    @PostMapping("/invalidBacklog")
    public Result<Void> invalidBacklog(@RequestBody FollowupFeedbackPlanSendDTO dto) {
        backlogService.invalidBacklog(dto);
        return Result.success();
    }

    /**
     * 失效三方调用健康接口生成的医生待办
     */
    @PostMapping("/invalidThirdPartyHealthTaskBacklogJob")
    public Result<Void> invalidThirdPartyHealthTaskBacklogJob(String param) {
        backlogService.invalidThirdPartyHealthTaskBacklogJob(param);
        return Result.success();
    }

    /**
     * 失效医生团队待接诊过期代办
     * @param
     * @return
     */
    @PostMapping("/invalidDoctorTeamConsultBacklog")
    public Result<Void> invalidDoctorTeamConsultBacklog(@RequestBody FollowupFeedbackPlanSendDTO dto) {
        backlogService.invalidDoctorTeamConsultBacklog(dto);
        return Result.success();
    }

    /**
     * 生成随访任务工单定时任务
     * @param
     * @return
     */
    @PostMapping("/createHospitalFollowupWorkOrderJob")
    public Result<Void> createHospitalFollowupWorkOrderJob(@RequestBody HospitalFollowupWorkOrderCreateDTO dto) {
        hospitalFollowupWorkOrderEventJob.createHospitalFollowupWorkOrderJob(dto);
        return Result.success();
    }
    @PostMapping("/healthManageWarnPushJob")
    public Result<Void> healthManageWarnPushJob() {
        workOrderStatisticsService.healthManageWarnPushJob();
        return Result.success();
    }
}
