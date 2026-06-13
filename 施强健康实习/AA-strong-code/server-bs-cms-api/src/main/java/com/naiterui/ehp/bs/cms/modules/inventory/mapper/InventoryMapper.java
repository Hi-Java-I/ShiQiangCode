package com.naiterui.ehp.bs.cms.modules.inventory.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryExcelVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Transactional(readOnly = true)
    List<InventoryVO> getInventoryBySku(@Param("skuNumber") String skuNumber,@Param("warehouseId")Long warehouseId);

    @Transactional(readOnly = true)
    Page<SkuInventoryVO> getPage(@Param("page") IPage<SkuInventoryVO> page, @Param("ew") Wrapper<SkuInventoryVO> entityWrapper);

    /**
     * 导出库存Excel所需数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<SkuInventoryExcelVO> getAllInventory(@Param("ew") Wrapper<SkuInventoryVO> entityWrapper);
}
