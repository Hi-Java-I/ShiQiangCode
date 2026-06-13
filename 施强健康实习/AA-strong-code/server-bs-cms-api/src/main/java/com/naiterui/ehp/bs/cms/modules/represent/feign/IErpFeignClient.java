package com.naiterui.ehp.bs.cms.modules.represent.feign;



import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.naiterui.ehp.bs.cms.modules.represent.utils.FeignConfig;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DeptInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient(name = "erp", url = "${erp.baseUrl}", configuration = FeignConfig.class)
public interface IErpFeignClient {

    /**
     * 获取部门列表
     * @return
     */
    @GetMapping("/DepartmentInfo/getDepartmentByName")
    Result<List<DeptInfoVO>> getDepartmentByName(@RequestParam("name") String name);

    /**
     * 获取部门下所有人员信息
     * @return
     */
    @GetMapping("/DepartmentInfo/getDepartmentById")
    Result<List<DeptInfoVO>> getDepartmentById(@RequestParam("id") List<Long> list);

    /**
     * 获取部门名字
     * @return
     */
    @GetMapping("/CheckUser/getStaffInfoByDptIds")
    Result<List<StaffVo>> getStaffInfoByDptIds(@RequestParam("dptIds") String staffSns);
}
