package com.drstrong.health.third.party.his.controller;

import com.drstrong.health.third.party.his.aop.HisApiError;
import com.drstrong.health.third.party.his.model.HisRequest;
import com.drstrong.health.third.party.his.model.HisResult;
import com.drstrong.health.third.party.his.service.HisPayBusinessService;
import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.QueryAccountRequest;
import com.drstrong.health.third.party.model.his.request.QueryOrgTipsRequest;
import com.drstrong.health.third.party.model.his.request.QueryPayResultRequest;
import com.drstrong.health.third.party.model.his.request.QueryUnsettleListRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import com.drstrong.health.third.party.model.his.vo.HisApiResponseCommonVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 提供给 HIS 调用的 controller
 * <p>接口路径等不要随意更改,以 HIS 给出的文档为准 </>
 *
 * @author liuqiuyi
 * @date 2023/2/9 10:28
 */
@RestController
@RequestMapping("/api")
@Slf4j
@Validated
@HisApiError
@Api(tags = {"提供给 HIS 调用的 controller"})
public class HisPayBusinessController {
	@Resource
	HisPayBusinessService hisPayBusinessService;

	/**
	 * 4.1.9 查询患者账户信息
	 *
	 * @author liuqiuyi
	 * @date 2023/2/14 16:22
	 */
	@PostMapping("/queryAccount")
	public HisResult queryAccount(@RequestBody @Valid HisRequest hisRequest) {
        return HisResult.success(hisPayBusinessService.queryAccount(hisRequest.convert(QueryAccountRequest.class)));
	}

	/**
	 * 4.1.10 查询患者待缴费费用列表
	 *
	 * @author liuqiuyi
	 * @date 2023/2/14 17:06
	 */
	@PostMapping("/queryUnsettleList")
	public HisResult queryUnsettleList(@RequestBody @Valid HisRequest hisRequest) {
		return HisResult.success(hisPayBusinessService.queryUnsettleList(hisRequest.convert(QueryUnsettleListRequest.class)));
	}

	/**
	 * 4.1.11 机构结算确认
	 *
	 * @author liuqiuyi
	 * @date 2023/2/16 14:48
	 */
	@PostMapping("/rechargeSettle")
	public HisResult rechargeSettle(@RequestBody @Valid HisRequest hisRequest) {
		hisPayBusinessService.rechargeSettle(hisRequest.convert(RechargeSettleRequest.class));
		return HisResult.success(new HisApiResponseCommonVO(HisApiResponseCommonVO.SUCCESS, ""));
	}

	/**
	 * 4.1.14 结算结果查询
	 *
	 * @author liuqiuyi
	 * @date 2023/2/16 17:50
	 */
	@PostMapping("/queryPayResult")
	public HisResult queryPayResult(@RequestBody @Valid HisRequest hisRequest) {
		return HisResult.success(hisPayBusinessService.queryPayResult(hisRequest.convert(QueryPayResultRequest.class)));
	}

	/**
	 * 4.1.16 机构退款确认
	 *
	 * @author liuqiuyi
	 * @date 2023/2/17 11:20
	 */
	@PostMapping("/refundConfirm")
	public HisResult refundConfirm(@RequestBody @Valid HisRequest hisRequest) {
		hisPayBusinessService.refundConfirm(hisRequest.convert(OrderRefundConfirmRequest.class));
		return HisResult.success(new HisApiResponseCommonVO(HisApiResponseCommonVO.SUCCESS, ""));
	}

	/**
	 * 4.1.19查询机构提醒
	 *
	 * @author liuqiuyi
	 * @date 2023/2/27 20:37
	 */
	@PostMapping("/queryOrgTips")
	public HisResult queryOrgTips(@RequestBody @Valid HisRequest hisRequest) {
		return HisResult.success(hisPayBusinessService.queryOrgTips(hisRequest.convert(QueryOrgTipsRequest.class)));
	}
}
