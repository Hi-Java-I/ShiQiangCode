package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;

/**
 * @author huangpeng
 * @description DrHealthPrescriptionMapper
 * @since 2024/1/24
 */
@DS(DsName.EHP)
public interface DrHealthPrescriptionMapper extends BaseMapper<DrHealthPrescription> {
}
