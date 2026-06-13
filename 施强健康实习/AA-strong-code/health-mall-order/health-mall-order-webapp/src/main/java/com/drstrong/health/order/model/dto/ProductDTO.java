package com.drstrong.health.order.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * @ClassName: ProductDTO
 * @Author:fant
 * @Description: 商品处理数据传输对象
 * @Date:Create in 17:25 2022/1/7
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = -8519973289810404937L;

    @ApiModelProperty(value = "健康辅助方id", hidden = true)
    private Map<Long,Integer> healthIdAndQuantityMap;

    @ApiModelProperty("数量")
    private Integer quantity;
}
