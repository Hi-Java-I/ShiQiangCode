package com.naiterui.ehp.bs.cms.modules.mall.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author lsx
 * @projectName bs-cms-api
 * @desc TODO
 * @createTime 2022/05/12 14:00
 * @since TODO
 */
@Data
@Builder
@ApiModel(description = "售后订单状态时间")
public class PostSaleOrderStatusVO implements Serializable {

    @ApiModelProperty(value = "待收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date toReceivedTime;

    @ApiModelProperty(value="已收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date hasReceivedTime;

    @ApiModelProperty(value = "待退款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date toRefundTime;

    @ApiModelProperty(value = "已退款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundedTime;


}
