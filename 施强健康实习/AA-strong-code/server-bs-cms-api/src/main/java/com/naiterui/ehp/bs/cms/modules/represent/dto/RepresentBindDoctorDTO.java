package com.naiterui.ehp.bs.cms.modules.represent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description:
 */
@Data
public class RepresentBindDoctorDTO {

    //ERP系统员工离职状态
    public static final int REPRESENT_LEAVE = 99;

    @ApiModelProperty(value = "员工姓名")
    private String userName;

    @ApiModelProperty(value = "账户状态 0:正常，1:离职")
    private Integer accountStatus;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生手机号")
    private String doctorPhone;

    @ApiModelProperty(value = "医生茴茴Id")
    private String doctorId;

    @ApiModelProperty(value = "销售代表Id")
    private Long businessId;

    @ApiModelProperty(value = "线下执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "医生注册时间")
    private String createdAt;

}
