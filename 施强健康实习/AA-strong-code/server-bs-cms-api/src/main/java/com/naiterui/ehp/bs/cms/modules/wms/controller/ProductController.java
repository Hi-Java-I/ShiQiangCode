package com.naiterui.ehp.bs.cms.modules.wms.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.naiterui.ehp.bs.cms.modules.wms.entity.SkuInvoice;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@RestController
@Api(tags = "商品")
@Slf4j
@RequestMapping("wms/product")
public class ProductController {

    @Autowired
    private IProductService productService;

    @Value("${patient.drug.blacklist.product.search.limit}")
    private Integer drugBlacklistProductSearchLimit;

    @GetMapping("/list")
    @ApiOperation(value = "商品列表")
    @PreAuthorize("hasPermission(authenticated,'wms:product:list')")
    public ResponseEntity<PageVO<ProductVO>> list(PageParamsVO pageParamsVO, ProductVO productVO) {
        PageVO<ProductVO> page = this.productService.queryPage(pageParamsVO, productVO);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/export")
    @ApiOperation(value = "商品列表导出")
//    @PreAuthorize("hasPermission(authenticated,'wms:product:list')")
    public ResponseEntity<Void> export(PageParamsVO pageParamsVO, ProductVO productVO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        this.productService.export(pageParamsVO, productVO, request, response);
        return ResponseEntity.ok();
    }

    @ApiOperation(value = "商品SKU列表")
    @GetMapping("/sku/list")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:list')")
    public ResponseEntity<PageVO<ProductSkuVO>> skuList(PageParamsVO pageParamsVO, ProductSkuVO skuVO) {
        PageVO<ProductSkuVO> page = productService.getSkuPage(pageParamsVO, skuVO);
        return ResponseEntity.ok(page);
    }

    @ApiOperation(value = "商品SKU上架")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuId", value = "skuID", required = true, dataType = "long")
    })
    @PostMapping("/sku/online")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:update')")
    public ResponseEntity<Void> skuOnline(@RequestParam Long skuId) throws BusinessException {
        productService.skuOnline(skuId);
        return ResponseEntity.ok();
    }

    @ApiOperation(value = "商品SKU下架")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuId", value = "skuID", required = true, dataType = "long")
    })
    @PostMapping("/sku/offline")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:update')")
    public ResponseEntity<Void> skuOffline(@RequestParam Long skuId) throws BusinessException {
        productService.skuOffline(skuId);
        return ResponseEntity.ok();
    }

    @ApiOperation(value = "商品SKU下架")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuId", value = "skuID", required = true, dataType = "long"),
            @ApiImplicitParam(name = "salePrice", value = "销售价：以分为单位", required = true, dataType = "int"),
    })
    @PostMapping("/sku/updatePrice")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:update')")
    public ResponseEntity<Void> skuOffline(@RequestParam Long skuId, @RequestParam Integer salePrice)
            throws BusinessException {
        productService.updateSkuPrice(skuId, salePrice);
        return ResponseEntity.ok();
    }

    @ApiOperation(value = "获取商品SKU发票信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuId", value = "skuID", required = true, dataType = "long")
    })
    @GetMapping("/sku/invoice/info")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:update')")
    public ResponseEntity<SkuInvoice> skuInvoiceInfo(@RequestParam Long skuId)
            throws BusinessException {
        return ResponseEntity.ok(productService.getSkuInvoiceInfo(skuId));
    }

    @ApiOperation(value = "更新商品SKU发票信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "skuId", value = "skuID", required = true, dataType = "long"),
            @ApiImplicitParam(name = "invoiceCode", value = "发票编码", required = true, dataType = "string"),
            @ApiImplicitParam(name = "taxRate", value = "发票税率:百分数（0-100）", required = true, dataType = "int"),
    })
    @PostMapping("/sku/invoice/update")
    @PreAuthorize("hasPermission(authenticated,'wms:product:sku:invoice:update')")
    public ResponseEntity<Void> skuInvoiceUpdate(@RequestParam Long skuId,
                                                 @RequestParam String invoiceCode, @RequestParam Integer taxRate)
            throws BusinessException {
        productService.updateSkuInvoice(skuId, invoiceCode, taxRate);
        return ResponseEntity.ok();
    }


    @GetMapping("/spu")
    @ApiOperation(value = "商品spu列表")
    public ResponseEntity<List<ProductVO>> getSpuList(@RequestParam String name, @RequestParam Integer type) {
        List<ProductVO> voList = this.productService.getSpuList(name, type);
        return ResponseEntity.ok(voList);
    }

    @GetMapping("/spu/detail")
    @ApiOperation(value = "商品信息")
    public Result<PageResult<ProductVO>> getSimpleProduct(@RequestParam @NotBlank String name, PageParamsVO pageParamsVO) {
        pageParamsVO.setPageNo(Objects.nonNull(pageParamsVO.getPageNo()) ? pageParamsVO.getPageNo() : 1);
        pageParamsVO.setPageSize(drugBlacklistProductSearchLimit);
        log.info("查询药的商品信息，name:{}, pageParamsVO:{}", name, pageParamsVO);
        PageResult<ProductVO> productVO = this.productService.getSimpleProduct(name, pageParamsVO);
        return Result.success(productVO);
    }
}
