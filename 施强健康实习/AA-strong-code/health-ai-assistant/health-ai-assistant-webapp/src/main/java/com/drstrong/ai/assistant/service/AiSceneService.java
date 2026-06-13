package com.drstrong.ai.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneEnableRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.pojo.DO.AiSceneDO;

import java.util.List;

/**
 * 医患场景service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:07 2025/7/3
 * @description ：医患场景service
 */
public interface AiSceneService extends IService<AiSceneDO> {
    AiSceneResponse saveAiScene(AiSceneSaveRequest saveRequest);

    List<AiSceneResponse> listAiScene(AiSceneListRequest listRequest);

    Boolean closeAiScene(AiSceneCloseRequest closeRequest);

    Boolean enableAiScene(AiSceneEnableRequest request);

    void inProgressAiScene(String sceneCode, Long patientUserId, Long doctorUserId);


}
