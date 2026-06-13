package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDto;
import com.drstrong.health.datasync.model.ehp.entity.EffectiveScanDto;
import com.drstrong.health.datasync.model.nmehp.entity.Prescription;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用药推荐 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-03
 */
@DS(DsName.EHP)
public interface DrMedicationRecomMapper extends BaseMapper<DrMedicationRecom> {
    /**
     * 海南电子处方数据
     *
     * @param recomId
     * @return
     */
    Prescription getPrescriptionData(@Param("recomId") Long recomId);

    Prescription getDoctorDeptInfoByDeptId(@Param("deptId") int deptId);

    Prescription getDiseasesCodeByNames(@Param("diagnosisList") String[] diagnosisList);

    List<DrMedicationRecomDto> selectMedicationRecomByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate,
                                                                @Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    Long getBusinessIdByDoctorIdAndCreatedAt(@Param("doctorId") Long doctorId, @Param("createdAt") LocalDateTime createdAt);

    Long selectIdByDoctorAndPatientAndDate(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("createdAt") LocalDateTime createdAt);

    List<EffectiveScanDto> selectEffectiveScansByMinId(@Param("minId") Long minId);

    List<EffectiveScanDto> selectEffectiveScansByIds(@Param("effectiveScanIds") Set<Long> effectiveScanIds);

    int updateDiseaseCourseCycleId(@Param("diseaseCourseCycleId") Long diseaseCourseCycleId, @Param("id") Long id);
}
