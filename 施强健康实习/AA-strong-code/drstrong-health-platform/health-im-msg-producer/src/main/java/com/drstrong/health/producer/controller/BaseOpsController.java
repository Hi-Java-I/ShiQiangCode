package com.drstrong.health.producer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BaseOpsController {

    @GetMapping("/echo.jsp")
    public String echo() {
        return "ok";
    }
}
