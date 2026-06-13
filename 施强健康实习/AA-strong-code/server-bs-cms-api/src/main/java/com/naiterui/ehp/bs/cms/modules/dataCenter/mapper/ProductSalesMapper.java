package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSalesExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.ProductSaleHistoryPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/30
 * @Description:
 */
@DS(DsName.EHP)
public interface ProductSalesMapper {

    /**
     * 查询医生所有
     * @param dateGte
     * @param dateLte
     * @param ew
     * @return
     */
    @Transactional(readOnly = true)
    List<ProductSalesExcelDTO> queryProductSalesAll(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte, @Param("ids") List<Long> ids, @Param("wpId") Long wpId, @Param("warehouseId") Long warehouseId, @Param("pharmacyId") Long pharmacyId,@Param("agencyId") Integer agencyId, @Param("ew") QueryWrapper<ProductSalesExcelDTO> ew);

    /**
     * 获取所有
     * @param ew
     * @return
     */
    @Transactional(readOnly = true)
    Page<ProductSaleHistoryPO> getSkuHistory(@Param("page") IPage<ProductSalesHistoryQueryVO> page, @Param("ew") QueryWrapper<ProductSalesHistoryQueryVO> ew);
    
}