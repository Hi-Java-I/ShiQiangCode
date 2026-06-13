package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 日程信息表
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ad_schedule_theme")
public class AdScheduleThemeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 日程主题名
     */
    private String scheduleThemeName;

    /**
     * 日程类型：0-手动新增日程，1-复诊提醒日程，2-预约单日程，3-签收工单日程
     */
    private Integer scheduleType;

    /**
     * 处方类型
     */
    private Integer prescriptionType;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 随访id
     */
    private Long followUpPlanId;

    /**
     * 用药结束时间
     */
    private Date medicationEndTime;

    /**
     * 销售用户中心id
     */
    private Long bdUcId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生名
     */
    private String doctorName;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者名
     */
    private String patientName;

    /**
     * 医患私聊群id
     */
    private String privateGroupId;

    /**
     * 日程时间，格式为yyyy-MM-dd HH:mm:ss
     */
    private Date scheduleTime;

    /**
     * 有效状态：0-有效，1-失效
     */
    private Integer scheduleEffective;

    /**
     * 删除标识：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;
}
