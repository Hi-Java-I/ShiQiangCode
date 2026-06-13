package com.drstrong.health.user.feign;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.net.multipart.UploadFile;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.util.*;

/**
 * ai feign 接口
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:18 2025/3/19
 * @description ：ai feign 接口
 */

public class AiFeignClient {


    public static String chat(String aiUrl,String prompt, Boolean stream, String model, List<String> files) {
        try {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(100000) // 设置连接超时时间，单位毫秒
                    .setSocketTimeout(100000) // 设置读取超时时间，单位毫秒
                    .build();
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultRequestConfig(requestConfig)
                    .build();
            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));
            // 创建 HTTP 头部
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            // 将多个文件添加到表单数据中
            for (String file : files) {
                byte[] bytes = HttpUtil.downloadBytes(file);
                Resource fileAsResource = new ByteArrayResource(bytes) {
                    @Override
                    public String getFilename() {
                        return UUID.randomUUID().toString();
                    }
                };
                builder.part("files", fileAsResource);
            }
            builder.part("stream", "false");
            builder.part("model", model);
            builder.part("prompt", prompt);
            HttpEntity<MultiValueMap<String, HttpEntity<?>>> entity = new HttpEntity<>(builder.build(), headers);
            // 发送 POST 请求上传文件
            ResponseEntity<String> response = restTemplate.exchange(aiUrl, HttpMethod.POST, entity, String.class);
            // 返回响应内容
            return response.getBody();
        }catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("调用ai接口失败");
        }
    }
}
