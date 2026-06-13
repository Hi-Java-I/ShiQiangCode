package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Accessors(chain = true)
@Data
public class GroupLastLimitChatRecordDTO implements Serializable {

    private static final long serialVersionUID = -4103763617300641196L;

    /**
     * 消息的接收方groupId
     */
    private String groupId;

    /**
     * 消息ID，如果该字段不为null，则筛选该消息以前的最近几条消息；如果该字段为null，则筛选最近几条消息；
     */
    private Long msgId;

    /**
     * 业务消息类型list，具体见 MsgTypeEnum 枚举类 code
     */
    private List<Integer> msgTypeList;

    /**
     * 消息条数
     */
    private Integer limit;


}
