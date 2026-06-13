package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/14 14:30
 * @ClassName: SortRuleDTO
 * @Description : 排序规则DTO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("排序规则DTO类")
public class SortRuleDTO {

    @ApiModelProperty("排序字段")
    private String field;

    @ApiModelProperty("升序or倒叙（ASC | DESC）")
    private String order;
}
