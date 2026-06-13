package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FeedBackDetailVo {

    private  Long medicine_id;
    private  Long recom_id;
    private  BigDecimal count;
    private  BigDecimal count_ok;
    private  BigDecimal count_notok;
}
