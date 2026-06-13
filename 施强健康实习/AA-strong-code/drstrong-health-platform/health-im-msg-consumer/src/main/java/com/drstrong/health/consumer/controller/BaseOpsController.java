package com.drstrong.health.consumer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
public class BaseOpsController {

    @GetMapping("/echo.jsp")
    public String echo() {
        return "ok";
    }
}
