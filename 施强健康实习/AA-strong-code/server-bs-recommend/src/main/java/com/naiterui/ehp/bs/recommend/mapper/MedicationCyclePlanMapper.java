package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.RequireMedicationCycleDTO;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;
import com.naiterui.ehp.bs.recommend.dto.XuFangRemindBacklogDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 药品用药周期计划 Mapper 接口
 */
@Mapper
public interface MedicationCyclePlanMapper extends BaseMapper<MedicationCyclePlan> {

    List<XuFangRemindBacklogDTO> queryMedicationPeriodLessThanThreeDays(@Param("ucUserId") String ucUserId);

    List<RequireMedicationCycleDTO> getRequireMedicationCyclePlan(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId);
}