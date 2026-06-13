package com.drstrong.health.third.party.remote.api.qniu.storage;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author lishixuan@cnstrong.cn
 * @since 2022/9/18
 */
@Api(tags = "七牛云调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/qniu/storage")
public interface QniuStorageRemoteApi {

    @ApiOperation(value = "医生收入明细文件上传", notes = "医生收入明细文件上传", httpMethod = "POST")
    @PostMapping(value = "/doctor/income/upload", consumes = "multipart/form-data")
    Result<String> uploadDoctorIncome(MultipartFile file, @RequestParam("year") Integer year, @RequestParam("month") Integer month, @RequestParam(value = "modelType", required = false) Integer modelType);

}
