package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 处理私聊标记mq
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DealPrivateChatWorkOrderFlagMqMsg extends BaseMessage {

    /**
     * 身份类型
     */
    private Integer userType;

    /**
     * 健管用户中心id
     */
    private Long ucUserId;

    /**
     * 群聊类型
     */
    private Integer groupType;

    /**
     * 群id
     */
    private String groupId;

}