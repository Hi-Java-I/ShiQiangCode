package com.naiterui.ehp.bs.cms.modules.healthmall.ware.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @description: 健康商城-库存管理 远程接口
 * @author: Mars
 * @date: 2021/12/20 15:33
 */
@FeignClient(name = ServiceNameConstants.WARE, path = "/pharmacy-goods")
public interface IPharmacyGoodsFeignClient {

    @ApiOperation("CMS后台同步SKU的库存")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "skuId", value = "sku id", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "operator", value = "操作人", dataType = "String")
    })
    @PostMapping("/sku/syncstock")
    Result<Void> skuSyncStock(@RequestParam("skuId") Long skuId, @RequestParam("operator") String operator);
}
