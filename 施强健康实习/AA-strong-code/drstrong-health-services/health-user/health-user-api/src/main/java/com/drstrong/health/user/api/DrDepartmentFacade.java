package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @since 2022/4/29
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/department")
@Api(tags = "医院部门信息")
public interface DrDepartmentFacade {

    @PostMapping("/select-name-by-id")
    @ApiOperation(value = "根据id获取医院部门信息")
    Result<String> selectNameById(@RequestParam("id") Integer id);

    @PostMapping("/selectNameMapByIdList")
    @ApiOperation(value = "根据ID批量获取姓名")
    Result<Map<Long, String>> selectNameMapByIdList(@RequestParam("idList") List<Long> idList);
}
