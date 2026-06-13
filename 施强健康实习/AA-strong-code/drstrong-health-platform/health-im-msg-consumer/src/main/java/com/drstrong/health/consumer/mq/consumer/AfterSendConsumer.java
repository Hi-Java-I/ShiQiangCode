package com.drstrong.health.consumer.mq.consumer;

import com.drstrong.health.consumer.mq.service.ConsumerMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 消息发送后回调
 * 消息撤回处理
 * 保存聊天记录
 * 图片视频文件的处理  七牛云
 * 微信公众号 通知
 * <p>
 * 群聊聊天消息回调示例：messageCallBack afterSend
 * 参考文档：https://docs-im.easemob.com/im/extensions/value/rtmsgcallback
 * {
 * chat_type=groupchat, // “chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调，默认全选
 * callId=1175210719239770#demo_912229168274475072, // 每个回调的ID都不一样
 * security=c6c4117cfc0f76afa34e98c6926b728e,
 * // 签名。格式如下: MD5（callId+密钥+timestamp） 环信MD5使用的是:org.apache.commons.codec.digest.DigestUtils#md5Hex
 * payload={    // 消息内容，与通过REST API发送过来的一致
 * ext={},
 * bodies=[{msg=嗯哼？, type=txt}]
 * },  // 其他类型返回格式参考 Payload.java
 * group_id=157076474101761,    // 群聊时才有此参数，回调消息所在的群组
 * host=msync@ebs-ali-beijing-msync42,
 * appkey=1175210719239770#demo,
 * from=xsh-test,       // 消息的发送方
 * to=157076474101761,  // 消息的接收方
 * eventType=chat,  // 必填。“chat“上行消息、“chat_offline”离线消息，可以都选择
 * msg_id=912229168274475072,   // 消息的 ID
 * timestamp=1629959704993 // 环信接收到此消息的时间戳
 * }
 * <p>
 * 群聊撤回回调示例：messageCallBack afterSend 被撤回的消息id为recallId
 * {
 * chat_type=recall,
 * callId=1175210719239770#demo_912229234078910528,
 * security=58c66bcc0dfcfa7603f2e222a55ca0d4,
 * payload={
 * ext={},
 * ack_message_id=912229168274475072,
 * bodies=[]
 * },
 * host=msync@ebs-ali-beijing-msync202,
 * appkey=1175210719239770#demo,
 * from=xsh-test,
 * recall_id=912229168274475072,
 * to=157076474101761,
 * eventType=chat,
 * msg_id=912229234078910528,
 * timestamp=1629959719759
 * }
 *
 * @author xushaohua
 * @return 环信不关心回调结果，http返回200即可
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.im-consumer.rocketmq.topic.im-after-send-topic.new}", consumerGroup = "${health.im-consumer.rocketmq.consumer-group.im-consumer-after-send.new}")
public class AfterSendConsumer implements RocketMQListener<String> {

    @Autowired
    private ConsumerMqService consumerMqService;

    @Override
    public void onMessage(String message) {
        consumerMqService.afterSend(message);
    }
}