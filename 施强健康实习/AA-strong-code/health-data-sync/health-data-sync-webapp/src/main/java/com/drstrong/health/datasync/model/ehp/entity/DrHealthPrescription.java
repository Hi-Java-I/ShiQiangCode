package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_health_prescription")
public class DrHealthPrescription extends Model<DrHealthPrescription> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String serialNumber;

    private String recomName;

    private Long doctorId;

    private Long patientId;

    private String patientName;

    private Integer patientAge;

    private String patientAgeUnit;

    private Integer patientGender;

    private Long sessionId;

    private Long totalPrice;

    private Integer status;

    private Integer agencyId;

    private Long businessId;

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer productType;

}
