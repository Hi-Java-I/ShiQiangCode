package com.drstrong.health.eventcenter.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/1
 */
@Slf4j
@RestController
public class BaseController {

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("ping sucess!!");
    }
}
