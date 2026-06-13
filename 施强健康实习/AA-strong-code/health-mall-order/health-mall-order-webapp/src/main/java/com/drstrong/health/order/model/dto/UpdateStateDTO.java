package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.constants.enums.DelFlagEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 更新购物车状态的入参
 *
 * @author liuqiuyi
 * @date 2022/1/5 09:51
 */
@Data
@NoArgsConstructor
public class UpdateStateDTO implements Serializable {
	private static final long serialVersionUID = -7597432855725116210L;

	/**
	 * 商城购物车 id,用于购买完成后删除购物车
	 */
	private Set<Long> shopCartIdList;

	/**
	 * 健康辅助方 id
	 */
	private Set<Long> prescriptionIdList;

	/**
	 * 添加购物车信息,用于取消订单后重新添加购物车
	 */
	private List<AddCartDTO> addCartDTOList;

	/**
	 * 用户 id
	 */
	private Long userId;


	/**
	 * 统一下单 入参， key:购物车类型  value 购物车id
	 */
	private Map<Integer, Set<Long>> prescriptionCartIds;

	/**
	 * 删除状态
	 */
	private DelFlagEnum delFlagEnum;

	@Data
	public static class AddCartDTO implements Serializable {
		private static final long serialVersionUID = -1752571606336576969L;

		/**
		 * skuId
		 */
		private Long skuId;

		/**
		 * 购买的份数
		 */
		private Integer count;
	}

	public UpdateStateDTO(Set<Long> shopCartIdList, Set<Long> prescriptionIdList, Long userId, DelFlagEnum delFlagEnum) {
		this.shopCartIdList = shopCartIdList;
		this.prescriptionIdList = prescriptionIdList;
		this.userId = userId;
		this.delFlagEnum = delFlagEnum;
	}


	public UpdateStateDTO(Set<Long> prescriptionIdList, Long userId, DelFlagEnum delFlagEnum) {
		this.prescriptionIdList = prescriptionIdList;
		this.userId = userId;
		this.delFlagEnum = delFlagEnum;
	}
}
