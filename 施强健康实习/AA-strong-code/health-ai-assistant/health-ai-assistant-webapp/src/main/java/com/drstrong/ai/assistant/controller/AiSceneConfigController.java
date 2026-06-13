package com.drstrong.ai.assistant.controller;

import com.drstrong.ai.assistant.model.common.Result;
import com.drstrong.ai.assistant.model.request.AiSceneConfigSaveRequest;
import com.drstrong.ai.assistant.model.request.AiSceneConfigUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiSceneConfigResponse;
import com.drstrong.ai.assistant.service.AiSceneConfigService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * ai场景配置controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:55 2025/7/3
 * @description ：ai场景配置controller
 */
@RestController
@RequestMapping("/ai-scene-config")
public class AiSceneConfigController {

    @Resource
    private AiSceneConfigService aiSceneConfigService;

    /**
     * 保存ai场景配置
     * @param saveRequest
     * @return
     */
    @PostMapping("/save")
    public Result<AiSceneConfigResponse> saveAiSceneConfig(@RequestBody AiSceneConfigSaveRequest saveRequest) {
        return Result.success(aiSceneConfigService.saveAiSceneConfig(saveRequest));
    }

    /**
     * 修改ai场景配置
     * @param updateRequest
     * @return
     */
    @PostMapping("/update")
    public Result<AiSceneConfigResponse> updateAiSceneConfig(@RequestBody AiSceneConfigUpdateRequest updateRequest) {
        return Result.success(aiSceneConfigService.updateAiSceneConfig(updateRequest));
    }

    /**
     * 根据场景编码获取ai场景配置
     * @param sceneCode
     * @return
     */
    @GetMapping(value = "/get-by-code")
    public Result<AiSceneConfigResponse> getAiSceneConfigByCode(@RequestParam(value = "sceneCode") String sceneCode) {
        return Result.success(aiSceneConfigService.getAiSceneConfigByCode(sceneCode));
    }


}
