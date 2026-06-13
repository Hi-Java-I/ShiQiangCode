package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseMessage implements IMqMessage, Serializable {
    private String messageId;
    private String content;
    private String env;
    private String targetEnv;
    private Long ucUserId;
    private Long createTime;

    public BaseMessage() {
        this.messageId = UUID.randomUUID().toString();
        this.env = TraceUtil.getCurrentEnv();
        this.targetEnv = TraceUtil.getTargetEnv();
        this.createTime = System.currentTimeMillis();
        try {
            this.ucUserId = UserUtil.getUserId();
        } catch (Exception e) {
            this.ucUserId = 0L;
        }
    }

    @Override
    public String getSerialNumber() {
        return messageId;
    }
}