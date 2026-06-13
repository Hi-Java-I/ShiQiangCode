package com.drstrong.health.order.model.old;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CartProductVO", description = "结算商品信息" )
public class CartProductVO {

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    @ApiModelProperty(value = "商品名(商品标题)")
    private String name;

    @ApiModelProperty(value = "商品图标")
    private String icon;

    @ApiModelProperty(value = "是否处方药(0:非处方, 1:处方)")
    private Integer rx;

    @ApiModelProperty(value = "数量")
    private Integer quantity;
    
    @ApiModelProperty(value = "库存不足")
    @Builder.Default
    private Boolean inventoryInsufficient = false;

    @ApiModelProperty(value = "售价(分)")
    @Fen2Yuan
    @Builder.Default
    private Integer salePrice = 0;

    @ApiModelProperty(value = "商品状态(0:缺货, 1:正常)")
    private Integer stockStatus;

    @ApiModelProperty(value = "商品sku状态(0:下架, 1:正常)")
    private Integer skuStatus;

}
