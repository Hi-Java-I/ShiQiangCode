package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineCategoryVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Repository
@DS(DsName.EHP)
public interface ProductMapper extends BaseMapper<Product> {
    @Transactional(readOnly = true)
    List<MedicineCategoryVO> getMedicineCategoryNameList(@Param("productIdSet") Set<Long> productIdSet);

    @Transactional(readOnly = true)
    List<MedicineCategoryVO> getMedicineWarehouseNameList(@Param("productIdSet") Set<Long> productIdSet);

    @Transactional(readOnly = true)
    List<MedicineCategoryVO> getMedicinePharmacyNameList(@Param("productIdSet") Set<Long> productIdSet);

    @Transactional(readOnly = true)
    IPage<ProductVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") QueryWrapper<ProductVO> entityWrapper,
                             @Param("categoryId") Long categoryId, @Param("pharmacyId") Long pharmacyId, @Param("pharmacyType") Integer pharmacyType);

    /**
     * 获取所有的商品
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<ProductExcelVO> getAllProduct(@Param("ew") QueryWrapper<ProductVO> entityWrapper,
                                       @Param("categoryId") Long categoryId, @Param("pharmacyId") Long pharmacyId, @Param("pharmacyType") Integer pharmacyType);

    @Transactional(readOnly = true)
    ProductVO getById(@Param("productId") Long productId);

}
