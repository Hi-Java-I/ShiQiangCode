package com.naiterui.ehp.bs.cms.modules.healthmall.ware.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.healthmall.ware.feign.IPharmacyGoodsFeignClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Api(tags = "健康商城-库存管理")
@RestController
@RequestMapping("/mall/wms/waresku")
public class WareSkuController {

    @Autowired
    private IPharmacyGoodsFeignClient pharmacyGoodsFeignClient;

    @PostMapping("/syncstock")
    @ApiOperation("CMS后台同步SKU的库存")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "skuId", value = "sku id", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "operator", value = "操作人", dataType = "String")
    })
//    @PreAuthorize("hasPermission(authenticated,'mall:wms:sku:syncstock')")
    public ResponseEntity<Void> skuSyncStock(@RequestParam("skuId") Long skuId,
                                                 @RequestParam("operator") String operator) {
        Result<Void> result = pharmacyGoodsFeignClient.skuSyncStock(skuId, operator);
        if (result.isSuccess()) {
            return ResponseEntity.ok();
        }

        return ResponseEntity.error(Integer.parseInt(result.getCode()), result.getMsg());
    }

}
