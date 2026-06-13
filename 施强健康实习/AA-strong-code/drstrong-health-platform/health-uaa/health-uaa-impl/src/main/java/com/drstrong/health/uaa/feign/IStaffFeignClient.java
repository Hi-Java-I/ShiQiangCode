package com.drstrong.health.uaa.feign;




import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.drstrong.health.uaa.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@RequestMapping("/erp/info")
@FeignClient(name = "staff", url = "${crm.baseUrl}",configuration = FeignConfig.class)
public interface IStaffFeignClient {

    /**
     * 查询员工基本信息
     *
     * @return
     */
    @GetMapping("/staffBaseInfo")
    Result<StaffVo> staffBaseInfo(@RequestParam("staffSn") String staffSn);



}
