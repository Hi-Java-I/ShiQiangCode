package com.drstrong.health.im.domain.mongo;

import com.drstrong.health.imapi.domain.dto.BatchSendMsgDTO;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

/**
 * @description: 环信群聊基本信息
 * @author: xushaohua
 * @date: 2022-9-5
 */
@Document(collection = "im_batch_send_msg_record")
@Data
@Accessors(chain = true)
public class BatchSendMsgRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    /**
     * 销售每次请求的唯一标识：ucUserId_timestamp
     */
    private String requestSerialNum;

    /**
     * 发送者环信id: emUserId
     */
    private String fromEmUserId;

    /**
     * 发送对象：toGroupId
     */
    private String groupId;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 图片路径
     */
    // private String imgUrl;

    /**
     * 消息类型：msgType MsgTypeEnum.TXT 20001 文本  MsgTypeEnum.IMG 20002 图片
     */
    private Integer msgType;

    /**
     * 状态 0：待发送   1：发送成功  -1：发送失败
     */
    private Integer sendStatus;

    /**
     * 重试参数
     */
    private BatchSendMsgDTO params;

    /**
     * 消息内容标识符
     */
    private String msgIdentifier;

    /**
     * 消息Id
     */
    private String msgId;

    /**
     * 创建时间 时间戳
     */
    private long createAtTimestamp;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String changeAt;

    /**
     * 删除标识： 0 正常  1：被删除
     */
    private Integer flag;
}
