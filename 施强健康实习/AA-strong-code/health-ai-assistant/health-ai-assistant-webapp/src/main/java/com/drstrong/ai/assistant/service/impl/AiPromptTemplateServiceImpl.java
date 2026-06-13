package com.drstrong.ai.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateSaveRequest;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiPromptTemplateResponse;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.drstrong.ai.assistant.service.AiPromptTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 提示词模版serviceImpl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:43 2025/7/3
 * @description ：提示词模版serviceImpl
 */
@Service
@Slf4j
public class AiPromptTemplateServiceImpl extends ServiceImpl<AiPromptTemplateMapper, AiPromptTemplateDO> implements AiPromptTemplateService {
    @Override
    public AiPromptTemplateResponse saveAiPromptTemplate(AiPromptTemplateSaveRequest saveRequest) {
        return null;
    }

    @Override
    public AiPromptTemplateResponse updateAiPromptTemplate(AiPromptTemplateUpdateRequest updateRequest) {
        return null;
    }

    @Override
    public AiPromptTemplateResponse getAiPromptTemplateByUnicode(String unicode) {
        return null;
    }
}
