package com.naiterui.ehp.bs.cms.modules.inventory.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class SkuInventoryVO implements java.io.Serializable {

    private static final long serialVersionUID = 3450144161857124370L;

    @ApiModelProperty(value = "sku id")
    private Long skuId;

    /**
     * 商品sku码
     */
    @NotEmpty(message = "商品sku码不能为null")
    @ApiModelProperty(value = "商品sku码")
    private String skuNumber;

    /**
     * 品牌名称
     */
    @ApiModelProperty(value = "品牌")
    private String brandName;

    /**
     * 商品种类
     */
    @ApiModelProperty(value = "商品种类：查询库存为商品时传入 2 ")
    private String type;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String skuName;

    /**
     * 实物库存
     */
    @ApiModelProperty(value = "实物库存")
    private Long totalPhysicalQuantity;

    /**
     * 欲占库存数量
     */
    @ApiModelProperty(value = "欲占库存数量")
    private Long totalWillQuantity;

    /**
     * 占用库存
     */
    @ApiModelProperty(value = "占用库存")
    private Long totalTakeUpQuantity;

    /**
     * 总可用库存
     */
    @ApiModelProperty(value = "总可用库存")
    private Long totalQuantity;

    @ApiModelProperty(value = "库存信息")
    private List<InventoryVO> inventors;

    /**
     * 仓库id
     */
    private Long warehouseId;
    /**
     * 互联网医院Id
     */
    private Integer agencyId;
    /**
     * 互联网医院地址
     */
    private String agencyName;

    /**
     * 药品属性ID
     */
    private Integer medicineAttributeId;

    /**
     * 药品属性Str
     */
    private String medicineAttributeStr;

    /**
     * 商品属性ID
     */
    private Integer commAttribute;

    /**
     * 商品属性Str
     */
    private String commAttributeStr;

}
