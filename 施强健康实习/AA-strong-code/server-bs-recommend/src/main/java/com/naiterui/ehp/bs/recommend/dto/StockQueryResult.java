package com.naiterui.ehp.bs.recommend.dto;

import com.drstrong.health.product.model.response.product.ProductInfoVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StockQueryResult {
    private ProductInfoVO productInfoVO;
    private Map<Long, Map<Long, BigDecimal>> filteredStockMap;
}
