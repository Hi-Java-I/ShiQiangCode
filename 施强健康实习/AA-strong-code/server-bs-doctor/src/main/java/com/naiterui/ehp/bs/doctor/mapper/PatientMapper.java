package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.doctor.vo.PatientNameVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PatientMapper extends BaseMapper<Patient> {

    List<Long> getPatientIdsByDoctorId(@Param("doctorId") Long doctorId, @Param("name") String name);

    List<PatientNameVO> getPatientDetailsByIds(@Param("doctorId") Long doctorId, @Param("patientIdList") List<Long> patientIdList);
}