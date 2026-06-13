package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.enums.RpMatchTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 药品匹配推荐查询
 *
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RpMedicationInfoReq {

    /**
     * @see RpMatchTypeEnum
     */
    @ApiModelProperty("推荐处方、协定方、套餐、单药品、健康用品")
    private Integer rpType;

    @ApiModelProperty("编码:推荐处方sn、协定方sn、套餐code、药品skuCode、健康用品code")
    private String rpCode;

    @ApiModelProperty("skuId")
    private Long rpSkuId;

    @ApiModelProperty("名称")
    private String rpName;

    @ApiModelProperty("数量")
    private Integer rpNum;

    @ApiModelProperty("上下架状态")
    private Integer rpState;

    @ApiModelProperty("sku来源")
    private List<SkuSource> skuSourceList;

    @ApiModelProperty("关联药品(推荐处方、套餐使用)")
    private List<IncludingSku> includingSkuList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class IncludingSku implements Serializable {

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("商品 sku 编码")
        private String skuCode;

        @ApiModelProperty("商品 sku 名称")
        private String skuName;

        @ApiModelProperty("商品 sku 数量")
        private Integer skuNum;

        @ApiModelProperty("库存数量")
        private Long stockQuantity;

        @ApiModelProperty("sku单价")
        private BigDecimal skuPrice;

        @ApiModelProperty("sku状态")
        private Integer skuState;

        @ApiModelProperty("商品类型")
        private Integer productType;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SkuSource implements Serializable {

        @ApiModelProperty("来源类型(组合方来源的sku不参与匹配推荐处方)")
        private Integer sourceType;

        @ApiModelProperty("来源编码(组合方来源的sku不参与匹配推荐处方)")
        private String sourceCode;

        @ApiModelProperty("sku 数量")
        private Integer skuNum;

        @ApiModelProperty("skuCode")
        private String skuCode;

    }
}
