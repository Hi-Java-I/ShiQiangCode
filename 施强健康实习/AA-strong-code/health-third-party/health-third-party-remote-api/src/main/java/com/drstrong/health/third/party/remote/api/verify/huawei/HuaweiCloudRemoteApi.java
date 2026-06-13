package com.drstrong.health.third.party.remote.api.verify.huawei;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.verify.huawei.request.IDCardOcrRequest;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zkp
 * @since 2022/11/03
 */
@Api(tags = "华为云调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/verify/huawei")
public interface HuaweiCloudRemoteApi {


    @PostMapping(value = "/doctor/apply/idCardOcr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "OCR身份证照片", httpMethod = "POST")
    Result<HuaweiCloudResponse.IdCard> idCardOcr(@RequestPart("idCardUp") MultipartFile idCardUp);

    @PostMapping(value = "/doctor/apply/idCardOcrNew")
    @ApiOperation(value = "OCR身份证正反面", httpMethod = "POST")
    Result<HuaweiCloudResponse.IdCard> idCardOcrNew(@Validated @RequestBody IDCardOcrRequest idCardOcrRequest);
}
