package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author wuheng
 */
@Data
@ApiModel("合作医院科室")
public class CooperationHospitalVO {

    @ApiModelProperty(value = "科室ID")
    private Long departmentId;

    @ApiModelProperty(value = "科室名称")
    private String departmentName;


}
