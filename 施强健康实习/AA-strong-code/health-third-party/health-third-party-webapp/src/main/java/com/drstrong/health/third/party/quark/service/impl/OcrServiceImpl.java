package com.drstrong.health.third.party.quark.service.impl;

import com.drstrong.health.third.party.quark.service.OcrService;
import com.drstrong.health.third.party.quark.util.OcrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@Service
@Slf4j
public class OcrServiceImpl implements OcrService {

    @Resource
    private OcrUtil ocrUtil;

    @Override
    public String scOcrCommonStr(MultipartFile file) {
        return ocrUtil.ocrInvokeStr(file);
    }

    @Override
    public String scOcrCommonStrUrl(String imageUrl) {
        return ocrUtil.ocrInvokeStr(imageUrl);
    }
}
