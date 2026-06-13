package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UnionDrugOperationResultVO {

    @ApiModelProperty("重复药品名")
    private Set<String> repeatSkuName;

    @ApiModelProperty("结果")
    private Boolean result;

}
