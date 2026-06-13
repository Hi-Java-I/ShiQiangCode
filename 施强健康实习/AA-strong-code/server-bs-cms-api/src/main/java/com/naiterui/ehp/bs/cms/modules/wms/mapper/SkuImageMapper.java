package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.SkuImage;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface SkuImageMapper extends BaseMapper<SkuImage> {

    @Transactional(readOnly = true)
    List<String> getBySkuId(@Param("skuId") Long skuId, @Param("type") Integer type);
}
