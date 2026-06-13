package com.drstrong.health.im.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 环信群聊基本信息： ps: 由于各种原因，表结构维护了2份，分别在im和consumer服务，若要修改字段，切记两边都要修改！！！
 * @author: xushaohua
 * @date: 2021-8-19
 */
@Document(collection = "im_chat_record")
@Data
@Accessors(chain = true)
public class ChatRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * mongoId
     */
    private String _id;

    /**
     * 消息的 ID
     */
    @Field("msg_id")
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

    /**
     * 消息是否 已读
     */
    private ReadStatus readStatus;

    /**
     * 群成员快照ID
     */
    private String groupMemberSnapshotId;

    /**
     * 定向消息，可看到消息的用户
     */
    @Field("direct_users")
    private List<String> directUsers;

    /**
     * IM通用配置
     */
    @Field("im_general_config")
    private ImGeneralConfig imGeneralConfig;

    /**
     * 操作的用户信息
     */
    private List<MessageOperationUserInfo> operationUsers;

}
