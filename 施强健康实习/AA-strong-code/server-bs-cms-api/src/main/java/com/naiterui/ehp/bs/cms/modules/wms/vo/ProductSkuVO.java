package com.naiterui.ehp.bs.cms.modules.wms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "SKU详情")
public class ProductSkuVO extends SkuVO {

    private static final long serialVersionUID = 1786318348277717993L;

    @ApiModelProperty("商品通用名")
    private String commonName;
    
    @ApiModelProperty("品牌名称")
    private String brandName;
    
    @ApiModelProperty("商品分类ID")
    private Long categoryId;
    
    @ApiModelProperty("商品分类名称")
    private String categoryName;

    @ApiModelProperty("商品属性")
    private Integer commAttribute;

    @ApiModelProperty("药房名称")
    private String warehouseName;
    
    @ApiModelProperty("发票编码")
    private String invoiceCode;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

    @ApiModelProperty(value = "药店或者药房id")
    private Long wpId;
    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;
    @ApiModelProperty(value = "药房/药店")
    private List<String> wpNameList;
    
}
