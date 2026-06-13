package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author wuheng
 */
@Data
@ApiModel("合作医院医生")
public class CooperationDoctorlVO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;


}
