package com.drstrong.health.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyResponseBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 处理重复跨域问题, 清除重复的response-header
 */
@Component
@Slf4j
public class CorsResponseFilterFactory extends ModifyResponseBodyGatewayFilterFactory {
    private final Set<String> corsHeaderSet;

    {
        corsHeaderSet = new HashSet<>();
        corsHeaderSet.add(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
        corsHeaderSet.add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS);
        corsHeaderSet.add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS);
        corsHeaderSet.add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        corsHeaderSet.add(HttpHeaders.ACCESS_CONTROL_MAX_AGE);
        corsHeaderSet.add(HttpHeaders.VARY);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return new ModifyResponseGatewayFilter(this.getConfig());
    }

    private Config getConfig() {
        Config cf = new Config();
        cf.setRewriteFunction(byte[].class, byte[].class, getRewriteFunction());
        return cf;
    }

    /**
     * 重写 Response 响应头
     * <p>
     * 如果跨域响应头重复则去除
     *
     * @return 重写方法
     */
    private RewriteFunction<byte[], byte[]> getRewriteFunction() {
        return (exchange, resp) -> {
            HttpHeaders oldHeaders = exchange.getResponse().getHeaders();
            HttpHeaders newHeaders = new HttpHeaders();
            oldHeaders.forEach((key, value) -> {
                if (judgeCorsHeader(key)) {
                    List<String> responseValue = value.stream().distinct().collect(Collectors.toList());
                    // 当去重后的集合大小小于去重前的集合大小，说明有重复响应头
                    if (value.size() > responseValue.size()) {
                        newHeaders.addAll(key, responseValue);
                    }
                }
            });

            newHeaders.forEach((key, value) -> {
                oldHeaders.remove(key);
                oldHeaders.addAll(key, value);
            });
            return Mono.just(resp);
        };
    }

    private boolean judgeCorsHeader(String header) {
        return corsHeaderSet.contains(header);
    }
}
