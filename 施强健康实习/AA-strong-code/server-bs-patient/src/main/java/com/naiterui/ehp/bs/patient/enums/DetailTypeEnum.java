/**
 * 
 */
package com.naiterui.ehp.bs.patient.enums;

/**
 * 预约状态
 * @author YongYang
 * @since 1.0.0
 */
public enum DetailTypeEnum {
    WAIT_PAY (1),// 待付款
    WAIT_ADVISORY (2),// 待咨询
    PATIENT_CANCEL (3),// 患者取消
    DOCTOR_CANCEL (4),// 医生取消
    NO_PAY_CANCEL (5),// 未支付取消
    DOCTOR_NO_CONNECT_VIDEO_CANCEL (6), // 医生超时未发起
    PATIENT_NO_CONNECT_VIDEO_CANCEL (7), // 患者超时未接通
    FILISH (8);// 完成

    private Integer type;

    /**
     * 构造函数
     */
    DetailTypeEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return this.type;
    }

}
