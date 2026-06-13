package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.old.UserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * cms 远程接口
 *
 * @author liuqiuyi
 * @date 2022/10/12 15:24
 */
@FeignClient(name = ServiceNameConstants.CMS)
public interface ICmsFeignClient {

	@GetMapping("/inner/user/doctor/userList")
	List<UserVO> userList(@RequestParam("list") List<Long> list);
}
