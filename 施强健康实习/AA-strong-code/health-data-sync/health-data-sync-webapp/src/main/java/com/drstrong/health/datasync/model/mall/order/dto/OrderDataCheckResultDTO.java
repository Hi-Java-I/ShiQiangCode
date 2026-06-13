package com.drstrong.health.datasync.model.mall.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 数据校验结果
 *
 * @author liuqiuyi
 * @date 2022/11/15 14:12
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDataCheckResultDTO implements Serializable {
	private static final long serialVersionUID = 1051537348425528281L;

	private String tableName;

	/**
	 * 老的订单 ID
	 */
	private Long eOrderId;

	/**
	 * 未校验通过的原因
	 */
	private String reason;
}
