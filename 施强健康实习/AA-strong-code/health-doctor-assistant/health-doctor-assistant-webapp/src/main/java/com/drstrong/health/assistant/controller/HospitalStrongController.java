package com.drstrong.health.assistant.controller;

import org.springframework.http.*;
import com.drstrong.health.common.model.Result;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Collections;

/**
 * @ClassName HospitalStrongController
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/2 9:23
 */
@RestController
@RequestMapping("/doctor-assistant/hospital")
@Api(tags = "医生助手")
public class HospitalStrongController {

    @Resource
    private RestTemplate restTemplate;

    @Value(value = "${doctor.assistant.hospital.strong.url:https://smarthospitaldev-zj.drstrong.cn/letao-user-center/clearCacheAndLogin}")
    private String workOrdersResultTypes;

    @PostMapping("/clearCacheAndLogin")
    @ApiOperation(value = "医患中心地址")
    public ResponseEntity<byte[]> clearCacheAndLogin(HttpServletRequest request, @RequestBody byte[] bodyBytes) throws IOException {
        String targetUrl = workOrdersResultTypes;
        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        Collections.list(request.getHeaderNames()).forEach(headerName -> {
            String headerValue = request.getHeader(headerName);
            headers.add(headerName, headerValue);
        });

        HttpEntity<byte[]> entity = new HttpEntity<>(bodyBytes, headers);

        // 发送 POST 请求
        ResponseEntity<byte[]> response = restTemplate.exchange(
                targetUrl,
                HttpMethod.POST,
                entity,
                byte[].class
        );
        // 原样返回响应内容（状态码 + header + body）
        return ResponseEntity
                .status(response.getStatusCode())
                .headers(response.getHeaders())
                .body(response.getBody());
    }
}
