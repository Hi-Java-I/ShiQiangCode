package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author xieYueFeng
 * @Date 2022/08/19/9:59
 */
@Data
public class OrderFeedbackResult implements Serializable {

    private static final long serialVersionUID = -8597582431875604662L;
    /** 结果[OK成功，false 失败] */
    private String result;
    /** 失败错误码 */
    private String errorCode;
    /** 失败详细信息 */
    private String errorDescription;
    private OrderFeedbackBody body;

}

