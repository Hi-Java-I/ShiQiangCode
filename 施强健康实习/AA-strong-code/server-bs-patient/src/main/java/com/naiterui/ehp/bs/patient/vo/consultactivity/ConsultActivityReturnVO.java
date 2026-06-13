package com.naiterui.ehp.bs.patient.vo.consultactivity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.ehp.bs.patient.vo.pay.PaymentVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "ConsultActivityReturnVO", description = "提交咨询后返回VO")
public class ConsultActivityReturnVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;
    /** 免费 */
    public static final int NO_CONSULT_ACTIVITY_COST = 0;
    /** 收费 */
    public static final int YES_CONSULT_ACTIVITY_COST = 1;

    @ApiModelProperty(value = "咨询活动是否收费 0:免费，1:收费,注:只有在收费的情况才会调预支付,免费的话给患者发消息 ")
    @JsonInclude(Include.NON_NULL)
    private Integer consultActivityCostType;

    @ApiModelProperty(value = "预支付信息")
    private PaymentVO paymentVO;

    public Integer getConsultActivityCostType() {
        return consultActivityCostType;
    }

    public void setConsultActivityCostType(Integer consultActivityCostType) {
        this.consultActivityCostType = consultActivityCostType;
    }

    public PaymentVO getPaymentVO() {
        return paymentVO;
    }

    public void setPaymentVO(PaymentVO paymentVO) {
        this.paymentVO = paymentVO;
    }

}
