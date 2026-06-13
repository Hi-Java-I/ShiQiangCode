package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/inner/affiliationChangeLog")
@Api(tags = "归属关系变更日志(内部调用)")
public interface AffiliationChangeLogInnerFacade {

    @PostMapping("/save")
    @ApiOperation("记录归属关系变更日志表")
    Result<Void> logAffiliationChange(@RequestBody @Valid AffiliationChangeRequest request);

    @PostMapping("/batchSave")
    @ApiOperation("批量记录归属关系变更日志表")
    Result<Void> batchLogAffiliationChange(@RequestBody @Valid List<AffiliationChangeRequest> request);
}
