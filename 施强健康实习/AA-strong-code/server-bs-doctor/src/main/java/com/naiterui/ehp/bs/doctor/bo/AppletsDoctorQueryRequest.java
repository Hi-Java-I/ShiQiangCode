package com.naiterui.ehp.bs.doctor.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 小程序，医生查询列表（分页）
 * @author zxr
 */
@Data
@ApiModel("小程序，医生查询列表（分页）入参")
public class AppletsDoctorQueryRequest {

    @ApiModelProperty(value = "患者 id", hidden = true)
    private Long patientId;

    @ApiModelProperty("职称 id")
    private Integer titleId;

    @ApiModelProperty("部门 id")
    private Integer departmentId;

    @ApiModelProperty("页面选择的部门 id,用于对结果进行筛选")
    private Long selectDepartmentId;

    @ApiModelProperty(value = "二级科室 id",hidden = true)
    private List<Integer> secondDepartmentList;

    @ApiModelProperty("医生名称 ")
    private String doctorName;

    @ApiModelProperty("医院 id")
    @NotNull(message = "医院ID不允许为空")
    private Integer hospitalId;

    @ApiModelProperty("排序方式 0-综合排序,1-诊费从高到低,2-诊费从低到高")
    @NotNull(message = "排序方式不允许为空")
    private Integer sortType;

    @ApiModelProperty(value = "医生id列表", hidden = true)
    private List<Long> doctorIdsList;

    @ApiModelProperty(value = "是否需要检查医生和用户的绑定关系,0-不需要,1-需要")
    private Integer checkDoctorBindFlag;

    @ApiModelProperty("查询的页码")
    private Integer pageNo = 1;

    @ApiModelProperty("查询的条数")
    private Integer pageSize = 10;

}
