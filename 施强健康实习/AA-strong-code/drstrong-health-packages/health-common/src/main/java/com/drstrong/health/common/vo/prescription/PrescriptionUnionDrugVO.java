package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "处方联合用药类型", description = "处方联合用药类型VO")
public class PrescriptionUnionDrugVO implements Serializable {

    @ApiModelProperty(value = "联合用药类型")
    private Integer unionType;

    @ApiModelProperty(value = "联合用药类型名")
    private String unionTypeDesc;

    @ApiModelProperty(value = "联合用药类型列表")
    private List<UnionDrugDetailVO> drugDetailList;

}
