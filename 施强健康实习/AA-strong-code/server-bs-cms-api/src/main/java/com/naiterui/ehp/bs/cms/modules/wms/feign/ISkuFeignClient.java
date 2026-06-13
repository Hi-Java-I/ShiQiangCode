package com.naiterui.ehp.bs.cms.modules.wms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import com.naiterui.ehp.bp.bo.b2c.cms.sku.SkuExtendVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;

@RequestMapping("/inner/cms/sku")
//@FeignClient(name = "sku", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface ISkuFeignClient {

    @PostMapping
    void saveOrUpdate(@RequestBody CmsSkuBO skuVO) throws BusinessException;

    @PutMapping("/defautl/{productId}/{skuId}")
    void updateDefatule(@PathVariable("productId") @NotNull(message = "productId不能为null") Long productId,
                        @PathVariable("skuId") @NotNull(message = "skuId不能为null") Long skuId) throws BusinessException;

    @PostMapping("/sendProduct")
	void sendProduct(@RequestParam("productId") Long productId);

    @GetMapping("/query/skuId")
    ResponseVO<SkuExtendVO> querySkuExtendInfoBySkuId(@RequestParam("skuId") Long skuId);
}
