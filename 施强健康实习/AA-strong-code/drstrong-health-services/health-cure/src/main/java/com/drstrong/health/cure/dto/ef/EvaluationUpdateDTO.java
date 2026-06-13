package com.drstrong.health.cure.dto.ef;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zws
 * 审核评价
 */
@Data
@Valid
@ApiModel
public class EvaluationUpdateDTO {

    @ApiModelProperty(value = "待更新的评价id集合")
    @NotEmpty
    private List<Long> evaluationIdList;

    @ApiModelProperty(value = "审核状态 0 待审核 1 审核 通过 2 审核不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty(value = "操作人id")
    private Long operatorId;

}
