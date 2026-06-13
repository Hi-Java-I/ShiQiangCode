package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.BsDataPermissionDTO;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/assistant-data-permission")
@Api(tags = "销售数据权限API")
public interface BsDataPermissionFacade {

    @ApiOperation(value = "根据ERP_ID查询", notes = "根据ERP_ID查询", httpMethod = "GET")
    @GetMapping("/select-by-erp-id")
    Result<BsDataPermissionVO> selectByErpId(@RequestParam("erpId") String erpId);

    @ApiOperation(value = "根据ERP_ID和roleId查询", notes = "根据ERP_ID和roleId查询", httpMethod = "GET")
    @GetMapping("/selectByErpIdAndRole")
    Result<BsDataPermissionVO> selectByErpIdAndRoleId(@RequestParam("erpId") String erpId, @RequestParam("roleId") Integer roleId);

    @ApiOperation(value = "保存数据权限", notes = "保存数据权限", httpMethod = "POST")
    @PostMapping("/save")
    Result<Void> save(@RequestBody BsDataPermissionDTO bsDataPermissionDTO);
}
