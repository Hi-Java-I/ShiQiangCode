package com.drstrong.health.common.mq;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalProcessMqMsg extends BaseMessage {

    /**
     * 业务 流程id
     */
    private Long businessId;

    /**
     * 是否成功
     */
    private Integer successFlag;

    /**
     * 消息内容
     */
    private String msgContent;
}
