/**
 *
 */
package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 医生VO
 */
@Data
@ApiModel(value = "DoctorVO", description = "医生信息")
public class DoctorVO implements java.io.Serializable {


    private static final long serialVersionUID = 2227655432364636113L;


    /**
     * 职称
     */
    @ApiModelProperty(value = "医生职称")
    private String title;

    /**
     * 职称id：<code>titleId</code>
     */
    @ApiModelProperty(value = "医生职称id")
    private Integer titleId;

    /**
     * 科室
     */
    @ApiModelProperty(value = "医生科室")
    private String department;

    /**
     * 科室id：<code>departmentId</code>
     */
    @ApiModelProperty(value = "医生科室ID")
    private Integer departmentId;

    /**
     * 医院
     */
    @ApiModelProperty(value = "医院")
    private String hospital;

    /**
     * 医院id：<code>hospitalId</code>
     */
    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    /**
     * 字段或域定义：<code>cityId</code>
     */
    @ApiModelProperty(value = "城市id")
    private Integer cityId;

    /**
     * 简介
     */
    @ApiModelProperty(value = "医生简介")
    private String introduction;

    /**
     * 专长
     */
    @ApiModelProperty(value = "医生专长")
    private String expertise;

}
