package com.drstrong.ai.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateSaveRequest;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiPromptTemplateResponse;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;

/**
 * 提示词模版service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:42 2025/7/3
 * @description ：提示词模版service
 */
public interface AiPromptTemplateService extends IService<AiPromptTemplateDO> {
    AiPromptTemplateResponse saveAiPromptTemplate(AiPromptTemplateSaveRequest saveRequest);

    AiPromptTemplateResponse updateAiPromptTemplate(AiPromptTemplateUpdateRequest updateRequest);

    AiPromptTemplateResponse getAiPromptTemplateByUnicode(String unicode);
}
