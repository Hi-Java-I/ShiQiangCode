package com.drstrong.health.uaa.api;

import com.drstrong.health.uaa.constants.ServiceConstant;
import com.drstrong.health.uaa.dto.request.init.UcPostInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "uaa/init")
public interface InitDataFacade {
    @PostMapping(value = "/generatePostInfoAndBindRole", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiIgnore
    void generatePostInfoAndBindRole(@RequestBody UcPostInfoDTO ucPostInfoDTO);
}
