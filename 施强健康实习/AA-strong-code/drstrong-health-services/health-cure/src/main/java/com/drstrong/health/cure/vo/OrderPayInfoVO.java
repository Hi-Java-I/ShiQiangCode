package com.drstrong.health.cure.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 15:40 2021/10/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
@Builder
public class OrderPayInfoVO {
    @ApiModelProperty(value = "支付人姓名")
    private String payBy;
    @ApiModelProperty(value = "支付时间")
    private Date payTime;
    //暂时写死 后续再从数据库取
    @ApiModelProperty(value = "支付方式")
    private String payWay = "微信支付";
}
