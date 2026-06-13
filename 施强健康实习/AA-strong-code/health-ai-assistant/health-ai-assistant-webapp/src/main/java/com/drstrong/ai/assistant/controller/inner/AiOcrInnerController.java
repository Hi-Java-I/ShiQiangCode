package com.drstrong.ai.assistant.controller.inner;

import com.drstrong.ai.assistant.service.OcrService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/ai-ocr")
@Slf4j
public class AiOcrInnerController {

    @Resource
    private OcrService ocrService;

    @GetMapping("/ocr")
    public String ocr(@RequestParam("text") String text) throws Exception {
        return ocrService.ocr(text);
    }

}
