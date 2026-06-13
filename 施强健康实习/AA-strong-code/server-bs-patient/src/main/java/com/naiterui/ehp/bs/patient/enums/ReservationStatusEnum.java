/**
 * 
 */
package com.naiterui.ehp.bs.patient.enums;

/**
 * 预约状态
 * @author YongYang
 * @since 1.0.0
 */
public enum ReservationStatusEnum {

    WAIT_PAY (1),// 待支付
    WAIT_ADVISORY (2),// 待咨询
    FILISH (4),// 完成
    CANCEL (3);// 取消

    private Integer status;

    /**
     * 构造函数
     */
    ReservationStatusEnum(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return this.status;
    }

}
