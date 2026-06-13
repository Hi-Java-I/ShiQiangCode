package com.drstrong.health.order.model.old;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "PriceVO", description = "价格信息")
public class PriceVO {

    @ApiModelProperty(value = "商品总额")
    @Fen2Yuan
    private Integer totalAmount;

    @ApiModelProperty(value = "运费")
    @Fen2Yuan
    private Integer freight;

    @ApiModelProperty(value = "减免后运费")
    @Fen2Yuan
    private Integer realFreight;

    @ApiModelProperty(value = "优惠券抵扣")
    @Fen2Yuan
    private Integer couponPay;

    @ApiModelProperty(value = "应付总额")
    @Fen2Yuan
    private Integer realAmount;


    public Integer getFreight() {
        return freight;
    }

    //设置运费时同时给 realFeight 赋值
    public void setFreight(Integer freight) {
        this.freight = freight;
        this.realFreight = freight;
    }


    public Integer getRealFreight() {
        return realFreight;
    }

    public void setRealFreight(Integer realFreight) {
        this.realFreight = realFreight;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getCouponPay() {
        return couponPay;
    }

    public void setCouponPay(Integer couponPay) {
        this.couponPay = couponPay;
    }

    public Integer getRealAmount() {
        return realAmount;
    }

    public void setRealAmount(Integer realAmount) {
        this.realAmount = realAmount;
    }

    @Override
    public String toString() {
        return "PriceVO{" +
                "totalAmount=" + totalAmount +
                ", freight=" + freight +
                ", realFreight=" + realFreight +
                ", couponPay=" + couponPay +
                ", realAmount=" + realAmount +
                '}';
    }
}