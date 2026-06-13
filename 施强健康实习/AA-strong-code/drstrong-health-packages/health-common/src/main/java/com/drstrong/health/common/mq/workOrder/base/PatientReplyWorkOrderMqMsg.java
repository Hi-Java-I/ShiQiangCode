package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title PatientReplyWorkOrderMqMsg
 * @description
 * @create 2023/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PatientReplyWorkOrderMqMsg extends BaseMessage {

    /**
     * 患者回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date replyTime;

    /**
     * 工单id
     */
    private String groupId;

    /**
     * 群聊类型：0-三方群，2-私聊群
     */
    private Integer groupType;

}
