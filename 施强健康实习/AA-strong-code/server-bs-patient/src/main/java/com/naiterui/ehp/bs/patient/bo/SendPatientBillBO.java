package com.naiterui.ehp.bs.patient.bo;

import java.io.Serializable;
import java.util.Date;

/**
 * <pre>
 *     给患者微信端推送退费成功失败消息
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/20 下午2:52
 * @since 1.0.0
 */
public class SendPatientBillBO implements Serializable {
    private static final long serialVersionUID = -8511590631328142175L;
    /**
     * 是否退费成功
     */
    private Boolean success;
    /**
     * 会话id
     */
    private String sessionId;
    /**
     * 医生ID
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 患者ID
     */
    private Long patientId;
    /**
     * 患者open id
     */
    private String patientOpenId;
    /**
     * 订单金额(分)
     */
    private Integer price;
    /**
     * 订单时间
     */
    private Date orderDate;

    private SendPatientBillBO(Builder builder) {
        setSuccess(builder.success);
        setSessionId(builder.sessionId);
        setDoctorId(builder.doctorId);
        setDoctorName(builder.doctorName);
        setPatientId(builder.patientId);
        setPatientOpenId(builder.patientOpenId);
        setPrice(builder.price);
        setOrderDate(builder.orderDate);
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientOpenId() {
        return patientOpenId;
    }

    public void setPatientOpenId(String patientOpenId) {
        this.patientOpenId = patientOpenId;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public static final class Builder {
        private Boolean success;
        private String sessionId;
        private Long doctorId;
        private String doctorName;
        private Long patientId;
        private String patientOpenId;
        private Integer price;
        private Date orderDate;

        private Builder() {
        }

        public Builder success(Boolean success) {
            this.success = success;
            return this;
        }

        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public Builder doctorId(Long doctorId) {
            this.doctorId = doctorId;
            return this;
        }

        public Builder doctorName(String doctorName) {
            this.doctorName = doctorName;
            return this;
        }

        public Builder patientId(Long patientId) {
            this.patientId = patientId;
            return this;
        }

        public Builder patientOpenId(String patientOpenId) {
            this.patientOpenId = patientOpenId;
            return this;
        }

        public Builder price(Integer price) {
            this.price = price;
            return this;
        }

        public Builder orderDate(Date orderDate) {
            this.orderDate = orderDate;
            return this;
        }

        public SendPatientBillBO build() {
            return new SendPatientBillBO(this);
        }
    }

    @Override
    public String toString() {
        return "SendPatientBillBO{" +
                "success=" + success +
                ", sessionId='" + sessionId + '\'' +
                ", doctorId=" + doctorId +
                ", doctorName='" + doctorName + '\'' +
                ", patientId=" + patientId +
                ", patientOpenId='" + patientOpenId + '\'' +
                ", price=" + price +
                ", orderDate=" + orderDate +
                '}';
    }
}
