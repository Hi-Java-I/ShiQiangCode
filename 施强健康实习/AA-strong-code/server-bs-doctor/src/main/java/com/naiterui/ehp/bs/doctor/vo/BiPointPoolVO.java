package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;

public class BiPointPoolVO {

    // {createdate=2016-11-15, cod_amount=824742.28, online_payment_amount=523982.22}
    private Date createdate;
    private Double cod_amount;
    private Double online_payment_amount;

    public Date getCreatedate() {
        return createdate;
    }

    public void setCreatedate(Date createdate) {
        this.createdate = createdate;
    }

    public Double getCod_amount() {
        return cod_amount;
    }

    public void setCod_amount(Double cod_amount) {
        this.cod_amount = cod_amount;
    }

    public Double getOnline_payment_amount() {
        return online_payment_amount;
    }

    public void setOnline_payment_amount(Double online_payment_amount) {
        this.online_payment_amount = online_payment_amount;
    }

    @Override
    public String toString() {
        return "BiPointPoolVO [createdate=" + createdate + ", cod_amount=" + cod_amount + ", online_payment_amount=" + online_payment_amount + "]";
    }

}
