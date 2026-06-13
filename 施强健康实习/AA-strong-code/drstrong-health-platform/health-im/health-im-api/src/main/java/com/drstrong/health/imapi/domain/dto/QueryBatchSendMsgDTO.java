package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author zzw
 * @desc 查询批量发送接口
 * @date 2024-05-16
 */
@Data
@Accessors(chain = true)
public class QueryBatchSendMsgDTO {

    @NotEmpty(message = "批次编号不能为空")
    private String requestSerialNum;

    /**
     * 发送状态
     */
    private Integer sendStatus;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 发送者环信id: emUserId
     */
    private String fromEmUserId;

    /**
     * 消息内容标识符
     */
    private String msgIdentifier;

    /**
     * 消息Id
     */
    private String msgId;


}
