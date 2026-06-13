package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 问卷关联医生表
 * </p>
 *
 * @author liping
 * @since 2023-07-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey_doctor")
public class DrSurveyDoctor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 问卷id
     */
    private Long surveyId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 疾病名称
     */
    private String illnessName;

    /**
     * 默认值类型0:全局 1:男性 2:女性 3:儿童
     */
    private Integer defaultType;

    /**
     * 默认值
     */
    private Integer defaultValue;

    /**
     * 是否为 仅首次问诊发送 0:仅首次问诊发送 1：每次问诊都发送
     */
    private Integer onlyFirstCure;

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
