package com.drstrong.health.third.party.verify.huawei.controller;


import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.verify.huawei.request.IDCardOcrRequest;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.verify.huawei.service.HuaweiCloudServicePlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/verify/huawei")
@Slf4j
@Validated
public class HuaweiCloudController {

    @Resource
    private HuaweiCloudServicePlus huaweiCloudServicePlus;

    @PostMapping("/doctor/apply/idCardOcr")
    Result<HuaweiCloudResponse.IdCard> idCardOcr(@RequestParam("idCardUp") MultipartFile idCardUp) {
        return huaweiCloudServicePlus.idCardOcr(idCardUp);
    }

    @PostMapping("/doctor/apply/idCardOcrNew")
    Result<HuaweiCloudResponse.IdCard> idCardOcrNew(@Validated @RequestBody IDCardOcrRequest idCardOcrRequest) {
        return huaweiCloudServicePlus.idCardOcr(idCardOcrRequest.getUcUserId(), idCardOcrRequest.getIdCardUp(), idCardOcrRequest.getIdCardDown());
    }
}
