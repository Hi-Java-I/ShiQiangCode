package com.drstrong.health.message.tccc.controller;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.tccc.client.ITcccClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/tccc")
public class TcccController {

    @Autowired
    private ITcccClient tcccClient;

    /**
     * 客服手机号，申请运营商白名单号码（此接口暂时没有使用场景，可以再tccc管理后台添加）
     *
     * @param calleePhones 手机号，不带0086前缀
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/seat/phone/apply-white-list")
    public Result<Void> applyWhiteListPhoneNumber(@RequestBody String[] calleePhones){
        log.info("applyWhitePhoneNumber, param={}", calleePhones);
        boolean b = tcccClient.applyWhiteListPhoneNumber(calleePhones);
        return b ? Result.success() : Result.failed("申请失败");
    }

    /**
     * 创建 SDK 登录 Token
     */
    @PostMapping("/create/sdk/login/token")
    public Result<String> createSDKLoginToken(){
        return Result.success(tcccClient.createSDKLoginToken(),"ok");
    }

    @PostMapping("/create/sdk/login/token-V2")
    public Result<String> createSDKLoginTokenV2(){
        return Result.success(tcccClient.createSDKLoginTokenV2(),"ok");
    }

    /**
     * 挂断电话
     */
    @GetMapping("/hang/up/call")
    public Result<Void> hangUpCall(@RequestParam("SessionId") String SessionId) {
        tcccClient.hangUpCall(SessionId);
        return Result.success();
    }


}
