package com.drstrong.ai.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.ai.assistant.model.request.AiSceneConfigSaveRequest;
import com.drstrong.ai.assistant.model.request.AiSceneConfigUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiSceneConfigResponse;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;

/**
 * ai场景配置service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:53 2025/7/3
 * @description ：ai场景配置service
 */
public interface AiSceneConfigService extends IService<AiSceneConfigDO> {
    AiSceneConfigResponse saveAiSceneConfig(AiSceneConfigSaveRequest saveRequest);

    AiSceneConfigResponse updateAiSceneConfig(AiSceneConfigUpdateRequest updateRequest);

    AiSceneConfigResponse getAiSceneConfigByCode(String sceneCode);
}
