package com.naiterui.ehp.bs.cms.modules.wms.vo;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "商品申请信息")
public class ProductApplyVO {
	
	public static final Integer STATUS_REJECT = 0;
	public static final Integer STATUS_PASS = 1;

    @ApiModelProperty(value = "商品申请id")
    private Long id;

    @ApiModelProperty(value = "商品id")
    private Long productId;
    
    @ApiModelProperty(value = "商品编码")
    private String number;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "通用名")
    private String commonName;
    
    @ApiModelProperty(value = "品牌名称")
    private String brandName;

    @ApiModelProperty(value = "商品分类Id")
    private Long categoryId;
    
    @ApiModelProperty(value = "商品分类名称")
    private String categoryName;
    
    @ApiModelProperty(value = "批准文号/注册码")
    private String approvalNumber;

    @ApiModelProperty(value = "生产企业")
    private String productionEnterprise;

    @ApiModelProperty(value = "关联的SKU数量")
    private Integer relationSku;

    @ApiModelProperty("状态：0-待提交, 1-待审核, 2-待上架, 3-已上架")
    private Integer status;
    
    @ApiModelProperty(value = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkAt;
    
    @ApiModelProperty(value = "审核备注")
    private String checkRemark;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    
    @ApiModelProperty(value = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;
    
    @ApiModelProperty(value = "商品申请属性列表")
    private List<ProductAttributeVO> attributes;
    
    @ApiModelProperty(value = "sku信息列表")
    private List<ProductApplySkuVO> skuList;

}
