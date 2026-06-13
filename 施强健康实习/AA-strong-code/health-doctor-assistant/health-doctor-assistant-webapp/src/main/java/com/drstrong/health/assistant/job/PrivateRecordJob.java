package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.docking.ChatRecordService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**

/**
 * @title PrivateRecordJob
 * @date 2022/7/29/029 15:15
 * @author Administrator
 * @description TODO
 */
@Slf4j
public class PrivateRecordJob {
    @Autowired
    private ChatRecordService chatRecordService;

    @XxlJob("startPrivateChatRecord")
    public ReturnT<String> startPrivateChatRecord(String param) {
        XxlJobHelper.log("xxl-job, startPrivateChatRecord start.");
        startAllotWorkOrderHandler();
        XxlJobHelper.log("xxl-job, startPrivateChatRecord end.");
        return ReturnT.SUCCESS;
    }

    private void startAllotWorkOrderHandler() {
        log.info("startPrivateChatRecord---start---->");
        try {
            chatRecordService.createWorkOrder();
        } catch (Exception e) {
            log.error("startPrivateChatRecord fail", e);
        }
        log.info("startPrivateChatRecord---end---->");
    }
}
