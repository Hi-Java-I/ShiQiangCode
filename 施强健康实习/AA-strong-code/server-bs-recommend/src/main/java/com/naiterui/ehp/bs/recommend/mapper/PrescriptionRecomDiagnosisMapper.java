package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ActivityDiagnosisVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrescriptionRecomDiagnosisMapper extends BaseMapper<PrescriptionRecomDiagnosisEntity> {

    List<Long> getRecomIdByDiagnosisIds(@Param("diagnosisIds") List<Long> diagnosisIds, @Param("agencyId") Integer agencyId);

    List<ActivityDiagnosisVO> selectActivityDiagnosis(@Param("agencyId") Integer agencyId, @Param("diagnosisName") String diagnosisName, @Param("statusFlag") Integer statusFlag, @Param("doctorId") Long doctorId);

    List<Long> selectActivitayTemplateIdByDiagnosisList(@Param("activityDiagnosisIdList") List<Long> activityDiagnosisIdList);

}
