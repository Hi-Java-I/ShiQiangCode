package com.drstrong.health.assistant.mq.service;


import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.response.workorder.BizInvalidResp;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.*;
import com.drstrong.health.common.mq.workOrder.business.FollowingFeedbackCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.common.uaa.UserMessage;

import java.util.List;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
public interface DoctorAssistantMqService {

    /**
     * 处理线下预约挂号的待办相关
     */
    void backlogCureReserve(BacklogMqMsg message);

    /**
     * 取消作废工单
     */
    void expireOrder(DoctorAssistantMqMsg message);

    /**
     * 生成医助工单
     */
    void generateOrder(DoctorAssistantMqMsg message);

    /**
     * 发送用户登录通知，切换坐班状态
     */
    void loginNotification(UserMessage message);

    /**
     * 发送用户登出通知，切换坐班状态，重新分配工单
     */
    void logoutNotification(UserMessage message);

    /**
     * 医生助手登录有效时间24小时，超时后自动登出，切换坐班状态，重新分配工单
     */
    void doctorAssistant24hLogoutNotification(DoctorAssistant24hLogOutUserMessage message);

    /**
     * 医助帮助患者发起付费问诊，患者付费后，需要发送就医记录至群聊中
     */
    void sendRecord(SendPatientDiseaseMqMsg message);

    /**
     * 私聊工单生成事件
     */
    void chatRecord(ChatRecordMqMsg chatRecordMqMsg);

    /**
     * 对接乐桃生成工单
     */
    void dockingEvent(ChatRecordMqMsg chatRecordMqMsg);

    /**
     * 生成日程
     */
    void generateSchedule(ScheduleGenerateMqMsg message);

    /**
     * 修改日程
     */
    void modifySchedule(ScheduleModifyMqMsg message);

    /**
     * 随访待确认工单生成触发事件
     */
    void createFollowupPlanToBeConfirmed(FollowupPlanToBeConfirmedMqMsg message);

    /**
     * 创建疗效跟踪 锁
     * @param message
     */
    void createEfficacyTracking(FollowupPlanToBeConfirmedMqMsg message);

    /**
     * 创建疗效跟踪工单
     * @param message
     */
    void createEfficacyTrackingWorkOrder(FollowupPlanToBeConfirmedMqMsg message);


    void privateChatWorkOrder(PrivateChatWorkOrderMqMsg message);

    void privateChatWorkOrderDelay(PrivateChatWorkOrderMqMsg message);

    /**
     * 内部处理工单
     * @param message
     */
    void innerHandleWorkOrder(HandleWorkOrderMqMsg message);

    /**
     * 测试方法
     * @param message
     */
    void test(FollowupPlanToBeConfirmedMqMsg message);

    WorkOrderContent getDAContent(String assistantPatientGroupId, Long ucUserId);

    /**
     * 疗效跟踪(待跟进)
     * @param message
     */
    void followingCreateEvent(FollowupPlanToBeConfirmedMqMsg message);

    void rollbackPendingWorkOrder(RollbackPendingWorkOrderMqMsg message);

    void rollbackDoingWorkOrder(RollbackDoingWorkOrderMqMsg message);

    void restRollbackWorkOrder(RestRollbackWorkOrderMqMsg message);

    void updatePatientReplyWorkOrderRelation(PatientReplyWorkOrderMqMsg message);

    void dealWaitingForWorkOrder(DaWorkOrderPoolDealMqMsg message);

    void allocateOneWorkOrder(AllocateOneWorkOrderMqMsg message);

    void rollbackOneWorkOrder(RollbackOneWorkOrderMqMsg message);

    boolean checkNeedRollbackOneWorkOrder(RollbackOneWorkOrderMqMsg message);

    void pullingWarningTip(WarningTipByPullingMqMsg message);

    void dealPrivateChatWorkOrderFlag(DealPrivateChatWorkOrderFlagMqMsg message);

    void satisfactionEvaluationCheck(SatisfactionEvaluationInvalidCheckMqMsg message);

    void privateChatDoctorWorkOrder(PrivateChatWorkOrderMqMsg message);

    void privateChatDoctorWorkOrderDelay(PrivateChatWorkOrderMqMsg message);

    void newFollowingCreateEvent(FollowupPlanToBeConfirmedMqMsg message);

    void workOrderAutoComplete(WorkOrderAutoCompleteMqMsg message);

    void followupRemindSubTask(FollowUpReminderSubTaskMqMsg message);

    List<BizInvalidResp> commonInvalidWorkOrderV2(BizInvalidCommonMqMsg message);

    List<BizInvalidResp> batchInvalidByWorkOrderInfos(List<WorkOrderInfoResp> workOrderInfoRespList, String invalidReason);

    List<BizInvalidResp> handlePatientOrDoctorNoResponseWorkOrder(String doctorNoResponseWorkOrderTypes, Integer accountType);

    /**
     * 工单失效事件V2：处理未回复
     */
    String startInvalidWorkOrdersNoResponse(String param);

    String startInvalidWorkOrdersReserveOverTime(String param);

    String startInvalidWorkOrdersRecomInvalid(String param);

    void doctorAssistantRest(DoctorAssistantRestMsg message);

    void cureReserveChangeEvent(CureReserveChangeMqMsg message);

    void privateChatWorkOrderCreateRightNow(PrivateChatWorkOrderMqMsg message);

    void handleInvalidTask(List<WorkOrderInfoResp> workOrderInfoRespList);

    void postSaleOrderInvalidEvent(PostsaleOrderInvalidEventMqMsg message);

    void backlogPrescriptionAudit(BacklogMqMsg message);

    void sendNewFollowUpReminderTomorrowWorkOrder(FollowUpReminderBdWorkOrderMqMsg message);

    void createRequireFollowWorkOrder(RequireFollowWorkOrderMqMsg message);

    void patientGuideDelayCheckIM(PatientGuideDelayCheckIMMqMsg message);

    void sendRequireFollowMessage(RequireFollowSendPartitionMqMsg message);

    void callRecordCallBack(CallRecordMqMsg message);

    void followingFeedbackCreate(FollowingFeedbackCreateMqMsg message);

    void postSaleOrderCurativeEffectInvalidEvent(PostsaleOrderCurativeeffectInvalidEventMqMsg message);

    void patientBindDoctor(PatientBindDoctorMqMsg message);

    void backlogThirdPartyByHealthTask(BacklogMqMsg message);

    void backlogDoctorTeamConsult(BacklogMqMsg message);

    void refreshDoctorTasks(BacklogMqMsg message);

    void handleUnderConsultationWaitForReplyBacklog(CreateUnderConsultationWaitForReplyBacklogMqMsg message);

    void completeUnderConsultationWaitForReplyBacklog(MsgReadNotifyDelayMqMsg message);

    void buildHospitalFollowWorkOrder(HospitalFollowSendPartitionMqMsg message);

    void invalidHospitalFollowupWorkOrder(HospitalFollowInvalidMqMsg message);

    void createAiFollowupTaskScene(AiFollowupTaskSendPartitionMqMsg message);

    void createFollowupTrackWorkOrder(FollowupCreateWorkOrderMqMsg message);

    void createPrescriptionWaitPurchaseNum(PrescriptionPurchaseNumReminderMqMsg message);

    void invalidPrescriptionWaitPurchaseNum(PrescriptionPurchaseNumInvalidMqMsg message);

    void creatPhoneConsultToBeConfirmed(ConsultConfirmedCreateEventMqMsg message);

    void completePhoneConsultToBeConfirmed(ConsultConfirmedCompleteEventMqMsg message);
}
