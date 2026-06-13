package com.drstrong.health.common.response.cure;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊预约订单 响应值")
public class ConsultOrderInfoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("咨询类型")
    private Integer consultType;

    @ApiModelProperty("咨询服务ID")
    private Long freeConfigId;

    @ApiModelProperty("咨询服务金额(分)")
    private Long servicePrice;

    @ApiModelProperty("时长(秒)")
    private Long originalDuration;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date orderTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date payTime;

    @ApiModelProperty("支付方式")
    private Integer paymentMethod;

    @ApiModelProperty("付款金额")
    private Long paymentAmount;

    @ApiModelProperty("剩余时间，单位秒")
    private Long leftSeconds;

    @ApiModelProperty("支付状态：0待支付、1支付成功、2支付失败、3取消支付")
    private Integer payStatus;

}
