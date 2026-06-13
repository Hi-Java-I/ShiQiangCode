package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author: zkp
 * @date: 2021/9/8
 */

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/user")
public interface UsercenterFeign {

    @ApiOperation("通过业务用户id获取用户中心的用户id")
    @PostMapping("/businessid-to-ucid")
    Result<UcUserIdVO> businessId2ucId(@Validated @RequestBody BusinessUserIdDTO dto);

    @ApiOperation("通过用户中心的用户id获取业务用户id")
    @PostMapping("/ucid-to-businessid")
    Result<BusinessUserIdVO> ucId2businessId(@Validated @RequestBody UcUserIdDTO dto);

}
