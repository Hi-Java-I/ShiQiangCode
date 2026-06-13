package com.drstrong.health.common.vo.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TrendsVO {

    @ApiModelProperty("统计时间")
    private String statDate;

    @ApiModelProperty("统计数量")
    private Integer cnt;
}