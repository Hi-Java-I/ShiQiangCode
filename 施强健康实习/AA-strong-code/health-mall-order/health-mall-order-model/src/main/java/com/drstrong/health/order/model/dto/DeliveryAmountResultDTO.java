package com.drstrong.health.order.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @ClassName: DeliveryResultDTO
 * @Author:fant
 * @Description: 运费计算结果dto
 * @Date:Create in 10:20 2021/12/17
 * @version: v1.0
 */
@Data
public class DeliveryAmountResultDTO implements Serializable {
    private static final long serialVersionUID = -5216346693268552696L;

    /**
     * 订单运费总价
     */
    private BigDecimal deliveryAmount;
    /**
     * 供应商id及对应的邮费结果集合
     */
    private Map<Long, BigDecimal> supplierIdAndDeliveryAmountMap;
    /**
     * 供应商id及对应的包邮费用结果集合
     */
    private Map<Long,Integer> allSupplierIdAndFreeDeliveryAmountMap;
    /**
     * 所有的供应商及其邮费的map集合
     */
    //private Map<Long,Integer> allSupplierIdAndDeliveryAmountMap;


}
