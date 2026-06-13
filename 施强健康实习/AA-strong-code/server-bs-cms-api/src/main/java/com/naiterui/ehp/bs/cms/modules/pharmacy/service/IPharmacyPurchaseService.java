package com.naiterui.ehp.bs.cms.modules.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.DepositPurchase;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.DeliveryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacySelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PurchaseVO;

import java.util.List;

public interface IPharmacyPurchaseService extends IService<DepositPurchase> {

    PageVO<PurchaseVO> purchaseList(PageParamsVO pageParamsVO, PurchaseVO purchaseVO);

    List<PharmacySelectVO> pharmacyList();

    PageVO<DeliveryVO> deliveryList(PageParamsVO pageParamsVO, DeliveryVO deliveryVO);

    PageVO<InventoryVO> inventoryList(PageParamsVO pageParamsVO, InventoryVO inventoryVO);
}
