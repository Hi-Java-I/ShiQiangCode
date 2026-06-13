package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bp.support.bean.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class MedicationSkuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "商品图")
    private String icon;

    @ApiModelProperty(value = "特殊药物")
    private boolean specialMedication;

    @ApiModelProperty(value = "商品id")
    private Long productId;

    @ApiModelProperty(value = "库存")
    private Integer quantity;

    /**
     * 药品类别：1，处方药；2，OTC药品
     */
    @ApiModelProperty(value = "药品类别：1，处方药；2，OTC药品")
    private Integer rx;
    /**
     * 售价(分)
     */
    @ApiModelProperty(value = "售价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "价格： 分")
    private Integer salePriceValue;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String company;

    /**
     * 状态(0:下架，1:正常)
     */
    @ApiModelProperty(value = "状态(0:下架，1:正常)")
    private Integer status;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String spec;
    /**
     * 用法用量
     */
    @ApiModelProperty(value = "用法用量")
    private String usage;

    /**
     * 药品属性，1常用药，2特效药
     */
    @ApiModelProperty(value = "药品属性")
    private Integer medicineAttributeId;
    /**
     * 是否推荐：0 否 1 是
     */
    private Integer recommendFlag;
}
