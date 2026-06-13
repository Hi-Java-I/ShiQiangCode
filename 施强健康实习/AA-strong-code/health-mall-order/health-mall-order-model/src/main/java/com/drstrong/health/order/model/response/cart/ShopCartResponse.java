package com.drstrong.health.order.model.response.cart;

import com.naiterui.ehp.bp.bo.b2c.mall.B2cCartVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 购物车商品返回值
 *
 * @author liuqiuyi
 * @date 2021/12/29 11:15
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("购物车商品返回值")
public class ShopCartResponse extends B2cCartVO implements Serializable {
	private static final long serialVersionUID = -4163953925342691175L;

	@ApiModelProperty("商城商品信息,该字段废弃,不要在使用")
	@Deprecated
	List<MallProductResponse> mallProductList;
}
