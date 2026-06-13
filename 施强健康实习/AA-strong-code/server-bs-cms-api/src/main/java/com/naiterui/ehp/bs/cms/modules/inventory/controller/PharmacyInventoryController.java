package com.naiterui.ehp.bs.cms.modules.inventory.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.inventory.service.IPharmacyInventoryService;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Validated
@RestController
@Api(tags = "三方药店库存管理")
@RequestMapping("auth/pharmacy/inventory")
public class PharmacyInventoryController {

    @Autowired
    private IPharmacyInventoryService pharmacyInventoryService;

    @SysLog("三方药店库存查询")
    @PostMapping("/list")
    @ApiOperation("三方药店库存查询")
    @PreAuthorize("hasPermission(authenticated,'pharmacyInventory:list')")
    public ResponseEntity<PageVO<PharmacyInventoryVO>> list(@RequestBody PageParamsVO pageParamsVO, @RequestParam("pharmacyId") Long pharmacyId) throws BusinessException {
        return ResponseEntity.ok(this.pharmacyInventoryService.queryPage(pageParamsVO, pharmacyId));
    }

    @SysLog("三方药店库存数据导出")
    @GetMapping("/export")
    @ApiOperation("三方药店库存数据导出")
    @PreAuthorize("hasPermission(authenticated,'pharmacyInventory:export')")
    public void export(Long pharmacyId, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        this.pharmacyInventoryService.export(pharmacyId, request, response);
    }

}
