package com.naiterui.ehp.bs.recommend.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecomPreSkuPriceBO implements Serializable {

    /**
     * 推荐处方药品sku总新药费
     */
    private BigDecimal totalMedicineFee;

    /**
     * 推荐处方药品sku总政策费
     */
    private BigDecimal totalPolicyFee;
}
