package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 更新购物车参数
 *
 * @author liuqiuyi
 * @date 2021/12/7 14:08
 */
@Data
@ApiModel("更新购物车入参")
public class UpdateCartRequest implements Serializable {
	private static final long serialVersionUID = 6416884317227490943L;

	@ApiModelProperty("购物车 id")
	@NotNull(message = "购物车 id 不能为空")
	private Long shopCartId;

	@ApiModelProperty("商品编码,和 skuId 编码任传其一")
	private String skuCode;

	@ApiModelProperty("skuId,和 skuCode 任传其一")
	private Long skuId;

	@ApiModelProperty("购买的数量")
	@Min(value = 1, message = "购买数量必须大于等于 1")
	private Integer count;

	@ApiModelProperty(value = "用户 id", hidden = true)
	private Long userId;
}
