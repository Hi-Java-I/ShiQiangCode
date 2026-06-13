package com.drstrong.health.order.model.request;

import com.drstrong.health.order.model.vo.OrderBaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @ClassName: OrderSubmitRequest
 * @Author:fant
 * @Description: 订单提交请求对象
 * @Date:Create in 17:16 2021/12/2
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("订单提交请求对象")
public class OrderSubmitRequest extends OrderBaseVO implements Serializable {
    private static final long serialVersionUID = 5661609574956718633L;

    /**
     * {@link com.drstrong.health.order.constants.enums.OrderSourceEnum}
     */
    @ApiModelProperty("订单来源类型:1Pc,2app客户端，3小程序")
    private Integer orderSourceType;

    @ApiModelProperty(value = "ip地址,request中直接过去",hidden = true)
    private String ip;

}
