package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableId;

import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 医生服务记录
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_service_record")
public class ServiceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 服务类型，1-线下预约 2-复诊复购 3-患者关怀
     */
    private Integer serviceType;

    /**
     * 跟进状态，1-有效跟进
     */
    private Integer followUpStatus;

    /**
     * 推送日期
     */
    private LocalDate pushDate;

    /**
     * 服务日期
     */
    private LocalDate serviceDate;

    /**
     * 统计日期:月 2021-07-01
     */
    private LocalDate statisticsDate;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 1-删除,0-正常
     */
    private Boolean delFlag;

    /**
     * 乐观锁
     */
    private Integer version;

}
