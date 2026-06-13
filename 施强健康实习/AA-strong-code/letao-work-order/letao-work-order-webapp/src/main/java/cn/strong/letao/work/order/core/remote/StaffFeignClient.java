package cn.strong.letao.work.order.core.remote;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * erp查询人员信息接口
 * @Author: zsy
 * @Date: 2024/8/23 14:52
 */
@FeignClient(name = "erp", url = "${crm.baseUrl}")
public interface StaffFeignClient {

    /**
     * 查询员工详细信息
     * @return
     */
    @GetMapping("/erp/info/staffBaseInfo")
    Result<StaffVo>  staffBaseInfo(@RequestParam("staffSn") String staffSn);

    /**
     * 查询上级领导
     * @param staffSn
     * @return
     */
    @GetMapping("/v2/erp/info/getAllLeaderByStaff")
    Result<List<StaffVo>> getAllLeaderByStaffNew(@RequestParam("staffSn") String staffSn);

}
