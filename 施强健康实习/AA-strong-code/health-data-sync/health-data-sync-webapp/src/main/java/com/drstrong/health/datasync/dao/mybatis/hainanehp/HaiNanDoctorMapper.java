package com.drstrong.health.datasync.dao.mybatis.hainanehp;

import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 医生基础信息-培培 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
import com.baomidou.dynamic.datasource.annotation.DS;
@DS(DsName.HAI_NAN_EHP)
public interface HaiNanDoctorMapper extends BaseMapper<HaiNanDoctor> {

}
