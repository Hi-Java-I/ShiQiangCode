package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;
@Data
public class ApplicationRecordDTO {
    @ApiModelProperty("页码")
    private int page = 1;
    @ApiModelProperty("每页记录数")
    private int num = 20;
    @ApiModelProperty("第一次分页的总记录数")
    private int offset = 0;
    @ApiModelProperty("父处方编号")
    private String parentSn;
    @ApiModelProperty("方笺流水编号 V2.5.0")
    private String serialNumber;
    private Set<Long> ucPatientIds;
    private Integer start;
    @ApiModelProperty("处方id")
    private Long instanceId;
    @ApiModelProperty("处方类型")
    private Integer recommendType;
}
