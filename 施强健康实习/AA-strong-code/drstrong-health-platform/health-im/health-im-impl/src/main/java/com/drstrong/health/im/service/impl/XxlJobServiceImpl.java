package com.drstrong.health.im.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.em.CallbacksStorageInfoDataResponse;
import com.drstrong.health.im.domain.em.CallbacksStorageInfoResponse;
import com.drstrong.health.im.domain.em.CallbacksStorageRetryRequest;
import com.drstrong.health.im.domain.em.CallbacksStorageRetryResponse;
import com.drstrong.health.im.domain.mongo.CallbacksStorageRetry;
import com.drstrong.health.im.service.IXxlJobService;
import com.drstrong.health.im.service.mongo.ICallbacksStorageRetryMongoService;
import com.drstrong.health.im.util.EmUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * xxlJob 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-09-23
 */
@Slf4j
@Service
public class XxlJobServiceImpl implements IXxlJobService {

    @Value("${health.im.retryCallback.url}")
    private String retryMsgCallbackUrl;

    /*@Value("${health.im.retry.limit}")
    private Integer retryLimit;*/

    @Autowired
    private EmUtils emUtils;

    @Autowired
    private ICallbacksStorageRetryMongoService callbacksStorageRetryMongoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * token存储的redisKey
     */
    private static final String REPEAT_RETRY_MSG_CALLBACK = "IM:EM:REPEAT:RETRY:MSG:CALLBACK";

    /**
     * 参考文档
     * 查询回调存储详情和补发回调消息
     * https://docs-im.easemob.com/ccim/rest/setupcallback#%E6%9F%A5%E8%AF%A2%E5%9B%9E%E8%B0%83%E5%82%A8%E5%AD%98%E8%AF%A6%E6%83%85%E6%8E%A5%E5%8F%A3%E6%8F%8F%E8%BF%B0
     * https://docs-im.easemob.com/ccim/rest/setupcallback#%E8%A1%A5%E5%8F%91%E5%9B%9E%E8%B0%83%E5%AD%98%E5%82%A8%E4%BF%A1%E6%81%AF%E6%8E%A5%E5%8F%A3%E6%8F%8F%E8%BF%B0
     * 查询回调异常缓存 测试环境示例：
     * curl -X GET 'http://a1.easemob.com/1113210915083491/test/callbacks/storage/info' -H 'Authorization: Bearer {{token}}'
     */
    @Override
    public void retryMsgCallback() {
        // 处理并发获取
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(REPEAT_RETRY_MSG_CALLBACK, "1", 1, TimeUnit.MINUTES);
        // 如果并发了 等待处理完后直接从redis获取  获取失败抛异常
        if (absent == null || !absent) {
            log.error("retryMsgCallback 已有定时任务处理, 请等待处理完成后再处理, redisKey={}", REPEAT_RETRY_MSG_CALLBACK);
            return;
        }

        try {
            // 查询回调失败的环信缓存数据
            CommonResponse<String> response = emUtils.synSendGet("callbacks/storage/info");

            // 成功后保存mongo 并进行回调补发 查询为空直接返回，查询失败记录错误日志并返回
            if (response.isSuccess()) {
                CallbacksStorageInfoResponse result = JSONObject.parseObject(response.getData(), CallbacksStorageInfoResponse.class);
                if (CollectionUtil.isEmpty(result.getData())) {
                    log.info("retryMsgCallback 查询回调异常缓存结果：为空, 不需要补发");
                    return;
                }
                handleRetry(result.getData());
            } else {
                log.error("retryMsgCallback 查询回调异常缓存结果：失败, response={}", response);
            }

        } finally {
            redisTemplate.delete(REPEAT_RETRY_MSG_CALLBACK);
        }
    }

    private void handleRetry(List<CallbacksStorageInfoDataResponse> data) {
        // 记录需要处理的数量等日志
        int failSum = data.stream().mapToInt(CallbacksStorageInfoDataResponse::getSize).sum();
        log.info("retryMsgCallback 查询回调异常缓存结果：失败总数量={}, 时间段数量={}, 详情={}, 开始保存mongo并处理补发", failSum, data.size(), data);

        // 保存到mongo
        List<CallbacksStorageRetry> retries = new ArrayList<>();
        Date date = new Date();
        String now = DateUtil.format(date, "yyyy-MM-dd HH:mm:ss");
        String serialNumPre = DateUtil.format(new Date(), "yyyyMMdd_HH:mm:ss:SSS_");
        for (int i = 0; i < data.size(); i++) {
            CallbacksStorageInfoDataResponse info = data.get(i);
            CallbacksStorageRetry retry = new CallbacksStorageRetry();
            String serialNum = serialNumPre + (i + 1);
            retry.setCreatedAt(now).setChangeAt(now).setFlag("0").setDateKey(info.getDate()).setRetry(info.getRetry())
                    .setSize(info.getSize()).setRetryStatus(CallbacksStorageRetry.RETRY_STATUS_DEFAULT)
                    .setSerialNum(serialNum).setFailResult("")
                    .setRetryResponse(new CallbacksStorageRetryResponse());
            retries.add(retry);
        }
        callbacksStorageRetryMongoService.batchSaveRetries(retries);

        // 开始补发，补发返回成功则更新mongo
        for (int i = 0; i < data.size(); i++) {
            String serialNum = serialNumPre + (i + 1);
            CallbacksStorageInfoDataResponse info = data.get(i);
            CallbacksStorageRetryRequest request = new CallbacksStorageRetryRequest()
                    .setDate(info.getDate()).setRetry(info.getRetry()).setTargetUrl(retryMsgCallbackUrl);
            CommonResponse<String> response = emUtils.synSendPost("callbacks/storage/retry", JSON.toJSONString(request));

            // 更新mongo
            if (response.isSuccess()) {
                CallbacksStorageRetryResponse result = JSONObject.parseObject(response.getData(), CallbacksStorageRetryResponse.class);
                Integer retryStatus = ("success".equals(result.getData()))
                        ? CallbacksStorageRetry.RETRY_STATUS_SUCCESS : CallbacksStorageRetry.RETRY_STATUS_FAIL;
                callbacksStorageRetryMongoService.updateStatusAndResponseBySerialNum(serialNum, retryStatus, result, null);
            } else {
                // 补发失败  更新mongo
                callbacksStorageRetryMongoService.updateStatusAndResponseBySerialNum(serialNum,
                        CallbacksStorageRetry.RETRY_STATUS_EXCEPTION, null, response.toString());
            }
        }

    }
}
