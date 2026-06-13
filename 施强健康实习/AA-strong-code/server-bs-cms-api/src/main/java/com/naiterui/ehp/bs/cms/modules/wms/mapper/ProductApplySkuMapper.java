package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApplySku;
import org.apache.ibatis.annotations.Param;

@DS(DsName.EHP)
public interface ProductApplySkuMapper extends BaseMapper<ProductApplySku> {

    int removeWarehouseId(@Param("id") Long id);
}
