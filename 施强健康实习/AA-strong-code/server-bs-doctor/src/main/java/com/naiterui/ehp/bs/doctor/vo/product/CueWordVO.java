package com.naiterui.ehp.bs.doctor.vo.product;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CueWordVO", description = "搜索商品提示词")
public class CueWordVO {

    /** 商品名称 */
    @ApiModelProperty(value = "商品名称", dataType = "String")
    private String name;
    /** 商品通用名 */
    @ApiModelProperty(value = "商品通用名", dataType = "String")
    private String commonName;

}
