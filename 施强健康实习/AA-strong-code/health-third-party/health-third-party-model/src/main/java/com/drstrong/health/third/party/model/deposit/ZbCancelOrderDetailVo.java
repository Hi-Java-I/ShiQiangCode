package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.math.BigDecimal;

/**
 * huangpeng
 * 2023/6/30 13:48
 */
@Data
public class ZbCancelOrderDetailVo {

    private String medicine_id;

    private  Long recom_id;

    private BigDecimal count;
}
