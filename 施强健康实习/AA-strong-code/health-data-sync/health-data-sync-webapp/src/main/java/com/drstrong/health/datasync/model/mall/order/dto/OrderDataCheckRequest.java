package com.drstrong.health.datasync.model.mall.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单校验的入参
 *
 * @author liuqiuyi
 * @date 2022/11/15 14:17
 */
@Data
public class OrderDataCheckRequest implements Serializable {
	private static final long serialVersionUID = 345549958532984560L;
	/**
	 * 要校验的老表名称
	 */
	private String tableName;

	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime startTime;

	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime endTime;

	/**
	 * 老的订单 id 集合
	 */
	private List<Long> oldOrderIdList;

	/**
	 * 本次数据校验的任务 id,前端不用传
	 */
	private String checkResultMongoId;

	/**
	 * 1-物理删除,0-逻辑删除
	 */
	private Integer deleteType = 0;
}
