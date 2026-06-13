package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/erp")
@Api(tags = "ERP相关接口")
public interface ErpFacade {
    @ApiOperation(value = "根据ERP_ID查询", notes = "根据ERP_ID查询", httpMethod = "GET")
    @GetMapping("/get-whole-department-tree")
    Result<List<ErpDepartmentVO>> getWholeDepartmentTree();

    @ApiOperation("判断员工是否为基层员工")
    @GetMapping("/assistant/getIsGrassrootsEmployee")
    Boolean getIsGrassrootsEmployee(@RequestParam("erpId") String erpId);


    @ApiOperation("判断员工是否为基层员工")
    @GetMapping("/info/baseInfoList")
    @Deprecated
    Map<String, StaffInfoDTO> baseInfoList(@RequestParam("staffSnList") List<String> staffSnList);

    @ApiOperation("判断员工是否为基层员工")
    @GetMapping("/info/new/baseInfoList")
    Map<String, StaffInfoDTO> newBaseInfoList(@RequestBody List<String> staffSnList);
}
