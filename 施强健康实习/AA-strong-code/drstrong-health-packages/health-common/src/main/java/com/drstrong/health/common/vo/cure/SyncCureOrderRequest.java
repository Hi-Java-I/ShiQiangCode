package com.drstrong.health.common.vo.cure;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.PayNotifyBusinessMsg;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/5 16:03
 */
@Data
public class SyncCureOrderRequest extends BaseMessage implements Serializable {
    private Long consultId;

    private Integer free;

    private Date settlementTime;

    private String orderNo;

    private Integer shouldPayAmount;

    private Integer discountAmount = 0;

    private Integer payStatus;

    private Integer payWay;

    private Integer orderType = 0;

    private PayNotifyBusinessMsg payNotifyBusinessMsg;

    private Long ucUserId;
}
