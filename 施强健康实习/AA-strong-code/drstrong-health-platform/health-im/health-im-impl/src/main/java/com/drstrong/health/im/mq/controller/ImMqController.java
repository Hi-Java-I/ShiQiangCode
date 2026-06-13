package com.drstrong.health.im.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.im.mq.service.ImMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 事件中心回调Controller
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/im")
public class ImMqController {

    @Autowired
    private ImMqService imMqService;

    /**
     * 添加聊天小结记录
     */
    @PostMapping(value = "/addChatSummary")
    public void addChatSummary(@RequestBody AddChatSummaryLogMqMsg message) {
        log.info("【{}】---【事件中心回调】---【添加聊天小结记录】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imMqService.addChatSummary(message);
    }

    /**
     * 通知超过24小时未处理，自动更新为【超时】
     */
    @PostMapping(value = "/groupNotice24hNotHandle")
    public void groupNotice24hNotHandle(@RequestBody NoticeMqMsg message) {
        log.info("【{}】---【事件中心回调】---【通知超过24小时未处理，自动更新为超时】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imMqService.groupNotice24hNotHandle(message);
    }

    /**
     * 群发消息mq
     */
    @PostMapping(value = "/batchSendMessage")
    public void batchSendMessage(@RequestBody BatchSendMessage message) {
        log.info("【{}】---【事件中心回调】---【群发消息mq】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imMqService.batchSendMessage(message);
    }

    @PostMapping(value = "/sendDelayMsg")
    public void sendDelayMsg(@RequestBody ImMsgDelaySendMqMsg imMsgDelaySendMqMsg) {
        log.info("【{}】---【事件中心回调】---【延迟发送消息】---请求体：{}", imMsgDelaySendMqMsg.getMessageId(), JSON.toJSONString(imMsgDelaySendMqMsg));
        imMqService.sendDelayMsg(imMsgDelaySendMqMsg);
    }

    /**
     * 审核通过后医生是否已读，若未读则再次发送MQ消息
     */
    @PostMapping(value = "/hasReadOrSendAgain")
    public void hasReadOrSendAgain(@RequestBody AuditReadMsg message){
        log.info("【{}】---【事件中心回调】---【医生注册IM消息阅读MQ】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imMqService.hasReadOrSendAgain(message);
    }

    @PostMapping(value = "/monitoringGroupMsg")
    public void monitoringGroupMsg(@RequestBody MonitoringGroupMqMsg message){
        log.info("【{}】---【事件中心回调】---【监控群聊发送延迟消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imMqService.monitoringGroupMsg(message);
    }

    @PostMapping(value = "/messages/updateWaitAuditRecommendMsgInfo")
    public Result<Void> updateWaitAuditRecommendMsgInfo(@RequestBody UpdateRecommendInfoMsg updateRecommendInfoMsg) {
        log.info("【{}】---【事件中心回调】---【修改处方im待审核消息中的购买状态或作废状态】---请求体：{}", updateRecommendInfoMsg.getMessageId(), JSON.toJSONString(updateRecommendInfoMsg));
        imMqService.updateWaitAuditRecommendMsgInfo(updateRecommendInfoMsg);
        return Result.success();
    }
}
