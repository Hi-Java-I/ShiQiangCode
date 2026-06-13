package com.drstrong.health.im.mapper;

import com.drstrong.health.im.domain.entity.Patient;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 病人基础信息-培培 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */
public interface PatientMapper extends BaseMapper<Patient> {

    Patient getUcId();

    List<Long> filterUcIds(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientIds") List<Long> ucPatientIds, @Param("patientSearchKey") String patientSearchKey);

    List<DrPatientRemarkname> getPatientRemarkname(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientIds") List<Long> ucPatientIds);
}
