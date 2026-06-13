package com.drstrong.health.third.party.remote.api.sign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.security.auth.message.AuthException;

/**
 * @Author Zan
 * @Create 2025/4/1 14:02
 * @ClassName: ThirdPartySignApi
 * @Description : 三方签名相关的API
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/sign")
public interface ThirdPartySignApi {

    @ApiOperation(value = "根据ApiKey对应的第三方信息")
    @GetMapping("/getInfoByApiKey")
    Result<ThirdPartyApiInformationVO> getInfoByApiKey(@RequestParam("apiKey") String apiKey) throws AuthException;
}
