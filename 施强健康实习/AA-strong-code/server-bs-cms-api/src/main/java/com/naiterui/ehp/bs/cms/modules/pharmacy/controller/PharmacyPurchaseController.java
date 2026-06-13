package com.naiterui.ehp.bs.cms.modules.pharmacy.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyPurchaseService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.DeliveryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacySelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PurchaseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Api(tags = "三方药店进销存管理")
@RestController
@AllArgsConstructor
@RequestMapping("pharmacy/purchase")
public class PharmacyPurchaseController {

    @Autowired
    private IPharmacyPurchaseService pharmacyPurchaseService;

    @SysLog("三方药店列表")
    @GetMapping("/pharmacyList")
    @ApiOperation("三方药店列表")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:purchase:purchaseList')")
    public ResponseEntity<List<PharmacySelectVO>> pharmacyList() {
        List<PharmacySelectVO> list = this.pharmacyPurchaseService.pharmacyList();
        return ResponseEntity.ok(list);
    }


    @SysLog("入库明细")
    @GetMapping("/purchaseList")
    @ApiOperation("入库明细")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:purchase:purchaseList')")
    public ResponseEntity<PageVO<PurchaseVO>> purchaseList(PageParamsVO pageParamsVO, PurchaseVO purchaseVO) {
        PageVO<PurchaseVO> page = this.pharmacyPurchaseService.purchaseList(pageParamsVO, purchaseVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("出库明细")
    @GetMapping("/deliveryList")
    @ApiOperation("出库明细")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:purchase:deliveryList')")
    public ResponseEntity<PageVO<DeliveryVO>> deliveryList(PageParamsVO pageParamsVO, DeliveryVO deliveryVO) {
        PageVO<DeliveryVO> page = this.pharmacyPurchaseService.deliveryList(pageParamsVO, deliveryVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("库存统计")
    @GetMapping("/inventoryList")
    @ApiOperation("库存统计")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:purchase:inventoryList')")
    public ResponseEntity<PageVO<InventoryVO>> inventoryList(PageParamsVO pageParamsVO, InventoryVO inventoryVO) {
        PageVO<InventoryVO> page = this.pharmacyPurchaseService.inventoryList(pageParamsVO, inventoryVO);
        return ResponseEntity.ok(page);
    }

}
