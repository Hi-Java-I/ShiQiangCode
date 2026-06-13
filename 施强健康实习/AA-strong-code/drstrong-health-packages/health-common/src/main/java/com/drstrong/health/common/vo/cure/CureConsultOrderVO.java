package com.drstrong.health.common.vo.cure;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@ApiModel
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CureConsultOrderVO {

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty(value = "订单编号(取第一笔支付成功订单)")
    private String orderNo;

    @ApiModelProperty("支付状态(取第一笔订单)")
    private Integer payStatus;

    @ApiModelProperty(value = "应付金额(单位/分)(取支付成功订单累计)")
    private Long shouldPayAmount;

    @ApiModelProperty(value = "优惠金额(单位/分)(取支付成功订单累计)")
    private Long discountAmount;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
