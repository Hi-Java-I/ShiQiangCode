package com.drstrong.health.datasync.service.data;

import com.drstrong.health.datasync.mq.model.DataRetryMqMessageDTO;

import java.util.List;

/**
 * Canal 数据处理统一的接口
 *
 * @author liuqiuyi
 * @date 2022/11/11 14:43
 */
public interface ICanalDataOperation<T> {
	/**
	 * 要关注的表名,这里指要接收哪张表的 binlog
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	String operationTableName();

	/**
	 * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	String businessUniqueType();

	/**
	 * 数据转换
	 *
	 * @param data 原始数据
	 * @return 转换后的数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	List<T> conver(List<?> data);

	/**
	 * 执行插入操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	void doInsert(List<T> data);

	/**
	 * 执行更新操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	void doUpdate(List<T> data);

	/**
	 * 执行删除操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	void doDelete(List<T> data);

	/**
	 * 执行消息重试
	 *
	 * @param message 消息体
	 * @author liuqiuyi
	 * @date 2024/1/19 14:43
	 */
	default void doRetry(DataRetryMqMessageDTO message) {

	}
}
