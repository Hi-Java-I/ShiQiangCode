package com.drstrong.health.order.model.vo;

import com.naiterui.ehp.bp.bo.util.BigDecimalUtil;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/26 15:08
 */
@Data
public class VirtualGoodsVO implements Serializable {
    private Long skuId;

    private String skuCode;

    private Integer quantity;

    private Integer productType;

    private Integer wpId;

    private Long recommendId;

    private Integer isB2c;

    private Integer agencyId;

    private Long price;

    private Long totalPay;

    private BigDecimal totalPrice;

    public Long getTotalPay() {
        return null != totalPrice ? BigDecimalUtil.yuan2Fen(totalPrice) : 0L;
    }
}
