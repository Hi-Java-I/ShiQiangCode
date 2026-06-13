package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2025/5/15 09:47
 */
@Data
public class DoctorTeamPatientInfoVO {

    private Long id;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;

    /**
     * 项目ID
     */
    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    /**
     * activity_project_scale_record 表的id 里面有量表填写状态字段
     */
    @ApiModelProperty(value = "量表记录ID")
    private Long scaleRecordId;

    /**
     * 医生团队名称 用于替换马甲
     */
    @ApiModelProperty(value = "医生团队名称")
    private String doctorTeamName;

    /**
     * 关联医生团队ID
     */
    @ApiModelProperty(value = "关联医生团队ID")
    private Long bindDoctorTeamId;

    /**
     * 推送抢单待办的医生IDs（完成+失效待办用）
     */
    @ApiModelProperty(value = "推送抢单待办的医生IDs")
    private String competeDoctorIds;

    /**
     * 绑定医生ID
     */
    @ApiModelProperty(value = "绑定医生ID")
    private Long bindDoctorId;

    /**
     * 绑定医生ID
     */
    @ApiModelProperty(value = "绑定医生用户中心ID")
    private Long bindUcDoctorId;

    /**
     * 失效标识 0-正常  1-未接诊失效
     */
    @ApiModelProperty(value = "失效标识")
    private Integer invalidFlag;

    /**
     * 咨询时间
     */
    @ApiModelProperty(value = "咨询时间")
    private Date pickTime;

    /**
     * 绑定时间
     */
    @ApiModelProperty(value = "绑定时间")
    private Date bindTime;

    /**
     * 版本号
     */
    @ApiModelProperty(value = "版本号")
    private Integer version;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

}
