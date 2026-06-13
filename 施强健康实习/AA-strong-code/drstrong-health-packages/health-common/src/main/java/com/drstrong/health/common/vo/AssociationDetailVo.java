package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/2/8
 */
@Data
@ApiModel(value = "关联处方明细")
@AllArgsConstructor
@NoArgsConstructor
public class AssociationDetailVo {

    @ApiModelProperty(value = "关联处方ID")
    private Long associationId;

    @ApiModelProperty(value = "关联处方名称")
    private String associationName;

    @ApiModelProperty(value = "关联处方编码")
    private String associationCode;

    @ApiModelProperty(value = "用药周期")
    private Double cycle;

    @ApiModelProperty(value = "用药周期单位")
    private String cycleUnit;

    public AssociationDetailVo(Long associationId, String associationName, String associationCode) {
        this.associationId = associationId;
        this.associationName = associationName;
        this.associationCode = associationCode;
    }
}
