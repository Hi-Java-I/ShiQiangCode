package com.drstrong.health.common.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ProjectPatientInfoDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 患者ID
     */
    private Long ucPatientId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 绑定状态：0-待绑定 1-绑定中 2-绑定成功 3-未接诊
     */
    private Integer bindStatus;

    /**
     * 绑定类型：2-医生 101-医生团队的医生
     */
    private Integer bindType;

    /**
     * 医生团队名称 用于替换马甲
     */
    private String doctorTeamName;

    /**
     * 关联医生团队ID
     */
    private Long bindDoctorTeamId;

    /**
     * 推送抢单待办的医生IDs（完成+失效待办用）
     */
    private String competeDoctorIds;

    /**
     * 绑定医生ID
     */
    private Long bindDoctorId;

    /**
     * 绑定医生用户中心ID
     */
    private Long bindUcDoctorId;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 咨询时间
     */
    private Date pickTime;

    /**
     * 绑定时间
     */
    private Date bindTime;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 备注
     */
    private String remarks;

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

    /**
     * 是否删除（0：未删除，1：删除）
     */
    private Integer delFlag;
}
