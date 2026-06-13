package com.drstrong.health.gateway.filter;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import com.drstrong.health.gateway.service.certification.CertVerifyContainer;
import com.drstrong.health.gateway.utils.WebFluxUtils;
import com.drstrong.health.satoken.utils.SaAuthUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMessage;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.net.InetSocketAddress;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : GlobalCertificationFilter </p>
 */
@Slf4j
@Component
public class GlobalCertificationFilter implements GlobalFilter, Ordered {

    @Resource
    private GatewaySecurityProperties gatewaySecurityProperties;

    /**
     * SA-TOKEN官方推荐方式不基于gateway全局过滤器，配置白名单URL较为复杂。
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        log.debug("[HEALTH-GATEWAY] |- Gateway Global Certification Filter in use!");

        CertVerifyContainer instance = CertVerifyContainer.getInstance();
        // 1.检查是否是免登陆连接
        // 2.检查是否是客户端凭证校验
        if (instance.whiteListVerify(exchange, gatewaySecurityProperties).isSuccess() || instance.clientCredentialsVerify(exchange, gatewaySecurityProperties).isSuccess()) {
            ServerHttpRequest newRequest = exchange.getRequest().mutate()
                    .header(GlobalConstant.GATEWAY_HEADER, GlobalConstant.GATEWAY_VALUE)
                    .header(GlobalConstant.GATEWAY_HEAD, GlobalConstant.GATEWAY_VALUE)
                    .build();
            ServerWebExchange newExchange = exchange.mutate().request(newRequest).build();
            return chain.filter(newExchange);
        }

        try {
            SaAuthUtil.checkLogin();
        } catch (Exception e) {
            log.error("[HEALTH-GATEWAY] | 登录异常，来源IP：{}, token：{}, path:{}", Optional.of(exchange).map(ServerWebExchange::getRequest).map(ServerHttpRequest::getRemoteAddress).map(InetSocketAddress::getHostName).orElse(CharSequenceUtil.EMPTY),
                    Optional.of(exchange)
                            .map(ServerWebExchange::getRequest)
                            .map(HttpMessage::getHeaders)
                            .map(x -> x.get(GlobalConstant.TOKEN_HEADER))
                            .map(y -> y.get(0))
                            .orElse(CharSequenceUtil.EMPTY), exchange.getRequest().getURI().getPath());
            return WebFluxUtils.writeJsonResponse(exchange.getResponse(), Result.failed(ResultStatus.SESSION_INVALID));
        }
        String ucUserId = SaAuthUtil.getUcUserId();
        String role = String.valueOf(SaAuthUtil.getRole());
        // 为请求头设置新属性
        ServerHttpRequest newRequest = exchange
                .getRequest()
                .mutate()
                // 为请求追加userId参数
                .header(GlobalConstant.USER_ID_HEADER, ucUserId)
                .header(GlobalConstant.USER_ID_HEAD, ucUserId)
                .header(GlobalConstant.ROLE_HEADER, role)
                .header(GlobalConstant.ROLE_HEAD, role)
                // 为请求追加gateway标识
                .header(GlobalConstant.GATEWAY_HEADER, GlobalConstant.GATEWAY_VALUE)
                .header(GlobalConstant.GATEWAY_HEAD, GlobalConstant.GATEWAY_VALUE)
                .build();
        ServerWebExchange newExchange = exchange.mutate().request(newRequest).build();
        return chain.filter(newExchange);
    }

    @Override
    public int getOrder() {
        return FilterOrder.GLOBAL_CERTIFICATION_FILTER_ORDER;
    }
}
