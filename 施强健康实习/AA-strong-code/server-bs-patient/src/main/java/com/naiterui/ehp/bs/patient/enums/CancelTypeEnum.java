/**
 * 
 */
package com.naiterui.ehp.bs.patient.enums;

/**
 * 预约状态
 * @author YongYang
 * @since 1.0.0
 */
public enum CancelTypeEnum {

    PATIENT_BEFORE (1),// 患者支付前取
    DOCTOR (2),// 医生取消
    NON_PAY (3),// 未支付取消
    DOCTOR_NO_CONNECT_VIDEO (4), // 医生超时未发起
    PATIENT_NO_CONNECT_VIDEO (5), // 患者超时未接受
    PATIENT_AFTER (6), // 患者支付后取消
    INVALID_VIDEO (7); // 无效视频

    private Integer type;

    /**
     * 构造函数
     */
    CancelTypeEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return this.type;
    }

}
