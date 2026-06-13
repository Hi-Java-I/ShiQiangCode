package com.drstrong.health.order.feign;

import cn.strong.common.base.Result;
import com.drstrong.health.order.model.old.StaffVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;


@FeignClient(name = "bderp", url = "${crm.baseUrl}")
public interface IStaffFeignClient {

	@GetMapping("/erp/info/allDepartment")
	Result<List<StaffVO>> getAllDepartment();
}
