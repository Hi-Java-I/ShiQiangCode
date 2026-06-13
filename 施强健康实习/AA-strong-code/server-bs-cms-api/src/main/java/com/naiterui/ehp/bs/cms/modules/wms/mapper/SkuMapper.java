package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Repository
@DS(DsName.EHP)
public interface SkuMapper extends BaseMapper<Sku> {
    @Transactional(readOnly = true)
    List<SkuVO> getSkuByProductId(@Param("productId") Long productId);

	IPage<ProductSkuVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") QueryWrapper<ProductSkuVO> query, @Param("pharmacyId") Long pharmacyId, @Param("pharmacyType") Integer pharmacyType);

	int updateStatus(@Param("skuId") Long skuId, @Param("status") Integer status);

	int updateSalePrice(@Param("skuId") Long skuId, @Param("salePrice") Integer salePrice);

	SkuVO getSkuById(@Param("skuId") Long skuId);

    Long insertHistory(@Param("skuBO")  CmsSkuBO skuBO);

	List<SkuVO> getskuNumber(@Param("ids") Set<Long> skuIds);

    List<MedicineSkuVO> getMedicineWarehouseNameList(@Param("skuIdSet") Set<Long> skuIdSet);

    List<MedicineSkuVO> getMedicinePharmacyNameList(@Param("skuIdSet") Set<Long> skuIdSet);
}
