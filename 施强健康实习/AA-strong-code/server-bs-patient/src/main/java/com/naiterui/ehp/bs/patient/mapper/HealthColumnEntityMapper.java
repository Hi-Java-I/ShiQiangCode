package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.vo.PatientHealthColumnVO;
import com.naiterui.ehp.bs.patient.domain.HealthColumnEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @description HealthColumnEntityMapper
 * @since 2025/8/6
 */
@Mapper
public interface HealthColumnEntityMapper extends BaseMapper<HealthColumnEntity> {

    List<PatientHealthColumnVO> getHealthColumnList(@Param("ucUserId") Long ucUserId);
}
