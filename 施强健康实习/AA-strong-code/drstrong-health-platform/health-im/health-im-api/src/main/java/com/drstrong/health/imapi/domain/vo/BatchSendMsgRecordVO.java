package com.drstrong.health.imapi.domain.vo;

import lombok.Data;


@Data
public class BatchSendMsgRecordVO {

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 消息内容唯一编码
     */
    private String msgIdentifier;

    /**
     * 发送状态：0-发送中，1-已完成
     */
    private Integer sendStatus;

    /**
     * 群发内容
     */
    private String msgContent;

    /**
     * 请求唯一标识
     */
    private String requestSerialNum;

    /**
     * 消息类型
     */
    private Integer msgType;

    /**
     * 环信消息id
     */
    private String msgId;

}
