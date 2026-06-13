package com.drstrong.health.producer.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.producer.mq.MqMsg;
import com.drstrong.health.producer.mq.RocketMqSupport;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @description: 消息回调接收
 * @author: xushaohua
 * @date: 2021-8-17
 */
@RequestMapping("/msg-producer/message-callback")
@RestController
@PropertySource(value = "classpath:config/${spring.profiles.active}/config.properties", encoding = "UTF-8")
public class ImCallBackController {

    private static final Logger log = LoggerFactory.getLogger(ImCallBackController.class);

    /**
     * 后置回调secret
     */
    @Value("${after.send.secret}")
    private String afterSendSecret;

    /**
     * im topic
     */
    @Value("${im.after.send.topic.new}")
    private String imAfterSendTopic;

    @Autowired
    private RocketMqSupport rocketMqSupport;

    /**
     * 测试ping
     *
     * @return
     */
    @GetMapping("/ping")
    public String ping() {
        log.info("ping success");
        return "ping success";
    }
    
    /**
     * 消息发送后回调
     * 消息撤回处理
     * 保存聊天记录
     * 图片视频文件的处理  七牛云
     * 微信公众号 通知
     *
     * 群聊聊天消息回调示例：messageCallBack afterSend
     * 参考文档：https://docs-im.easemob.com/im/extensions/value/rtmsgcallback
     * {
     * chat_type=groupchat, // “chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调，默认全选
     * callId=1175210719239770#demo_912229168274475072, // 每个回调的ID都不一样
     * security=c6c4117cfc0f76afa34e98c6926b728e,
     * // 签名。格式如下: MD5（callId+密钥+timestamp） 环信MD5使用的是:org.apache.commons.codec.digest.DigestUtils#md5Hex
     * payload={    // 消息内容，与通过REST API发送过来的一致
     *          ext={},
     *          bodies=[{msg=嗯哼？, type=txt}]
     *          },  // 其他类型返回格式参考 Payload.java
     * group_id=157076474101761,    // 群聊时才有此参数，回调消息所在的群组
     * host=msync@ebs-ali-beijing-msync42,
     * appkey=1175210719239770#demo,
     * from=xsh-test,       // 消息的发送方
     * to=157076474101761,  // 消息的接收方
     * eventType=chat,  // 必填。“chat“上行消息、“chat_offline”离线消息，可以都选择
     * msg_id=912229168274475072,   // 消息的 ID
     * timestamp=1629959704993 // 环信接收到此消息的时间戳
     * }
     *
     * 群聊撤回回调示例：messageCallBack afterSend 被撤回的消息id为recallId
     * {
     * chat_type=recall,
     * callId=1175210719239770#demo_912229234078910528,
     * security=58c66bcc0dfcfa7603f2e222a55ca0d4,
     * payload={
     *          ext={},
     *          ack_message_id=912229168274475072,
     *          bodies=[]
     *          },
     * host=msync@ebs-ali-beijing-msync202,
     * appkey=1175210719239770#demo,
     * from=xsh-test,
     * recall_id=912229168274475072,
     * to=157076474101761,
     * eventType=chat,
     * msg_id=912229234078910528,
     * timestamp=1629959719759
     * }
     * @param map
     * @return 环信不关心回调结果，http返回200即可
     */
    @PostMapping("/after-send")
    public String afterSend(@RequestBody Map<String, Object> map) {
        log.info("messageCallBack afterSend request: {}", map);
        // 数据来源安全性校验
        if (!securityCheck(map.getOrDefault("callId", "") + afterSendSecret
                        + map.getOrDefault("timestamp", "")
                , map.getOrDefault("security", "").toString())) {
            return "auth check fail";
        }

        // 发送mq
        MqMsg mqMsg = new MqMsg();
        mqMsg.setTopic(imAfterSendTopic);
        mqMsg.setContent(JSON.toJSONString(map));
        rocketMqSupport.send(mqMsg);
        return "finish";
    }

    @PostMapping("/after-send/retry")
    public String afterSendRetry(@RequestBody Map<String, Object> map) {
        // 加上重试标识：retryFlag
        map.put("retryFlag", 1);
        log.info("retryMsgCallback afterSendRetry flag request:{}", map);
        return this.afterSend(map);
    }

    public static boolean securityCheck(String sign, String security) {
        // MD5（callId+回调密钥+timestamp）  异常情况记录错误日志
        String md5String = DigestUtils.md5Hex(sign);
        boolean flag = security.equals(md5String);
        if (!flag) {
            log.error("security check failed, security={}, md5String={}", security, md5String);
        }
        return flag;
    }
}
