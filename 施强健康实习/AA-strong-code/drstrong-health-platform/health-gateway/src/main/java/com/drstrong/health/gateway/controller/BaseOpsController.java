package com.drstrong.health.gateway.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.gateway.utils.WebFluxUtils;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import springfox.documentation.annotations.ApiIgnore;

/**
 * <pre>
 *      运维设置
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/6/2 下午3:28
 * @since 1.0.0
 */
@ApiIgnore
@RestController
public class BaseOpsController {

    @GetMapping("/echo.jsp")
    public Mono<Void> echo(ServerHttpResponse response) {
        return WebFluxUtils.writeJsonResponse(response, Result.success());
    }
}
