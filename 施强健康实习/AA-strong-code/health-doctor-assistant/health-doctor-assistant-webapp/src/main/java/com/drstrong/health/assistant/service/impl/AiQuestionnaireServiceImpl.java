package com.drstrong.health.assistant.service.impl;


import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.bo.AiToDoBusinessBO;
import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.service.IAiQuestionnaireService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoTaskRemoteApi;
import com.drstrong.health.user.api.LeTaoUserFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 日程信息表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
@Service
@Slf4j
public class AiQuestionnaireServiceImpl implements IAiQuestionnaireService {

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private LetaoTaskRemoteApi letaoTaskRemoteApi;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Value("${ai.questionnaire.url:http://infratest4.drstrong.cn/survey-center-mobile/#/Scale?surveyId=%d&userId=203004&tempWorkOrderId=%s}")
    private String aiQuestionnaireUrl;

    @Value("${no.ai.tool.employee.scale.id:100}")
    private Integer noAiToolEmployeeScaleId;

    @Value("${have.ai.tool.employee.scale.id:101}")
    private Integer haveAiToolEmployeeScaleId;

    public static final String TEMP_WORK_ORDER_ID_CACHE_KEY = "AI_TEMP_WORK_ORDER_ID_%s";

    public static final String TEMP_AI_TOOL_EMPLOYEE_ERP_CACHE_KEY = "TEMP_AI_TOOL_EMPLOYEE_ERP_CACHE";

    @Override
    @Deprecated
    public void batchPushAiQuestionnaire(List<String> erpIds) {
        Map<String, Long> leTaoUserIdMap = leTaoUserFacade.mapUserIdsByStaffList(erpIds).getData();
        leTaoUserIdMap.forEach((k, v) -> {
            String tempWorkOrderId = StrUtil.toString(IdWorker.getId());
            String key = String.format(TEMP_WORK_ORDER_ID_CACHE_KEY, tempWorkOrderId);
            String url = String.format(aiQuestionnaireUrl, tempWorkOrderId);
            Long workOrderId = create(v, url);
            redisTemplate.opsForValue().set(key, StrUtil.toString(workOrderId), 30, TimeUnit.DAYS);
        });
    }

    @Override
    public void batchPushAiQuestionnaireV2(PushAIToolToDoRequest request) {
        List<String> erpIds = request.getErpIds();
        Integer type = request.getBusinessType();
        Map<String, Long> leTaoUserIdMap = leTaoUserFacade.mapUserIdsByStaffList(erpIds).getData();
        leTaoUserIdMap.forEach((k, v) -> {
            String tempBusinessId = StrUtil.toString(IdWorker.getId());
            String url = String.format(aiQuestionnaireUrl, ObjectUtil.equals(type, 1) ? haveAiToolEmployeeScaleId : noAiToolEmployeeScaleId, tempBusinessId);
            Long workOrderId = create(v, url);
            String key = String.format(TEMP_WORK_ORDER_ID_CACHE_KEY, tempBusinessId);
            //缓存临时id关联工单id，完成待办需要
            AiToDoBusinessBO aiToDoBusinessBO = new AiToDoBusinessBO(workOrderId, k);
            redisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(aiToDoBusinessBO), 30, TimeUnit.DAYS);
            // 插入erpId数据（无则创建，有则追加）
            redisTemplate.opsForList().rightPush(TEMP_AI_TOOL_EMPLOYEE_ERP_CACHE_KEY, k);
            log.info("推送AI工具待办成功, erpId:{},userId:{},workOrderId:{}", k, v, workOrderId);
        });
        // 设置过期时间（30天）
        redisTemplate.expire(TEMP_AI_TOOL_EMPLOYEE_ERP_CACHE_KEY, 30, TimeUnit.DAYS);
    }

    @Override
    public void completeToDo(String tempWorkOrderId) {
        String key = String.format(TEMP_WORK_ORDER_ID_CACHE_KEY, tempWorkOrderId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!BooleanUtil.isTrue(hasKey)) {
            log.error("缓存不存在AI问卷工单id:{}", tempWorkOrderId);
            return;
        }
        String json = redisTemplate.opsForValue().get(key);
        if (StrUtil.isEmpty(json)) {
            return;
        }
        AiToDoBusinessBO aiToDoBusinessBO = JSONUtil.toBean(json, AiToDoBusinessBO.class);
        Long workOrderId = aiToDoBusinessBO.getWorkOrderId();
        TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
        taskDealEventRequest.setTaskId(workOrderId);
        taskDealEventRequest.setOperatorId(0L);
        Result<Boolean> resultVO = letaoTaskRemoteApi.complete(taskDealEventRequest);
        if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
            log.error("AI问卷待办完成失败,workOrderId:{}", workOrderId);
        }
        redisTemplate.delete(key);
        redisTemplate.opsForList().remove(TEMP_AI_TOOL_EMPLOYEE_ERP_CACHE_KEY, 1, aiToDoBusinessBO.getErpId());
    }

    private Long create(Long userId, String url) {
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(userId);
        taskCreateEventRequest.setTitle("AI知识库问卷调查");
        taskCreateEventRequest.setMsgText("请尽快提交问卷");
        taskCreateEventRequest.setTaskTypeCode("AI_KNOWLEDGE_BASE_QUESTIONNAIRE");
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        TaskCreateEventRequest.UrlDTO urlDTO = new TaskCreateEventRequest.UrlDTO();
        urlDTO.setType(2);
        urlDTO.setUrl(url);
        urlDTO.setMsg("问卷链接缺失");
        taskCreateEventRequest.setTargetUrls(Collections.singletonList(urlDTO));
        return letaoTaskRemotePlus.create(taskCreateEventRequest);
    }
}
