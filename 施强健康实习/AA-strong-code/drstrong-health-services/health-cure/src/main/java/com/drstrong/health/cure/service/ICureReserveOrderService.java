package com.drstrong.health.cure.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.CompleteReserveDetailResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.DoctorFollowUpCntResponse;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.workBench.CompleteDetailAgainVO;
import com.drstrong.health.common.vo.workBench.UnCompleteDetailVO;
import com.drstrong.health.cure.dto.CureReserveLogDTO;
import com.drstrong.health.cure.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.cure.dto.request.CureReserveOrderNewRequest;
import com.drstrong.health.cure.dto.request.*;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.enums.UnRevisitReasonEnum;
import com.drstrong.health.cure.request.HospitalAppointmentStatisticsRequest;
import com.drstrong.health.cure.request.RecordUnRevisitReasonRequest;
import com.drstrong.health.cure.vo.consult.ReserveDateCountVO;
import com.drstrong.health.cure.vo.doctor.CureReserveOrderStatisticsVO;
import com.drstrong.health.cure.vo.doctor.DoctorVO;
import com.drstrong.health.cure.vo.reserve.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/2
 */
public interface ICureReserveOrderService extends IService<CureReserveOrder> {

    /**
     * 获取预约单操作日志
     *
     * @param reserveSn
     * @return
     */
    List<CureReserveLogs> reserveOperationLog(String reserveSn);

    List<CompleteDetailAgainVO> fetchCompleteDetails(List<Long> reserveIds);

    List<UnCompleteDetailVO> fetchUnCompleteDetails(List<Long> reserveIds);

    CureReserveOrderVO detail(Long id);
    List<CompleteReserveDetailResponse> getCompleteReserveDetails(List<Long> reserveIds, Integer reType);
    CureReserveOrderNewVO detailNew(Long reserveId);

    List<String> getReserveOrderDays(CureReserveOrderNewRequest cureReserveOrderNewRequest);

    PageResult<CureReserveOrderVO> queryPage(Integer current, Integer size, CureReserveOrderRequest cureReserveOrderRequest);

    PageResult<CureReserveOrderNewVO>  queryPageNew(Integer current, Integer size, CureReserveOrderNewRequest cureReserveOrderNewRequest);

    PageResult<CureReserveOrderNewVO>  queryPageNew(Integer current, Integer size, CureReserveOrderNewRequest cureReserveOrderNewRequest, Long patientProfileId);

    ReserveBaseInfoVO baseInfo(Long ucDoctorId, Long ucPatientId);

    IPage<AppointmentCardVO> appointmentCard(CureReserveAssistantRequest cureReserveAssistantRequest);

    ReserveCountVO total(CureReserveAssistantRequest cureReserveAssistantRequest);

    Integer getWaitConfirmCount(String erpId);

    IPage<AppointmentCardVO> myRegistration(Integer pageNo, Integer pageSize, Long ucPatientId, Long patientProfileId);

    void updateState(Long reserveId, String erpId, Integer confirm);

    CommonResponse<CureReserveOrder> submit(CureReserveSubmitRequest cureReserveSubmitRequest) throws BusinessException;

    CommonResponse<CureReserveOrder> submitNew(CureReserveSubmitRequest cureReserveSubmitRequest);

    void makeAnAppointment(Long ucDoctorId, Long ucPatientId, Long ucDoctorAssistantId, String groupId);

    void makeAnAppointmentByBd(Long ucDoctorId, Long ucPatientId, Long ucUserId, String groupId);

    CureReserveOrderVO jumpDetails(String reserveSn);

    List<DoctorVO> validDoctorList(Long ucPatientId);

    /**
     * 线下挂号预约状态变更
     *
     * @param changeRequest
     * @return
     */
    CommonResponse<UpdateResultVO> updateCureReserveStatus(CureReserveStatusChangeRequest changeRequest);

    /**
     * 预约状态校验
     *
     * @param reserveId
     * @param reserveState  预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方
     * @param operatorType  操作类型: 0: 修改预约 1: 确认预约单  2: 取消预约单  3: 确认未就诊  4: 确认已就诊  5: 无需开方  6: 开具处方  ReserveOperationEnum枚举类
     * @return
     */
    CommonResponse<ReserveCheckStatusVO> reserveStateCheck(Long reserveId, Integer reserveState, Integer operatorType);

    /**
     * 修改预约时间
     *
     * @param updateRequest
     * @return
     */
    CommonResponse<Void> updateCureReserveTime(CureReserveUpdateRequest updateRequest);

    /**
     * 挂号人数限制
     * @param  cureReserveSubmitRequest
     * @return
     */
    CommonResponse<Void> numberLimit(CureReserveSubmitRequest cureReserveSubmitRequest);

