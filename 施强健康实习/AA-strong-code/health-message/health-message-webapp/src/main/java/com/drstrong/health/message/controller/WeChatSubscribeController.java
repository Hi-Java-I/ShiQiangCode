package com.drstrong.health.message.controller;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;
import com.drstrong.health.message.service.handle.SmsHandler;
import com.drstrong.health.message.service.patient.IPatientService;
import com.drstrong.health.message.service.sms.ISmsService;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.subscribe.SubscribeMessageServiceFactory;
import com.drstrong.health.message.service.weChat.IWeChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@RestController
@RequestMapping("/weChat")
public class WeChatSubscribeController {

    @Autowired
    private IPatientService patientService;

    @Autowired
    private SmsHandler smsHandler;

    @Autowired
    private ISmsService smsService;

    @Autowired
    private IWeChatService weChatService;

    /**
     * 获取微信公众号关注状态
     */
    @RequestMapping("/official-account/get-subscribe")
    public Result<Integer> getSubscribe() {
        Long userId = UserUtil.getUserId();
        Integer code = patientService.getSubscribe(userId);
        return Result.success(code);
    }

    /**
     * 获取短链接参数
     * @return
     */
    @RequestMapping("/get-short-link-parameters")
    public Result<String> getShortLinkParameters(String shortUrl) {
        return Result.success(smsService.getShortLinkParameters(shortUrl),"");
    }

    /**
     * 生成小程序二维码
     */
    @PostMapping("/generate/mini/qrCode")
    Result<String> generateMiniQrCode(@RequestBody GenerateMiniQrCodeRequest generateMiniQrCodeRequest){
        return Result.success(weChatService.generateMiniQrCode(generateMiniQrCodeRequest),"ok");
    }


    // --------------------------------------------------- 以下均为 自己手动调用接口---------------------------------------------------

    /**
     * 初始化历史数据
     */
    @RequestMapping("/initialization")
    public Result<Void> initialization(String message) {
        if (message.equals("chushihualishishuju")){
            patientService.initialization();
        }
        return Result.success();
    }

    @RequestMapping("/send")
    public void send(String message) {
        String[] arr = message.split(StrUtil.COLON);
        String msgType = arr[0];
        ISubscribeMessageService subscribeMessageService = SubscribeMessageServiceFactory.getMessage(msgType);
        subscribeMessageService.startProcessSubscribeMessage(arr);
    }

    @RequestMapping("/sendsms")
    public void sendsms(String message) {
        smsHandler.realTimeSMSSending(message);
    }

    @RequestMapping("/senddelaysms")
    public void senddelaysms(String message) {
        smsService.send(message);
    }
}
