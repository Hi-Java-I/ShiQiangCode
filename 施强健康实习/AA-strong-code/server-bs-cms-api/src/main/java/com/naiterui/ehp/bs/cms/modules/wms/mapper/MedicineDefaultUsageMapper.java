package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.MedicineDefaultUsage;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuInfoVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteParamVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author guoyongxiang
 * @date 2020/6/23 18:47
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface MedicineDefaultUsageMapper extends BaseMapper<MedicineDefaultUsage> {

    @Transactional(readOnly = true)
    IPage<SkuUsageLiteVO> getPage(@Param("page") IPage<SkuUsageLiteParamVO> page, @Param("ew") QueryWrapper<SkuUsageLiteParamVO> entityWrapper);

    @Transactional(readOnly = true)
    SkuInfoVO getSkuById(@Param("skuId") Long skuId);

    @Transactional(readOnly = true)
    UsageVO getUsageById(@Param("skuId") Long skuId);

    @Transactional(readOnly = true)
    List<SkuUsageExcelVO> getUnsetUsageSkuList();

}
