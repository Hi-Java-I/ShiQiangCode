package com.naiterui.ehp.bs.recommend.vo.recom;

import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Sku implements Serializable {

    private static final long serialVersionUID = -8892574136107662307L;

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "sku名称")
    private String name;

    @ApiModelProperty(value = "药品数量")
    private Integer quantity;

    @ApiModelProperty(value = "药品总数")
    private Integer realNum;

    @ApiModelProperty(value = "药品属性：1，常用药；2，特效药")
    private Integer medicineAttributeId;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;
}
