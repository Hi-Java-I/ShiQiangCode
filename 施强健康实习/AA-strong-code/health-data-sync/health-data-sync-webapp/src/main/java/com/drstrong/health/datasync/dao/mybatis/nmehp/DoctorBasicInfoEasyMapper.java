package com.drstrong.health.datasync.dao.mybatis.nmehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.nmehp.entity.DoctorBasicInfoEasy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生信息表(从海南监管库DOCTOR_BASIC_INFO同步) Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-01
 */
@DS(DsName.NM_EHP)
public interface DoctorBasicInfoEasyMapper extends BaseMapper<DoctorBasicInfoEasy> {

}
