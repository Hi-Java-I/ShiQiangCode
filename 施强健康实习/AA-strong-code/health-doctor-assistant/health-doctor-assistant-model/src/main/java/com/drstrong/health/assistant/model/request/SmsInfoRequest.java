package com.drstrong.health.assistant.model.request;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/30 10:13
 * @Description:
 */
@Data
public class SmsInfoRequest implements Serializable {

    /**
     * 发送人ucId
     */
    private Long sendPersonId;

    /**
     * 接收人UCid
     */
    private List<Long> receivePersonIds;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;
}
