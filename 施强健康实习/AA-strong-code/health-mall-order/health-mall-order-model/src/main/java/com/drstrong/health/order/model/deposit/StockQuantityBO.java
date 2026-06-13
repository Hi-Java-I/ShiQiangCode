package com.drstrong.health.order.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author xieYueFeng
 * @Date 2022/08/19/17:06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockQuantityBO implements Serializable {

    private static final long serialVersionUID = 7626136146126673179L;

    /**
     * 商品skuId
     */
    private Long skuId;

    /**
     * 商品数量
     */
    private Integer quantity;

}
