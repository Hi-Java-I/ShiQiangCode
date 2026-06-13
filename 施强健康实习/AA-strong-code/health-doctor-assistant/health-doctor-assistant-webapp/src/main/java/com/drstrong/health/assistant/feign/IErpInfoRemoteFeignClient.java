package com.drstrong.health.assistant.feign;

import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@FeignClient(name = "strong-crm", url = "${health.crmUrl}", path = "/strong-crm/erp/info")
public interface IErpInfoRemoteFeignClient {

    @GetMapping({"/staffBaseInfo"})
    @ApiOperation("查询员工基本信息")
    Result<Map<String, Object>> getStaffBaseInfo(@NotBlank @RequestParam("staffSn") String erpId);
}
