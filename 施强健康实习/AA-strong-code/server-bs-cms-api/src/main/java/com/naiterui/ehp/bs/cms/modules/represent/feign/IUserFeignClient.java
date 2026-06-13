package com.naiterui.ehp.bs.cms.modules.represent.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.vo.UserVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @InterfaceName: IUserFeignClinet
 * @Author: yaofeng
 * @Description:
 * @create: 2024-08-08 19:43
 **/
@FeignClient(name = ServiceNameConstants.HEALTH_USER)
public interface IUserFeignClient {


    @ApiOperation("通过ID和类型获取用户信息")
    @GetMapping("/user/getUserByIdAndType")
    Result<UserVO> getUserByIdAndType(@RequestParam("id") Long id, @RequestParam("accountType") Integer accountType);
}
