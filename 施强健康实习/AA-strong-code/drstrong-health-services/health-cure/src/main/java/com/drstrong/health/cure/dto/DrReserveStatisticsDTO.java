package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DrReserveStatisticsDTO {

    @ApiModelProperty("医生复诊预约统计ID")
    private Long drReserveStatisticsId;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("分页页码，从1开始")
    private Integer pageNo = 1;

    @ApiModelProperty("分页大小，默认每页10条记录")
    private Integer pageSize = 10;

}
