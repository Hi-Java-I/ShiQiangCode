package com.drstrong.health.cure.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.request.cure.DoctorFollowUpCntRequest;
import com.drstrong.health.common.response.cure.DoctorFollowUpCntResponse;
import com.drstrong.health.common.vo.cure.AppointmentCardVO;
import com.drstrong.health.common.vo.cure.CureReserveAssistantRequest;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.request.QueryCureReserveRequest;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.vo.consult.ReserveDateCountVO;
import com.drstrong.health.cure.vo.doctor.CureReserveOrderStatisticsVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/2
 */
public interface CureReserveOrderMapper extends BaseMapper<CureReserveOrder> {

    IPage<AppointmentCardVO> getAppointmentCard(IPage<CureReserveOrder> page, @Param("erpId") String erpId, @Param("reserveState") List<Integer> reserveState, @Param("name") String name, @Param("ucPatientId") Long ucPatientId);

    IPage<AppointmentCardVO> getAppointmentCardByHelperUcId(IPage<CureReserveOrder> page, @Param("helperUcId") Long helperUcId, @Param("reserveState") Integer reserveState, @Param("name") String name);

    Integer getReserveCount(@Param("erpId") String erpId, @Param("reserveState") Integer reserveState, @Param("name") String name);

    Integer getReserveCountByHelperUcId(@Param("helperUcId") Long helperUcId, @Param("reserveState") Integer reserveState, @Param("name") String name);

    IPage<AppointmentCardVO> getReserveListByPatient(IPage<CureReserveOrder> page, @Param("ucPatientId") Long ucPatientId);

    IPage<AppointmentCardVO> getReserveListByPatientAndPatientProfileId(IPage<CureReserveOrder> page, @Param("ucPatientId") Long ucPatientId, @Param("patientProfileId")Long patientProfileId);

    List<ReserveCountDTO> getReserveCountMap(@Param("erpId") String erpId, @Param("name") String name);

    void saveReserveInfo(CureReserveOrder cureReserveOrder);

    Integer numberLimit(@Param("ucDoctorId")Long ucDoctorId, @Param("startTimes")String startTimes, @Param("endTimes")String endTimes);

    List<ReserveDateCountVO> getReserveCountInfoByDoctorId(@Param("doctorId") Long doctorId);

    IPage<ReverseDataDTO> getReserveListByDoctor(IPage<CureReserveOrder> page, @Param("request") QueryCureReserveRequest request,@Param("patientProfileIds") List<Long> patientProfileIds);

    List<ReverseDataDTO> getReserveListTotal(@Param("request") QueryCureReserveRequest request);

    List<CureReserveWorkOrderDTO> getCureReserveListByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Integer  selectCountByDateAndIdAndCreatTime(@Param("ucPatientId") Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);

    List<CureReserveWorkOrderDTO> getYesterdayCureReserves(@Param("ucPatientIds") Set<Long> ucPatientIds);

    Long getByUcPatientIdAndUcDoctorIdAndDate(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("reserveStates") List<Integer> reserveStates);

    List<CureReserveOrder> getListByUcPatientIdAndUcDoctorIdAndDate(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("reserveStates") List<Integer> reserveStates);

    List<CureReserveOrder> getByDateAndReserveStates(@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("reserveStates") List<Integer> reserveStates);

    List<ReserveCountDTO> getReserveCountMapByDoctorHelper(@Param("userId") Long userId, @Param("name") String name);

    Integer getReserveCountByDoctorHelper(@Param("userId") Long userId, @Param("reserveState") Integer reserveState, @Param("name") String name);

    AppointmentCardVO getPatientLastAppointmentCard(@Param("request") CureReserveAssistantRequest cureReserveAssistantRequest);

    List<CureReserveOrder> getReserveByDoctorIdAndPatientIdAndStatus(@Param("ucDoctorId")Long ucDoctorId,@Param("ucPatientId") Long ucPatientId,@Param("reserveState") Integer reserveState);

    List<CureReserveOrder> getReserveByUcDoctorIdAndPatientIdAndBusinessId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("businessSourceId") String businessSourceId);

    void preToSave(@Param("id") Long id);

    List<CureReserveOrder> getByDateAndDoctor(@Param("startTime") Date startTime, @Param("endTime") Date endTime,@Param("doctorIds") List<Long> doctorId);

    CureReserveOrder getCureReserveBySource(@Param("businessType") Integer businessType, @Param("businessId") String businessId);

    List<CureReserveOrder> getCureReserveBySourceIds(@Param("businessType") Integer businessType, @Param("businessIds") List<String> businessIds);

    List<CureReserveOrder> getFutureToConsultCureReserve(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId);

    List<CureReserveOrder> getSourceReserveByUcDoctorIdAndPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    CureReserveDTO getCureReserveDTOById(@Param("cureReserveId") Long cureReserveId);

    Integer updateCancelReserveListStatus(@Param("reserveIds") List<Long> reserveIds,
                                          @Param("finalState") Integer finalState,
                                          @Param("ucUserId") Long ucUserId);

    List<CureReserveOrder> getReserveByUcUserIdAndTime(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("ucUserId") Long ucUserId, @Param("startTime") Date startTime ,@Param("endTime") Date endTime);

    Long getCureReserveId(@Param("ucDoctorId") Long ucDoctorId,@Param("ucPatientId") Long ucPatientId);

    List<CureReserveOrder> getCureReserveDTOByIdList(@Param("cureReserveIds") List<Long> cureReserveIds);

    List<CureReserveDTO> getCureReserveByBusinessTypeAndBusinessIds(@Param("businessType") Integer businessType, @Param("businessIds") List<String> businessIds);

    List<CureReserveDTO> getCureReserveByReserveDateConfirmTime(@Param("startTime") String startTime, @Param("endTime") String endTime);

    List<CureReserveOrderStatisticsVO> queryHospitalStatistics(@Param("query") HospitalStatisticsDTO query);

    List<DoctorFollowUpCntResponse> getReservationWriteOffList(@Param("request") DoctorFollowUpCntRequest request);

    List<BasicReserveInfo> selectBasicReserveInfo(List<Long> reserveIds);
    List<ReConsultationInfo> selectReConsultationInfo(@Param("list") List<String> reserveSns);
    List<ReConsultationInfo> selectFollowComplete(List<String> reserveSns);
    List<FollowUpReserve> selectFollowUpReserveIds(List<String> businessIds);
    List<FollowUpReserveDate> selectFollowUpReserveDates(List<Long> reserveIds);
    List<FollowUpReserve> selectBusinessTypeByReserveSn(@Param("reserveIds") List<Long> reserveIds);

    List<AdSubTaskRecordDetail> selectAdSubTaskRecordsByReserveIds(List<Long> reserveIds);

    Long getIfAmrRelationByCureReserveId(@Param("reserveId") Long reserveId);
}
