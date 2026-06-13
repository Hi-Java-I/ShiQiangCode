package com.drstrong.health.third.party.quark.service;

import org.springframework.web.multipart.MultipartFile;

public interface OcrService {
    String scOcrCommonStr(MultipartFile file);

    String scOcrCommonStrUrl(String imageUrl);
}
