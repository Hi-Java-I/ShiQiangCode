package com.naiterui.ehp.bs.cms.modules.baseSales.feign;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.cms.modules.represent.utils.FeignConfig;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.DeptVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author liping
 * @since 2023/2/16
 */
@FeignClient(name = "erpFeign", url = "${erp.link}", configuration = FeignConfig.class)
public interface IErpFeignClient {

    /**
     * 根据部门id查询部门信息
     *
     * @return
     */
    @GetMapping("/CheckUser/getDptInfoById")
    Result<List<DeptVO>> getDptInfoById(@RequestParam("dptIdList") String dptIdList);

    /**
     * 根据部门编号查询部门信息
     *
     * @return
     */
    @GetMapping("/CheckUser/getDptInfo")
    Result<List<DeptVO>> getDptInfoByDeptCode(@RequestParam("dptSnList") String dptSnList);

    /**
     * 根据部门名称模糊搜索
     *
     * @return
     */
    @GetMapping("/CheckUser/getDptInfoList")
    Result<List<DeptVO>> getDptInfoListByDeptName(@RequestParam("name") String name);

}
