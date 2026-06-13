package com.naiterui.ehp.bs.cms.modules.pharmacy.controller;

import java.util.Set;

import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.feign.WarehouseGoodsFeignClient;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IWarehouseGoodsService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseGoodsVO;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Slf4j
@Validated
@Api(tags = "药店合作商品")
@RestController
@RequestMapping("pharmacy/warehouse/goods")
public class WarehouseGoodsController {

    @Autowired
    private IWarehouseGoodsService warehouseGoodsService;
    @Autowired
    private WarehouseGoodsFeignClient warehouseGoodsFeignClient;

    /**
     * 商品查询
     */
    @SysLog("商品查询:cms中录入的商品")
    @GetMapping("/list")
    @ApiOperation("商品查询，cms中录入的商品")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:goods:list')")
    public ResponseEntity<PageVO<WarehouseGoodsVO>> list(PageParamsVO pageParamsVO, @Valid WarehouseGoodsVO warehouseGoodsVO) {
        PageVO<WarehouseGoodsVO> page = this.warehouseGoodsService.queryPage(pageParamsVO, warehouseGoodsVO);
        return ResponseEntity.ok(page);
    }

    /**
     * 已选合作商品
     */
    @SysLog("已选合作商品")
    @GetMapping("/select/list/{warehouseId}")
    @ApiOperation("已选合作商品")
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:goods:list')")
    public ResponseEntity<PageVO<WarehouseGoodsVO>> selectList(PageParamsVO pageParamsVO, @PathVariable("warehouseId") Long warehouseId) {
        PageVO<WarehouseGoodsVO> page = this.warehouseGoodsService.selectList(pageParamsVO, warehouseId);
        return ResponseEntity.ok(page);
    }

    /**
     * 删除合作商品
     */
    @SysLog("删除合作商品")
    @DeleteMapping("/select/list/{warehouseId}")
    @ApiOperation("删除合作商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuIds", value = "记录ID数组", dataType = "int", paramType = "body", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:delete')")
    public ResponseEntity<Void> delSelectList(@RequestBody Set<Long> skuIds, @PathVariable("warehouseId") Long warehouseId) throws BusinessException {
        this.warehouseGoodsFeignClient.delSelectList(warehouseId, skuIds);
        return ResponseEntity.ok();
    }

    /**
     * 设置合作商品
     */
    @SysLog("设置合作商品")
    @PostMapping("/select/list/{warehouseId}")
    @ApiOperation("设置合作商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuIds", value = "记录ID数组", dataType = "int", paramType = "body", required = true),
    })
    @PreAuthorize("hasPermission(authenticated,'pharmacy:partner:set')")
    public ResponseEntity<Void> setSelectList(@RequestBody Set<Long> skuIds, @PathVariable("warehouseId") Long warehouseId) throws BusinessException {
        String result = this.warehouseGoodsFeignClient.setSelectList(warehouseId, skuIds);
        log.info("result:",result);
        if (StringUtils.isNotBlank(result)){
            return ResponseEntity.error(result);
        }
        return ResponseEntity.ok();
    }

}
