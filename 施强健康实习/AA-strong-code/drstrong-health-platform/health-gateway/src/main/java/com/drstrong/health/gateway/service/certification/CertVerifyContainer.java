package com.drstrong.health.gateway.service.certification;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import org.springframework.web.server.ServerWebExchange;

/**
 * 由于网关请求量过多，采用策略模式会new出大量对象占用内存，故将单例和策略结合使用
 */
public class CertVerifyContainer {
    private static CertVerifyContainer instance = new CertVerifyContainer();

    private IVerify whiteListVerify = new WhiteListVerify();

    private IVerify clientCredentialsVerify = new ClientCredentialsVerify();

    private CertVerifyContainer() {

    }

    public static CertVerifyContainer getInstance() {
        return instance;
    }

    public Result<Void> whiteListVerify(ServerWebExchange exchange, GatewaySecurityProperties gatewaySecurityProperties) {
        return whiteListVerify.exec(exchange, gatewaySecurityProperties);
    }

    public Result<Void> clientCredentialsVerify(ServerWebExchange exchange, GatewaySecurityProperties gatewaySecurityProperties) {
        return clientCredentialsVerify.exec(exchange, gatewaySecurityProperties);
    }
}
