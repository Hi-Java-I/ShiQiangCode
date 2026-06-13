package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNameConstants.HEALTH_AI_ASSISTANT)
public interface AiAssistantFeginClient {

    @GetMapping("/inner/ai-ocr/ocr")
    String ocr(@RequestParam("text") String text);
}
