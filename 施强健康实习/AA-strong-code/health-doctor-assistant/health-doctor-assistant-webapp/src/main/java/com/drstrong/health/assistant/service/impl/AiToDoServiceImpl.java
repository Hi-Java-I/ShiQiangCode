package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.bo.AiToDoBusinessBO;
import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.service.IAiToDoService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoTaskRemoteApi;
import com.drstrong.health.user.api.LeTaoUserFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class AiToDoServiceImpl implements IAiToDoService {

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private LetaoTaskRemoteApi letaoTaskRemoteApi;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Value("${ai.tool.target.url:https://infratest4.drstrong.cn/bd-work-bench/#/activity/TodoRichDetail?tempBusinessId=%s}")
    private String aiToolTargetUrl;

    public static final String TEMP_WORK_BUSINESS_CACHE_KEY = "AI_TEMP_BUSINESS_ID_%s";

    @Override
    public void batchPushAiChatToolTodo(List<String> erpIds) {
        Map<String, Long> leTaoUserIdMap = leTaoUserFacade.mapUserIdsByStaffList(erpIds).getData();
        leTaoUserIdMap.forEach((k, v) -> {
            String tempBusinessId = StrUtil.toString(IdWorker.getId());
            String key = String.format(TEMP_WORK_BUSINESS_CACHE_KEY, tempBusinessId);
            String url = String.format(aiToolTargetUrl, tempBusinessId);
            Long workOrderId = create(v, url);
            redisTemplate.opsForValue().set(key, StrUtil.toString(workOrderId), 30, TimeUnit.DAYS);
            log.info("推送AI工具待办成功, erpId:{},userId:{},workOrderId:{}", k, v, workOrderId);
        });
    }

    @Override
    public void completeAiChatToolToDo(String tempBusinessId) {
        log.info("完成AI工具待办,tempBusinessId:{}", tempBusinessId);
        String key = String.format(TEMP_WORK_BUSINESS_CACHE_KEY, tempBusinessId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!BooleanUtil.isTrue(hasKey)) {
            log.error("缓存不存在AI工具业务id:{}", tempBusinessId);
            return;
        }
        String workOrderId = redisTemplate.opsForValue().get(key);
        if (StrUtil.isEmpty(workOrderId)) {
            return;
        }
        TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
        taskDealEventRequest.setTaskId(Long.valueOf(workOrderId));
        taskDealEventRequest.setOperatorId(0L);
        Result<Boolean> resultVO = letaoTaskRemoteApi.complete(taskDealEventRequest);
        if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
            log.error("AI工具待办完成失败,workOrderId:{}", workOrderId);
        }
        redisTemplate.delete(key);
    }

    private Long create(Long userId, String url) {
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(userId);
        taskCreateEventRequest.setTitle("AI工具说明");
        taskCreateEventRequest.setMsgText("AI工具说明");
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.INTRODUCTION_TO_NEW_FEATURES.getValue());
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        TaskCreateEventRequest.UrlDTO urlDTO = new TaskCreateEventRequest.UrlDTO();
        urlDTO.setType(2);
        urlDTO.setUrl(url);
        urlDTO.setMsg("链接缺失");
        taskCreateEventRequest.setTargetUrls(Collections.singletonList(urlDTO));
        return letaoTaskRemotePlus.create(taskCreateEventRequest);
    }
}
