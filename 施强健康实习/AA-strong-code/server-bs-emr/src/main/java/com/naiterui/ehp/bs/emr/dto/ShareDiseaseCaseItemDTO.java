package com.naiterui.ehp.bs.emr.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2023/3/23 14:56
 */
@Data
@ApiModel("ShareDiseaseCaseItemDTO")
public class ShareDiseaseCaseItemDTO {
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "病例明细项类型：1线上病例、2线下病例、3中药处方、4西药处方、5线下处方、6健康辅助方、7随访量表、8检查表单、9沟通小结")
    @NotNull(message = "病例明细项类型不能为空")
    private Integer itemType;

    @ApiModelProperty(value = "病例明细项id")
    @NotBlank(message = "病例明细项id不能为空")
    private String itemId;

    @ApiModelProperty(value = "病例明细项数据信息")
    @NotBlank(message = "病例明细项数据信息不能为空")
    private String itemData;
}
