package com.drstrong.health.common.mq.wechat;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 17:01
 */
@Data
public class WechatTextMessage extends BaseMessage {
    private Integer agencyId;

    private Long ucPatientId;

    private Long ucDoctorId;

    /**
     * 关联业务id
     * 复诊预约单医嘱提醒时，业务id为复诊预约单id
     */
    private Long businessId;

    /**
     * 业务时间
     * 复诊预约单医嘱提醒时，业务时间为预约单状态改变时间
     */
    private Date businessTime;

    private TextMessageDTO message;
}
