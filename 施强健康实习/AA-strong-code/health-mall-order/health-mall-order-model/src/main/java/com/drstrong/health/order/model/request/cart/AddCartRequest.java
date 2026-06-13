package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 添加购物车的入参
 *
 * @author liuqiuyi
 * @date 2021/12/7 13:58
 */
@Data
@ApiModel("添加购物车")
public class AddCartRequest implements Serializable {
	private static final long serialVersionUID = -1173666893104420122L;

	@ApiModelProperty("商品编码,和 skuId 编码任传其一")
	private String skuCode;

	@ApiModelProperty("skuId,和 skuCode 任传其一")
	private Long skuId;

	@ApiModelProperty("购买的份数")
	@NotNull(message = "count 不能为空")
	private Integer count;

	@ApiModelProperty(value = "用户 id", hidden = true)
	private Long userId;
}
