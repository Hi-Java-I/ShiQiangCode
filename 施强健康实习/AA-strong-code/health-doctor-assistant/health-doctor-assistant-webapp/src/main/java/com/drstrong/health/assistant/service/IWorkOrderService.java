package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderAutoCompleteEventReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventBatchReq;
import cn.strong.letao.work.order.model.request.query.QueryBdWorkOrderPageReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkInfoPage;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.request.transfer.TransferEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.LeTaoWorkOrderMqMsg;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderBO;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderTypeBO;
import com.drstrong.health.assistant.bo.EfficacyFeedbackBO;
import com.drstrong.health.assistant.bo.WorkOrderInfoBO;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.subTask.BatchDealSubTaskRequest;
import com.drstrong.health.assistant.model.request.workOrder.*;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceIndicatorsResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderExcel;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskPopResponse;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.HospitalFollowupCreateMqMsg;
import com.drstrong.health.common.response.hospital.followup.FollowupHospitalConfigResponse;
import com.drstrong.health.imapi.domain.dto.BatchQueryGroupDTO;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.PatientDaGroupVO;
import com.drstrong.health.imapi.domain.vo.PrivateChatGroupInfoVO;
import com.xxl.job.core.biz.model.ReturnT;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IWorkOrderService extends IService<DaWorkOrderEntity> {

    /**
     * 代办工单列表
     * @param request
     * @return
     */
    Result<PageResult<WorkOrderVO>> workOrderList(WorkOrderRequest request);

    Result<WorkOrderVO> workOrderById(WorkOrderRequest request);

    /**
     * 工作台工单列表
     * @param request
     * @return
     */
    Result<PageResult<WorkOrderVO>> workbenchList(SimpleWorkOrderRequest request);

    Result<WorkOrderCountVO> workbenchCount(SimpleWorkOrderRequest request);

    /**
     * 工单状态列表
     * @return
     */
    Result<List<OrderStatusVO>> orderStatusList();

    Result<List<EventTypeVO>> eventTypeList();

    /**
     * 分配工单
     * @return
     */
    Result<Void> allotOrder();

    /**
     * 工单分配--支持BD承接
     */
    Result<Void> allotOrderSupportBD();

    Result<Void> pendingChat(Long request, Long ucPatientId, String groupId);

    /**
     * 患者发送消息到导诊群时生成工单
     *
     * @param patientId   患者id
     * @param ucPatientId uc患者id
     * @param groupId     组id
     * @return {@link Result}<{@link Void}>
     */
    Result<Void> generateMedicalGuideWorkOrder(Long patientId, Long ucPatientId, String groupId);

    /**
     * 立即处理工单
     *
     * @param request
     * @return
     */
    Result<HandleWorkOrderVO> handle(HandleOrderRequest request);

    /**
     * 结束处理工单
     *
     * @param request
     * @return
     */
    Result<Integer> finish(HandleOrderRequest request);

    /**
     * 判断是否需要跳出弹窗
     * @param request
     * @return
     */
    Integer checkFollowingPushByBach(BatchHandleOrderRequest request);
    /**
     * 判断是否需要跳出弹窗
     * @param ids
     * @return
     */
    Integer checkFollowingPushByBach(List<Long> ids);

    /**
     * 结束处理工单,乐桃工单系统处理
     *
     * @param request
     * @return
     */
    Result<Void> finishBySystem(HandleOrderRequest request);

    Result<Void> finishBySystemWithoutUser(HandleOrderRequest request, Integer orderStatus);

    /**
     * 医助私聊患者
     *
     * @param request
     * @return
     */
    Result<PatientDaGroupVO> chatToPatient(PatientDaChatRequest request);


    /**
     * 医助私聊医生
     *
     * @param request
     * @return
     */
    Result<DoctorDaGroupVO> chatToDoctor(DoctorDaChatRequest request);

    /**
     * 查询是否有关联工单
     * @param request
     * @return
     */
    Result<List<Long>> queryRelationOrder(QueryRelationOrderRequest request);

    /**
     * 手动转交工单
     * @param request
     * @return
     */
    Result<TransferFlagVO> transferOrder(TransferOrderRequest request);

    /**
     * 转交工单
     * @param request
     * @return
     */
    Result<WorkOrderTransferEventVO> transferOrderNew(TransferEventReq request);

    Result<TransferOrderInfoVO> queryTransferOrderInfo(QueryTransferOrderInfoRequest request);

    void workOrderToWaitAllot(Long ucUserId, Integer shiftStatus);

    Result<Set<String>> queryAllGroupId(Long ucAssistantId, Integer workOrderSource);

    Result<GroupMemberVO> queryGroupMembers(QueryGroupMembersRequest request);

    /**
     * 处理工单-调用工单中心
     * @return
     */
    Result<GroupChatIdVO> handelWorkOrder(WorkOrderBaseRequest request);

    /**
     * 待处理工单列表
     * @param request
     * @return
     */
    Result<PageResult<PendingWorkOrderVO>> getPendingWorkOrderList(QueryWorkInfoPage request);

    /**
     * 处理中/待处理工单数量
     * @return
     */
    Result<WorkOrderCountVO> queryCount(String erpSn) throws BusinessException;

    /**
     * 处理中工单列表
     * @return
     */
    Result<List<ProcessingWorkOrderVO>> getProcessingWorkOrderList(@RequestBody QueryWorkInfoPage request);

    /**
     * 工单对应群组信息
     * @return
     */
    Result<ProcessingWorkOrderGroupInfoVO> getWorkOrderGroupInfo(String groupId);

    List<LeTaoWorkOrderVO> buildLeTaoWorkOrderVOList(List<WorkOrderInfoRespDto> list);

    /**
     * 工单详情
     *
     * @param request
     * @return
     */
    Result<PageResult<LeTaoWorkOrderVO>> getWorkOrderPageList(WorkOrderInfoQueryReq request, Long ucUserId);


    /**
     * 工单详情
     * @param workOrderId
     * @return
     */
    Result<WorkOrderDetailVO> getWorkOrderDetailById(Long workOrderId, Boolean hasAllLog);

    /**
     * 查询工单分配信息
     */
    WorkOrderAllocateInfoVO queryAllocateInfo();

    /**
     * 工单分配成功以后通知
     */
    void allocateNotice(List<String> erpIdList);

    /**
     * 查询是否有关联工单
     * @param workOrderId
     * @return
     */
    Result<List<RelationWorkOrderInfoVO>> queryWorkOrderCenterRelationOrder(Long workOrderId);

    /**
     * 取消随访工单
     * @param planId
     */
    void cancelFollowupPlanWorkOrder(Long planId, Integer isRepeat);

    /**
     * 随访待确认重合消失事件
     * @param ucPatientId
     */
    CommonResponse<Boolean> followupPlanConfirmedVanish(Long ucPatientId);

    /**
     * 查询最新处理中包含处方的工单
     * @param patientId
     * @param doctorId
     * @param assistantId
     * @return
     */
    CommonResponse<Void> queryLastPrescription(Long patientId, Long doctorId, Long assistantId);

    /**
     * 定时任务：创建预约待联系工单
     */
    void createCureReserveWorkOrder();


    void createSignWorkOrder(Date timeFrom , Date timeTo);
    /**
     * 导出工单数据
     */
    List<WorkOrderExcel> exportWorkOrder(WorkOrderInfoQueryReq req);

    Integer effectiveFollowing();

    /**
     * 患者说话医生学生账号加入私聊群
     */
    void doctorHelperJoinPrivateGroup(PrivateChatGroupInfoVO privateChatGroupInfoVO, String groupId, Long ucDoctorId);

    /**
     * 定时任务：预处理工单数据
     *
     * @param workOrderBusinessType 工单类型 {@link cn.strong.letao.work.order.constants.WorkOrderBusinessType}
     */
    void workOrderDataPre(Integer workOrderBusinessType);

    void workOrderCreate(Integer workOrderBusinessType);

    PendingPageVO queryPendingWorkOrderList();

    Result<List<ProcessingWorkOrderVO>> queryProcessingWorkOrderList(@RequestBody QueryWorkInfoPage request);

    PendingPageVO queryPendingWorkOrderListV2();

    Result<ProcessingWorkOrderV2VO> queryProcessingWorkOrderListV2(@RequestBody QueryWorkInfoPage request);

    void workOrderPreAllotToPool(AllotDoctorAssistantWorkOrderBO bo, AllotDoctorAssistantWorkOrderTypeBO allotBo);

    void saveSinglePreAllot(DistributeSaveDTO dto);

    void dealWorkOrderBufferPool(AllotDoctorAssistantWorkOrderBO bo);

    Result<GroupChatIdVO> handelWorkOrderV2(HandleOrderV2Request request, Long ucUserId);

    Result<CheckRollbackBeforeHandleVO> checkRollbackBeforeHandle(HandleOrderV2Request request);

    Result<OperateWorkOrderReturnVO> transferOrderV2(TransferOrderV2Request request);

    Result<FinishWorkOrderReturnVO> finishV2(FinishOrderV2Request request);
    Result<FinishPreCheckResponse> checkIfCanFinish(FinishPreCheckRequest request);

    Result<ProcessingWorkOrderGroupInfoVO> getGroupInfoV2(String groupId);

    Integer getStateByWorkOrderId(Long workOrderId);

    void rollbackWorkOrder(Integer allocateTag, Integer rollbackDetailType, List<WorkOrderInfoRespDto> dtoList, Boolean hasForceRollback);

    Integer getWorkOrderAllocateTag(WorkOrderInfoRespDto dto);

    LocalDateTime getRecentCommunicateTime(WorkOrderInfoRespDto dto, Boolean flag);

    Integer getIsHaveDoingWorkOrderByUserId(QueryHaveDoingWorkOrderRequest request);

    void trimAllotWorkOrderListByErpId(String erpId);

    void sendAllocateOneWorkOrderMq(String erpId, String userName);

    void getOneWorkOrder();

    void generatePrivateChatWorkOrderFlag(Long ucDoctorId,
                                          Long ucPatientId);

    void updatePrivateChatWorkOrderFlag(Long ucDoctorId,
                                        Long ucPatientId,
                                        Long ucDoctorAssistantId);

    void deletePrivateChatWorkOrderFlag(Long ucDoctorId,
                                        Long ucPatientId,
                                        Long ucDoctorAssistantId);

    Result<String> helpBdWorkOrder(DaFollowCreateEventRequest daFollowCreateEventRequest);

    Boolean checkIsCreateEffectiveScanCodeWorkOrder(Long ucDoctorId);

    void allocateByWorkOrderId(Long workOrderId, String erpId);

    boolean checkIsCreateWorkOrderByDate(Long ucDoctorId, Long ucPatientId, Integer businessType, Long cureReserveId);

    boolean sendToAddFollowupDateCreateEvent(ToAddFollowupDateCreateEventRequest request);

    /**
     * 异步查询工单分页
     * <p/>如果是管理员查询所有的数据,异步;否则同步返回
     *
     * @author liuqiuyi
     * @date 2024/6/14 10:56
     */
    Result<PageResult<LeTaoWorkOrderVO>> getAsynWorkOrderPageList(WorkOrderInfoQueryReq request);

    /**
     * MQ 异步查询处理
     *
     * @author liuqiuyi
     * @date 2024/6/14 11:35
     */
    void doGetAsynWorkOrderPageList(LeTaoWorkOrderMqMsg leTaoWorkOrderMqMsg);

    /**
     * 根据 taskId 查询结果
     * @author liuqiuyi
     * @date 2024/6/14 12:22
     */
    Result<PageResult<LeTaoWorkOrderVO>> asynWorkOrderPageListByTaskId(String taskId);

    CommonResponse<Boolean> haveWorkRecord(HaveWorkRecordRequest request);

    void evaluationPush(EvaluationPushRequest request);

    /**
     * 业务——新增工单备注功能
     * @Date 2024/6/24
     * @param request
     * @return com.drstrong.health.common.model.Result<java.lang.Void>
    **/
    Result<Void> workOrderRemark(WorkOrderRemarkRequest request);

    void startAiFollowupReminderTomorrowEventJob(LocalDate now, List<Long> ucDoctorIds);

    void bdToDaWorkOrder(List<WorkOrderFromBdToDaRequest> requestList);

    /**
     * 工单挂起
     * @param request
     * @return
     */
    Result<SuspendResponse> suspend(SuspendRequest request);

    ReturnT<String> startForceRollbackSuspendWorkOrder(String param);

    ReturnT<String> startForceAllDaToRest(String param);

    ReturnT<String> startForceRollbackSuspendWorkOrderCheck(String param);

    List<WorkOrderBusinessTypeDictVO> workOrderBusinessTypeDictList();

    List<WorkOrderFollowupProcessTitleVO> getIfFinishBdSubTask(List<Long> workOrderIds);

    Result<Set<String>> queryDaHandleGroupIds();

    void addBatchGroupParam(Set<BatchQueryGroupDTO> batchGroupIdsSet, Long ucDoctorId, Long ucPatientId, Integer groupType);

    void sendRenewalApplicationCreateEventMsg(String workOrderId, Integer backlogType, List<String> skuNames);

    void renewalApplicationCreateEvent(RenewalApplicationCreateEventMsg message);

    Result<WorkOrderDetailVO> workOrderDetailForFollowupReminder(Long subTaskId, Boolean hasAllLog, Integer followBusinessType);
    Result<Void> processHistoricalData(ProcessHistoricalDataRequest request);

    WorkOrderRollbackInfoVO queryWorkOrderRollbackInfo();


    AutoChangeStatusVO autoRollbackWorkOrder(AutoRollbackWorkOrderRequest request);

    Result<List<LeTaoWorkOrderVO>> queryRelationWorkOrder(Long workOrderId);

    List<Long> judgeIfGenerateDaWorkOrder(LocalDate nowDate, List<Long> ucDoctorIds);

    Result<WorkOrderSubTaskPopResponse> subTaskPopWindow(Long workOrderId);

    String prescriptionRecomDeniedWorkOrder(PrescriptionDeniedEventRequest request);


    List<WorkOrderProcessTraceVo> listWorkOrderProcessTrace(Long workOrderId, Long adSubTaskId, Integer userRole);

    Result<PerformanceIndicatorsResp> getPerformanceIndicators(Long workOrderId, Long adSubTaskRecordId);

    /**
     * 健管工单处理前失效处理
     */
    void startFollowUpRemindDealBeforeNoEffect(String startTime,String endTime);

    /**
     * 批量获取医生和患者名称
     * @param adSubTaskRecords
     * @param patientMap
     * @param doctorMap
     */
    void getDoctorPatientInfo(List<AdSubTaskRecord> adSubTaskRecords, Map<Long, String> patientMap, Map<Long, String> doctorMap);

    /**
     * 复诊提醒子工单日志拼接
     * @param doctorMap
     * @param patientMap
     * @param type
     * @param date
     * @param adSubTaskRecord
     * @return
     */
    WorkOrderProcessCreateEventReq getWorkOrderSubProcessCreateEventReq(Map<Long, String> doctorMap, Map<Long, String> patientMap, Integer type, Date date, AdSubTaskRecord adSubTaskRecord);

    /**
     * 完成工单事件拼接
     * @param type
     * @param date
     * @param status
     * @param businessType
     * @param workOrderId
     * @return
     */
    ReminderAutoCompleteEventReq getWorkOrderProcessCompleteEventReq(Integer type, Date date, Integer status, String businessType, Long workOrderId);

    /**
     * 失效工单事件拼接
     * @param type
     * @param date
     * @param status
     * @param businessType
     * @param workOrderId
     * @param stateTag
     * @return
     */
    ReminderInvalidEventBatchReq getWorkOrderProcessInvalidEventReq(Integer type, Date date, Integer status, String businessType, Long workOrderId, Integer stateTag);

    /**
     * 复诊提醒处理前失效
     */
    void followUpRemindDealBeforeNoEffect(String startTime,String endTime);

    /**
     * 根据工单ID处理子待办留痕及日志
     * @param request
     */
    void dealSubTaskStatusByOrderId(BatchDealSubTaskRequest request);

    /**
     * 处理线上已终态的工单对应的子待办的状态
     * @param orderIds
     */
    void dealSubTaskStatus(String orderIds);

    /**
     * 生成健管工单优化
     */
    void startFollowUpRemindCreateDaOrder(List<Long> ucDoctorIds);


    /**
     * 生成健管工单优化
     */
    void followUpRemindCreateDaOrder(List<Long> ucDoctorIds);

    /**
     * BD工单列表分页
     */
    Result<PageResult<BdWorkOrderVO>> getBdWorkOrderPageList(QueryBdWorkOrderPageReq request);

    /**
     * 复诊提醒bd工单创建
     */
    void sendNewFollowUpReminderTomorrowWorkOrder(FollowUpReminderBdWorkOrderMqMsg message);

    /**
     * 需求跟踪工单创建
     */
    void createRequireFollowWorkOrder(RequireFollowWorkOrderMqMsg message);

    Result<Void> generateMedicalGuideWorkOrderByArtificial(Long patientId, Long ucPatientId, String groupId);

    void sendRequireFollowMessage(RequireFollowSendPartitionMqMsg message);

    Result<MedicalGuideCommunicationVO> medicalGuideCommunication(MedicalGuideCommunicationReq medicalGuideCommunicationReq);

    Result<MedicalGuideInfoVO> enterMedicalGuideGroup(String groupId);

    Result<GuideRecommendedInfoVO> guideRecommendedInfo(Long workOrderId);

    Result<Void> doctorAssistantSubmitFeedback(EfficacyFeedbackBO bo);

    /**
     * 查询复诊提醒工单子待办痕迹/触达情况（实时）
     * @param workOrderId
     * @param adSubTaskId
     * @param operationBehavior
     * @return
     */
    QualityTraceDetectionVO queryQualityTraceDetection(Long workOrderId, Long adSubTaskId, Integer operationBehavior, Long ucUserId);

    /**
     * 查询复诊提醒工单子待办痕迹接口（健管-bd工单列表，固化）
     * @param workOrderId
     * @return
     */
    List<WorkOrderProcessTraceVo> querySolidifyQualityTraceDetection(Long workOrderId, Long adSubTaskId, Integer userRole);

    GuideGroupInfoVO getGuideGroupId(Long doctorUcId);

    Result<GuideRecommendedDoctorInfoVO> guideRecommendedDoctorInfo(Long workOrderId);

    void repairLatestGuideGroup(Long ucPatientId);

    String createFollowupWorkOrder(HospitalFollowupCreateMqMsg mqMsg);

    Map<Long, FollowupHospitalConfigResponse> getDoctorHospitalConfigMap(List<Long> doctorIds);

    void createAiFollowupTaskScene(AiFollowupTaskSendPartitionMqMsg message);

    /**
     * @param cureReserveWorkOrderListPlus
     * @param doctorIdList
     * @param ucDoctorIdMap
     * @return
     * 调用返回工单数据集合
     */
    List<WorkOrderInfoBO> getWorkOrderInfoBO(List<CureReserveWorkOrderDTO> cureReserveWorkOrderListPlus, List<Long> doctorIdList, Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap,String chatSummaryId, Integer isComplaint);
    /**
     * @param workOrderInfoBos
     * @param ucDoctorWorkIdMap
     * 保存工单，父工单信息插入
     */
    void callSaveWorkOrder(List<WorkOrderInfoBO> workOrderInfoBos, Map<Long, String> ucDoctorWorkIdMap);

     void callBuildExtraPatent(List<CureReserveWorkOrderDTO> cureList, AdSubTaskRecord adSubTaskRecord);

}
