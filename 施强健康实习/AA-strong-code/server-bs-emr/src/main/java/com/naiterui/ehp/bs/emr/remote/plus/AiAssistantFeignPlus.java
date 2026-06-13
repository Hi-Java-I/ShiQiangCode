package com.naiterui.ehp.bs.emr.remote.plus;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.utils.JsonParserUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.naiterui.ehp.bs.emr.remote.AiAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName AiAssistnatFeignPuls
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/25 14:12
 */
@Component
@Slf4j
public class AiAssistantFeignPlus {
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
}
