package com.drstrong.health.order.service;

import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2022/9/27 10:10
 */
public interface IDataRenovateService {

	/**
	 * 用于 erp 组织架构变动后,重新跑尾表的数据使用
	 *
	 * @param subOrderSnList 要修复的子订单集合
	 * @author liuqiuyi
	 * @date 2022/9/27 10:11
	 */
	Integer updateDept(List<String> subOrderSnList);

	/**
	 * 用于出现数据缺失的场景下,手动补充数据
	 *
	 * @param subOrderSnList 子订单编号集合
	 * @author liuqiuyi
	 * @date 2022/9/27 10:11
	 */
	Integer addDept(@RequestBody List<String> subOrderSnList);

	/**
	 * 在已知消息体的情况下,手动重发尾表 MQ 消息
	 *
	 * @author liuqiuyi
	 * @date 2022/9/27 19:30
	 */
	Integer mqReSend(List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents);

	/**
	 * 根据订单编号,手动增加 whole_order_info 数据
	 *
	 * @author liuqiuyi
	 * @date 2022/12/1 15:08
	 */
	void addOrderMongo(Set<String> orderSnList);

	/**
	 * 根据订单编号,手动更新 whole_order_info 中发票和物流信息
	 *
	 * @author liuqiuyi
	 * @date 2022/12/1 16:30
	 */
	void updateMongoOtherInfo(Set<String> orderSnList);

	/**
	 * 数据修复：供应链四期上线完成后，将老系统中未购买的购物车数据同步到新的商城购物车中
	 * <p/> 一次性接口，调用后可删除
	 * <p/> 数据同步范围：西药处方-近24h  健康辅助方-近6个月
	 *
	 * @author liuqiuyi
	 * @date 2023/10/24 14:13
	 */
    void oldCartSync();

	void repairOrderDeptData(String date, Set<String> orderSnList, Boolean currentTime);

	/**
	 * 重新推送订单到供应商,无视订单状态,用于极端场景数据推送
	 *
	 * @author liuqiuyi
	 * @date 2025/2/3 15:34
	 */
	void rePushOrder(List<String> orderSnList);
}
