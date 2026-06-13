package com.naiterui.ehp.bs.doctor.fegin;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import cn.strong.erp.query.model.StaffVo;
import com.naiterui.ehp.bs.doctor.utils.FeignConfig;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@RequestMapping("/erp/info")
@FeignClient(name = "staff", url = "${crm.baseUrl}", configuration = FeignConfig.class)
public interface IStaffFeignClient {

    /**
     * 查询直接管辖部门
     *
     * @param staffSn
     * @return
     */
    @GetMapping("getDirectSubDepartment")
    Result<List<Department>> getDirectSubDepartment(@RequestParam("staffSn") String staffSn);

    /**
     * 员工管辖范围内所有部门查询
     */
    @GetMapping({"/subordinateDepartment"})
    Result<List<DepartmentVo>> getSubordinateDepartmentByStaff(@RequestParam("staffSn") @NotNull String var1);

    @GetMapping({"/staffBaseInfo"})
    @ApiOperation("查询员工基本信息")
    Result<StaffVo> getStaffBaseInfo(@RequestParam("staffSn") @NotBlank String var1);

    @ApiOperation("查询所有部门")
    @GetMapping({"/allDepartment"})
    Result<List<Department>> getAllDepartment();
}
