package com.drstrong.health.cure.controller;

import com.drstrong.health.cure.properties.EnvProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 根据配置文件返回当前是否为线上环境
 * @author xialiang
 * @Description
 * @date Created in 17:36 2021/10/14
 */
@RestController
@RequestMapping(value = "cure/env-check")
@ResponseBody
public class EnvCheck {
    @Autowired
    private EnvProperties envProperties;

    @GetMapping
    public Boolean getEnvNow(){
        return envProperties.getEnv();
    }
}
