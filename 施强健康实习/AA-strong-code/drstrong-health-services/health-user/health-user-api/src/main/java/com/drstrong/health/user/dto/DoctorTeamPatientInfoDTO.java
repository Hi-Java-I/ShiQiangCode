package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/14 15:27
 */
@Data
public class DoctorTeamPatientInfoDTO implements Serializable {

    private Long id;

    private List<Long> ids;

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
     * 绑定状态：0-待绑定 1-绑定中 2-绑定成功 3-未接诊
     */
    @ApiModelProperty(value = "绑定状态：0-待绑定 1-绑定中 2-绑定成功 3-未接诊")
    private Integer bindStatus;

    /**
     * 绑定类型：2-医生 101-医生团队的医生
     */
    @ApiModelProperty(value = "绑定类型：2-医生 101-医生团队的医生")
    private Integer bindType;

    /**
     * 问诊id
     */
    @ApiModelProperty(value = "问诊id")
    private Long consultId;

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
