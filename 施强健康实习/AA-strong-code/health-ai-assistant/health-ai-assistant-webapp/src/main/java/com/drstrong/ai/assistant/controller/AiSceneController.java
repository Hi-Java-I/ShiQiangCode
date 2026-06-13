package com.drstrong.ai.assistant.controller;

import com.drstrong.ai.assistant.model.common.Result;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneEnableRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.service.AiSceneService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 医患场景controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:10 2025/7/3
 * @description ：医患场景controller
 */
@RestController
@RequestMapping("/ai-scene")
public class AiSceneController {

    @Resource
    private AiSceneService aiSceneService;

    /**
     * 医患AI服务场景保存
     * @param saveRequest
     * @return
     */
    @PostMapping(value = "/save")
    public Result<AiSceneResponse> saveAiScene(@RequestBody AiSceneSaveRequest saveRequest) {
        return Result.success(aiSceneService.saveAiScene(saveRequest));
    }

    /**
     * 医患AI服务场景列表
     * @param listRequest
     * @return
     */
    @PostMapping(value = "/list")
    public Result<List<AiSceneResponse>> getAiSceneList(@RequestBody AiSceneListRequest listRequest) {
        return Result.success(aiSceneService.listAiScene(listRequest));
    }

    /**
     * 医患AI服务场景关闭
     * @param closeRequest
     * @return
     */
    @PostMapping(value = "/close")
    public Result<Boolean> closeAiScene(@RequestBody AiSceneCloseRequest closeRequest) {
        return Result.success(aiSceneService.closeAiScene(closeRequest));
    }

    /**
     * 医患AI服务场景启用
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/enableAiScene")
    public Result<Boolean> enableAiScene(@RequestBody AiSceneEnableRequest request) {
        return Result.success(aiSceneService.enableAiScene(request));
    }

    /**
     * 医患AI服务场景进行中
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/inProgressAiScene")
    public Result<Void> inProgressAiScene(@RequestBody AiSceneEnableRequest request) {
        aiSceneService.inProgressAiScene(request.getSceneCode(), request.getPatientUserId(), request.getDoctorUserId());
        return Result.success();
    }

}
