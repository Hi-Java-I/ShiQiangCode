package com.naiterui.ehp.bs.cms.modules.pharmacy.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyGoodsDicBO;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyPurchasePriceBO;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyRelatedBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RequestMapping("/inner/cms/pharmacy/goods")
//@FeignClient(name = "pharmacyGoods", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface PharmacyGoodsFeignClient {

    /**
     * 根据ID查找三方药店商品字典
     */
    @GetMapping("/getDic/{pharmacyId}/{goodsId}")
    PharmacyGoodsDicBO getDic(@PathVariable("pharmacyId") Long pharmacyId, @PathVariable("goodsId") String goodsId);

    /**
     * 删除选中商品
     */
    @DeleteMapping("/{pharmacyId}")
    void delSelectList(@PathVariable("pharmacyId") Long pharmacyId, @RequestBody Set<Long> skuIds) throws BusinessException;

    /**
     * 设置选中商品
     */
    @PostMapping("/{pharmacyId}")
    String setSelectList(@PathVariable("pharmacyId") Long pharmacyId, @RequestBody Set<Long> skuIds) throws BusinessException;

    /**
     * 修改进货单价
     */
    @PostMapping("/updatePurchasePrice")
    void updatePurchasePrice(@RequestBody PharmacyPurchasePriceBO pharmacyPurchasePriceBO);

    /**
     * 关联三方药店商品
     */
    @PostMapping("/related")
    String related(@RequestBody PharmacyRelatedBO pharmacyRelatedBO);
}
