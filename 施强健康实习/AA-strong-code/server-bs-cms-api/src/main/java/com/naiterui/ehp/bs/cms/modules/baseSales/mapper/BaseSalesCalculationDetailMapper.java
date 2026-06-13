package com.naiterui.ehp.bs.cms.modules.baseSales.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.BaseSalesCalculationDetailEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 基础销售额计算明细表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-02-14
 */
@DS(DsName.MANAGEMENT)
public interface BaseSalesCalculationDetailMapper extends BaseMapper<BaseSalesCalculationDetailEntity> {

}
