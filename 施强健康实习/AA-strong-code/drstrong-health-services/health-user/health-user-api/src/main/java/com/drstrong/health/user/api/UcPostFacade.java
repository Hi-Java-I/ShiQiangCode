package com.drstrong.health.user.api;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.PermissionParam;
import com.drstrong.health.user.vo.UcPermissionVO;
import com.drstrong.health.user.vo.UcPostInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/user")
@Validated
@Api(tags = "用户中心岗位信息API")
public interface UcPostFacade {

    @ApiOperation("查询所有岗位信息")
    @PostMapping("/post/list")
    Result<PageResult<UcPostInfoVO>> list(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo
            , @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize);

    @ApiOperation("查询所有权限列表")
    @PostMapping("/permission")
    Result<List<UcPermissionVO>> getPermission();

    @ApiOperation("保存角色权限")
    @PostMapping("/role-permission/saveOrUpdate")
    Result<Void> saveOrUpdate(@RequestBody PermissionParam permissionParam);

}
