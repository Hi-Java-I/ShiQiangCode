package com.naiterui.ehp.bs.recommend.remote;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.*;
import com.naiterui.ehp.bs.recommend.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;


@FeignClient(name = "bderp", url = "${crm.baseUrl}", configuration = FeignConfig.class)
public interface IStaffFeignClient {

    /**
     * 查询上级领导
     *
     * @param staffSn
     * @return
     */
    @GetMapping("/v2/erp/info/getAllLeaderByStaff")
    Result<List<StaffVo>> getAllLeaderByStaffNew(@RequestParam("staffSn") String staffSn);

    /**
     * 员工基本信息批量查询
     *
     * @return
     */
    @GetMapping("/erp/info/baseInfoList")
    Result<List<StaffVo>> baseInfoList(@RequestParam("staffSnList") List<String> staffSnList);

    /**
     * 员工管辖范围内所有员工
     *
     * @param staffSn
     * @return
     */
    @GetMapping("/erp/info/subordinateStaff")
    Result<List<StaffVo>> subordinateStaff(@RequestParam("staffSn") String staffSn);

    @GetMapping("/erp/info/recursiveParentDepartment")
    Result<DepartmentVo> recursiveParentDepartment(@RequestParam("dptId") Long var1);

    @GetMapping("/erp/info/getAllStaffInfoByDptList")
    Result<List<StaffInfoVo>> getAllStaffInfoByDptList(@RequestParam("dptIds") Set<Long> set);
}
