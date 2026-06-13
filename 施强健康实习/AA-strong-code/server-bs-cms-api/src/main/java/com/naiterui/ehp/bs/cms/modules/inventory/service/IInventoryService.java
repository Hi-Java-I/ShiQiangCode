package com.naiterui.ehp.bs.cms.modules.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface IInventoryService extends IService<Inventory> {

    PageVO<SkuInventoryVO> queryPage(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory);

    List<Inventory> queryBySkuIdsAndWarehouseId(Set<Long> skuIds,Long warehouseId);

    /**
     * 
     * @param pageParamsVO
     * @param skuInventory
     * @param request
     * @param response
     * @return
     */
    void export(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

}
