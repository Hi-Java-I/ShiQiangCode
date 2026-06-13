package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class HotRecomSkuVO implements Serializable {

    private static final long serialVersionUID = 4741596931635405979L;

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "通用名")
    private String name;

    @ApiModelProperty(value = "购买数量")
    private Integer quantity;

    @ApiModelProperty("政策标签")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;
}
