package com.drstrong.health.datasync.service.mall.order;

import com.drstrong.health.datasync.model.ehp.entity.ErpDataRepairRequest;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.model.mall.order.event.MallOrderDataCheckEvent;

import java.util.List;
import java.util.Set;

public interface IMallOrderService {
	/**
	 * 执行数据对比
	 *
	 * @param orderDataCheckRequest 数据对比入参
	 * @return 任务 id
	 * @author liuqiuyi
	 * @date 2022/11/28 14:25
	 */
	String checkOrderInfo(OrderDataCheckRequest orderDataCheckRequest);

	/**
	 * 异步执行对比的方法
	 *
	 * @param dataCheckEvent 参数
	 * @author liuqiuyi
	 * @date 2022/11/28 14:26
	 */
	void doDateCheck(MallOrderDataCheckEvent dataCheckEvent);

	/**
	 * 删除迁移的数据
	 *
	 * @author liuqiuyi
	 * @date 2022/11/30 16:24
	 */
	void deleteMoveData(OrderDataCheckRequest orderDataCheckRequest);

	/**
	 * 订单 sku 占用库存校准
	 *
	 * @author liuqiuyi
	 * @date 2024/2/7 15:56
	 */
	void orderStockVerify();

	/**
	 * 20250613 协定方售后明细异常数据处理
	 * https://txnbzwmryle.feishu.cn/wiki/MfgFwIVNli882wkTmoscawz8nXb?docs_banner_login=
	 *
	 * @author liuqiuyi
	 * @date 2025/6/13 10:18
	 */
	void repairPostSaleOrderItem(Set<String> mallPostSaleSnList);

	/**
	 * 20250630 erp 数据修复
	 *
	 * @author liuqiuyi
	 * @date 2025/6/30 21:32
	 */
	void erpDataRepair(List<ErpDataRepairRequest> erpDataRepairRequestList);
}
