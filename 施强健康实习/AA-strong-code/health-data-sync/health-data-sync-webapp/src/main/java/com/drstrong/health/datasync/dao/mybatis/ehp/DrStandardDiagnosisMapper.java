package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrStandardDiagnosisEntity;

/**
 * 西药诊断
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:48
 */
@DS(DsName.EHP)
public interface DrStandardDiagnosisMapper extends BaseMapper<DrStandardDiagnosisEntity> {

}

