package com.naiterui.ehp.bs.cms.modules.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface IPharmacyInventoryService extends IService<Inventory> {

    PageVO<PharmacyInventoryVO> queryPage(PageParamsVO pageParamsVO, Long pharmacyId) throws BusinessException;

    void export(Long pharmacyId, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

}
