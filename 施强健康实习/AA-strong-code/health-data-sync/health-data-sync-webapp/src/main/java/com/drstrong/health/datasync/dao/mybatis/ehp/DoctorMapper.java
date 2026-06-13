package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生基础信息-培培 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-08
 */
@DS(DsName.EHP)
public interface DoctorMapper extends BaseMapper<Doctor> {

}
