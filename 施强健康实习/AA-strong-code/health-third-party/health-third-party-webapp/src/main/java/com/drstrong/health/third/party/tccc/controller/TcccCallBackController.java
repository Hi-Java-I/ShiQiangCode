package com.drstrong.health.third.party.tccc.controller;

import com.drstrong.health.third.party.tccc.request.TcccCallBackRequest;
import com.drstrong.health.third.party.tccc.response.CallBackResponse;
import com.drstrong.health.third.party.tccc.service.TcccRemotePlusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


/**
 * @author zkp
 * @Description
 * @date Created in 15:50 2022/10/25
 */
@RestController
@RequestMapping("/tccc")
@Slf4j
public class TcccCallBackController {

    @Autowired
    private TcccRemotePlusService tcccRemotePlusService;

    @RequestMapping("/data-push/callback")
    public CallBackResponse callback(@RequestParam("action") String action, @RequestBody Map<String, Object> params) {
        log.info("tccc callback, action={}, params={}", action, params);
        TcccCallBackRequest request = TcccCallBackRequest.builder().action(action).params(params).build();
        return tcccRemotePlusService.callback(request);
    }

}
