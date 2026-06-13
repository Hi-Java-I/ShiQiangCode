package com.drstrong.health.message.ai.util;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.ai.constant.AIConstants;
import com.drstrong.health.message.ai.dto.AIRequest;
import com.drstrong.health.message.ai.dto.AIResult;
import com.drstrong.health.message.ai.properties.AIProperties;
import com.drstrong.health.message.ai.service.AIService;
import com.drstrong.health.message.dao.mongo.MessageAIRequestLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.TreeMap;

@Slf4j
@Component
public class AIRequestUtils {

    @Resource
    private AIProperties aiProperties;

    @Resource
    @Lazy
    private AIService aiService;

    public <T> AIResult<T> execute(AIRequest aiRequest, Class<T> claszz) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(aiRequest, executeParams);
        log.info("[远程调用人工智能平台]url:{}, param:{}", aiRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        String result = request.execute().body();
        log.info("[远程调用人工智能平台]url:{}, result:{}", aiRequest.getUrl(), result);

        aiService.saveRequestToMongo(aiRequest, result);
        AIResult<T> aiResult;
        try {

            aiResult = JSON.parseObject(result, new TypeReference<AIResult<T>>() {
            });

            if (null != claszz) {
                aiResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用人工智能平台]未知异常 url:{}, result:{}", aiRequest.getUrl(), result, e);
            throw new BusinessException(result);
        }

        if (null == aiResult || !aiResult.isSuccess()) {
            log.error("[远程调用人工智能平台失败]url:{}, result:{}", aiRequest.getUrl(), result);
        }
        return aiResult;
    }


    private HttpRequest buildHttpRequest(AIRequest aiRequest, TreeMap<String, Object> executeParams) {
        HttpRequest request = HttpRequest.get(aiRequest.getUrl());
        request.setReadTimeout(aiProperties.getReadTimeout());
        if (MapUtil.isNotEmpty(aiRequest.getParams())) {
            log.info("[远程调用人工智能平台]url:{}, 明文参数:{}", aiRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(aiRequest.getParams()), 3000));
            executeParams.put(AIConstants.AI_DATA_NAME, aiRequest.getParams().get(AIConstants.AI_DATA_NAME));
        }
        request.form(executeParams);
        return request;
    }
}
