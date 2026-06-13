package com.drstrong.health.third.party.his.service;


import com.drstrong.health.third.party.model.his.request.CheckTradeDetRequest;
import com.drstrong.health.third.party.model.his.request.CheckTradeRequest;
import com.drstrong.health.third.party.model.his.request.DepartmentSyncRequest;
import com.drstrong.health.third.party.model.his.request.DiagnosisSyncRequest;
import com.drstrong.health.third.party.model.his.request.DrugSyncRequest;
import com.drstrong.health.third.party.model.his.request.FrequencySyncRequest;
import com.drstrong.health.third.party.model.his.request.OrderRefundRequest;
import com.drstrong.health.third.party.model.his.request.QueryHisPayResultRequest;
import com.drstrong.health.third.party.model.his.request.QueryItemMatchRequest;
import com.drstrong.health.third.party.model.his.request.QueryRefundResultRequest;
import com.drstrong.health.third.party.model.his.request.SubmitOrderRequest;
import com.drstrong.health.third.party.model.his.vo.CheckTradeDetResultVO;
import com.drstrong.health.third.party.model.his.vo.OrderRefundVO;
import com.drstrong.health.third.party.model.his.vo.QueryHisPayResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryItemMatchVO;
import com.drstrong.health.third.party.model.his.vo.QueryRefundResultVO;
import com.drstrong.health.third.party.model.his.vo.SubmitOrderVO;

/**
 * HIS 远程接口调用
 *
 * @author liuqiuyi
 * @date 2023/2/8 17:34
 */
public interface HisRemoteApiService {
	/**
	 * 4.1.1 疾病与诊断目录 同步
	 *
	 * @param diagnosisSyncDTO 诊断信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	void diagnosisSync(DiagnosisSyncRequest diagnosisSyncDTO);

	/**
	 * 4.1.2 药品目录 同步
	 *
	 * @param drugSyncDTO 药品信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	void drugSync(DrugSyncRequest drugSyncDTO);

	/**
	 * 4.1.6 科室信息 同步
	 *
	 * @param departmentSyncDTO 科室信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	void departmentSync(DepartmentSyncRequest departmentSyncDTO);

	/**
	 * 4.1.7 频次信息 同步
	 *
	 * @param frequencySyncDTO 频次信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	void frequencySync(FrequencySyncRequest frequencySyncDTO);

	/**
	 * 4.1.8 支付下单
	 *
	 * @param submitOrderRequest 提交订单
	 * @return 响应结果
	 * @author liuqiuyi
	 * @date 2023/2/9 15:57
	 */
	SubmitOrderVO submitOrder(SubmitOrderRequest submitOrderRequest);

	/**
	 * 4.1.12 退款申请
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 17:18
	 */
	OrderRefundVO orderRefund(OrderRefundRequest orderRefundRequest);

	/**
	 * 4.1.13 查询退款结果
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 17:19
	 */
	QueryRefundResultVO queryRefundResult(QueryRefundResultRequest queryRefundResultRequest);

	/**
	 * 4.1.15 订单支付结果查询
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 17:19
	 */
	QueryHisPayResultVO queryPayResult(QueryHisPayResultRequest queryHisPayResultRequest);

	/**
	 * 4.1.17 费用结算对总账
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 17:22
	 */
	void checkTrade(CheckTradeRequest checkTradeRequest);
	
	/**
	 * 4.1.18 费用结算对明细账
	 *
	 * @author liuqiuyi
	 * @date 2023/3/6 11:37
	 */
	CheckTradeDetResultVO checkTradeDet(CheckTradeDetRequest checkTradeDetRequest) throws Exception;

	/**
	 * 4.1.20 药品耗材收费项目对照查询
	 *
	 * @author liuqiuyi
	 * @date 2023/4/14 10:18
	 */
	QueryItemMatchVO queryItemMatch(QueryItemMatchRequest queryItemMatchRequest);
}
