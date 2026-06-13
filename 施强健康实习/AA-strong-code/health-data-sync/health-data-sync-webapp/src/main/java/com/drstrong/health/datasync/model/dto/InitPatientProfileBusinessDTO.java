package com.drstrong.health.datasync.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel
public class InitPatientProfileBusinessDTO {

    @ApiModelProperty("要初始化的表名")
    private List<String> tableNames;

    @ApiModelProperty("覆盖批量处理的size")
    private Integer patientProfileBatchSize;

    @ApiModelProperty("是否多线程异步处理 0-否 1-是")
    @NotNull(message = "是否多线程异步处理 不能为空 0-否 1-是")
    private Integer synFlag;

}
