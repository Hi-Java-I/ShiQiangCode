package com.naiterui.ehp.bs.cms.modules.represent.feign;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import cn.strong.erp.query.model.StaffVo;
import com.naiterui.ehp.bs.cms.modules.represent.utils.FeignConfig;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ErpStaffDetailVo;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ErpStaffVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping("/erp/info")
@FeignClient(name = "staff", url = "${crm.baseUrl}", configuration = FeignConfig.class)
public interface IStaffFeignClient {

    /**
     * 根据条件查询员工信息, 分页查询
     * @return
     */
    @GetMapping("/staffInfoQuery")
    Result<Page<ErpStaffVo>> staffInfoQuery (@RequestParam("pageSize") Integer pageSize,
                                             @RequestParam("curPage") Integer pageCount,
                                             @RequestParam("staffSn") String staffSn,
                                             @RequestParam("trueName") String trueName,
                                             @RequestParam("stuffStateList") List<String> stuffStateList
    );

    /**
     * 员工基本信息批量查询
     * @param s
     * @return
     */
    @GetMapping("/baseInfoList")
    Result<List<StaffVo>> baseInfoList (@RequestParam("staffSnList") List<String> s) ;

    /**
     * 查询员工详细信息
     * @return
     */
    @GetMapping("/staffDetailInfo")
    Result<ErpStaffDetailVo>  staffDetailInfo(@RequestParam("staffSn") String staffSn);

    /**
     * 查询员工基本信息
     * @return
     */
    @GetMapping("/staffBaseInfo")
    Result<StaffVo> staffBaseInfo(@RequestParam("staffSn") String staffSn);

    /**
     * 离职员工条件查询, 分页查询
     * @return
     */
    @GetMapping("/getLeavingStaffByQuery")
    Result<Page<StaffVo>> getLeavingStaffByQuery(@RequestParam("pageSize") Integer pageSize,
                                                 @RequestParam("pageCount") Integer pageCount,
                                                 @RequestParam("trueName") String trueName,
                                                 @RequestParam("staffSn") String staffSn,
                                                 @RequestParam("stateSort") String stateSort);
    /**
     * 获取部门列表
     * @return
     */
    @GetMapping("/allDepartment")
    Result<List<DepartmentVo>> allDepartment();

    /**
     * 递归查询下级部门
     * @return
     */
    @GetMapping("/recursiveChildrenDepartment")
    Result<DepartmentVo> getRecursiveChildrenDepartment(@RequestParam("dptId") Long dptId);

    /**
     * 根据部门id批量查询部门名称
     * @return
     */
    @GetMapping("/getDepartmentList")
    Result<List<Department>> getDepartmentList(@RequestParam("dptIds") List<Long> dptIds);



}
