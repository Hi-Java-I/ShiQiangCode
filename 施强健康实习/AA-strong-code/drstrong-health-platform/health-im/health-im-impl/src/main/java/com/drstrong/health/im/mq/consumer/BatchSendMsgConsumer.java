/*
package com.drstrong.health.im.mq.consumer;

import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.mq.BatchSendMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.service.IMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

*/
/**
 * @author liping
 * @since 2022/8/23
 *//*

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.im.rocketmq.topic.bd-batch-send-msg}",
        selectorExpression = MqConstant.TAGID_BATCH_SEND,
        consumerGroup = "${health.im.rocketmq.consumer-group.bd-batch-send-msg}")
@Slf4j
public class BatchSendMsgConsumer implements RocketMQListener<BatchSendMessage> {

    @Autowired
    private IMessageService messageService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void onMessage(BatchSendMessage batchSendMessage) {
        Long ucUserId = batchSendMessage.getBusinessId();
        List<String> groupList = batchSendMessage.getGroups();
        Map<String, Object> extension = new HashMap<>();
        extension.put(CommonConstant.SEND_TYPE, CommonConstant.SEND_TYPE_BATCH_SEND);
        if (null != batchSendMessage.getMsgContent() && !batchSendMessage.getMsgContent().isEmpty()) {
            // 获取用的环信id
            String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(UserTypeEnum.ASSISTANT.getValue()));
            String content = batchSendMessage.getMsgContent();
            groupList.forEach(l -> messageService.batchSendTextMessageToGroup(emUserId, l, content, extension));
        }
        if (null != batchSendMessage.getImgUrl() && !batchSendMessage.getImgUrl().isEmpty()) {
            String imgUrl = batchSendMessage.getImgUrl();
            groupList.forEach(l -> messageService.batchSendImageMessageToGroup(UserTypeEnum.ASSISTANT.getValue(), String.valueOf(ucUserId), l, imgUrl, extension));
        }
        redisTemplate.delete(batchSendMessage.getRedisKey());
    }

}
*/
