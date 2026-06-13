package com.naiterui.ehp.bs.patient.controller.openapi;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.wechat.service.IAccessTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author zkp
 * @Date 2023 01 16 15 36
 **/
@RequestMapping("accesstoken")
@RestController
public class AccessTokenController {

    @Autowired
    private IAccessTokenService accessTokenService;


    @GetMapping("/get")
    public Result getAccessToken(@RequestParam("agencyId") Integer agencyId) {
        return Result.success().data(accessTokenService.accessTokenSaaS(agencyId));
    }


    @GetMapping("/getByAppIdAndSecret")
    public Result<String> getByAppIdAndSecret(@RequestParam("appId") String appId, @RequestParam("appSecret") String appSecret) {
        String tokenSaaS = accessTokenService.accessTokenSaaS(appId, appSecret);
        Result<String> data = Result.success();
        data.data(tokenSaaS);
        return data;
    }
}
