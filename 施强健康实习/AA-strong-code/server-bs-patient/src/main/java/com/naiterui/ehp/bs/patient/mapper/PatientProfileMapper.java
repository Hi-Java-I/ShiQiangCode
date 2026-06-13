package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.naiterui.ehp.bs.patient.domain.PatientProfile;
import com.naiterui.ehp.bs.patient.dto.cure.SimpleConsultInfoDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PatientProfileMapper extends BaseMapper<PatientProfile> {

    SimpleConsultInfoDTO getLatestCureConsultPatientProfile(@Param("dto") PatientProfileBusinessDTO dto);

    Long getLatestReservePatientProfile(@Param("dto") PatientProfileBusinessDTO dto);

    Long getPatientProfileIdByParentSn(@Param("businessId") String businessId);

    Long getPatientProfileIdByInformationId(@Param("businessId") String businessId);

    // Long getPatientProfileIdByDoctorUcId(@Param("businessId") String businessId);

    Long getPatientProfileIdByFollowUpPlanCardId(@Param("businessId") String businessId);

    Long getPatientProfileIdByRecordId(@Param("businessId") String businessId);

    Long getPatientProfileIdByConsultId(@Param("businessId") String businessId);

    // Long getPatientProfileIdByPatientId(@Param("businessId") String businessId);









}
