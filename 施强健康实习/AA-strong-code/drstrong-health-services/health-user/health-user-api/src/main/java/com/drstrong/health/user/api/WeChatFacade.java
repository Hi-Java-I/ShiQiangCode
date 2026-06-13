package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.WxMaJscode2SessionResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/wechat")
//@FeignClient(name = ServiceConstant.SERVICE_NAME, url = "http://localhost:8889/user/register")
@Api(tags = "微信API")
public interface WeChatFacade {
    @ApiOperation("code2session")
    @PostMapping("/code2session")
    Result<WxMaJscode2SessionResultVO> code2session(@RequestParam("jsCode") String jsCode);
}
