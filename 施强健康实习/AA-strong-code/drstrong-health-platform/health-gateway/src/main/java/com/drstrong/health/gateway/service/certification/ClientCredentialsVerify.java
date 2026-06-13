package com.drstrong.health.gateway.service.certification;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.properties.ClientCredentialsProperties;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import com.drstrong.health.gateway.utils.WebFluxUtils;
import org.springframework.http.HttpMessage;
import org.springframework.web.server.ServerWebExchange;

import java.util.Optional;

public class ClientCredentialsVerify implements IVerify {
    @Override
    public Result<Void> exec(ServerWebExchange exchange, GatewaySecurityProperties gatewaySecurityProperties) {
        ClientCredentialsProperties clientCredentials = gatewaySecurityProperties.getClientCredentials();

        if (null != clientCredentials) {
            String secret = Optional.ofNullable(exchange).map(ServerWebExchange::getRequest).map(HttpMessage::getHeaders).map(x -> x.get(clientCredentials.getHeader()))
                    .map(y -> y.get(0))
                    .orElse(GlobalConstant.EMPTY_STRING);
            if (CharSequenceUtil.isNotEmpty(secret) && secret.equalsIgnoreCase(clientCredentials.getSecret()) && CollUtil.isNotEmpty(clientCredentials.getResourceList())) {
                return WebFluxUtils.isPathMatch(clientCredentials.getResourceList(), exchange.getRequest().getURI().getPath()) ? Result.success() : Result.failed(ResultStatus.FAIL);
            }
        }
        return Result.failed(ResultStatus.FAIL);
    }
}
