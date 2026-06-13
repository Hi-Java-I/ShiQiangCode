package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.AdvanceMedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 预病历表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
@Mapper
public interface AdvanceMedicalRecordMapper extends BaseMapper<AdvanceMedicalRecord> {

    AdvanceMedicalRecord getByIdAndDoctorId(@Param("id") Long id, @Param("doctorId") Long doctorId);
}
