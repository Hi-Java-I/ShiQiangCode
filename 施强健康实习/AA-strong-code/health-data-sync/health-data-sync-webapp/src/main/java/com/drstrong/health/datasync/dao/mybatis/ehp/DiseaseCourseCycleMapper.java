package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DiseaseCourseCycleEntity;

/**
 * 全病程周期表
 *
 * @author liuqiuyi
 * @date 2024/11/12 15:14
 */
@DS(DsName.EHP)
public interface DiseaseCourseCycleMapper extends BaseMapper<DiseaseCourseCycleEntity> {

}
