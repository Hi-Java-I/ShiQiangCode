package com.drstrong.ai.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.ai.assistant.pojo.DO.AiLlmJusticeDO;

public interface LlmJusticeSaveService extends IService<AiLlmJusticeDO> {
    /**
     * 保存评判结果
     * @param judgeDO 评判结果
     * @return 是否成功
     */
    boolean saveJusticeResult(AiLlmJusticeDO judgeDO);

    /**
     * 根据会话ID获取评判结果
     * @param chatId 会话ID
     * @return 评判结果
     */
    AiLlmJusticeDO getJusticeResultByChatId(String chatId);
}