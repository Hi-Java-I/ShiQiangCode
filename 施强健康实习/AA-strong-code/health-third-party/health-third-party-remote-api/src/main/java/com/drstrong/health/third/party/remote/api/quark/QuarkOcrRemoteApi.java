package com.drstrong.health.third.party.remote.api.quark;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@Api(tags = "ocr识别服务")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/quark/ocr")
public interface QuarkOcrRemoteApi {

    @ApiOperation(value = "通用OCR识别", notes = "通用OCR识别", httpMethod = "POST")
    @PostMapping(value = "/sc-ocr-common", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<String> scOcrCommonStr(@RequestPart("file") MultipartFile file);

    @ApiOperation(value = "通用OCR识别使用url", notes = "通用OCR识别", httpMethod = "GET")
    @GetMapping(value = "/sc-ocr-common-url")
    Result<String> scOcrCommonStrUrl(@RequestParam("imageUrl") String imageUrl);

}
