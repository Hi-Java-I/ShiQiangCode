package com.drstrong.health.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScaleInfoParamDTO implements Serializable {
    private static final long serialVersionUID = 3214122169347343202L;

    @ApiModelProperty(value = "阶段 1阶段 2 阶段 3阶段")
    private Integer phase;
    @ApiModelProperty(value = "认证状态 0：未认证；1：已认证")
    private Integer status;
    @ApiModelProperty(value = "患者姓名")
    private String userName;
    @ApiModelProperty(value = "年龄")
    private Integer useAge;
    @ApiModelProperty(value = "性别  0：女 1：男  2：未知")
    private Integer sex;
    @ApiModelProperty(value = "受教育程度")
    private String educational;
    @ApiModelProperty(value = "病程时间")
    private Integer medicalHistory;
    @ApiModelProperty(value = "是否存在压力")
    private Integer contradiction;
    @ApiModelProperty(value = "是否容易入睡")
    private Integer fallingAsleep;

}
