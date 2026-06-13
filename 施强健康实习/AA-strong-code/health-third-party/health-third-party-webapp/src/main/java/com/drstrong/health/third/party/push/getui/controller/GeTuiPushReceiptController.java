package com.drstrong.health.third.party.push.getui.controller;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.push.getui.response.PushReceiptResult;
import com.drstrong.health.third.party.push.getui.service.IPushService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author huangpeng
 * @description GeTuiPushReceiptController
 * @since 2025/6/23
 */
@RestController
@RequestMapping("/getui")
@Slf4j
public class GeTuiPushReceiptController {

    @Resource(name = "geTuiPushServiceImpl")
    private IPushService geTuiPushServiceImpl;

    @PostMapping("/push/receipt")
    @ApiOperation(value = "单推推送回执", httpMethod = "POST")
    public Map<String, String> singlePushReceipt(@RequestBody String body) {
        return geTuiPushServiceImpl.singlePushReceipt(JSONObject.parseArray(String.format("[%s]", body), PushReceiptResult.class));
    }
}
