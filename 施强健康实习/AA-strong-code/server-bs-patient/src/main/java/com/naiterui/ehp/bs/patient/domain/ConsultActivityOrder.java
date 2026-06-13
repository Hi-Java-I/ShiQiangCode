package com.naiterui.ehp.bs.patient.domain;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

/**
 * <pre>
 * 活动咨询订单
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/16 下午3:23
 * @since 1.0.0
 */
@SuppressWarnings({ "unused", "WeakerAccess" })
@Entity
@Table(name = "consult_activity_order")
public class ConsultActivityOrder implements java.io.Serializable {
    /**
     * 订单状态 待支付
     */
    public static final int WAIT_PAY = 1;
    /**
     * 订单状态 支付成功
     */
    public static final int PAY_SUCCESS = 2;
    /**
     * 订单状态 支付失败
     */
    public static final int PAY_FAIL = 3;

    /**
     * 订单状态 退款
     */
    public static final int REFUND = 4;

    private static final long serialVersionUID = -3327849023236785617L;
    /**
     * The Id.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /**
     * 业务订单号
     */
    @Column(name = "order_sn", nullable = false)
    private String orderSn;
    /**
     * 医生ID
     */
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    /**
     * 患者id
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 支付金额(单位为分)
     */
    @Column(name = "price", nullable = false)
    private Integer price;
    /**
     * 积分
     */
    @Column(name = "point", nullable = false)
    private Integer point;

    /**
     * 订单状态
     * 1：待支付
     * 2：已支付
     * 3：支付失败
     * 4：系统已退款
     * 默认1
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /**
     * 会话id(mysql)
     */
    @Column(name = "consult_session_id")
    private Long consultSessionId;

    /**
     * 会话id(mongo)
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    @Version
    @Column(name = "version")
    private Integer version;

    @Column(name = "activity_message_id")
    private Long activityMessageId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getPoint() {
        return point;
    }

    public void setPoint(Integer point) {
        this.point = point;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getConsultSessionId() {
        return consultSessionId;
    }

    public void setConsultSessionId(Long consultSessionId) {
        this.consultSessionId = consultSessionId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Long getActivityMessageId() {
        return activityMessageId;
    }

    public void setActivityMessageId(Long activityMessageId) {
        this.activityMessageId = activityMessageId;
    }

    @Override
    public String toString() {
        return "PatientConsultActivityOrder{" + "id=" + id + ", orderSn='" + orderSn + '\'' + ", doctorId=" + doctorId + ", patientId=" + patientId
                + ", price=" + price + ", point=" + point + ", status=" + status + ", consultSessionId=" + consultSessionId + ", sessionId="
                + sessionId + ", createdAt=" + createdAt + ", createdBy='" + createdBy + '\'' + ", changedBy='" + changedBy + '\'' + ", changedAt="
                + changedAt + '}';
    }
}
