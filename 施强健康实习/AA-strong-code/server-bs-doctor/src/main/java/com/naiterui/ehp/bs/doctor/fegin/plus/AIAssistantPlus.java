package com.naiterui.ehp.bs.doctor.fegin.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.fegin.AiAssistantFeginClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AIAssistantPlus {

    @Resource
    private AiAssistantFeginClient aiAssistantFeginClient;

    public String ocr(String text) {
        String ocrJson = null;
        try {
            log.info("调用AI识别，text:{}", text);
            ocrJson = aiAssistantFeginClient.ocr(text);
            log.info("AI识别结果：{}", ocrJson);
        } catch (Exception e) {
            log.error("AI识别异常：", e);
            throw new BusinessException("AI处理异常");
        }
        return ocrJson;
    }
}
