package com.naiterui.ehp.bs.doctor.vo.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.b2c.cms.pack.SkuPackageInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductInfoVO implements Serializable {

    private static final long serialVersionUID = 3791913582559446114L;

    /**
     * 状态(0:下架，1:正常)
     */
    public static final int PRODUCT_STATUS_DOWN = 0;
    public static final int PRODUCT_STATUS_UP = 1;

    /** 药品类型：处方药 */
    public static final int PRODUCT_TYPE_RX = 1;
    /** 药品类型： OTC */
    public static final int PRODUCT_TYPE_OTC = 2;

    /** 常用药标识：是 */
    public static final int MEDICATION_BOX_TAG_YEAH = 1;
    /** 常用药标识：否 */
    public static final int MEDICATION_BOX_TAG_NO = 0;

    /**
     * 商品ID
     */
    @ApiModelProperty(value = "商品ID")
    private Long productId;

    /**
     * skuID
     */
    @ApiModelProperty(value = "skuID")
    private Long skuId;

    /**
     * sku名称（商品名 通用名 规格）
     */
    @ApiModelProperty(value = "sku名称（商品名 通用名 规格）")
    private String name;

    /**
     * 商品封面图片
     */
    @ApiModelProperty(value = "商品封面图片")
    private String icon;

    /**
     * 药品类别：1，处方药；2，OTC药品
     */
    @ApiModelProperty(value = "药品类别：1，处方药；2，OTC药品")
    private Integer rx;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String company;

    /**
     * 售价
     */
    @ApiModelProperty(value = "售价")
    private String salePrice;
    
    /**
     * 售价值
     */
    @ApiModelProperty(value = "售价值：以分为单位")
    private Integer salePriceValue;

    /**
     * 库存数量
     */
    @ApiModelProperty(value = "库存数量")
    private Long quantity;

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
     * 常用药标识：0，否；1，是
     */
    @ApiModelProperty(value = "常用药标识：0，否；1，是")
    private Integer boxTag;

    /**
     * 药品属性，1常用药，2特效药
     */
    @ApiModelProperty(value = "药品属性")
    private Integer medicineAttributeId;
    /**
     * 是否推荐：0 否 1 是
     */
    private Integer recommendFlag;
    @ApiModelProperty(value = "商品属性")
    private  Integer commAttribute;
    @ApiModelProperty(value = "商品属性图标")
    private  String url;

    @ApiModelProperty(value = "店铺id")
    private  Long storeId=0L;

    @ApiModelProperty(value = "店铺名称")
    private  String storeName="自营";

    /**
     * sku类型
     */
    private Integer skuType;

    /**
     * 套餐信息，当skuType为4时，有值
     */
    private SkuPackageInfoVO skuPackageInfoVO;
}
