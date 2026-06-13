package com.naiterui.ehp.bs.cms.modules.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 三方药店采购单
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("deposit_purchase")
public class DepositPurchase extends BaseEntity {

    private static final long serialVersionUID = 1054102002489090140L;
    private Integer agencyId;
    private String orderNumber;
    private BigDecimal totalAmt;
    private BigDecimal discountAmt;
    private BigDecimal deliveryAmt;
    private Date createTime;
}
