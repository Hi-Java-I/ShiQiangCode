package com.drstrong.health.order.model.response.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售端展示的订单信息
 *
 * @author liuqiuyi
 * @date 2022/8/23 14:56
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssistantOrderInfoResponse implements Serializable {
    private static final long serialVersionUID = 8932213808584094780L;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("业务 id")
    private List<Long> businessIdList;

    @ApiModelProperty("订单id,老业务中需要")
    private Long orderId;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

    @ApiModelProperty("子订单状态")
    private Integer orderSubStatus;

    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ApiModelProperty("快递公司id")
    private Long logisticsCompanyId;

    @ApiModelProperty("物流公司")
    private String logisticsCompanyName;

    @ApiModelProperty(value = "物流单号")
    private String deliveryId;

    @ApiModelProperty("路由状态（0：暂无，1：已揽收，2：运输中，3:已签收，4：拒收）")
    private Integer routeStatus;

    @ApiModelProperty("路由状态名称（0：暂无，1：已揽收，2：运输中，3:已签收，4：拒收）")
    private String routeStatusName;

    @ApiModelProperty(value = "订单点评")
    private String reviewContent;
}
