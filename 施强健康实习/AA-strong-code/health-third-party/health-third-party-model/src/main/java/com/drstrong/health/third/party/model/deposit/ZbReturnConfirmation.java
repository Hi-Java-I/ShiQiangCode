package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

@Data
public class ZbReturnConfirmation<T> {

    private String order_id;

    private  String return_time;

    private  String sign;

    private  T orderdetail;

}
