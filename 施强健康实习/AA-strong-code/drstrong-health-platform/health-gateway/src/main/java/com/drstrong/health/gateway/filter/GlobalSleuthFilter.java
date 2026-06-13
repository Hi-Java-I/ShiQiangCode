package com.drstrong.health.gateway.filter;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.sleuth.utils.TraceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 全链路追踪请求头
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/7/28 17:31
 */
@Slf4j
@Component
public class GlobalSleuthFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // 生成RequestId
        HttpHeaders headers = exchange.getRequest().getHeaders();
        List<String> requestIdList = headers.get(GlobalConstant.REQUEST_ID);
        List<String> callChainList = headers.get(GlobalConstant.CALL_CHAIN);
        String requestId = CollUtil.isEmpty(requestIdList) ? TraceUtil.generateRequestId() : requestIdList.get(0);

        callChainList = CollUtil.isEmpty(callChainList) ? new ArrayList<>() : new ArrayList<>(callChainList);
        callChainList.add(TraceUtil.getServiceNameAndEnv());
        ServerHttpRequest newRequest = exchange
                .getRequest()
                .mutate()
                // 为请求追加gateway标识
                .header(GlobalConstant.REQUEST_ID, requestId)
                .header(GlobalConstant.CALL_CHAIN, String.join(StrUtil.COMMA, callChainList))
                .header(GlobalConstant.ENV_KEY, headers.getFirst(GlobalConstant.ENV_KEY))
                .build();

        // sleuth-log
        ServerHttpRequest request = exchange.getRequest();
        String hostName = Optional.of(exchange).map(ServerWebExchange::getRequest).map(ServerHttpRequest::getRemoteAddress).map(InetSocketAddress::getHostName).orElse(CharSequenceUtil.EMPTY);
        String clientIp = Optional.of(exchange).map(ServerWebExchange::getRequest).map(ServerHttpRequest::getRemoteAddress).map(InetSocketAddress::getAddress).map(InetAddress::getHostAddress).orElse(CharSequenceUtil.EMPTY);
        String token = Optional.of(exchange)
                .map(ServerWebExchange::getRequest)
                .map(HttpMessage::getHeaders)
                .map(x -> x.get(GlobalConstant.TOKEN_HEADER))
                .map(y -> y.get(0))
                .orElse(CharSequenceUtil.EMPTY);
        log.info("[gray-loadbalancer] requestId:{}, env:{}, remoteAddress:[{}]{}, requestToken:{}, requestUrl:[{}]{}, callChain:{}", requestId, headers.getFirst(GlobalConstant.ENV_KEY),
                hostName, clientIp, token, request.getMethod(), Optional.of(exchange).map(ServerWebExchange::getRequest).map(HttpRequest::getURI).map(URI::getPath).orElse(CharSequenceUtil.EMPTY), String.join(StrUtil.COMMA, callChainList));
        ServerWebExchange newExchange = exchange.mutate().request(newRequest).build();
        return chain.filter(newExchange);
    }

    @Override
    public int getOrder() {
        return FilterOrder.GLOBAL_SLEUTH_FILTER_ORDER;
    }
}
