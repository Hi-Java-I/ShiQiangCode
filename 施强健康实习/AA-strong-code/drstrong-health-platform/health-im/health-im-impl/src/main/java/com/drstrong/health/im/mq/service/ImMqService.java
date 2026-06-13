package com.drstrong.health.im.mq.service;


import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
public interface ImMqService {

    /**
     * 添加聊天小结记录
     */
    void addChatSummary(AddChatSummaryLogMqMsg message);

    /**
     * 通知超过24小时未处理，自动更新为【超时】
     */
    void groupNotice24hNotHandle(NoticeMqMsg message);


    void batchSendMessage(BatchSendMessage message);

    void sendDelayMsg(ImMsgDelaySendMqMsg imMsgDelaySendMqMsg);

    void hasReadOrSendAgain(AuditReadMsg message);

    void monitoringGroupMsg(MonitoringGroupMqMsg message);

    /**
     * 修改处方im待审核消息中的购买状态或作废状态
     *
     * @author liuqiuyi
     * @date 2025/8/23 11:18
     */
    void updateWaitAuditRecommendMsgInfo(UpdateRecommendInfoMsg updateRecommendInfoMsg);
}
