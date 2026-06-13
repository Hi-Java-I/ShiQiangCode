package com.naiterui.ehp.bs.doctor.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author zxr
 */
@Data
@ApiModel("医院 id 或部门 id入参")
public class QueryDoctorBO implements Serializable {

    private static final long serialVersionUID = -3654785448412595481L;

    @ApiModelProperty("部门 id")
    private List<Integer> departmentIdList;

    @ApiModelProperty("科室 id ，可能为一级也可能为二级")
    private Integer departmentId;

    @ApiModelProperty("医院Id")
    @NotNull(message = "医院Id 不允许为空")
    private Integer hospitalId;
}