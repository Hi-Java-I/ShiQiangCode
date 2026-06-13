package com.naiterui.ehp.bs.emr.entity.mongo;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 患者线上诊室病历
 *
 * @author lichaopi
 * @since 1.0.0
 */
@SuppressWarnings("unused")
public class PtConsultRoomRecord extends BaseMedicalRecordConsultRoom {
    /**
     * 已编辑
     */
    public static final int CUSTOMERSERVICE_FLAG_YES = 1;
    /**
     * 未编辑
     */
    public static final int CUSTOMERSERVICE_FLAG_NO = 2;
    /**
     * 已发送
     */
    public static final int SEND_FLAG_YES = 1;
    /**
     * 未发送
     */
    public static final int SEND_FLAG_NO = 2;
    private static final long serialVersionUID = 2357416954975478041L;

    /**
     * 客服是否编辑过，1编辑过,2或空:未编辑
     */
    private Integer customerServiceFlag;
    /**
     * 病历是否发送给医生,1:已发送,2或空:未发送
     */
    private Integer sendFlag;

    public Integer getCustomerServiceFlag() {
        return this.customerServiceFlag;
    }

    public void setCustomerServiceFlag(Integer customerServiceFlag) {
        this.customerServiceFlag = customerServiceFlag;
    }

    public Integer getSendFlag() {
        return this.sendFlag;
    }

    public void setSendFlag(Integer sendFlag) {
        this.sendFlag = sendFlag;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
