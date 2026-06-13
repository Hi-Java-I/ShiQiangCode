package com.drstrong.health.gateway.service.certification;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import com.drstrong.health.gateway.utils.WebFluxUtils;
import org.springframework.web.server.ServerWebExchange;

public class WhiteListVerify implements IVerify {
    @Override
    public Result<Void> exec(ServerWebExchange exchange, GatewaySecurityProperties gatewaySecurityProperties) {
        return WebFluxUtils.isPathMatch(gatewaySecurityProperties.getWhiteList(), exchange.getRequest().getURI().getPath()) ? Result.success() : Result.failed(ResultStatus.FAIL);
    }
}
