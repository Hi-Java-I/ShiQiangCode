package com.drstrong.health.order.model.response.cart;

import com.drstrong.health.order.model.dto.ShopCartProductDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author liuqiuyi
 * @date 2021/12/29 13:38
 */
@Data
@ApiModel("购物车商品信息")
public class MallProductResponse implements Serializable {

	private static final long serialVersionUID = 8921036566167503601L;

	@ApiModelProperty("店铺 id")
	private Long storeId;

	@ApiModelProperty("店铺名称")
	private String storeName;

	@ApiModelProperty("商品列表")
	private List<ShopCartProductDTO> productList;
}
