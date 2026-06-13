package com.drstrong.health.common.request.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/8 17:27
 * @ClassName: DelCombinationRequest
 * @Description : 删除组合方Request类
 */
@Data
@ApiModel("删除组合方Request类")
public class DelCombinationRequest {

    @ApiModelProperty("组合方Ids")
    private List<Long> combinationIds;

    @ApiModelProperty(value = "操作人ucId", required = false)
    private Long operatorUcId;

    @ApiModelProperty(value = "操作人姓名", required = false)
    private String operatorUcName;
}
