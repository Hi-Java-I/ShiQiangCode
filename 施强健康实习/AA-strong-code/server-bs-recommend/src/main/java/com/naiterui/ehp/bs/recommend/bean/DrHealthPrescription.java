package com.naiterui.ehp.bs.recommend.bean;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_health_prescription")
public class DrHealthPrescription extends BaseEntity {

    @Column(name = "id")
    private Long id;

    /**
     * 辅助方流水号
     */
	@Column(name = "serial_number")
    private String serialNumber;
    /**
     * 辅助方名称
     */
	@Column(name = "recom_name")
    private String recomName;
    
    @Column(name = "doctor_id")
    private Long doctorId;
    
    @Column(name = "doctor_name")
    private String doctorName;
    
    @Column(name = "patient_id")
    private Long patientId;
    
    @Column(name = "patient_name")
    private String patientName;
    
    /** 患者年龄*/
    @Column(name = "patient_age")
    private Integer patientAge;
    
    /** 患者年龄单位*/
    @Column(name = "patient_age_unit")
    private String patientAgeUnit;
    
    /** 患者性别 0:女,1:男 */
    @Column(name = "patient_gender")
    private Integer patientGender;
    
    /**
     * 问诊会话ID
     */
    @Column(name = "session_id")
    private Long sessionId;
    /**
     * 辅助方总金额：以分为单位
     */
    @Column(name = "total_price")
    private Integer totalPrice;
    
    /**
     * 辅助方状态，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    @Column(name = "status")
    private Integer status;
    
    /**
     * 机构id，关联cms_record_agency表 1:海南 2：桐庐
     */
    @Column(name = "agency_id")
    private Integer agencyId;
    /**
     * 代表id
     */
    @Column(name = "business_id")
    private Long businessId;

    /**
     * 用户中心患者ID
     */
    @Column(name = "uc_patient_id")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    @Column(name = "patient_profile_id")
    private Long patientProfileId;

    /**
     * 用户中心医生id
     */
    @Column(name = "uc_doctor_id")
    private Long ucDoctorId;

    /**
     * 辅助方商品类型(0-自营;1-三方)
     */
    @Column(name = "product_type", columnDefinition = "tinyint")
    private Integer productType = 0;

    @Column(name = "expire_at")
    private Date expireAt;

    @Column(name = "invalid", columnDefinition = "tinyint")
    private Integer invalid = 0;

    @Column(name = "invalid_at")
    private Date invalidAt;
}
