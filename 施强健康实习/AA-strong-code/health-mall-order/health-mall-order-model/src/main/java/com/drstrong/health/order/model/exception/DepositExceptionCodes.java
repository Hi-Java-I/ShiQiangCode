package com.drstrong.health.order.model.exception;

/**
 * 进销存异常
 */
public interface DepositExceptionCodes{

    /**
     * 进销存同步药品失败
     */
    String DEPOSIT_SEND_MEDICINE_LIST_FAIL = "进销存同步药品失败";
    /**
     * 进销存发处方失败
     */
    String DEPOSIT_SEND_MEDICINE_REQUEST_FAIL = "进销存发处方失败";
    /**
     * 进销存取消订单失败
     */
    String DEPOSIT_CANCEL_ORDER_REQUEST_FAIL = "进销存取消订单失败";

    /**
     * 三方药店发处方失败
     */
    String PHARMACY_SEND_MEDICINE_REQUEST_FAIL = "三方药店发处方失败";

}
