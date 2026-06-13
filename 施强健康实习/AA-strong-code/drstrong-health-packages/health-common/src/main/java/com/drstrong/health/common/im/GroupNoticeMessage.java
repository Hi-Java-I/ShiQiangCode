package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 群通知消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupNoticeMessage implements ImMessage {

    /**
     * 事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群
     */
    private Integer eventType;

    /**
     * 发起人类型，0患者，1医生，6医助
     */
    private Integer creatorType;

    /**
     * 发起人
     */
    private String creator;

    /**
     * 被处理人类型，0患者，1医生，6医助
     */
    private Integer targetType;
    /**
     * 被处理人
     */
    private String target;

    /**
     * 内容
     */
    private String content;

    /**
     * 扩展1
     */
    private String extension1;

    /**
     * 扩展2
     */
    private String extension2;

}
