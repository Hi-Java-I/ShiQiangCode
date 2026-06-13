package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "activity_project_patient_group", autoResultMap = true)
public class ActivityProjectPatientGroupEntity implements Serializable {

    private static final long serialVersionUID = 202503141733523523L;

    /**
     * 主键
     */
    private Long id;
    /**
     * 关联活动项目ID
     */
    private Long projectId;
    /**
     * 项目编码
     */
    private String projectCode;
    /**
     * 关联机构ID
     */
    private Long orgId;
    /**
     * 关联组id
     */
    private Long activityGroupId;
    /**
     * 微信用户唯一标识
     */
    private String unionId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 入组规则等信息JSON 格式
     */
    private String detail;
    /**
     * 入组状态：0：正常 1：退出
     */
    private Integer patientGroupStatus;
    /**
     * 入组标签3-处方购买类型入组，4-补充诊疗记录入组
     */
    private Integer joinBusinessType;
    /**
     * 患者入组时间
     */
    private Date patientJoinTime;
    /**
     * 业务结算统计入组时间
     */
    private Date businessJoinTime;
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
    private Integer deleteFlag;
}
