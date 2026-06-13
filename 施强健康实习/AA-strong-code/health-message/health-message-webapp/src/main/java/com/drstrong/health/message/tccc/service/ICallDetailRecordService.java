package com.drstrong.health.message.tccc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.CallAiChatSummaryCreateMqMsg;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.*;
import com.drstrong.health.message.tccc.response.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 通话记录 服务类
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
public interface ICallDetailRecordService extends IService<CallDetailRecord> {

    /**
     * 保存通话记录
     *
     * @param callDetailRecord
     * @return
     */
    Boolean saveOrUpdateCallDetailRecord(CallDetailRecord callDetailRecord);

    /**
     * 客户端拨打电话前，先保存通话记录业务信息，并返回唤醒小程序拨打电话路径
     *
     * @param cdrSaveRequest cdr保存请求
     * @return {@link Result}<{@link CdrSaveVO}>
     */
    Result<CdrSaveVO> saveBeforeCall(CdrSaveRequest cdrSaveRequest);


    /**
     * 医生助手拨打电话前，先保存通话记录业务信息，并返回对应技能组ID
     *
     * @param callRecordSaveRequest cdr保存请求
     * @return {@link Result}<{@link SkillGroupVO}>
     */
    Result<SkillGroupVO> recordSaveBeforeCall(CallRecordSaveRequest callRecordSaveRequest);

    /**
     * 分页查询通话记录
     *
     * @param cdrQueryRequest cdr查询请求
     * @return {@link Result}<{@link PageResult}<{@link CdrVO}>>
     */
    Result<PageResult<CdrVO>> pageCdr(CdrQueryRequest cdrQueryRequest);

    /**
     * 分页查询通话记录
     *
     * @param callRecordQueryRequest cdr查询请求
     * @return {@link Result}<{@link PageResult}<{@link CdrQueryVO}>>
     */
    Result<PageResult<CdrQueryVO>> pageQueryCdr(CallRecordQueryRequest callRecordQueryRequest,String userIds);

    /**
     * 查询通话记录
     *
     * @param cdrQueryRequest cdr查询请求
     * @return {@link Result}<{@link PageResult}<{@link CdrVO}>>
     */
    Result<List<CdrVO>> listCdr(CdrQueryRequest cdrQueryRequest);

    /**
     * 统计当前销售bd通话总时长
     *
     * @param
     * @return {@link Result}<{@link TotalCallDurationVO}>
     */
    Result<TotalCallDurationVO> statisticsAssistantTotalCallDuration();

    /**
     * 按月分组统计当前销售通话记录
     *
     * @param pageRequest 页面请求
     * @return {@link Result}<{@link CdrGroupVO}>
     */
    Result<PageResult<CdrGroupVO>> groupStatisticsAssistantByMonth(PageRequest pageRequest);

    /**
     * 通过时间+用户查询通话记录
     */
    List<CdrVO> findListByUcCallerIdAndUcCalleeId(Long ucUserFirst, Long ucUserSecond,  LocalDateTime timeFrom ,LocalDateTime timeTO,Long chatTime);


    /**
     * 通过时间+用户查询通话记录 （单向版）
     */
    List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(TcccTimeRequest request);

    CdrVO findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(Long ucUserFirst, Long ucUserSecond, Long chatTime);

    List<Long> getWorkOrderList(String phone);

    List<SimpleCdrVO> getCdrList(Long ucPatientId, Long prePatientId, Long ucDoctorId, Long ucAssistantId);

    CrdCallerVo getSummaryCdr(Long cdrId);

    List<String> queryUser(Integer accountType);

    StatusVO processed(Integer cdrId);

    Integer unProcessedCount(String userIds);

    CallerInfoVO getCalleeInfo(String phone);

    List<CdrExportVO> dataList(CdrDataExportRequest cdrDataExportRequest);

    Map<Long, List<CdrVO>> batchGetLatestCallerCdr(LatestCallersRequest request);

    Result<Void> updateCdrMatters(CdrMattersSaveRequest cdrMattersSaveRequest);

    List<CallDetailRecordVO> findListByBusinessInfoAndUcUserId(TcccInspectionRequest request);

    Result<CallDetailRecordVO> getBySessionId(String sessionId);


    String checkBdAndPatientCall(Long bdUserId, Long patientId);

    Boolean updateCdr(CdrUpdateRequest cdrUpdateRequest);

    CdrVO getCdrById(Long cdrId);

    List<CallDetailRecordVO> findConsultCallRecords(TcccInspectionRequest request);

    List<CallDetailRecordVO> findConsultCallRecordListByBusinessIdList(TcccInspectionRequest request);

    List<CallDetailRecordVO> findUserCallRecordList(TcccInspectionRequest request);

    void sendPushPhoneCallsHandling();

    void sendAiChatSummaryForCall(CallAiChatSummaryCreateMqMsg msg);

    Map<String, Date> getLastActiveTime(List<Long> patientIds);


}
