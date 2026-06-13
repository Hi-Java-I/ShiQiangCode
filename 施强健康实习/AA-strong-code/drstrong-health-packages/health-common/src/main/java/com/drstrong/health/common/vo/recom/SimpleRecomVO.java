package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "处方VO")
public class SimpleRecomVO {
    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "开方时间")
    @JsonFormat(pattern= "yyyy/MM/dd",timezone = "GMT+8")
    private Date createdAt;
}