    /**
     * 根据医生id查询未来2周出诊时间及人数
     * @param doctorId
     * @return
     */
    List<ReserveDateCountVO> getReserveCountInfoByDoctorId(Long doctorId);

    /**
     * 预约记录搜索
     * @param request
     * @return
     */
    PageResult<ReserveListVO> queryReserveList(QueryCureReserveRequest request);

    /**
     * 变更状态
     * @param reserveId
     * @param originalState
     * @param finalState
     * @param failReasonType
     * @param failReasonContent
     * @param operatorAccountType  操作人类型  如果是bd 需要更新为医助协助
     * @param consultId  问诊id
     */
    boolean cureReserveStatusChange(Long reserveId, ReserveStateEnum originalState, ReserveStateEnum finalState,
                                    Integer operatorAccountType, Long ucUserId, Integer failReasonType,
                                    String failReasonContent, Long consultId);

    boolean cureReserveStatusChange(Long reserveId, ReserveStateEnum originalState, ReserveStateEnum finalState,
                                    Integer operatorAccountType, Long ucUserId, Integer failReasonType,
                                    String failReasonContent, Long consultId, Date reserveDate);

    String creatPrivate(Long bdUserId, Long ucPatientId, Long ucDoctorId);

    /**
     * 查询状态为待确认的预约挂号记录
     * @return
     */
    List<CureReserveWorkOrderDTO> getCureReserveList();

    Integer selectCureReserveCountByDateAndIdAndCreatTime(Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo);

    void updateCureReverseRemindFlagById(Long cureReserveId);

    /**
     * 根据患者id集合获取昨日的预约单
     * @param ucPatientIds
     * @return
     */
    List<CureReserveWorkOrderDTO> getYesterdayCureReserves(Set<Long> ucPatientIds);

    List<CureReserveDoctorNumDTO> getTomorrowWaitForCureReserves(LocalDate localDate);

    List<CureReserveWorkOrderDTO> getYesterdayNotCompletedCureReserves(LocalDate localDate);

    List<CureReserveWorkOrderDTO> getUnconfirmedCureReservesByDate(LocalDate localDate);

    Long getUnFinishIdByUcPatientIdAndUcDoctorIdAndDate(Long ucPatientId, Long ucDoctorId, Date startTime, Date endTime);

