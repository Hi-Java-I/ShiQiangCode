package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@ApiModel("根据姓名匹配用户")
public class MatchUserByNameDTO {

    @ApiModelProperty("匹配的姓名")
    @NotEmpty(message = "匹配的姓名不能为空")
    private String matchName;

    @ApiModelProperty("匹配的用户类型 不传匹配所有")
    private List<Integer> accountType;

    @ApiModelProperty("是否模糊匹配：默认精确匹配  模糊匹配需要传true")
    private boolean fuzzyMatch;

}
