package com.naiterui.ehp.bs.cms.modules.wms.controller;

import java.io.IOException;
import java.util.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import com.naiterui.ehp.bp.bo.b2c.cms.sku.SkuExtendVO;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.wms.feign.ISkuFeignClient;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISkuService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuManageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuVO;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * <pre>
 *      sku
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-05-20 19:29
 * @since 1.0.0
 */
@Slf4j
@Validated
@RestController
@Api(tags = "商品SKU：药品相关接口")
@RequestMapping("wms/medicine/sku")
public class SkuController {
    @Autowired
    private ISkuService skuService;
    @Autowired
    private ISkuFeignClient skuFeignClient;

    /**
     * 列表
     */
    @SysLog("SKU列表")
    @ApiOperation(value = "SKU列表")
    @GetMapping("/list/{productId}")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:sku:list')")
    public ResponseEntity<SkuManageVO> list(@PathVariable Long productId) {
        SkuManageVO skuManageVO = this.skuService.getSkuManage(productId);
        return ResponseEntity.ok(skuManageVO);
    }

    @SysLog("保存修改SKU:药品")
    @PostMapping("/update")
    @ApiOperation(value = "保存修改SKU:药品")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:sku:update')")
    public ResponseEntity<SkuManageVO> update(@Valid @RequestBody SkuVO skuVO) throws BusinessException {
        this.skuService.updateSku(skuVO);
        SkuManageVO skuManageVO = this.skuService.getSkuManage(skuVO.getProductId());
        return ResponseEntity.ok(skuManageVO);
    }
    @Deprecated
    @PostMapping("/addErpInfo")
    @ApiOperation(value = "保存修改SKU:药品 迁移到health-mall-product")
    public ResponseEntity<String> addErpInfo(@Valid @RequestBody CmsSkuBO skuVO ){

        this.skuService.addErpInfo( skuVO );
        return ResponseEntity.ok();
    }
    @SysLog("设置默认sku")
    @PostMapping("/default/{productId}/{skuId}")
    @ApiOperation(value = "设置默认sku")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:sku:update')")
    public ResponseEntity updateDefatule(@PathVariable("productId") Long productId, @PathVariable("skuId") Long skuId) throws BusinessException {
        this.skuFeignClient.updateDefatule(productId, skuId);
        SkuManageVO skuManageVO = this.skuService.getSkuManage(productId);
        return ResponseEntity.ok(skuManageVO);
    }

    @PostMapping("/upload")
    @PreAuthorize("hasPermission(authenticated,'wms:medicine:sku:update')")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        String url = this.skuService.upload(file);
        return ResponseEntity.ok(url);
    }

    @PostMapping("/getskuNumber")
    @ApiOperation("sku对应sku编码")
    public ResponseEntity<List<Map<Long,String>>> getskuNumber(@RequestBody Set<Long>   skuIds,@RequestParam("recomType") Integer recomType) {
        log.info("sku对应sku编码 prescripSalesList:{}{} ", skuIds,recomType);
        Map<Long,String>  page =  this.skuService.getskuNumber(skuIds,recomType);
        List<Map<Long,String>> skuList = new ArrayList<>();
        skuList.add(page);
        return ResponseEntity.ok(skuList);
    }

    @SysLog("SKU扩展信息详情")
    @ApiOperation(value = "SKU扩展信息详情")
    @GetMapping("/skuExtendInfo")
    public ResponseVO<SkuExtendVO> skuExtendInfo(@RequestParam("skuId") Long skuId) {
        return skuFeignClient.querySkuExtendInfoBySkuId(skuId);
    }

}
