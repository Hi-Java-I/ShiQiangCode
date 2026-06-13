package com.naiterui.ehp.bs.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchRecommendSkuBO {

    @ApiModelProperty("商品编码")
    private String skuCode;

    @ApiModelProperty("老的商品编码")
    private String oldSkuCode;

    @ApiModelProperty("商品数量")
    private Integer skuNum;

}
