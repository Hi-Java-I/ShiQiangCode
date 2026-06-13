package com.naiterui.ehp.bs.recommend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PatientMapper {

	Integer getPatientAgencyId(@Param("patientId") Long patientId);

	List<Long> filterUcIds(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("patientSearchKey") String patientSearchKey);

	List<Long> filterUcIdsV2(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("patientProfileSearchKey") String patientProfileSearchKey);

}
