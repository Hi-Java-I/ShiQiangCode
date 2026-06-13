package com.drstrong.health.assistant.controller.docking;

import com.drstrong.health.assistant.service.docking.ChatRecordService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/chat/reply")
@Api(tags = "私聊记录")
public class ChatRecordController {

    @Autowired
    private ChatRecordService chatRecordService;

    @GetMapping("/createWorkOrder")
    @ApiOperation(value = "生成私聊工单事件")
    public Result<Void> createWorkOrder() {
        log.info("createWorkOrder:生成私聊工单事件");
           chatRecordService.createWorkOrder();
        return Result.success();
    }
}
