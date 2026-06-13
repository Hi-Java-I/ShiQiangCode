package com.naiterui.ehp.bs.cms.modules.oms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.vo.OrderAuditControlVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 订单审核控制接口
 *
 * @author lsx
 * @date 2019-01-28 11:42
 * @since 1.0.0
 */
@RequestMapping("/auth/combine/order")
@FeignClient(name = ServiceNameConstants.ORDER, configuration = BusinessFeignClientsConfiguration.class)
public interface IOrderAuditControlFeignClient {

    /**
     * 订单审核控制
     */
    @PostMapping("/audit/control")
    ResultVO<Void> auditControl(@RequestBody OrderAuditControlVO orderAuditControlVO) throws BusinessException;

}
