package com.drstrong.health.third.party.his.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.his.service.HisRemoteApiService;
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
import com.drstrong.health.third.party.remote.api.his.HisRemoteApi;
import io.swagger.annotations.Api;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2023/2/8 17:28
 */
@RestController
@RequestMapping("/inner/his")
@Slf4j
@Api(tags = {"调用HIS的controller"})
public class HisRemoteApiController implements HisRemoteApi {
	@Resource
	HisRemoteApiService hisRemoteApiService;

	@Override
	public Result<Void> diagnosisSync(DiagnosisSyncRequest diagnosisSyncDTO) {
		hisRemoteApiService.diagnosisSync(diagnosisSyncDTO);
		return Result.success();
	}

	@Override
	public Result<Void> drugSync(DrugSyncRequest drugSyncDTO) {
		hisRemoteApiService.drugSync(drugSyncDTO);
		return Result.success();
	}

	@Override
	public Result<Void> departmentSync(DepartmentSyncRequest departmentSyncDTO) {
		hisRemoteApiService.departmentSync(departmentSyncDTO);
		return Result.success();
	}

	@Override
	public Result<Void> frequencySync(FrequencySyncRequest frequencySyncDTO) {
		hisRemoteApiService.frequencySync(frequencySyncDTO);
		return Result.success();
	}

	@Override
	public Result<SubmitOrderVO> submitOrder(SubmitOrderRequest submitOrderRequest) {
		return Result.success(hisRemoteApiService.submitOrder(submitOrderRequest));
	}

	@Override
	public Result<OrderRefundVO> orderRefund(OrderRefundRequest orderRefundRequest) {
		return Result.success(hisRemoteApiService.orderRefund(orderRefundRequest));
	}

	@Override
	public Result<QueryRefundResultVO> queryRefundResult(QueryRefundResultRequest queryRefundResultRequest) {
		return Result.success(hisRemoteApiService.queryRefundResult(queryRefundResultRequest));
	}

	@Override
	public Result<QueryHisPayResultVO> queryPayResult(QueryHisPayResultRequest queryHisPayResultRequest) {
		return Result.success(hisRemoteApiService.queryPayResult(queryHisPayResultRequest));
	}

	@Override
	public Result<Void> checkTrade(CheckTradeRequest checkTradeRequest) {
		// 对明细账时，顺带对总账，不需要单独对总账
//		hisRemoteApiService.checkTrade(checkTradeRequest);
		return Result.success();
	}

	@SneakyThrows
	@Override
	public Result<CheckTradeDetResultVO> checkTradeDet(CheckTradeDetRequest checkTradeDetRequest) {
		return Result.success(hisRemoteApiService.checkTradeDet(checkTradeDetRequest));
	}

	@Override
	public Result<QueryItemMatchVO> queryItemMatch(QueryItemMatchRequest queryItemMatchRequest) {
		return Result.success(hisRemoteApiService.queryItemMatch(queryItemMatchRequest));
	}
}
