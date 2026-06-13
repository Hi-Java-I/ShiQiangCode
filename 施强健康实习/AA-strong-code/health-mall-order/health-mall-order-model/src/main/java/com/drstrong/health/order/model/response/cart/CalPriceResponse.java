package com.drstrong.health.order.model.response.cart;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车价格计算返回值
 *
 * @author liuqiuyi
 * @date 2021/12/31 10:54
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("购物车价格计算返回值")
public class CalPriceResponse implements Serializable {
	private static final long serialVersionUID = 2540819380298620768L;

	@ApiModelProperty("总价格")
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private BigDecimal totalPrice;

	@ApiModelProperty("问诊费")
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private BigDecimal consultationFee;
}
