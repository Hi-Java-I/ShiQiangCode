package com.naiterui.ehp.bs.cms.modules.pharmacy.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/inner/cms/pharmacy")
//@FeignClient(name = "pharmacy", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface PharmacyFeignClient {

    /**
     * 保存更新
     */
    @PostMapping
    Long saveOrUpdate(@RequestBody PharmacyBO pharmacyBO) throws BusinessException;

    /**
     * 更新状态
     */
    @PutMapping("/{id}/{status}")
    void updateStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status) throws BusinessException;
}
