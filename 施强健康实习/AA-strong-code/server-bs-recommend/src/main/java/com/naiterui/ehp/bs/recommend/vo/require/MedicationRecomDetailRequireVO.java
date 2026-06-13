package com.naiterui.ehp.bs.recommend.vo.require;

import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "MedicationRecomDetailVO", description = "医生端求药上次处方详情信息--药品信息")
public class MedicationRecomDetailRequireVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品ID")
    private Long pid;

    @ApiModelProperty(value = "sku ID")
    private Long skuId;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "通用名")
    private String commonName;

    @ApiModelProperty(value = "处方合规化药品名称：通用名+规格")
    private String recomName;

    @ApiModelProperty(value = "备注")
    private String bakup;

    @ApiModelProperty(value = "商品数量")
    private Integer quantity;

    @ApiModelProperty(value = "用法用量")
    private String usages;

    @ApiModelProperty(value = "药品销售价格(单位：分)")
    private Integer salePrice;

    @ApiModelProperty(value = "药品属性：1常用药，2 I类特效药, 3 Ⅱ类特效药")
    private Integer medicineAttribute;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;
}