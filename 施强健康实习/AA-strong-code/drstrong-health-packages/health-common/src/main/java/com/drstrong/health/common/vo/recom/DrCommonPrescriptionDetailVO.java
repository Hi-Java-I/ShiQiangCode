package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DrCommonPrescriptionDetailVO implements Serializable {
    private static final long serialVersionUID = -1239534238180505883L;
    @ApiModelProperty(value = "常用处方详情ID")
    private Long id;

    @ApiModelProperty(value = "商品ID")
    private Long pid;

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "通用名")
    private String commonName;

    /**
     * 推荐使用药品名称
     */
    @ApiModelProperty(value = "推荐使用药品名称——【医生端V3.4.0-by gongbaoqiang】")
    private String recomName;

    @ApiModelProperty(value = "商品数量")
    private Integer quantity;

    @ApiModelProperty(value = "用法用量")
    private String usages;

    @ApiModelProperty(value = "备注")
    private String backup;

    @ApiModelProperty(value = "用量周期")
    private Double dosageCycle;

    @ApiModelProperty(value = "用量周期单位")
    private String dosageCycleUnit;

    @ApiModelProperty(value = "用量次数")
    private String dosageCount;

    @ApiModelProperty(value = "每次用量")
    private String eachDosageCount;

    @ApiModelProperty(value = "每次用量单位")
    private String eachDoseUnit;

    @ApiModelProperty(value = "服用方法")
    private String usageMethod;


    @ApiModelProperty(value = "使用时间")
    private String usageTime;

    @ApiModelProperty(value = "用药周期")
    private Double drugCycle;

    @ApiModelProperty(value = "用药周期单位")
    private String drugCycleUnit;

    @ApiModelProperty(value = "推荐购买数量单位")
    private String quantityUnit;

    @ApiModelProperty(value = "规格")
    private String spec;

    @ApiModelProperty(value = "详情页用法用量")
    private String usage;

    @ApiModelProperty(value = "销售价")
    private String salePrice;

    @ApiModelProperty(value = "默认用量字符串")
    private String dosageStr;

    @ApiModelProperty(value = "用法用量是否存在")
    private boolean containUsageDetail;

    @ApiModelProperty(value = "上下架状态：0，下架；1，上架")
    private Integer status;

    @ApiModelProperty(value = "药品属性：1，常用药；2，特效药")
    private Integer medicineAttributeId;

    @ApiModelProperty("商品图片")
    private List<String> imageUrlList;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;

    @ApiModelProperty("用法用量文案")
    private String usageFullName;
}
