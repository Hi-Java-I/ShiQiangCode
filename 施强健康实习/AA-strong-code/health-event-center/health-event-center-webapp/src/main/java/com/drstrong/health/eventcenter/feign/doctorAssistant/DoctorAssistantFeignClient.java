package com.drstrong.health.eventcenter.feign.doctorAssistant;

import com.drstrong.health.assistant.LeTaoWorkOrderMqMsg;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.*;
import com.drstrong.health.common.mq.workOrder.business.*;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.common.uaa.UserMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT, url = "${feign.url.doctor.assistant}")
public interface DoctorAssistantFeignClient {

    @PostMapping(value = "/inner/mq/doctorAssistant/backlogCureReserve")
    Result<Void> backlogCureReserve(@RequestBody BacklogMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/expireOrder")
    void expireOrder(@RequestBody DoctorAssistantMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/generateOrder")
    void generateOrder(@RequestBody DoctorAssistantMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/loginNotification")
    void loginNotification(@RequestBody UserMessage message);

    @PostMapping(value = "/inner/mq/doctorAssistant/doctorAssistant24hLogoutNotification")
    void doctorAssistant24hLogoutNotification(@RequestBody DoctorAssistant24hLogOutUserMessage message);

    @PostMapping(value = "/inner/mq/doctorAssistant/logoutNotification")
    void logoutNotification(@RequestBody UserMessage message);

    @PostMapping(value = "/inner/mq/doctorAssistant/sendRecord")
    void sendRecord(@RequestBody SendPatientDiseaseMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/chatRecord")
    void chatRecord(@RequestBody ChatRecordMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/dockingEvent")
    void dockingEvent(@RequestBody ChatRecordMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/generateSchedule")
    void generateSchedule(@RequestBody ScheduleGenerateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/modifySchedule")
    void modifySchedule(@RequestBody ScheduleModifyMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/followupPlanToBeConfirmed")
    void createFollowupPlanConfirmedWorkOrder(@RequestBody FollowupPlanToBeConfirmedMqMsg message);


    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/efficacyTracking")
    void efficacyTracking(@RequestBody FollowupPlanToBeConfirmedMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/privateChatWorkOrder")
    void privateChatWorkOrder(@RequestBody PrivateChatWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/privateChatWorkOrderDelay")
    void privateChatWorkOrderDelay(@RequestBody PrivateChatWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/privateChatWorkOrderCreateRightNow")
    void privateChatWorkOrderCreateRightNow(@RequestBody PrivateChatWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/privateChatDoctorWorkOrder")
    void privateChatDoctorWorkOrder(@RequestBody PrivateChatWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/privateChatDoctorWorkOrderDelay")
    void privateChatDoctorWorkOrderDelay(@RequestBody PrivateChatWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/handleWorkOrder")
    void innerHandleWorkOrder(@RequestBody HandleWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/sendEventHandle")
    void sendEventHandle(@RequestBody WorkOrderEventRequest request);

    @PostMapping(value = "/inner/mq/doctorAssistant/signForCreateMqMsg")
    void signForCreateMqMsg(@RequestBody SignForCreateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/signForFollowupCreateMqMsg")
    void signForFollowupCreateMqMsg(@RequestBody SignForFollowupCreateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/signForAssistantCreateMqMsg")
    void signForAssistantCreateMqMsg(@RequestBody SignForAssistantCreateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/signForCompleteMqMsg")
    void signForCompleteMqMsg(@RequestBody SignForCompleteMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/followUpRemindCreateMqMsg")
    void followUpRemindCreateMqMsg(@RequestBody FollowUpRemindCreateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/effectivenessCreateMqMsg")
    void effectivenessCreateMqMsg(@RequestBody EffectivenessCreateMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/effectivenessInvalidMqMsg")
    void effectivenessInvalidMqMsg(@RequestBody EffectivenessInvalidMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/bizCompleteEventDealImpl")
    void bizCompleteEventDealImpl(@RequestBody BizCompleteWorkOrderMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/followingPushCompletedEventReqMqMsg")
    void followingPushCompletedEventReqMqMsg(@RequestBody FollowingPushCompletedEventReqMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/signForInvalidEventMqMsg")
    void signForInvalidEventMqMsg(@RequestBody SignForInvalidEventMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/requireMedicationWorkOrderMsg")
    void requireMedicationWorkOrderMsg(@RequestBody RequireMedicationWorkOrderMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/renewalApplicationCreateEvent")
    void renewalApplicationCreateEvent(@RequestBody RenewalApplicationCreateEventMsg message);

    /**
     * 公共工单失效事件
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/commonInvalidEventMqMsg")
    void commonInvalidEventMqMsg(@RequestBody CommonInvalidEventMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/commonImEventMqMsg")
    void commonImEventMqMsg(@RequestBody CommonImEventMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/bdScheduleHandle")
    void bdScheduleHandle(@RequestBody ScheduleHandleMqMsg msg);


    /**
     * 工单完成时绩效相关计算逻辑
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/workOrderPoint")
    void workOrderPoint(@RequestBody WorkCompleteMsg msg);

    /**
     * 满意度评价卡片逻辑
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/pushEvaluation")
    void pushEvaluation(@RequestBody EvaluationPushMqMsg msg);

    /**
     * 疗效跟踪(待跟进)
     * @param message
     */
    @Deprecated
    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/followingCreate")
    void followingCreateEvent(@RequestBody FollowupPlanToBeConfirmedMqMsg message);

    /**
     * 新疗效跟踪
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/newFollowingCreate")
    void newFollowingCreateEvent(@RequestBody FollowupPlanToBeConfirmedMqMsg message);

    /**
     * 疗效判定工单失效事件
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/effectivenessEvalInvalidEvent")
    void effectivenessEvalInvalidEvent(@RequestBody PostSaleFinishInvalidMedicationMqMsg message);


    /**
     * 新增用户事件
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant//addNewDa")
    void addNewDa(@RequestBody UserMessage message);

    /**
     * 生成预约病历工单事件
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/reserveMedicalRecordCreateEventMsg")
    void reserveMedicalRecordCreateEventMsg(@RequestBody ReserveMedicalRecordCreateEventMqMsg message);

    /**
     * 分配一条工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/allocateOneWorkOrder")
    void allocateOneWorkOrder(AllocateOneWorkOrderMqMsg message);

    /**
     * 处理健管等待分配列表
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/dealWaitingForWorkOrder")
    void dealWaitingForWorkOrder(DaWorkOrderPoolDealMqMsg message);

    /**
     * 处理患者回复工单信息
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/updatePatientReplyWorkOrderRelation")
    void updatePatientReplyWorkOrderRelation(PatientReplyWorkOrderMqMsg message);

    /**
     * 坐班状态切换为休息中工单回滚
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/restRollbackWorkOrder")
    void restRollbackWorkOrder(RestRollbackWorkOrderMqMsg message);

    /**
     * 回滚处理中工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/rollbackDoingWorkOrder")
    void rollbackDoingWorkOrder(RollbackDoingWorkOrderMqMsg message);

    /**
     * 处理中工单超出上限，回滚一条工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/rollbackOneWorkOrder")
    void rollbackOneWorkOrder(RollbackOneWorkOrderMqMsg message);

    /**
     * 回滚待处理工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/rollbackPendingWorkOrder")
    void rollbackPendingWorkOrder(RollbackPendingWorkOrderMqMsg message);

    /**
     * 登录获取预警提示弹框
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/pullingWarningTip")
    void pullingWarningTip(WarningTipByPullingMqMsg message);

    /**
     * 处理私聊工单标记
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/dealPrivateChatWorkOrderFlag")
    void dealPrivateChatWorkOrderFlag(DealPrivateChatWorkOrderFlagMqMsg message);

    /**
     * 检查满意度评价
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/satisfactionEvaluationCheck")
    void satisfactionEvaluationCheck(SatisfactionEvaluationInvalidCheckMqMsg message);

    /**
     * 生成复诊日期不同意工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createFollowupDateDisagree")
    void createFollowupDateDisagree(@RequestBody FollowupDateDisagreeOrUnConfirmCreateMqMsg message);

    /**
     * 失效复诊日期不同意工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidFollowupDateDisagree")
    void invalidFollowupDateDisagree(@RequestBody FollowupDateDisagreeOrUnConfirmInvalidMqMsg message);

    /**
     * 失效复诊日期待确认工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidFollowupDateUnConfirm")
    void invalidFollowupDateUnConfirm(@RequestBody FollowupDateDisagreeOrUnConfirmInvalidMqMsg message);

    /**
     * 失效复诊跟踪工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidFollowupTrack")
    void invalidFollowupTrack(@RequestBody FollowupTrackInvalidMqMsg message);

    /**
     * 生成待添加复诊日期工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createToAddFollowupDate")
    void createToAddFollowupDate(@RequestBody ToAddFollowupDateCreateMqMsg message);

    /**
     * 失效待添加复诊日期工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidToAddFollowupDate")
    void invalidToAddFollowupDate(@RequestBody ToAddFollowupDateInvalidEventMqMsg message);

    /**
     * 失效补充诊疗记录工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidSupplementMedicalRecord")
    void invalidSupplementMedicalRecord(@RequestBody SupplementMedicalRecordInvalidMqMsg message);

    /**
     * 生成补充诊疗记录工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createSupplementMedicalRecord")
    void createSupplementMedicalRecord(@RequestBody SupplementMedicalRecordCreateMqMsg message);

    /**
     * 待接诊工单创建
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/toBeReceivedCreateEvent")
    void toBeReceivedCreateEvent(@RequestBody ToBeReceivedCreateEventMqMsg message);

    /**
     * 生成有效扫码工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createEffectiveScanCode")
    void createEffectiveScanCode(@RequestBody EffectiveScanCodeCreateMqMsg message);

    /**
     * 失效有效扫码工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidEffectiveScanCode")
    void invalidEffectiveScanCode(@RequestBody EffectiveScanCodeInvalidMqMsg message);

    /**
     * 异步查询工单列表
     *
     * @return
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/asynWorkOrderPageList")
    Result<Void> doGetAsynWorkOrderPageList(@RequestBody LeTaoWorkOrderMqMsg leTaoWorkOrderMqMsg);

    /**
     * 发送疗效跟踪卡片
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendNewFollowingCard")
    void sendNewFollowingCard(@RequestBody SendNewFollowEventMqMsg message);

    /**
     * 完成处方审核未通过工单
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/completePrescriptionRecomDenied")
    void completePrescriptionRecomDenied(@RequestBody PrescriptionRecomDeniedCompleteMqMsg message);

    /**
     * 自动完成工单(BD或DA)
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/workOrderAutoComplete")
    void workOrderAutoComplete(@RequestBody WorkOrderAutoCompleteMqMsg message);

    /**
     * 自动完成工单(BD或DA)
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/followupRemindSubTask")
    void followupRemindSubTask(@RequestBody FollowUpReminderSubTaskMqMsg message);
    /**
     * 创建监管工单
     */
    @PostMapping(value = "/inner/doctor/register/send-to-assistant")
    Result sendWorkOrderToAssistant(@RequestBody CreateDoctorRegisterOrderRequest request);
    /**
     * 关闭监管工单
     */
    @PostMapping(value = "/inner/doctor/register/close-order")
    Result close(@RequestBody MsgReadNotifyMqMsg request);

    @PostMapping(value = "/inner/mq/doctorAssistant/commonInvalidWorkOrderV2")
    void commonInvalidWorkOrderV2(@RequestBody BizInvalidCommonMqMsg message);

    /**
     * 预约单状态变更事件
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/cureReserveChangeEvent")
    void cureReserveChangeEvent(@RequestBody CureReserveChangeMqMsg message);

    /**
     * 医生自动休息操作
     * @param message
     @PostMapping(value = "/inner/mq/doctorAssistant/commonInvalidWorkOrderV2")
     void commonInvalidWorkOrderV2(@RequestBody BizInvalidCommonMqMsg message);
     /**
      * 创建监管工单
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/doctorAssistantRest")
    void doctorAssistantRest(@RequestBody DoctorAssistantRestMsg message);

    /**
     * 售后取消失效工单
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/postSaleOrderInvalidEvent")
    void postSaleOrderInvalidEvent(@RequestBody PostsaleOrderInvalidEventMqMsg message);

    /**
     * 发放疗效反馈卡片事件
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendFollowFeedbackCardEvent")
    void sendFollowFeedbackCardEvent(SendFollowFeedbackCardEventMqMsg message);

    /**
     * 协定方待审核事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createPrescriptionAudit")
    void createPrescriptionAuditPass(@RequestBody PrescriptionAuditPassMqMsg message);

    /**
     * 协定方医生审核不通过事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createPrescriptionAuditNotPass")
    void createPrescriptionAuditNotPass(@RequestBody PrescriptionAuditNotPassMqMsg message);

    /**
     * 协定方待审核失效事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidPrescriptionAudit")
    void invalidPrescriptionAudit(@RequestBody InvalidPrescriptionAuditMqMsg message);

    /**
     * 协定方待审核完成事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/completePrescriptionAudit")
    void completePrescriptionAudit(@RequestBody CompletePrescriptionAuditMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/backlogPrescriptionAudit")
    void backlogPrescriptionAudit(@RequestBody BacklogMqMsg message);

    /**
     * 发放疗效跟踪卡片事件
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendNewFollowUpPlanCardEvent")
    void sendNewFollowUpPlanCardEvent(SendNewFollowUpPlanCardEventMqMsg message);

    /**
     * 新疗效判定工单自动完成事件
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/effectivenessCompleteMqMsg")
    void effectivenessCompleteMqMsg(@RequestBody EffectivenessCompleteMqMsg message);

    /**
     * 复诊提醒bd工单创建
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendNewFollowUpReminderTomorrowWorkOrder")
    void sendNewFollowUpReminderTomorrowWorkOrder(@RequestBody FollowUpReminderBdWorkOrderMqMsg message);

    /**
     * 开启全病程周期
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/startDiseaseCourseCycle")
    Result<Void> startDiseaseCourseCycle(StartDiseaseCourseCycleMqMsg message);

    /**
     * 关闭全病程周期
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/stopDiseaseCourseCycle")
    Result<Void> stopDiseaseCourseCycle(StopDiseaseCourseCycleMqMsg message);

    /**
     * 疗效反馈工单创建
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/followingFeedbackCreate")
    void followingFeedbackCreate(@RequestBody FollowingFeedbackCreateMqMsg message);


    /**
     * 发起售后-疗效跟踪/反馈卡片工单失效
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/postSaleOrderCurativeEffectInvalidEvent")
    void postSaleOrderCurativeEffectInvalidEvent(@RequestBody PostsaleOrderCurativeeffectInvalidEventMqMsg message);

    @PostMapping("/inner/mq/doctorAssistant/callRecordCallBack")
    void callRecordCallBack(@RequestBody CallRecordMqMsg callRecordMqMsg);

    /**
     * 需求跟踪工单创建
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createRequireFollowWorkOrder")
    void createRequireFollowWorkOrder(@RequestBody RequireFollowWorkOrderMqMsg message);

    /**
     * 需求跟踪消息发放
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendRequireFollowMessage")
    void sendRequireFollowMessage(@RequestBody RequireFollowSendPartitionMqMsg message);

    /**
     * 判断患者导诊群五分钟内有无说话
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/patientGuideDelayCheckIM")
    void patientGuideDelayCheckIM(@RequestBody PatientGuideDelayCheckIMMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/patientBindDoctor")
    void patientBindDoctor(@RequestBody PatientBindDoctorMqMsg message);

    /**
     * 三方回调添加医生待办
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/backlogThirdPartyByHealthTask")
    void backlogThirdPartyByHealthTask(@RequestBody BacklogMqMsg message);

    /**
     * 三方服务——通用接口——添加/完成/失效医生待办
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/thirdPartyCallBackGenericBacklog")
    Result<Void> thirdPartyCallBackGenericBacklog(@RequestBody BacklogMqMsg message);

    /**
     * 医生团队待接诊代办
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/backlogDoctorTeamConsult")
    Result<Void> backlogDoctorTeamConsult(@RequestBody BacklogMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/handleUnderConsultationWaitForReplyBacklog")
    void handleUnderConsultationWaitForReplyBacklog(@RequestBody CreateUnderConsultationWaitForReplyBacklogMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/completeUnderConsultationWaitForReplyBacklog")
    void completeUnderConsultationWaitForReplyBacklog(@RequestBody MsgReadNotifyDelayMqMsg message);

    /**
     * 刷新医生待办透穿消息
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/refreshDoctorTasks")
    Result<Void> refreshDoctorTasks(@RequestBody BacklogMqMsg message);

    @PostMapping(value = "/inner/mq/doctorAssistant/dealPushBacklogNoticeMq")
    void dealPushBacklogNoticeMq(@RequestBody PushBacklogNoticeMqMsg message);

    /**
     * 合作医院获取每日随访任务工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/buildHospitalFollowWorkOrder")
    void buildHospitalFollowWorkOrder(@RequestBody HospitalFollowSendPartitionMqMsg message);

    /**
     * 合作医院随访任务工单失效事件
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidHospitalFollowupWorkOrder")
    void invalidHospitalFollowupWorkOrder(@RequestBody HospitalFollowInvalidMqMsg message);

    /**
     * 处方待购数量工单创建
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createPrescriptionWaitPurchaseNum")
    void createPrescriptionWaitPurchaseNum(@RequestBody PrescriptionPurchaseNumReminderMqMsg message);

    /**
     * 处方待购数量工单失效
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/invalidPrescriptionWaitPurchaseNum")
    void invalidPrescriptionWaitPurchaseNum(@RequestBody PrescriptionPurchaseNumInvalidMqMsg message);

    /**
     * 创建复诊跟踪智能体
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createAiFollowupTaskScene")
    void createAiFollowupTaskScene(@RequestBody AiFollowupTaskSendPartitionMqMsg message);

    /**
     * 创建复诊跟踪工单
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createFollowupTrackWorkOrder")
    void createFollowupTrackWorkOrder(@RequestBody FollowupCreateWorkOrderMqMsg message);

    /**
     * 电话咨询待确认创建事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/createWorkOrder/consultReservationToBeConfirmedCreateEvent")
    void consultReservationToBeConfirmedCreateEvent(@RequestBody ConsultConfirmedCreateEventMqMsg message);

    /**
     * 电话咨询待确认创建事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/completePhoneConsultToBeConfirmed")
    void completePhoneConsultToBeConfirmed(@RequestBody ConsultConfirmedCompleteEventMqMsg message);
}
