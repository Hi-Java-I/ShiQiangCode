package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.support.IMqMessage;
import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 订单操作事件对象
 *
 * @author liuqiuyi
 * @date 2022/1/4 16:25
 */
@Data
public class OrderOperateEvent extends BaseMessage {
	private static final long serialVersionUID = -3609321788492567595L;

	private List<OrderOperateDTO> orderOperateDTOList;

	@Override
	public String getSerialNumber() {
		return null;
	}

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	public static class OrderOperateDTO implements Serializable {
		private static final long serialVersionUID = -8509667191248931607L;

		/**
		 * 订单类型
		 * {@link OrderTypeEnum}
		 */
		private Integer orderType;

		/**
		 * 订单编号
		 */
		private String orderSn;

		/**
		 * 操作人类型
		 * {@link OrderOperateTypeEnum}
		 */
		private Integer operateUserType;

		/**
		 * 操作人 id
		 */
		private Long operateUserId;
		/**
		 * 操作之前订单主状态
		 */
		private Integer beforeOrderStatus;

		/**
		 * 操作之前订单子状态
		 */
		private Integer beforeOrderSubStatus;

		/**
		 * 操作之后订单主状态
		 */
		private Integer afterOrderStatus;

		/**
		 * 操作之后订单子状态
		 */
		private Integer afterOrderSubStatus;
		/**
		 * 备注
		 */
		private String content;
	}
}
