package com.drstrong.health.third.party.quark.util;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.cloudapi.sdk.client.ApacheHttpClient;
import com.alibaba.cloudapi.sdk.constant.SdkConstant;
import com.alibaba.cloudapi.sdk.enums.HttpMethod;
import com.alibaba.cloudapi.sdk.enums.ParamPosition;
import com.alibaba.cloudapi.sdk.enums.Scheme;
import com.alibaba.cloudapi.sdk.model.ApiRequest;
import com.alibaba.cloudapi.sdk.model.ApiResponse;
import com.alibaba.cloudapi.sdk.model.HttpClientBuilderParams;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.response.ocr.OcrResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class OcrUtil extends ApacheHttpClient {

    @Value("${quark.ocr.baseUrl:openai.edu-aliyun.com}")
    public String baseUrl;
    @Value("${quark.ocr.keyId:PUi92QiC}")
    public String keyId;
    @Value("${quark.ocr.secret:PGXW7vBZ3TBhmED87ss}")
    public String secret;
    @Value("${quark.ocr.ocrPath:/scc/sc-ocr-common}")
    public String path;

    public ApiResponse invoke(String path, Object params) {
        ObjectMapper objectMapper = new ObjectMapper();
        byte[] body = null;
        try {
            body = objectMapper.writeValueAsString(params).getBytes(SdkConstant.CLOUDAPI_ENCODING);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        ApiRequest request = new ApiRequest(HttpMethod.POST_BODY, path, body);
        return sendSyncRequest(request);
    }

    public ApiResponse invoke(String path, Object params, Map<String, String> headers) {
        byte[] body = null;
        try {
            body = JSON.toJSONString(params).getBytes(SdkConstant.CLOUDAPI_ENCODING);
        } catch (Exception e) {
            e.printStackTrace();
        }
        ApiRequest request = new ApiRequest(HttpMethod.POST_BODY, path, body);
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addParam(entry.getKey(), entry.getValue(),
                        ParamPosition.HEAD, false);
            }
        }
        return sendSyncRequest(request);
    }

    public ApiResponse invoke(ApiRequest request) {
        return sendSyncRequest(request);
    }

    /**
     * 文字识别封装请求
     *
     * @param imageUrl
     * @return
     */
    public OcrResponse ocrInvoke(String imageUrl) {
        log.info("夸克 ocrInvoke[url],开始识别");;
        return invoke(convertImageToBase64(imageUrl));
    }

    public OcrResponse ocrInvoke(MultipartFile file) {
        log.info("夸克 ocrInvoke[MultipartFile],开始识别");
        return invoke(convertMultipartFileToBase64(file));
    }

    private OcrResponse invoke(String base64) {
        init();
        Map<String, String> params = new HashMap<>();
        params.put("dataBase64", base64);
        Map<String, String> headers = new HashMap<>();
        headers.put("x-scc-version", "");
        ApiResponse apiResponse = invoke(path, params, headers);
        String s = new String(apiResponse.getBody(), StandardCharsets.UTF_8);
        return JSONObject.parseObject(s, OcrResponse.class);
    }

    public String convertMultipartFileToBase64(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            byte[] fileBytes = file.getBytes();
            return Base64.getEncoder().encodeToString(fileBytes);
        } catch (IOException e) {
            log.error("图片转化Base64异常", e);
            throw new BusinessException("图片转化Base64异常");
        }
    }

    public String ocrInvokeStr(String imageUrl) {
        return ocrResponseToStr(ocrInvoke(imageUrl));
    }

    public String ocrInvokeStr(MultipartFile file) {
        return ocrResponseToStr(ocrInvoke(file));
    }

    public String ocrResponseToStr(OcrResponse response) {
        if (Objects.isNull(response)) {
            return "";
        }
        return Optional.of(response)
                .map(OcrResponse::getData)
                .map(OcrResponse.OcrData::getOcrInfo)
                .filter(CollUtil::isNotEmpty)
                .orElse(Lists.newArrayList())
                .stream()
                .findFirst()
                .map(OcrResponse.OcrInfo::getText)
                .orElse("");
    }

    private void init() {
        HttpClientBuilderParams httpClientBuilderParams = new HttpClientBuilderParams();
        httpClientBuilderParams.setScheme(Scheme.HTTPS);
        httpClientBuilderParams.setHost(baseUrl);
        httpClientBuilderParams.setAppKey(keyId);
        httpClientBuilderParams.setAppSecret(secret);
        httpClientBuilderParams.setConnectionTimeout(5000L);
        super.init(httpClientBuilderParams);
    }

    public static String convertImageToBase64(String imageUrl) {
        try (InputStream inputStream = new URL(imageUrl).openStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (IOException e) {
            log.error("图片转化Base64异常", e);
            throw new BusinessException("图片转化Base64异常");
        }
    }
}
