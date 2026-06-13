package com.drstrong.health.third.party.quark.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.quark.service.OcrService;
import com.drstrong.health.third.party.remote.api.quark.QuarkOcrRemoteApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/quark/ocr")
public class OcrController implements QuarkOcrRemoteApi {

    @Resource
    private OcrService ocrService;

    @Override
    public Result<String> scOcrCommonStr(@RequestPart("file") MultipartFile file) {
        String ocrText = ocrService.scOcrCommonStr(file);
        return Result.success(ocrText);
    }

    @Override
    public Result<String> scOcrCommonStrUrl(@RequestParam("imageUrl") String imageUrl) {
        String ocrText = ocrService.scOcrCommonStrUrl(imageUrl);
        return Result.success(ocrText);
    }
}
