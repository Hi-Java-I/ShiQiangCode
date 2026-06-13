package com.naiterui.ehp.bs.cms.modules.template.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/20 19:40
 */
@Data
public class LabelDoctorBO {
    @ApiModelProperty(value = "账户状态 0:正常，1:非正常")
    private Integer accountStatus;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生手机号")
    private String doctorPhone;

    private Integer status;

    private Integer recordStatus;

    private Integer isCancel;

    @ApiModelProperty(value = "医生茴茴Id")
    private Long doctorId;

    @ApiModelProperty(value = "线下执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "医生注册时间")
    private String createdAt;
}
