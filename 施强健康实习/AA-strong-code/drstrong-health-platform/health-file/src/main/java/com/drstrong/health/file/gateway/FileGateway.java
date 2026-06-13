package com.drstrong.health.file.gateway;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;
import com.drstrong.health.file.gateway.service.AuthCheckChainService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 16:52
 */
@RestController
@Slf4j
public class FileGateway {

    @Resource
    private AuthCheckChainService authCheckChainService;

    @Value("${file.ip.whiteList:192.168.24.181}")
    private String ipWhiteList;

    private List<String> getSplitIpList() {
        return CharSequenceUtil.split(ipWhiteList, StrPool.COMMA);
    }

    @GetMapping("/auth-check")
    @ApiOperation(value = "用于进行认证校验", httpMethod = "GET")
    public ResponseEntity<Void> authCheck(@RequestParam("filePath") String filePath, @RequestHeader(value = "token", required = false) String token, HttpServletRequest httpServletRequest) {
        FileRequest fileRequest = new FileRequest();
        fileRequest.setFilePath(filePath);
        fileRequest.setToken(token);
        log.info("文件鉴权接收到参数：param：{}, remoteIp:{}, x-real-ip:{}", JSON.toJSONString(fileRequest), getClientIp(httpServletRequest), httpServletRequest.getHeader("X-Real-IP"));

        List<String> splitIpList = getSplitIpList();

        List<String> intersection = (List<String>) CollUtil.intersection(splitIpList, getClientIp(httpServletRequest));
        if (CollUtil.isNotEmpty(intersection)) {
            return ResponseEntity.status(HttpStatus.OK).build();
        }

        FileResult proceed = authCheckChainService.proceed(fileRequest);
        if (null != proceed) {
            if (proceed.isSuccess()) {
                return ResponseEntity.status(HttpStatus.OK).build();
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    public List<String> getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return CharSequenceUtil.split(ipAddress, StrPool.COMMA);
    }
}
