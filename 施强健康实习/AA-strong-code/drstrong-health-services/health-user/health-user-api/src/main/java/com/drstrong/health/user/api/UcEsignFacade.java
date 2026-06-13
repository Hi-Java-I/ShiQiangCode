package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.EsignDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/esign")
public interface UcEsignFacade {


    @ApiOperation("保存用户电子签章")
    @PostMapping("/save")
    Result<Void> saveEsign(@RequestBody EsignDTO esignDTO);

    @ApiOperation("批量保存用户电子签章")
    @PostMapping("/batch/save")
    Result<Void> batchSaveEsign(@RequestBody List<EsignDTO> esignDTOList);
}
