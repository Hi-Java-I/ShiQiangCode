package com.drstrong.health.user.vo.scale;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/10/13 17:10
 * @ClassName: ScaleCenterSendVO
 * @Description : 量表中心发送记录VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterSendVO {

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    /**
     * 表单版本号，表单填写的时候支持使用版本号
     */
    @ApiModelProperty("量表中心版本号")
    private Integer scaleCenterVersion;

    @ApiModelProperty("发送人角色ID")
    private Integer sendUserType;

    @ApiModelProperty("发送人用户中心ID")
    private Long sendUserId;

    @ApiModelProperty("接收人角色ID")
    private Integer receiveUserType;

    @ApiModelProperty("接收人用户中心ID")
    private Long receiveUserId;

    @ApiModelProperty("发送时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医助随访计划Id：随访子计划ID")
    private Long adPlanId;
}
