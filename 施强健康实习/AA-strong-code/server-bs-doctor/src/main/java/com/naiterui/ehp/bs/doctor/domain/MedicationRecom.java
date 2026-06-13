package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description MedicationRecom
 * @since 2024/1/10
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_medication_recom")
public class MedicationRecom implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long doctorId;

    private Long patientId;

    private String orderId;

    private Long sessionId;

    private Integer orderAmount;

    private Integer status;

    private Date createdAt;

    private Date changedAt;

    private String extId;

    private Integer type;

    private Long requireId;

    private Date expireAt;

    private String diagnosis;

    private String serialNumber;

    private String mainComplaint;

    private Integer forceRecom;

    private Byte visiable;

    private Date lastRequireAt;

    private Integer collectStatus;

    private Long originRecom;

    private Integer dataSource;

    private Integer safeStatus;

    private Integer invalid;

    private Date invalidAt;

    private Integer recomType;

    private Integer dosageType;

    private String medicineDetail;

    private String summation;

    private String usageDosage;

    private String advice;

    private String pharmacyRemark;

    private Integer consultReminder;

    private String taboo;

    private Integer postsNum;

    private Long prescriptionAmount;

    private Integer agencyId;

    private Long businessId;

    private String recomName;

    private Integer recomSource;

    private Long prescriptionId;

    private Byte refundStatus;

    private Long refundAmount;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer prescriptionSource;

    private Integer isModify;

    private Date planEndDate;

    private String remark;
}
