package com.naiterui.ehp.bs.cms.modules.oms.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 订单远程接口
 *
 * @author wangzehao
 * @date 2019-01-28 11:42
 * @since 1.0.0
 */
@RequestMapping("/inner/logistics/company")
@FeignClient(name = ServiceNameConstants.B2C,configuration =  BusinessFeignClientsConfiguration.class)
public interface IOrdeLogisticsClient {

    /**
     * 更新订单物流信息
     */
    @GetMapping("/update")
    void update(@RequestParam("orderId") Long orderId) throws BusinessException;


}
