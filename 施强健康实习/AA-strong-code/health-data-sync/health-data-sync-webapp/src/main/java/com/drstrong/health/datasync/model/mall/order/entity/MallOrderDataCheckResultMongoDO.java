package com.drstrong.health.datasync.model.mall.order.entity;

import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckResultDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/11/21 14:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("mall_order_data_check_result")
public class MallOrderDataCheckResultMongoDO implements Serializable {
	private static final long serialVersionUID = 1744255599336776749L;

	public static final Integer IN_EXECUTION = 0;
	public static final Integer SUCCESS = 1;
	public static final Integer FAIL = 2;

	@Id
	private ObjectId id;

	/**
	 * 任务状态 0-执行中,1-执行成功,2-执行失败
	 */
	private Integer taskStatus;

	/**
	 * 校验的入参
	 */
	private OrderDataCheckRequest orderDataCheckRequest;

	/**
	 * 校验的结果
	 */
	private List<OrderDataCheckResultDTO> dataCheckResultDTOList;

	private LocalDateTime createdAt;

	private LocalDateTime changedAt;

	private Boolean delFlag;

	public static MallOrderDataCheckResultMongoDO buildDefaultDO(OrderDataCheckRequest orderDataCheckRequest) {
		LocalDateTime now = LocalDateTime.now();
		return MallOrderDataCheckResultMongoDO.builder()
				.id(new ObjectId())
				.taskStatus(MallOrderDataCheckResultMongoDO.IN_EXECUTION)
				.orderDataCheckRequest(orderDataCheckRequest)
				.createdAt(now)
				.changedAt(now)
				.delFlag(Boolean.FALSE)
				.build();
	}
}
