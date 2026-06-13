package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 购物车计算价格的入参
 *
 * @author liuqiuyi
 * @date 2021/12/31 09:54
 */
@Data
@ApiModel("购物车计算价格的入参")
public class CalPriceRequest implements Serializable {
	private static final long serialVersionUID = 2076469370207182908L;

	@ApiModelProperty("处方、健康辅助方购物车列表信息")
	@NotNull(message = "购物车列表不能为空")
	private List<CartTypeRequest> cartItemList;


	@ApiModelProperty("健康辅助方 处方药的购物车 id")
	private Set<Long> healthCartIdList;

	@ApiModelProperty("商城商品的购物车信息")
	private List<MallCartRequest> mallCartInfoList;

	@Data
	@ApiModel("购物车计算价格 - 商城商品购物车信息")
	public static class MallCartRequest implements Serializable {
		private static final long serialVersionUID = 3716487834359414425L;

		/**
		 * 购物车 id
		 */
		@ApiModelProperty("商城商品购物车 id")
		private Long mallCartId;

		/**
		 * 购买的商品数量
		 */
		@ApiModelProperty("购买数")
		private Integer byCount;
	}

	@Data
	public static class CartTypeRequest implements Serializable {

		private static final long serialVersionUID = -146368462235323518L;
		@ApiModelProperty("1:b2c购物车；2：商城购物车")
		private Integer type;

		@ApiModelProperty("购物车id")
		private Long cartItemId;
	}
}