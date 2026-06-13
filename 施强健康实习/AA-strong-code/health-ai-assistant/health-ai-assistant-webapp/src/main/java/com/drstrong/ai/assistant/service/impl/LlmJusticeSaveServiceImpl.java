package com.drstrong.ai.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.ai.assistant.mapper.AiLlmJusticeMapper;
import com.drstrong.ai.assistant.pojo.DO.AiLlmJusticeDO;
import com.drstrong.ai.assistant.service.LlmJusticeSaveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LlmJusticeSaveServiceImpl extends ServiceImpl<AiLlmJusticeMapper, AiLlmJusticeDO> implements LlmJusticeSaveService {

    @Override
    public boolean saveJusticeResult(AiLlmJusticeDO aiLlmJusticeDO) {
        try {
            // 检查是否已存在
            AiLlmJusticeDO existResult = this.lambdaQuery()
                    .eq(AiLlmJusticeDO::getChatId, aiLlmJusticeDO.getChatId())
                    .one();
            
            if (existResult != null) {
                log.info("评判结果已存在，更新记录, chatId: {}", aiLlmJusticeDO.getChatId());
                return this.lambdaUpdate()
                        .eq(AiLlmJusticeDO::getChatId, aiLlmJusticeDO.getChatId())
                        .update(aiLlmJusticeDO);
            }
            
            return this.save(aiLlmJusticeDO);
        } catch (Exception e) {
            log.error("保存评判结果失败, chatId: {}, error: ", aiLlmJusticeDO.getChatId(), e);
            return false;
        }
    }

    @Override
    public AiLlmJusticeDO getJusticeResultByChatId(String chatId) {
        return this.lambdaQuery()
                .eq(AiLlmJusticeDO::getChatId, chatId)
                .one();
    }
}