package com.drstrong.health.assistant.controller.docking;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.docking.event.DetailDockingEvent;
import com.drstrong.health.assistant.service.docking.IDockingService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/event")
@Api(tags = "私聊记录")
public class EventController {

    @Autowired
    private IDockingService iDockingService;

    @PostMapping("/receive")
    @ApiOperation(value = "生成私聊工单事件")
    public Result<Void> receiveEvent(@RequestBody JSONObject jsonObject) {
//        Result<DetailDockingEvent> eventResult = iDockingService.parseRequest(jsonObject);
//        log.info("createWorkOrder:生成私聊工单事件");
//        return iDockingService.receive(eventResult.getData());
        return iDockingService.receive(jsonObject);
    }
}
