package com.drstrong.health.order.model.old;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单基本信息,后面根据业务自己添加
 *
 * @author liuqiuyi
 * @date 2022/8/29 20:00
 */
@Data
@ApiModel("订单基本信息的 VO 类")
public class OrderVO implements Serializable {
	private static final long serialVersionUID = -5596901865600224235L;

	@ApiModelProperty(value = "订单ID")
	private Long orderId;

	@ApiModelProperty(value = "订单编号")
	private String orderSn;

	@ApiModelProperty(value = "机构id 1-海南 2-桐庐")
	private Integer agencyId;
}
