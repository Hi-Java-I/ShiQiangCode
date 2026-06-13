package com.drstrong.health.order.model.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 物流跟踪信息
 * @author: Mars
 * @date: 2021/12/29 10:29
 */
@Accessors(chain = true)
@Data
public class LogisticsInfoBO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 快递单号
     */
    private String deliveryId;

    /**
     * 物流状态 0：暂时没有物流状态 ，1：物流公司收取快递 ，2：运输中，3：签收，4：拒收
     */
    private Integer status;

    /**
     * 物流信息
     */
    private List<LogisticsTraceLogBO> traceLogs;

    /**
     * 操作人用户id
     */
    private Long operateUserId;
}
