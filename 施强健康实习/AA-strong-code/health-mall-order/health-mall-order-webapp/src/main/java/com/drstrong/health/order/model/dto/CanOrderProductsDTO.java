package com.drstrong.health.order.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/**
 * @ClassName: CanOrderProductsDTO
 * @Author:fant
 * @Description: 可下单商品数据传输对象
 * @Date:Create in 17:35 2021/12/27
 * @version: v1.0
 */
@Data
public class CanOrderProductsDTO implements Serializable {
    private static final long serialVersionUID = -3247322966038268506L;

    //private List<OrderStoreProductsVO> canOrderStoreProductList;
    private Map<Long, BigDecimal> supplierIdAndTotalAmountMap;

    private BigDecimal productTotalAmount;

    private Set<Long> healthIds;

    private Set<Long> shopCartIds;
}
