package com.drstrong.health.order.model.old.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "OrderPayInfoVO", description = "支付相关信息")
@Builder
public class OrderPayInfoVO {
    @ApiModelProperty(value = "支付人姓名")
    private String payBy;
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    //暂时写死 后续再从数据库取
    @ApiModelProperty(value = "支付方式")
    private String payWay = "微信支付";
}
