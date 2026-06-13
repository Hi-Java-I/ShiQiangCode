package com.naiterui.ehp.bs.cms.modules.combination.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/17 17:39
 * @ClassName: CombinationSkuInfoDTO
 * @Description : 组合方药品信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinationSkuInfoDTO {

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("产品名称")
    private String skuName;

    @ApiModelProperty("数量")
    private Integer skuCount;
}
