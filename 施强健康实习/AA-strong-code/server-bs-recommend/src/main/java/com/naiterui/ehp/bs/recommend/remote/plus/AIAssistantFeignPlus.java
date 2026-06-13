package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.naiterui.ehp.bs.recommend.remote.AiAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.util.JsonParserUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class AIAssistantFeignPlus {

    @Resource
    private AiAssistantFeignClient aiAssistantFeignClient;

    public String call(String chatId, Long patientUcUserId,
                       Long doctorUcUserId, String userContent, String bizType) {
        try {
            log.info("调用AI聊天参数，chatId:{},patientUcUserId:{},doctorUcUserId:{},userContent:{},bizType:{}", chatId, patientUcUserId, doctorUcUserId, userContent, bizType);
            return aiAssistantFeignClient.call(chatId, patientUcUserId, doctorUcUserId, userContent, bizType);
        } catch (Exception e) {
            log.error("调用AI聊天失败", e);
        }
        return StrUtil.EMPTY;
    }

    public AiSceneResponse aiSceneSave(AiSceneRequest request) {
        log.info("医患AI服务场景保存，request:{}", JSONUtil.toJsonStr(request));
        try {
            JSONObject jsonObject = aiAssistantFeignClient.aiSceneSave(request);
            Result<AiSceneResponse> result = JsonParserUtil.parseResult(jsonObject, new TypeReference<Result<AiSceneResponse>>() {
            });
            if (result.isSuccess()) {
                return result.getData();
            }
            log.error("医患AI服务场景保存失败,result:{}", result);
        } catch (Exception e) {
            log.error("医患AI服务场景保存失败", e);
        }
        return null;
    }

    public Boolean aiSceneClose(AiSceneRequest request) {
        log.info("医患AI服务场景关闭，request:{}", JSONUtil.toJsonStr(request));
        try {
            JSONObject jsonObject = aiAssistantFeignClient.aiSceneClose(request);
            Result<Boolean> result = JsonParserUtil.parseResult(jsonObject, new TypeReference<Result<Boolean>>() {
            });
            return result.getData();
        } catch (Exception e) {
            log.error("医患AI服务场景关闭失败", e);
        }
        return null;
    }

    public List<AiSceneResponse> aiSceneList(AiSceneRequest request) {
        log.info("获取医患AI服务场景列表，request:{}", JSONUtil.toJsonStr(request));
        try {
            JSONObject jsonObject = aiAssistantFeignClient.aiSceneList(request);
            Result<List<AiSceneResponse>> result = JsonParserUtil.parseResult(jsonObject, new TypeReference<Result<List<AiSceneResponse>>>() {
            });
            if (result.isSuccess()) {
                return result.getData();
            }
            log.error("获取医患AI服务场景列表失败,result:{}", result);
        } catch (Exception e) {
            log.error("获取医患AI服务场景列表失败", e);
        }
        return new ArrayList<>();
    }

    public void inProgressAiScene(AiSceneRequest request) {
        log.info("医患AI服务场景置为进行中，request:{}", JSONUtil.toJsonStr(request));
        try {
            aiAssistantFeignClient.inProgressAiScene(request);
        } catch (Exception e) {
            log.error("医患AI服务场景置为进行中失败", e);
        }
    }
}
