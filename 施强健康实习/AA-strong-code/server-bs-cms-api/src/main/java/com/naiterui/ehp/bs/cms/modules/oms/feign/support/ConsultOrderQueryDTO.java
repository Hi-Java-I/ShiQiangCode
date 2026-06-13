package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@ApiModel
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultOrderQueryDTO {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    /**
     * 其实是问诊的状态,3自动取消和4医生主动取消统一为5已取消
     */
    @ApiModelProperty("订单状态：0待支付、1进行中、2已结束、5已取消")
    private Integer orderStatus;

    @ApiModelProperty("订单支付状态（1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款）")
    private Integer payStatus;

    @ApiModelProperty("支付方式：0微信、1支付宝")
    private Integer payWay;

    @ApiModelProperty("支付开始时间")
    private String payStartTime;

    @ApiModelProperty("支付结束时间")
    private String payEndTime;

    @ApiModelProperty("创建开始时间")
    private String createdStartTime;

    @ApiModelProperty("创建结束时间")
    private String createdEndTime;

    @ApiModelProperty("订单号")
    private String tradeSn;

    @ApiModelProperty("排序方式,asc升序、desc降序")
    private String orderBy;

    @ApiModelProperty("排序字段")
    private String orderByField;

}
