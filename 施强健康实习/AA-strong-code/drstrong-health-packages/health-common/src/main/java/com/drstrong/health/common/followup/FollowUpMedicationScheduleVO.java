package com.drstrong.health.common.followup;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName FollowUpMedicationScheduleVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/6/19 9:26
 */
@Data
public class FollowUpMedicationScheduleVO implements Serializable {
    private static final long serialVersionUID = 202406192136523523L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 处方类型：1-西药处方 2-中药处方 3-线下处方 4-医生随访（无处方）
     */
    private Integer prescriptionType;

    /**
     * 业务id，type=3为线下病历id  type=4为子随访ID
     */
    private String businessId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 有效状态：0-有效 1-无效
     */
    private Integer effectiveFlag;

    /**
     * 过期状态：0-未过期 1-过期
     */
    private Integer expiredFlag;

    /**
     * 用药开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;

    /**
     * 用药结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 处方创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recomCreatedAt;

    /**
     * 用药计划结束日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planEndDate;

    /**
     * 用药周期
     */
    private Integer medicationCycle;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记：0-正常未删除 1-已删除
     */
    private Boolean deleteFlag;

}
