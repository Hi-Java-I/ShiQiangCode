package com.drstrong.health.common.dto.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Accessors(chain = true)
@Data
public class DrOutpatientInfoListDTO {

    @ApiModelProperty("坐诊机构ID")
    private Long drOutpatientInfoId;

    @ApiModelProperty("医院ID")
    private Long hospitalId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("医生ids")
    private List<Long> doctorIds;

    @ApiModelProperty("查询数量限制")
    private Integer limit = 1000;

}