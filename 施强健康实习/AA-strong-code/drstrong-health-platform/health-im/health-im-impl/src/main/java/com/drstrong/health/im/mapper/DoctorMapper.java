package com.drstrong.health.im.mapper;

import com.drstrong.health.im.domain.entity.Doctor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生基础信息-培培 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */
public interface DoctorMapper extends BaseMapper<Doctor> {

    Doctor selectDoctorByNameAndPatientId(String name, Long patientId);
}
