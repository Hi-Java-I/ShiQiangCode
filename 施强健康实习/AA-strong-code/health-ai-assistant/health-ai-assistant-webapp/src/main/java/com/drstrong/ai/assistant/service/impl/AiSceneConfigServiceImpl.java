package com.drstrong.ai.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.ai.assistant.mapper.AiSceneConfigMapper;
import com.drstrong.ai.assistant.model.request.AiSceneConfigSaveRequest;
import com.drstrong.ai.assistant.model.request.AiSceneConfigUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiSceneConfigResponse;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;
import com.drstrong.ai.assistant.service.AiSceneConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * ai场景配置service Impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:53 2025/7/3
 * @description ：ai场景配置service Impl
 */
@Service
@Slf4j
public class AiSceneConfigServiceImpl extends ServiceImpl<AiSceneConfigMapper, AiSceneConfigDO> implements AiSceneConfigService {
    @Override
    public AiSceneConfigResponse saveAiSceneConfig(AiSceneConfigSaveRequest saveRequest) {
        return null;
    }

    @Override
    public AiSceneConfigResponse updateAiSceneConfig(AiSceneConfigUpdateRequest updateRequest) {
        return null;
    }

    @Override
    public AiSceneConfigResponse getAiSceneConfigByCode(String sceneCode) {
        return null;
    }
}
