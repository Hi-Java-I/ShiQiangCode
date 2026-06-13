package com.drstrong.health.third.party.his.service;

import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.QueryAccountRequest;
import com.drstrong.health.third.party.model.his.request.QueryOrgTipsRequest;
import com.drstrong.health.third.party.model.his.request.QueryPayResultRequest;
import com.drstrong.health.third.party.model.his.request.QueryUnsettleListRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import com.drstrong.health.third.party.model.his.vo.QueryAccountVO;
import com.drstrong.health.third.party.model.his.vo.QueryOrgTipsResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryPayResultVO;
import com.drstrong.health.third.party.model.his.vo.QueryUnsettleListVO;

public interface HisPayBusinessService {
	/**
	 * 4.1.9 查询患者账户信息
	 *
	 * @author liuqiuyi
	 * @date 2023/2/14 16:25
	 */
	QueryAccountVO queryAccount(QueryAccountRequest queryAccountRequest);

	/**
	 * 4.1.10 查询患者待缴费费用列表
	 *
	 * @author liuqiuyi
	 * @date 2023/2/14 17:06
	 */
	QueryUnsettleListVO queryUnsettleList(QueryUnsettleListRequest queryUnsettleListRequest);

	/**
	 * 4.1.11 机构结算确认
	 *
	 * @author liuqiuyi
	 * @date 2023/2/16 14:48
	 */
	void rechargeSettle(RechargeSettleRequest rechargeSettleRequest);

	/**
	 * 4.1.14 结算结果查询
	 *
	 * @author liuqiuyi
	 * @date 2023/2/16 17:53
	 */
	QueryPayResultVO queryPayResult(QueryPayResultRequest queryPayResultRequest);

	/**
	 * 4.1.16 机构退款确认
	 *
	 * @author liuqiuyi
	 * @date 2023/2/17 11:20
	 */
	void refundConfirm(OrderRefundConfirmRequest orderRefundConfirmRequest);

	/**
	 * 4.1.19查询机构提醒
	 *
	 * @author liuqiuyi
	 * @date 2023/2/27 20:59
	 */
	QueryOrgTipsResultVO queryOrgTips(QueryOrgTipsRequest queryOrgTipsRequest);
}
