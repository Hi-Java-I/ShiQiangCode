package com.drstrong.health.order.model.response.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description AgreementWaitMakeAmountVO
 * @since 2024/7/17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgreementDeliveryInfoVO implements Serializable {

    private static final long serialVersionUID = -747362472766957432L;

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("处方来源类型:1-平台,3-合作")
    private Integer sourceType;

    @ApiModelProperty("发货信息")
    private String deliveryMsg;

    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("本批单数")
    private Integer thisBatchOrderCount;

    @ApiModelProperty("最近七日销量")
    private Integer sevenDaySales;
}
