package com.naiterui.ehp.bs.cms.modules.pharmacy.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RequestMapping("/inner/cms/warehouse/goods")
//@FeignClient(name = "warehouseGoods", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C,  configuration = BusinessFeignClientsConfiguration.class)
public interface WarehouseGoodsFeignClient {

    /**
     * 删除选中商品
     */
    @DeleteMapping("/{warehouseId}")
    void delSelectList(@PathVariable("warehouseId") Long warehouseId, @RequestBody Set<Long> skuIds) throws BusinessException;

    /**
     * 设置选中商品
     */
    @PostMapping("/{warehouseId}")
    String setSelectList(@PathVariable("warehouseId") Long warehouseId, @RequestBody Set<Long> skuIds) throws BusinessException;

}
