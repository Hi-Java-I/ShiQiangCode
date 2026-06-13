package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 推荐处方信息
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_medication_recom_info")
@SourceTable(DrMedicationRecomInfo.class)
public class HaiNanCopyDrMedicationRecomInfo extends Model<HaiNanCopyDrMedicationRecomInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 推荐ID
     */
    private Long recommendId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 患者年龄
     */
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    private String patientAgeUnit;

    /**
     * 患者性别 0:女,1:男
     */
    private Integer patientGender;

    private String hospitalName;

    /**
     * 科室名
     */
    private String departmentName;

    /**
     * 备案医院ID
     */
    private Integer recordHospitalId;

    /**
     * 医生电子签名状态(-1:不需要签名 0:未签名,1:已签名(含部分签名成功),2:签名失败)
     */
    private Integer doctorSignStatus;

    /**
     * 医生电子签名时间
     */
    private Date doctorSignTime;

    /**
     * 药师姓名
     */
    private String pharmacistName;

    /**
     * 药师电子签名状态(0:未签名,1:已签名)
     */
    private Integer pharmacistSignStatus;

    /**
     * 药师电子签名时间
     */
    private Date pharmacistSignTime;

    /**
     * 处方审核状态 0:默认(不需要审核), 1:审核中, 2:审核通过, 3:审核不通过
     */
    private Integer checkingStatus;

    /**
     * 处方审核结果描述
     */
    private String checkingDesc;

    /**
     * 审核开关(0:关闭,1:自动审核,2:人工审核)
     */
    private Integer checkingConfig;

    /**
     * 自动审核延迟时间(秒)
     */
    private Integer checkingDelay;

    /**
     * 审核PIN码开关状态(0:关闭,1:开启)
     */
    private Integer checkingPinStatus;

    /**
     * 药师签名开关配置(0:关闭,1:开启)
     */
    private Integer pharmacistSignConfig;

    /**
     * 处方开具方式(0:签名开出 1:免签开出)
     */
    private Integer sendType;

    /**
     * B2C处方提示
     */
    private String tips;

    /**
     * 患者是否展示阳光化诊金费用(0:不展示,1:展示)
     */
    private Integer showPublicFee;

    /**
     * 咨询费金额(单位分)
     */
    private Integer consultFee;

    /**
     * 随访服务费金额(单位分)
     */
    private Integer visitFee;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 核对发药人
     */
    private String checkMedicationName;

    /**
     * 核对发药时间
     */
    private Date checkMedicationTime;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
