package com.drstrong.health.im.controller;

import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.drstrong.health.im.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;

@ApiIgnore
@RestController
@Slf4j
@RefreshScope
public class BaseOpsController {

    // 不可动态读取
    @NacosValue(value = "${qiniu.auth.enable}",autoRefreshed = true)
    private Boolean qiniuAuthEnable;

    // 需配合@RefreshScope注册
    @Value(value = "${qiniu.auth.enable}")
    private Boolean vaule;

    // 可动态读取
    @Autowired
    private ConfigurableApplicationContext configurableApplicationContext;

    @GetMapping("/echo.jsp")
    public String echo() {
        return "ok";
    }

    @GetMapping("/echo/header")
    public String echoHeader(HttpServletRequest request) {

        HashMap<String, String> stringStringHashMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while(headerNames.hasMoreElements()){
            String name = headerNames.nextElement();
            String header = request.getHeader(name);
            log.info(name + "-----" + header);
            stringStringHashMap.put(name, header);
        }
        log.info("before-access-url,所有请求头：{}",stringStringHashMap);
        return JacksonUtils.toJsonString(stringStringHashMap);
    }


    @GetMapping("/echo/nacos/config")
    public String echoNacosConfig(HttpServletRequest request) {
        String auth = configurableApplicationContext.getEnvironment().getProperty("qiniu.auth.enable");
        return qiniuAuthEnable + "---" + auth + "___" +vaule;
    }

}
