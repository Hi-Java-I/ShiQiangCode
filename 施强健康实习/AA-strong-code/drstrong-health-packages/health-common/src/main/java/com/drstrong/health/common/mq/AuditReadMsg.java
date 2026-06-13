package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
/**
 * @author Gao Linhua
 * @date 2024/07/16
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AuditReadMsg extends BaseMessage{
    /**
     * 医助群ID
     */
    private String groupId;
    /**
     * IM消息ID，用于已读未读判断
     */
    private String msgId;

    /**
     * 群成员身份类型
     */
    private Integer identityType;
    /**
     * 若未读待发的话术2
     */
    private String imSendUnread;
    /**
     * 话术2在消息队列中停留的时间
     */
    private Long imSendUnreadTime;
    /**
     * 话术类型,1代表话术1,2代表话术2
     */
    private Integer type;
    /**
     * 医生ID
     */
    private Long doctorId;
    /**
     *医生姓名
     */
    private String doctorName;
}
