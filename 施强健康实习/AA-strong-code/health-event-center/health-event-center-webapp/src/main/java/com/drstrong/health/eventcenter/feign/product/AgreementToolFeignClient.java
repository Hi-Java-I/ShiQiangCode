package com.drstrong.health.eventcenter.feign.product;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.product.model.response.result.ResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;

/**
 * @author huangpeng
 * @description AgreementToolFeignClient
 * @since 2024/5/7
 */
@FeignClient(name = ServiceNameConstants.PRODUCT, url = "${feign.url.product}")
public interface AgreementToolFeignClient {

    @GetMapping("/agreement/tool/invalidAgreementTask")
    ResultVO<Void> invalidAgreementTask(@NotNull(message = "待办ID不能为空") @RequestParam("taskId") Long taskId);
}
