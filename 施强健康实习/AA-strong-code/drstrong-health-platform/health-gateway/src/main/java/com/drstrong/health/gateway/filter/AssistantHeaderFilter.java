package com.drstrong.health.gateway.filter;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMessage;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

/**
 *  因医助端请求头TOKEN的Key被占用，在访问网关这一层需要替换成认证中心的TOKEN 兼容销售端V2.1.9版本之前的逻辑后续可考虑删除
 */
@Slf4j
@Component
public class AssistantHeaderFilter implements GlobalFilter, Ordered {
    private static final String UC_TOKEN = "uctoken";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        List<String> list = exchange.getRequest().getHeaders().get(UC_TOKEN);
        if (CollUtil.isNotEmpty(list)) {
            String token = list.get(0);

            // 为请求头设置新属性
            log.info("原HEADER-TOEKN字段占用，原token：{}替换新token：{}",
                    Optional.of(exchange).map(ServerWebExchange::getRequest)
                    .map(HttpMessage::getHeaders)
                    .map(x -> x.get(GlobalConstant.TOKEN_HEADER))
                    .map(y -> y.get(0))
                    .orElse(CharSequenceUtil.EMPTY), token);


            ServerHttpRequest newRequest = exchange
                    .getRequest()
                    .mutate()
                    // 请求头替换token参数
                    .header(GlobalConstant.TOKEN_HEADER, token)
                    .build();
            ServerWebExchange newExchange = exchange.mutate().request(newRequest).build();
            return chain.filter(newExchange);
        } else {
            return chain.filter(exchange);
        }
    }

    @Override
    public int getOrder() {
        return FilterOrder.GLOBAL_HEAD_FILTER_ORDER;
    }
}
