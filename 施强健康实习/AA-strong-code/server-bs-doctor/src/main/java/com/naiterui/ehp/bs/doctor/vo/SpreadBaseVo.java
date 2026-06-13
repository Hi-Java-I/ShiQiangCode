package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Data
@ApiModel(description = "医生基本信息")
public class SpreadBaseVo implements Serializable {

    private static final long serialVersionUID = -5937824456510937674L;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String name;
    /**
     * 职称
     */
    @ApiModelProperty(value = "职称 ")
    private String title;
    /**
     * 科室
     */
    @ApiModelProperty(value = "科室 ")
    private String department;
    /**
     * 医院
     */
    @ApiModelProperty(value = "医院 ")
    private String hospital;
    /**
     * 医生图像
     */
    @ApiModelProperty(value = "医生图像 ")
    private String iconUrl;

    @ApiModelProperty(value = "认证状态(0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善)")
    private Integer status;

    @ApiModelProperty(value = "备案状态(0:未申请备案，1:备案审核中，2:备案成功，3:备案失败)")
    private Integer recordStatus;

    @ApiModelProperty(value = "擅长")
    private String expertise;

    /**
     * 注册时间
     */
    @ApiModelProperty(value = "注册时间(格式:yyyy-mm) ")
    private String registDate;

}
