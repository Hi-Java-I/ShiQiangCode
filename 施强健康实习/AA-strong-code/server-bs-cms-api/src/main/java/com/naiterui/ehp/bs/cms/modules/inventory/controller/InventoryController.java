package com.naiterui.ehp.bs.cms.modules.inventory.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.inventory.service.IInventoryService;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Validated
@RestController
@Api(tags = "库存管理")
@RequestMapping("inventory")
public class InventoryController {

    @Autowired
    private IInventoryService inventoryService;

    /**
     * 库存查询
     */
    @SysLog("库存查询")
    @GetMapping("/list")
    @ApiOperation("库存查询")
    @PreAuthorize("hasPermission(authenticated,'inventory:list')")
    public ResponseEntity<PageVO<SkuInventoryVO>> list(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory) {
        return ResponseEntity.ok(this.inventoryService.queryPage(pageParamsVO, skuInventory));
    }
    
    /**
     * 库存导出
     */
    @SysLog("库存导出")
    @GetMapping("/export")
    @ApiOperation("库存导出")
    @PreAuthorize("hasPermission(authenticated,'inventory:export')")
    public ResponseEntity<List> export(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        this.inventoryService.export(pageParamsVO, skuInventory,request,response);
        return ResponseEntity.ok(new ArrayList<>(0));
    }

}
