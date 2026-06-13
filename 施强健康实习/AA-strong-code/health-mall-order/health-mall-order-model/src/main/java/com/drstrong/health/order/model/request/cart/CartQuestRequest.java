package com.drstrong.health.order.model.request.cart;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 购物车公共查询对象
 *
 * @author liuqiuyi
 * @date 2021/12/21 20:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartQuestRequest implements Serializable {
	private static final long serialVersionUID = 6286230364705892439L;

	/**
	 * 购物车 id
	 */
	private Long shopCartId;
	/**
	 * 购物车 id 集合
	 */
	private Set<Long> shopCartIdList;
	/**
	 * 用户 id
	 */
	private Long userId;

	/**
	 * 业务 id
	 */
	private Long businessId;

	/**
	 * 业务 id 集合
	 */
	private Set<Long> businessIdList;

	/**
	 * 购物车商品类型
	 */
	private CartProductTypeEnum cartProductTypeEnum;

	private List<CartProductTypeEnum> cartProductTypeEnumList;


	public List<CartProductTypeEnum> getCartProductTypeEnumList() {
		return CollUtil.isEmpty(cartProductTypeEnumList) ? Collections.singletonList(cartProductTypeEnum) : cartProductTypeEnumList;
	}
}
