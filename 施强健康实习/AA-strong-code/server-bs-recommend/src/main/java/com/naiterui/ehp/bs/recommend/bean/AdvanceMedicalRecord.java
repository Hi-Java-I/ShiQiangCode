package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 预病历表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-04-29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "advance_medical_record", autoResultMap = true)
public class AdvanceMedicalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * type = 1 or 2 ：陪诊记录ID
     * type = 3 or 4 ：默认为0
     */
    private Long accompanyPatientsRecordId;

    /**
     * type = 1 or 2 or 3 ；默认为0
     * type = 4 ：量表中心结果ID
     */
    private Long scaleResultId;

    /**
     * 类型1：西药联合，2：配方颗粒，3：用药建议，4：量表测评预病历
     */
    private Integer medicalRecordType;

    /**
     * 预病历开方参数
     */
    private String prescriptionParam;

    /**
     * 预病历埋点参数
     */
    private String actionEventContent;

    /**
     * 预病历状态 0：待确认 1：已确认 2:驳回
     */
    private Integer recordState;

    /**
     * 用药建议完善信息状态 0：未完善，1已完善
     */
    private Integer informationState;

    /**
     * 医生用户中心ID
     */
    @TableField("uc_doctor_id")
    private Long ucDoctorId;

    /**
     * 审核时间（通过、驳回）
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;

}
