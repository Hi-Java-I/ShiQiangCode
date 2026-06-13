//package com.drstrong.health.gateway.filter;
//
//import cn.hutool.core.text.CharSequenceUtil;
//import com.drstrong.health.common.constant.GlobalConstant;
//import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.core.Ordered;
//import org.springframework.http.HttpMessage;
//import org.springframework.http.HttpRequest;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import javax.annotation.Resource;
//import java.net.InetAddress;
//import java.net.InetSocketAddress;
//import java.net.URI;
//import java.util.Optional;
//
///**
// * @author zhaoyingjie@cnstrong.cn
// * <p> Description : GlobalLogFilter </p>
// *
// * 优化网关日志，日志迁移到sleuth过滤器
// */
//@Slf4j
//@Component
//public class GlobalLogFilter implements GlobalFilter, Ordered {
//    @Resource
//    private GatewaySecurityProperties gatewaySecurityProperties;
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//
//        if (Boolean.TRUE.equals(gatewaySecurityProperties.getLogEnable())) {
//            ServerHttpRequest request = exchange.getRequest();
//            String hostName = Optional.of(exchange).map(ServerWebExchange::getRequest).map(ServerHttpRequest::getRemoteAddress).map(InetSocketAddress::getHostName).orElse(CharSequenceUtil.EMPTY);
//            String clientIp = Optional.of(exchange).map(ServerWebExchange::getRequest).map(ServerHttpRequest::getRemoteAddress).map(InetSocketAddress::getAddress).map(InetAddress::getHostAddress).orElse(CharSequenceUtil.EMPTY);
//            log.info("==REMOTE ADDRESS  : [{}]{}", hostName, clientIp);
//            log.info("==REQUEST URL     : [{}]{}", request.getMethod(), Optional.of(exchange).map(ServerWebExchange::getRequest).map(HttpRequest::getURI).map(URI::getPath).orElse(CharSequenceUtil.EMPTY));
//            log.info("==REQUEST TOKEN   : [{}]", Optional.of(exchange)
//                    .map(ServerWebExchange::getRequest)
//                    .map(HttpMessage::getHeaders)
//                    .map(x -> x.get(GlobalConstant.TOKEN_HEADER))
//                    .map(y -> y.get(0))
//                    .orElse(CharSequenceUtil.EMPTY));
//        }
//        return chain.filter(exchange);
//    }
//
//    @Override
//    public int getOrder() {
//        return FilterOrder.GLOBAL_LOG_FILTER_ORDER;
//    }
//}
