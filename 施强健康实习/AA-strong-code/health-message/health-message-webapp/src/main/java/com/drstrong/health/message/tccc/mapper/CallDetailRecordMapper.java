package com.drstrong.health.message.tccc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.CallRecordQueryRequest;
import com.drstrong.health.message.tccc.request.CdrDataExportRequest;
import com.drstrong.health.message.tccc.request.CdrQueryRequest;
import com.drstrong.health.message.tccc.response.CdrExportVO;
import com.drstrong.health.message.tccc.response.CdrQueryVO;
import com.drstrong.health.message.tccc.response.CdrVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 通话记录 Mapper 接口
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@Repository
public interface CallDetailRecordMapper extends BaseMapper<CallDetailRecord> {

    IPage<CdrVO> pageCdr(Page<?> page, @Param("queryDTO") CdrQueryRequest queryDTO);

    IPage<CdrQueryVO> pageQueryCdr(Page<?> page, @Param("callRecordQueryRequest") CallRecordQueryRequest callRecordQueryRequest, @Param("ucUserId") Long ucUserId);

    IPage<CdrVO> pageCallerCdr(Page<?> page, @Param("callerUcUserId")Long callerUcUserId);

    Long statisticsCallerTotalCallDuration(@Param("callerUcUserId")Long callerUcUserId);

    Long statisticsCallerTotalCallDurationWithTime(@Param("callerUcUserId")Long callerUcUserId,
                                                   @Param("beginTime")Date beginTime,
                                                   @Param("endTime")Date endTime);

    /**
     * 通过时间+用户查询通话记录
     */
    List<CdrVO> findListByUcCallerIdAndUcCalleeId(@Param("ucUserFirst")Long ucUserFirst, @Param("ucUserSecond")Long ucUserSecond, @Param("timeFrom")LocalDateTime timeFrom , @Param("timeTO")LocalDateTime timeTO, @Param("chatTime") Long chatTime);


    /**
     * 通过时间+用户查询通话记录 （单向版）
     */
    List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(@Param("request") TcccTimeRequest request);

    /**
     * 通过呼入/呼出用户id查询最后一次通话时间（单向版）
     */
    CdrVO findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(@Param("ucUserFirst") Long ucUserFirst, @Param("ucUserSecond") Long ucUserSecond, @Param("chatTime") Long chatTime);

    /**
     * 获取相关通话记录
     */
    List<CallDetailRecord> selectByUserIdAndType(@Param("ucUserId") Long ucUserId, @Param("type") Integer type);

    void processedById(@Param("cdrId") Integer cdrId,@Param("processingId") Long processingId);

    Integer unProcessedCount(@Param("ucUserId") Long ucUserId);

    List<CdrExportVO> selectDataList(@Param("cdrDataExportRequest") CdrDataExportRequest cdrDataExportRequest, @Param("erpIds") List<String> erpIds);

    IPage<CdrQueryVO> pageQuery(Page<?> page, @Param("callRecordQueryRequest") CallRecordQueryRequest callRecordQueryRequest);

    List<CallDetailRecord> getCdrList(@Param("ucDoctorAssistantId") Long ucDoctorAssistantId, @Param("ucPatientId") Long ucPatientId, @Param("prePatientId") Long prePatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("ucAssistantId") Long ucAssistantId);

    List<CdrVO> batchGetLatestCallerCdr(@Param("latestCallersRequest") LatestCallersRequest latestCallersRequest);

    List<String> selectNameByCallerType(@Param("accountType") Integer accountType);

    List<String> selectNameByCalleeType(@Param("accountType") Integer accountType);

    // 在 CallDetailRecordMapper 接口中添加方法
    Long sumTcccDurationByConditions(@Param("callerType") Integer callerType,
                                     @Param("endStatus") String endStatus,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);


    void processedByPhone(@Param("phone") String phone,@Param("processingId") Long processingId);
    List<CallDetailRecord> getLastActiveTime(@Param("patientIds") List<Long> patientIds);

}
