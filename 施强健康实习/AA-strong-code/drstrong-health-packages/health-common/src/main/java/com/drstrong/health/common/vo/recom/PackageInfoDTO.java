package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/15 15:12
 * @ClassName: PackageInfoDTO
 * @Description : 套餐DTO类
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("套餐DTO类")
public class PackageInfoDTO {

    @ApiModelProperty("套餐ID")
    private Long id;

    @ApiModelProperty("套餐名称")
    private String activityPackageName;

    @ApiModelProperty("套餐编码")
    private String activityPackageCode;

    @ApiModelProperty("套餐价格(分)")
    private Long activityPackagePrice;

    @ApiModelProperty("最终套餐sku优惠的单个价格(分)")
    private Long skuPrice;

    @ApiModelProperty("活动套餐备注")
    private String activityPackageRemark;

    @ApiModelProperty("套餐商品编码")
    private String skuCode;

    @ApiModelProperty("活动套餐商品名称")
    private String skuName;

    @ApiModelProperty("套餐商品数量")
    private Integer amount;
}