    List<CureReserveOrder> getListByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId, String startTime, String endTime);

    List<CureReserveOrder> getByDateAndReserveStates(@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("reserveStates") List<Integer> reserveStates);

    /**
     * 根据日期和医生，查询患者数量
     *
     * @return
     */
    List<CureReserveOrder> getByDateAndDoctor(@Param("time") Date time, @Param("doctorId") List<Long> doctorId);

    /**
     * 复诊预约单核销
     *
     * @Date 2024/4/8
     * @param  request
     * @return com.drstrong.health.common.model.CommonResponse<java.lang.Void>
    **/
    CommonResponse<Void> cancelReserve(CancelCureReserveRequest request);

    CommonResponse<Void> cancelReserveByWorkOrder(CancelCureReserveByWorkOrderRequest request);

    /**
     * 根据业务id（business_source_id）查询复诊预约单信息
     *
     * @Date 2024/4/12
     * @param businessSourceId
     **/
    CureReserveOrderVO getCureReserveByBusinessSourceId(String businessSourceId);

    /**
     * 查询卡片是否可修改复诊日期
     *
     * @Date 2024/4/12
     * @param cureReserveConfirmRequest
     **/
    CommonResponse<Boolean> checkReversedConfirm(ReservedConfirmRequest cureReserveConfirmRequest);

    /**
     * 医生和患者确认复诊信息接口
     *
     * @Date 2024/4/12
     * @param cureReserveConfirmRequest
     **/
    Boolean reversedConfirm(ReservedConfirmRequest cureReserveConfirmRequest, boolean completeSubTaskFlag);

    void reversedConfirmBatch(List<ReservedConfirmV2Request> cureReserveConfirmListRequest) throws BusinessException;

    Result<CureReserveInfoResponse> preSaveReserve(CureReserveInfoRequest cureReserveInfoRequest);

    Result<CureReserveInfoResponse> getEffectiveReserveInfo(CureReserveInfoRequest cureReserveInfoRequest);

    Result<CureReserveInfoResponse> confirmSaveReserve(CureReserveInfoRequest cureReserveInfoRequest);

    Result<CureReserveInfoResponse> saveReserve(CureReserveInfoRequest cureReserveInfoRequest);

    CureReserveOrder getPresPreSave(CureReserveInfoRequest cureReserveInfoRequest);

    CureReserveOrder getPresPreSaveWithLogicDelete(CureReserveInfoRequest cureReserveInfoRequest);

    Result<Void> invalidReserve(CureReserveInfoRequest cureReserveInfoRequest);

    Integer judgeNeedConfirmRole(CureReserveOrder cureReserveOrder);

    Result<CureReserveInfoResponse> updateReserve(UpdateCureReserveInfoRequest updateCureReserveInfoRequest);

    Result<CureReserveInfoResponse> invalidAndCreatReserve(InvalidAndCreatReserveRequest invalidAndCreatReserveRequest);

    Result<CureReserveInfoResponse> updateReserveAll(UpdateCureReserveInfoRequest request);
    /**
     * 患者最新预约单
     * @param cureReserveAssistantRequest
     * @return
     */
    AppointmentCardVO getPatientLastAppointmentCard(CureReserveAssistantRequest cureReserveAssistantRequest);


    List<CureReserveWorkOrderDTO> getToConsultCureReservesByDate(LocalDate localDate);

    CureReserveWorkOrderDTO getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate(Long ucDoctorId, Long ucPatientId, Date date);

    List<CureReserveInfoResponse> getReserveListInfoByOrderSn(String orderSn);

    CureReserveDTO getCureReserveBySource(Integer businessType, String businessId);

    Boolean haveFutureToConsultCureReserve(Long ucPatientId, Long ucDoctorId);

    Boolean getSourceReserveByUcDoctorIdAndPatientId(Long ucPatientId, Long ucDoctorId);

    CureReserveDTO getCureReserveDTOById(Long cureReserveId);

    List<UnRevisitReasonEnum> getAllUnRevisitReason();

    Boolean recordUnRevisitReason(RecordUnRevisitReasonRequest request);

    CureReserveInfoResponse baseDetail(Long reserveId);

    List<CureReserveWorkOrderDTO> getContactedCureReservesByDate(LocalDate localDate);

    PageResult<CureReserveInfoResponse> reserveList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest cureReserveOrderNewRequest);

    Boolean existWriteOffRecord(Long workOrderId);

    CureReserveOrderVO getCureReserveByBusinessTypeAndId(Integer businessType, String businessId);

    Boolean existReserveByUcUserIdAndTime(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest cureReserveOrderNewRequest);

    List<CureReserveInfoResponse> baseDetailList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest cureReserveOrderNewRequest);

    Long getCureReserveId(Long ucPatientId, Long ucDoctorId);

    List<CureReserveWorkOrderDTO> getOfflineToConsultCureReservesByDate(LocalDate localDate);

    ReserveQueryPopWindowVO queryPopWindow(Long ucPatientId, Long patientId, Long ucDoctorId, Long doctorId, Integer operationType);

    List<CureReserveWorkOrderDTO> queryList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest request);

    /**
     * 校验是否当天存在待就诊或待确认预约单
     */
    Boolean checkIfCombinedDate(Long ucPatientId, Long ucDoctorId, Date reserveDate);

    /**
     * 查询待就诊或待确认预约单，并按第一优先级：当天>以前>未来 第二优先级:取最近一条排序
     */
    List<CureReserveInfoResponse> getCureReserveListAndOrder(Long ucPatientId, Long ucDoctorId, Date reserveDate);

    List<CureReserveOrder> selectCombinedDate(Long ucPatientId, Long ucDoctorId, Date reserveDate);

    /**
     * 根据复诊提醒 id 或者 sn 查询复诊预约单基础信息
     *
     * @author liuqiuyi
     * @date 2024/8/9 15:19
     */
    List<CureReserveDTO> listByReserveIdListOrSnList(CureReserveOrderCommonRequest cureReserveOrderCommonRequest);

    ReserveQueryExistVO queryExistCureReserve(Long ucPatientId, Long ucDoctorId, String reserveDate);

    /**
     * 查询取消弹窗
     */
    ReserveQueryExistVO queryCureReserveVO(Long ucPatientId,Long patientId, Long ucDoctorId);

    /**
     * 批量更新预约单
     */
    void doUpdateCureReserveList(List<UpdateCureReserveInfoRequest> updateCureReserveInfoRequestList);

    /**
     * 先核销再取消预约单逻辑
     */
    Boolean writeOffAndCancelCureReserve(CureReserveWriteOffAndCancelRequest request);

    /**
     * 根据医生和患者ucUserId查询待确定和待就诊的预约单
     */
    List<CureReserveInfoResponse> getCureReserveByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId);

    List<CureReserveInfoResponse> getCureReserveByUcPatientIdAndUcDoctorIdAndPatientProfileId(Long ucPatientId, Long ucDoctorId, Long patientProfileId);

    /**
     * 查询预约时间列表返回预约状态
     */
    List<CureReserveDaysAndStatesVO> getReserveOrderDaysAndStates(CureReserveOrderNewRequest cureReserveOrderNewRequest);

    /**
     * 患者最新复诊预约，全病程1.5大逻辑，先根据查询出最近预约单原则
     */
    AppointmentCardVO patientLastCureForNewRule(CureReserveAssistantRequest cureReserveAssistantRequest);


    List<Long> getCureReserveInfo( List<Long> idList,  Integer reserveState, String formDateTime,  String toDateTime);

    List<CureReserveDTO> getCureReserveBySourceIds(Integer businessType, List<String> businessIds);

    /**
     * 获取患者月份的复诊标签
     * @param cureReserveOrderTagRequest
     * @return
     */
    List<CureReserveTagVO> queryCureReserveTag(CureReserveOrderTagRequest cureReserveOrderTagRequest);

    /**
     * 根据创建日期和医生列表获取预约单信息
     */
    List<CureReserveInfoResponse> getCureReserveListByCreateAndUcPatientId(LocalDateTime createTime, List<Long> ucDoctorIds);

    /**
     * 根据开始、结束时间、医生、患者查询所有待确认和待就诊预约单
     */
    List<CureReserveInfoResponse> getCureReserveListByCreateAndDoctorPatient(List<CureReserveOrderRequireRequest> request);

    /**
     * 查询最近一次的预约单信息，限制待确认\待就诊\待患者确定
     */
    CureReserveInfoResponse selectCureRecently(Long ucPatientId, Long ucDoctorId);

    /**
     * 查询最近一次的预约单信息，无状态限制
     */
    CureReserveInfoResponse queryCureUnLimitRecently(Long ucPatientId, Long ucDoctorId, List<Integer> reserveStates);

    /**
     * 查询预约单限制和系统推荐日期
     */
    CureReserveDateVO queryLimitAndDefaultDate(String reserveDate);

    /**
     * 根据医生患者获取中间态的复诊日
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    CureReserveDayVO queryCureByUcDoctorUcPatient(Long ucDoctorId,Long ucPatientId);

    void updateCureDate(CureReserveLogDTO cureReserveLogDTO);

    List<CureReserveDTO> getCureReserveByReserveDateConfirmTime(String startTime, String endTime);

    Map<Long, CureReserveInfoResponse> baseDetailToMap(List<Long> reserveId);

    /**
     * 预约挂号统计
     *
     * @param request
     * @return
     */
    List<CureReserveOrderStatisticsVO> queryAppointRegisterstatistics(HospitalAppointmentStatisticsRequest request);

    /**
     * 根据id获取预约单信息
     * @param reserveId
     * @return
     */
    CureReserveOrder getCureReserveOrderById(Long reserveId);

    /**
     * 获取预约挂号+预约成功+昨天+更新时间升序的第一条记录
     * @return
     */
    CureReserveOrder getAppointReserveOrderByQuery();

    void updateSendSmsStatus(Long reserveId, Integer sendSmsStatus);

    /**
     * 跳过限制日期
     */
    CureSkipReserveDateVO querySkipHolidayDate(String reserveDate);

    /**
     * 获取节假日名称
     */
    CureHolidayNameVO queryHolidayName(String reserveDate);

    /**
     * 根据医患 +时间 批量查询 预约单信息
     * @param cureHealthPreQueryDTO
     * @return
     */
    List<CureReserveHealthPreDTO> selectCureReserveList(@RequestBody CureHealthPreQueryDTO cureHealthPreQueryDTO);

    List<DoctorFollowUpCntResponse> getReservationWriteOffList(DoctorFollowUpCntRequest request);

    /**
     * 获取今日之后线下预约单信息
     *
     * @return
     */
    List<CureReserveInfoResponse> getAfterTodayOfflineCureReserveOrder();

    /**
     * 修复复诊预约患者待办
     *
     * @param ucUserId
     * @param reserveDate 哪个时间之后的数据
     */
    void repairCureReserveBacklog(Long ucUserId, String reserveDate);

    /**
     * 修复复诊提醒患者待办
     *
     * @param ucUserId
     */
    void repairCureRemindBacklog(Long ucUserId);

    /**
     * 根据医患ID和日期查询待就诊的预约单列表
     * @param ucDoctorId 医生UCID
     * @param ucPatientId 患者UCID
     * @param localDate 预约日期
     * @return 预约单列表
     */
    List<CureReserveWorkOrderDTO> getToConsultCureReservesByDoctorPatientAndDate(
            Long ucDoctorId, Long ucPatientId, LocalDate localDate);

    /**
     * 医患id查询待确认最新一条预约单，患者id《token》
     * @param ucDoctorId
     * @return 单个预约单
     */
    CureReserveInfoResponse getToConfirmedCureReserveInfoByPatIdDocId( Long ucDoctorId);
}
