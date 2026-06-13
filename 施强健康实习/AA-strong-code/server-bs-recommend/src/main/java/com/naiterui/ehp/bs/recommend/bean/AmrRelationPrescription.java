package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.ShareMedicationRecommendationTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 预病历-治疗方案关联表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-05-14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "amr_relation_prescription", autoResultMap = true)
public class AmrRelationPrescription implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 预病历ID
     */
    private Long advanceMedicalRecordId;

    /**
     * 治疗方案父编号
     */
    private String prescriptionSn;

    /**
     * 发送状态 0：未发送 1：已发送
     */
    private Integer sendState;

    /**
     * 认领状态 0：未认领 1：已认领
     */
    private Integer receiveState;

    /**
     * 是否通过短信发送，0不是，1是
     */
    private Integer sendMessage;

    /**
     * 用药建议分享类型
     *
     * @see ShareMedicationRecommendationTypeEnum
     */
    private Integer shareType;

    /**
     * 用药建议分享短信手机号
     */
    private String sharePhone;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生uc_id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者uc_id
     */
    private Long ucPatientId;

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
    private Integer delFlag;

}
