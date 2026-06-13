package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ZbFeedBackDetailVo {

    /**
     * 药品编号
     */
    private String medicine_id;

    /**
     * 处方编号
     */
    private  Long recom_id;;

    /**
     * 总数量
     */
    private  BigDecimal count;

    /**
     * 合格数量
     */
    private  BigDecimal count_ok;

    /**
     * 不合格数量
     */
    private  BigDecimal count_notok;
}
