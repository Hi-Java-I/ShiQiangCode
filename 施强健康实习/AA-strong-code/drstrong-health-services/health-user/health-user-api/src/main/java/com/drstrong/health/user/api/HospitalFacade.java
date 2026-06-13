package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.response.HospitalResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author liping
 * @since 2022/4/28
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/hospital")
@Api(tags = "医院信息API")
public interface HospitalFacade {

    @PostMapping("/selectById")
    @ApiOperation("根据医院ID获取医院信息")
    @ApiImplicitParam(paramType = "query", name = "hospitalId", value = "医院ID", dataType = "Integer")
    Result<String> selectById(@RequestParam("hospitalId") Integer hospitalId);

    @PostMapping("/selectByIds")
    @ApiOperation("根据医院ID批量获取医院信息")
    Result<List<HospitalResponse>> selectByIds(@RequestBody List<Integer> hospitalIds);
}
