package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.assistant.enums.CycleStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 全病程周期
 *
 * @author liuqiuyi
 * @date 2024/11/12 15:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@Builder
@TableName("disease_course_cycle")
public class DiseaseCourseCycleEntity implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * BD的Id
     */
    private Long bdId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 全病程周期状态：0-进行中，1-已结束
     *
     * @see CycleStatusEnum
     */
    private Integer cycleStatus;

    /**
     * 周期开始时间
     */
    private Date cycleStartTime;

    /**
     * 周期结束时间
     */
    private Date cycleEndTime;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;
}
