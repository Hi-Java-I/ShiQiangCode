package com.drstrong.health.cure.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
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
    public String echo() {
        return "ok";
    }
}
