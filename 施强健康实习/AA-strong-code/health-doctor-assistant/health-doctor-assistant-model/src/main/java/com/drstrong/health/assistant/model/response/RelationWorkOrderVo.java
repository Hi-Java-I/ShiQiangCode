package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/25 17:34
 */
@Data
public class RelationWorkOrderVo {

    @ApiModelProperty("工单id")
    private Long id;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String ucPatientName;
}
