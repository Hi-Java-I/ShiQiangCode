package com.drstrong.health.common.request.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/10 14:34
 * @ClassName: UpdateUseStateCombinationRequest
 * @Description : 修改组合方状态Request
 */
@Data
@ApiModel("修改组合方状态Request")
public class UpdateUseStateCombinationRequest {

    @ApiModelProperty("组合方Ids")
    private List<Long> combinationIds;

    @ApiModelProperty("使用状态, 0不使用，1使用")
    private Integer useState;

    @ApiModelProperty(value = "操作人ucId", required = false)
    private Long operatorUcId;

    @ApiModelProperty(value = "操作人姓名", required = false)
    private String operatorUcName;
}
