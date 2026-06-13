package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author zxr
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CooperativeHospitalDoctorVo {

    @ApiModelProperty(value = "医院所属的科室id", dataType = "Long")
    private Integer departmentId;
    @ApiModelProperty(value = "医生所属科室的名称", dataType = "String")
    private String departmentName;
    @ApiModelProperty(value = "医生 id", dataType = "Long")
    private Long doctorId;
    @ApiModelProperty(value = "医生名称", dataType = "String")
    private String doctorName;
    @ApiModelProperty(value = "医院专业和专长", dataType = "String")
    private String expertise;
    @ApiModelProperty(value = "医生头像地址", dataType = "String")
    private String headUrl;
    @ApiModelProperty(value = "医院 id", dataType = "Long")
    private Integer hospitalId;
    @ApiModelProperty(value = "医院名称", dataType = "String")
    private String hospitalName;
    @ApiModelProperty(value = "职级id。0医师，1副主任医师，2主任医师，3主治医师，4主院医师", dataType = "Integer")
    private Integer titleId;
    @ApiModelProperty(value = "职级名")
    private String titleName;
    @ApiModelProperty(value = "医生手机号", dataType = "String")
    private String phone;
    @ApiModelProperty(value = "认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善", dataType = "Integer")
    private Integer status;
    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败", dataType = "Integer")
    private Integer recordStatus;
    @ApiModelProperty(value = "医生注册时间", dataType = "LocalDateTime")
    private LocalDateTime registerTime;
    @ApiModelProperty(value = "医生备案时间", dataType = "LocalDateTime")
    private LocalDateTime recordTime;
    @ApiModelProperty(value = "公众号 1是海南公众号   2是桐庐公众号")
    private Integer agencyId;
    @ApiModelProperty(value = "医生用户中心 id")
    private Long ucUserId;

    /**
     * 原始诊费
     */
    @ApiModelProperty(value = "原始诊费,单位(分)")
    private Integer originalCharge;



    /**
     * 问诊量
     */
    @ApiModelProperty(value = "问诊量", hidden = true)
    private Long consultations;

}
