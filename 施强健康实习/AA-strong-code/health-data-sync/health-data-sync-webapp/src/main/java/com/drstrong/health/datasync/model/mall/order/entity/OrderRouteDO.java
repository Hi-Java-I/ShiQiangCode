package com.drstrong.health.datasync.model.mall.order.entity;

import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author lsx
 * @projectName order
 * @createTime 2022/03/14 17:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRouteDO {


	/**
	 * 物流状态
	 * {@link LogisticsStatusEnum}
	 */
	private Integer status;
	/**
	 * 路由信息
	 */
	private String content;

	/**
	 * 创建时间
	 */
	private Date createdAt;
}
