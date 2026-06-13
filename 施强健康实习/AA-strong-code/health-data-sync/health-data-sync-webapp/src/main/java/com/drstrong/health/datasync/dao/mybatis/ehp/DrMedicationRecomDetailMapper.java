package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 用药推荐详情 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@DS(DsName.EHP)
public interface DrMedicationRecomDetailMapper extends BaseMapper<DrMedicationRecomDetail> {

}
