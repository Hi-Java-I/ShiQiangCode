package com.drstrong.health.cure.controller.api;

import com.drstrong.health.cure.service.ILeTaoService;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
@Api(tags = "问诊内部服务调用")
@RequestMapping("/cure/inner/letao/task")
public class LeTaoTaskApi {

    @Autowired
    private ILeTaoService leTaoService;


    /**
     * 失效日程、代办
     */
    @PostMapping("/invalid")
    public void invalid(@RequestBody TaskDealEventRequest request) {
        leTaoService.invalidLeTaoTaskRemote(request);
    }
}
