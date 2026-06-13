package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositReceiverParam implements Serializable {
    private static final long serialVersionUID = 2924285698717273483L;

    //订单编号
    private String orderSn;
    //收货人名称
    private String receiver;
    //详细地址
    private String address;
    //收货人电话
    private String phone;

}
