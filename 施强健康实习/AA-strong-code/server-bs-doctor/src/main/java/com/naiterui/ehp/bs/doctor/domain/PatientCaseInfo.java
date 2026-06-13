package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 患者病历信息表
 *
 * @Author: zsy
 * @Date: 2025/5/19 10:37
 */
@Data
@TableName("patient_case_info")
@ApiModel(value = "PatientCaseInfo", description = "患者病历信息表")
public class PatientCaseInfo implements Serializable {

    /**
     *  主键ID
     */
    private Long id;

    /**
     *  医生ID
     */
    private Long doctorId;

    /**
     *  医生用户ID
     */
    private Long ucDoctorId;

    /**
     *  病例已读状态 0-未读 1-已读
     */
    private Integer readStatus;

    /**
     *  医生团队ID
     */
    private Long doctorTeamId;

    /**
     *  成员id
     */
    private Long teamMemberUcId;

    /**
     *  成员角色
     */
    private Integer teamMemberRole;

    /**
     *  患者ID
     */
    private Long ucPatientId;

    /**
     *  年龄
     */
    private Integer patientAge;

    /**
     *  小结内容
     */
    private String summary;

    /**
     *  聊天记录ids
     */
    private String imMsgId;

    /**
     *  版本号
     */
    private Integer version;

    /**
     *  备注
     */
    private String remarks;

    /**
     *  问诊id
     */
    private Long consultId;

    /**
     *  治疗方案ids
     */
    private String recomIds;

    /**
     *  指导意见
     */
    private String guidanceAdvice;

    /**
     * 审核时间
     */
    private Date reviewTime;

    /**
     * 审核人
     */
    private Long reviewerUcUserId;

    /**
     *  创建人
     */
    private Long createdBy;

    /**
     *  创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     *  修改人
     */
    private Long changedBy;

    /**
     *  修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     *  是否删除（0：未删除，1：删除）
     */
    @TableLogic
    private Integer delFlag;
}
