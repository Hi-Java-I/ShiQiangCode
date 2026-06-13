package com.drstrong.health.datasync.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@ApiModel
public class InitPatientProfileSelfDTO {

    @ApiModelProperty("ucUserIds")
    private List<Long> ucUserIds;

    @ApiModelProperty("0-只查询 1-处理业务数据 2-处理saveOrUpdate")
//    @NotNull(message = "handleType不能为空")
    private Integer handleType = 0;

    @ApiModelProperty("最大的患者id")
    private Long maxPatientId;

    @ApiModelProperty("是否预加载 0-否 1-是")
    private Integer preloadFlag = 1;

    @ApiModelProperty("权限字段")
    @NotEmpty(message = "权限字段不能为空")
    private String permission;

    @ApiModelProperty("0-只查询不更新 1-更新数据")
    @NotNull(message = "更新标识不能为空")
    private Integer updateFlag;

    @ApiModelProperty("覆盖批量处理的size")
    private Integer patientProfileBatchSize;

}
