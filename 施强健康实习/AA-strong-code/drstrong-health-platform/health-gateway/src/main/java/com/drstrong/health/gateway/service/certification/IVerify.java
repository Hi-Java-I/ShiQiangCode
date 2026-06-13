package com.drstrong.health.gateway.service.certification;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import org.springframework.web.server.ServerWebExchange;

public interface IVerify {
    Result<Void> exec(ServerWebExchange exchange, GatewaySecurityProperties gatewaySecurityProperties);
}
