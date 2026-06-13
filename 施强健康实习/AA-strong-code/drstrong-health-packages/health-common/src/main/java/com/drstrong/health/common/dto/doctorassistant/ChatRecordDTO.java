package com.drstrong.health.common.dto.doctorassistant;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class ChatRecordDTO {

    private Long msgId;

    /**
     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
     */
    private Integer msgType;

    /**
     * 消息状态 0：正常  -1 撤回
     */
    private Integer msgStatus = 0;

    /**
     * chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调，默认全选
     */
    private String chat_type;

    /**
     * 消息的发送方
     */
    private String from;

    /**
     * 消息的接收方
     */
    private String to;

    /**
     * 环信接收到此消息的时间戳
     */
    private Long timestamp;

    /**
     * 环信接收到此消息的时间
     */
    private Date date;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 环信接收到此消息的时间
     */
    private Long timeInterval;

    /**
     * 撤回时间
     */
    private Long recallTimestamp;

    /**
     * 必填。“chat“上行消息、“chat_offline”离线消息，可以都选择
     */
    // private String eventType;

    /**
     * 消息内容，与通过REST API发送过来的一致 参考如下
     * https://docs-im.easemob.com/im/server/basics/chatrecord#%E8%81%8A%E5%A4%A9%E8%AE%B0%E5%BD%95%E6%95%B0%E6%8D%AE%E7%BB%93%E6%9E%84
     */
    private PayLoad payload;

    /**
     * 重试标识
     */
    private Integer retryFlag;

    static class PayLoad implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 发送人username
         */
        private String from;

        /**
         * 接收人的username或者接收group的ID
         */
        private String to;

        /**
         * 自定义扩展属性
         */
        private Map<String, Object> ext;

        private List<Map<String, Object>> bodies;
    }

}
