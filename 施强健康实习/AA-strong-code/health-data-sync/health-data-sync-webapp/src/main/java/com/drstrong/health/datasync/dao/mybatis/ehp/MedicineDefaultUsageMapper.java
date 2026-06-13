package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;

/**
 * 西药频次
 *
 * @author liuqiuyi
 * @date 2023/2/8 16:24
 */
@DS(DsName.EHP)
public interface MedicineDefaultUsageMapper extends BaseMapper<MedicineDefaultUsageEntity> {
}
