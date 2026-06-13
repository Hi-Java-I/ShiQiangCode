package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("待办列表扩展VO类")
public class BacklogExtVO extends BacklogVO {

    @ApiModelProperty("处方类型（1 - 西药联合, 2 - 中药）")
    private Integer prescriptionType;

    @ApiModelProperty("联合处方编码")
    private String instanceSn;

    @ApiModelProperty("患者id")
    private Long patientId;
}
