package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDiagnosis;

/**
 * @author huangpeng
 * @description DrMedicationRecomDiagnosisMapper
 * @since 2024/6/12
 */
@DS(DsName.EHP)
public interface DrMedicationRecomDiagnosisMapper extends BaseMapper<DrMedicationRecomDiagnosis> {
}
