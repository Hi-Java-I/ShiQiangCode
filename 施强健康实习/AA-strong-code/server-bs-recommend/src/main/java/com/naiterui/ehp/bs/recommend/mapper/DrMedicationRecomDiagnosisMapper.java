package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bo.DrMedicationRecomInfoBO;
import com.naiterui.ehp.bs.recommend.dto.diagnosis.MedicationRecomWithDiagnosisDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DrMedicationRecomDiagnosisMapper extends BaseMapper<DrMedicationRecomDiagnosis> {

    List<DrMedicationRecomDiagnosis> listDiagnosisBySerialNumber(@Param("instanceSns") List<String> instanceSns);

    List<DrMedicationRecomInfoBO> listDiagnosisBySerialNumbers(@Param("instanceSns") List<String> instanceSns);

    PatientDiagnosisInfoVO getLastPatientDiagnosisInfoByUcPatientId(@Param("ucPatientId") Long ucPatientId);

    List<MedicationRecomWithDiagnosisDTO> selectRecomWithDiagnosis(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    List<MedicationRecomWithDiagnosisDTO> selectRecomWithDiagnosisByRecommendId(@Param("recommendId") Long recommendId);
}