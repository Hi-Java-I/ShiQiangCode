package com.drstrong.ai.assistant.controller;

import com.drstrong.ai.assistant.model.common.Result;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateSaveRequest;
import com.drstrong.ai.assistant.model.request.AiPromptTemplateUpdateRequest;
import com.drstrong.ai.assistant.model.response.AiPromptTemplateResponse;
import com.drstrong.ai.assistant.service.AiPromptTemplateService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 提示词模版controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:46 2025/7/3
 * @description ：提示词模版controller
 */
@RestController
@RequestMapping("/ai-prompt-template")
public class AiPromptTemplateController {

    @Resource
    private AiPromptTemplateService aiPromptTemplateService;

    /**
     * ai提示词模版保存
     * @param saveRequest
     * @return
     */
    @PostMapping("/save")
    public Result<AiPromptTemplateResponse> saveAiPromptTemplate(@RequestBody AiPromptTemplateSaveRequest saveRequest) {
        return Result.success(aiPromptTemplateService.saveAiPromptTemplate(saveRequest));
    }

    /**
     * ai提示词模版更新
     * @param updateRequest
     * @return
     */
    @PostMapping("/update")
    public Result<AiPromptTemplateResponse> updateAiPromptTemplate(@RequestBody AiPromptTemplateUpdateRequest updateRequest) {
        return Result.success(aiPromptTemplateService.updateAiPromptTemplate(updateRequest));
    }

    /**
     * 根据unicode获取ai提示词模版
     * @param unicode
     * @return
     */
    @GetMapping("/get-by-unicode")
    public Result<AiPromptTemplateResponse> getAiPromptTemplateByUnicode(@RequestParam(value = "unicode") String unicode) {
        return Result.success(aiPromptTemplateService.getAiPromptTemplateByUnicode(unicode));
    }

}
