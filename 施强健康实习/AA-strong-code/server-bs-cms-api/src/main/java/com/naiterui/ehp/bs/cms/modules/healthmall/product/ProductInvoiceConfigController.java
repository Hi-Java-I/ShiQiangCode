package com.naiterui.ehp.bs.cms.modules.healthmall.product;

import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.model.request.product.CskuInvoiceConfigRequest;
import com.drstrong.health.product.model.request.product.ProductInvoiceConfigRequest;
import com.drstrong.health.product.model.response.product.ProductInvoiceConfigVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductInvoiceConfigRemoteApi;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @author huangpeng
 * @description ProductInvoiceConfigController
 * @since 2023/11/29
 */
@RestController
@RequestMapping("/auth/product/invoice/congfig")
public class ProductInvoiceConfigController {

    @Autowired
    private ProductInvoiceConfigRemoteApi productInvoiceConfigRemoteApi;

    /**
     * 根据后台一级分类ID获取商品税收信息
     *
     * @param backCategoryId
     * @return
     */
    @ApiOperation("根据后台一级分类ID获取商品税收信息")
    @GetMapping({"/getInfo"})
    @PreAuthorize("hasPermission(authenticated,'product:invoice:congfig:getInfo')")
    public ResultVO<ProductInvoiceConfigVO> getProductInvoiceConfigInfo(@RequestParam("backCategoryId") @NotNull Long backCategoryId) {
        return productInvoiceConfigRemoteApi.getProductInvoiceConfigInfo(backCategoryId);
    }

    /**
     * 新增/修改商品分类税收信息
     *
     * @param productInvoiceConfigRequest
     * @return
     */
    @ApiOperation("新增/修改商品税收信息")
    @PostMapping({"/saveOrUpdate"})
    @PreAuthorize("hasPermission(authenticated,'product:invoice:congfig:saveOrUpdate')")
    public ResultVO<Void> saveOrUpdateProductInvoiceConfig(@RequestBody @Valid ProductInvoiceConfigRequest productInvoiceConfigRequest) {
        productInvoiceConfigRequest.setUserId(UserUtil.getUserId());
        return productInvoiceConfigRemoteApi.saveOrUpdateCategoryInvoiceConfig(productInvoiceConfigRequest);
    }

    /**
     * 获取商品库商品税收信息
     *
     * @param specCode
     * @return
     */
    @ApiOperation("获取商品库商品税收信息")
    @GetMapping({"/csku/getInfo"})
    @PreAuthorize("hasPermission(authenticated,'product:invoice:congfig:csku:saveOrUpdate')")
    public ResultVO<ProductInvoiceConfigVO> getCskuInvoiceConfigInfo(@RequestParam("specCode") @NotNull String specCode) {
        return productInvoiceConfigRemoteApi.getCskuInvoiceConfigInfo(specCode);
    }

    /**
     * 新增/修改商品库商品分类税收信息
     *
     * @param cskuInvoiceConfigRequest
     * @return
     */
    @ApiOperation("新增/修改商品库商品分类税收信息")
    @PostMapping({"/csku/saveOrUpdate"})
    @PreAuthorize("hasPermission(authenticated,'product:invoice:congfig:csku:saveOrUpdate')")
    public ResultVO<Void> saveOrUpdateCskuInvoiceConfig(@RequestBody @Valid CskuInvoiceConfigRequest cskuInvoiceConfigRequest) {
        cskuInvoiceConfigRequest.setUserId(UserUtil.getUserId());
        return productInvoiceConfigRemoteApi.saveOrUpdateCskuInvoiceConfig(cskuInvoiceConfigRequest);
    }

    @ApiOperation("初始化中药材税收信息数据")
    @PostMapping({"initializeChineseInvoiceInfo"})
    public void initializeChineseInvoiceInfo() {
//        dataSyncFacade.initSkuDiagnosisInfo();
    }

}
