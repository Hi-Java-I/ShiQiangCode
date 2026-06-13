package com.drstrong.health.user.feign;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.DepartmentVo;
import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.dto.StaffInfoDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@FeignClient(name = "strong-crm", url = "${health.crmUrl}", path = "/strong-crm/erp/info")
public interface IErpInfoRemoteFeignClient {

    @ApiOperation("查询整棵部门树")
    @GetMapping({"/wholeDepartmentTree"})
    Result<DepartmentVo> getWholeDepartmentTree(@NotNull @RequestParam("dptId") Long var1);

    @GetMapping({"/staffBaseInfo"})
    @ApiOperation("查询员工基本信息")
    Result<ErpStaff> getStaffBaseInfo(@NotBlank @RequestParam("staffSn") String var1);

    /**
     *
     * 批量查询员工基本信息
     */
    @GetMapping("/info/baseInfoList")
    @ApiOperation("批量查询员工基本信息")
    Result<List<StaffInfoDTO>> baseInfoList(@RequestParam("staffSnList") List<String> staffSnList);

}
