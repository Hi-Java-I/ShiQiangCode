package com.drstrong.health.third.party.remote.api.his;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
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
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用于和 HIS 对接的远程接口
 *
 * @author liuqiuyi
 * @date 2023/2/8 17:17
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/his")
public interface HisRemoteApi {

	/**
	 * 4.1.1 疾病与诊断目录 同步
	 *
	 * @param diagnosisSyncDTO 诊断信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@PostMapping(value = "/diagnosis/sync")
	Result<Void> diagnosisSync(@RequestBody DiagnosisSyncRequest diagnosisSyncDTO);

	/**
	 * 4.1.2 药品目录 同步
	 *
	 * @param drugSyncDTO 药品信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@PostMapping(value = "/drug/sync")
	Result<Void> drugSync(@RequestBody DrugSyncRequest drugSyncDTO);

	/**
	 * 4.1.6 科室信息 同步
	 *
	 * @param departmentSyncDTO 科室信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@PostMapping(value = "/department/sync")
	Result<Void> departmentSync(@RequestBody DepartmentSyncRequest departmentSyncDTO);

	/**
	 * 4.1.7 频次信息 同步
	 *
	 * @param frequencySyncDTO 频次信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@PostMapping(value = "/frequency/sync")
	Result<Void> frequencySync(@RequestBody FrequencySyncRequest frequencySyncDTO);

	/**
	 * 4.1.8 支付下单
	 *
	 * @param submitOrderRequest 提交的订单信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/8 17:21
	 */
	@PostMapping(value = "/submit/order")
	Result<SubmitOrderVO> submitOrder(@RequestBody SubmitOrderRequest submitOrderRequest);

	/**
	 * 4.1.12 退款申请
	 *
	 * @param orderRefundRequest 退款的订单信息
	 * @return 结果
	 * @author liuqiuyi
	 * @date 2023/2/9 16:01
	 */
	@PostMapping(value = "/order/refund")
	Result<OrderRefundVO> orderRefund(@RequestBody OrderRefundRequest orderRefundRequest);

	/**
	 * 4.1.13 查询退款结果
	 *
	 * @param queryRefundResultRequest 查询退款信息
	 * @return 退款结果
	 * @author liuqiuyi
	 * @date 2023/2/9 16:05
	 */
	@PostMapping(value = "/query/refund/result")
	Result<QueryRefundResultVO> queryRefundResult(@RequestBody QueryRefundResultRequest queryRefundResultRequest);

	/**
	 * 4.1.15 订单支付结果查询
	 *
	 * @param queryHisPayResultRequest 查询支付结果
	 * @return 查询结果
	 * @author liuqiuyi
	 * @date 2023/2/9 17:00
	 */
	@PostMapping(value = "/query/pay/result")
	Result<QueryHisPayResultVO> queryPayResult(@RequestBody QueryHisPayResultRequest queryHisPayResultRequest);

	/**
	 * 4.1.17 费用结算对总账
	 *
	 * @param checkTradeRequest 对账
	 * @return 查询结果
	 * @author liuqiuyi
	 * @date 2023/2/9 17:00
	 */
	@PostMapping(value = "/check/trade")
	Result<Void> checkTrade(@RequestBody CheckTradeRequest checkTradeRequest);

	/**
	 * 4.1.18 费用结算对明细账
	 *
	 * @param checkTradeDetRequest 对明细
	 * @return 查询结果
	 * @author liuqiuyi
	 * @date 2023/2/9 17:00
	 */
	@PostMapping(value = "/check/trade/det")
	Result<CheckTradeDetResultVO> checkTradeDet(@RequestBody CheckTradeDetRequest checkTradeDetRequest);

	/**
	 * 4.1.20 药品耗材收费项目对照查询
	 *
	 * @author liuqiuyi
	 * @date 2023/4/14 10:17
	 */
	@PostMapping(value = "/queryItemMatch")
	Result<QueryItemMatchVO> queryItemMatch(@RequestBody QueryItemMatchRequest queryItemMatchRequest);
}
