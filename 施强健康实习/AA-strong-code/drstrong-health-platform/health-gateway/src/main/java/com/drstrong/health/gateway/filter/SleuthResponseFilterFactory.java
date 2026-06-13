package com.drstrong.health.gateway.filter;

import com.drstrong.health.common.constant.GlobalConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyResponseBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/1 16:24
*/
@Component
@Slf4j
public class SleuthResponseFilterFactory extends ModifyResponseBodyGatewayFilterFactory {
    private final Set<String> sleuthHeaderSet;

    {
        sleuthHeaderSet = new HashSet<>();
        sleuthHeaderSet.add(GlobalConstant.REQUEST_ID);
        sleuthHeaderSet.add(GlobalConstant.ENV_KEY);
        sleuthHeaderSet.add(GlobalConstant.UC_USER_ID_KEY);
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

    private RewriteFunction<byte[], byte[]> getRewriteFunction() {
        return (exchange, resp) -> {
            HttpHeaders requestHeaders = exchange.getRequest().getHeaders();
            HttpHeaders oldHeaders = exchange.getResponse().getHeaders();
            HttpHeaders newHeaders = new HttpHeaders();

            requestHeaders.forEach((key, value) -> {
                if (judgeSleuthHeader(key)) {
                    newHeaders.addAll(key, value);
                }
            });

            oldHeaders.forEach(newHeaders::addAll);
            newHeaders.forEach((key, value) -> {
                oldHeaders.remove(key);
                oldHeaders.addAll(key, value);
            });
            return Mono.just(resp);
        };
    }

    private boolean judgeSleuthHeader(String header) {
        return sleuthHeaderSet.contains(header);
    }
}
