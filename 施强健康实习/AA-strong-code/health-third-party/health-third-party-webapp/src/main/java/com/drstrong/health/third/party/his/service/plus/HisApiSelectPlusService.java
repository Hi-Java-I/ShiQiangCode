package com.drstrong.health.third.party.his.service.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.payment.model.request.inner.QueryTradeInfoRequest;
import com.drstrong.health.payment.model.response.inner.CommonResponse;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.model.response.inner.QueryByTradeSnBO;
import com.drstrong.health.payment.remote.api.PayFacade;
import com.drstrong.health.third.party.his.feign.InnerFileRemoteFeign;
import com.drstrong.health.third.party.his.feign.InnerOrderRemoteFeign;
import com.drstrong.health.third.party.his.feign.InnerPatientRemoteFeign;
import com.drstrong.health.third.party.his.feign.InnerPaymentRemoteFeign;
import com.drstrong.health.third.party.his.feign.PaymentNotifyFeign;
import com.drstrong.health.third.party.his.feign.model.ByteUploadRequest;
import com.drstrong.health.third.party.model.his.request.OrderRefundConfirmRequest;
import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * @author liuqiuyi
 * @date 2023/2/14 16:51
 */
@Slf4j
@Service
public class HisApiSelectPlusService {
	@Resource
	PatientFacade patientFacade;

	@Resource
	InnerPatientRemoteFeign innerPatientRemoteFeign;

	@Resource
	InnerPaymentRemoteFeign innerPaymentRemoteFeign;

	@Resource
	InnerOrderRemoteFeign innerOrderRemoteFeign;

	@Resource
	InnerFileRemoteFeign innerFileRemoteFeign;

	@Resource
	PayFacade payFacade;

	@Resource
	OrderRemoteApi orderRemoteApi;

	@Resource
	PaymentNotifyFeign paymentNotifyFeign;

	public PatientVO selectByIdCard(String idCard) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		return execute(param -> patientFacade.selectByIdCardUnEncrypt(param), idCard);
		return execute(param -> {
			RouteCallbackRequest<String> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_ACCOUNT);
			return innerPatientRemoteFeign.selectByIdCardUnEncrypt(callbackRequest);
		}, idCard);
	}

	public QueryByTradeSnBO queryByTradeSn(String tradeSn) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		return execute(param -> payFacade.queryByTradeSn(param), tradeSn);
		return execute(param -> {
			RouteCallbackRequest<String> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_BY_TRADESN);
			return innerPaymentRemoteFeign.queryByTradeSn(callbackRequest);
		}, tradeSn);
	}

	public List<QueryByTradeSnBO> queryTradeInfo(QueryTradeInfoRequest queryTradeInfoRequest) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		return execute(param -> payFacade.queryTradeInfo(param), queryTradeInfoRequest);
		return execute(param -> {
			RouteCallbackRequest<QueryTradeInfoRequest> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_TRADE_INFO);
			return innerPaymentRemoteFeign.queryTradeInfo(callbackRequest);
		}, queryTradeInfoRequest);
	}

	public PayQueryResultBO payQuery(String orderSn) {
		log.info("invoke payFacade.payQuery() param:{}", orderSn);
		CommonResponse<PayQueryResultBO> resultBoCommonResponse;
		try {
			// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//			resultBoCommonResponse = payFacade.payQuery(orderSn);

			RouteCallbackRequest<String> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(orderSn);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_PAY_RESULT);
			resultBoCommonResponse = innerPaymentRemoteFeign.payQuery(callbackRequest);
		} catch (Exception e) {
			log.error("调用payFacade.payQuery接口出错,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(orderSn), e);
			throw e;
		}
		if (Objects.isNull(resultBoCommonResponse) || !resultBoCommonResponse.isSuccess()) {
			log.error("调用payFacade.payQuery接口出错,返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(orderSn), JSONUtil.toJsonStr(resultBoCommonResponse));
			throw new BusinessException("调用远程接口出错!");
		}
		return resultBoCommonResponse.getData();
	}

	public OrderExtendResponse queryOrderExtend(QueryOrderExtendRequest queryOrderExtendRequest) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		return execute(param -> orderRemoteApi.queryOrderExtend(param), queryOrderExtendRequest);
		return execute(param -> {
			RouteCallbackRequest<QueryOrderExtendRequest> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_ORDER_EXTEND);
			return innerOrderRemoteFeign.blueGreenQueryOrderExtend(callbackRequest);
		}, queryOrderExtendRequest);
	}

	public void rechargeSettle(RechargeSettleRequest rechargeSettleRequest) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		execute(param -> paymentNotifyFeign.hisPayCallback(param), rechargeSettleRequest);
		execute(param -> {
			RouteCallbackRequest<RechargeSettleRequest> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_PAY_RECHARGESETTLE);
			return innerPaymentRemoteFeign.hisPayCallback(callbackRequest);
		}, rechargeSettleRequest);
	}

	public void hisRefundCallback(OrderRefundConfirmRequest orderRefundConfirmRequest) {
		// FIXME 第一期上线时为了进行蓝绿测试,后续可以使用注释掉的方法
//		execute(param -> paymentNotifyFeign.hisRefundCallback(param), orderRefundConfirmRequest);
		execute(param -> {
			RouteCallbackRequest<OrderRefundConfirmRequest> callbackRequest = new RouteCallbackRequest<>();
			callbackRequest.setRequest(param);
			callbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_HIS_REFUND);
			return innerPaymentRemoteFeign.hisRefundCallback(callbackRequest);
		}, orderRefundConfirmRequest);
	}

	/**
	 * 调用文件上传服务
	 *
	 * @author liuqiuyi
	 * @date 2023/3/6 14:37uploadFile
	 */
	public List<String> uploadFile(Integer type, String filePostfix, byte[] data) {
		com.drstrong.health.common.model.CommonResponse<List<String>> listCommonResponse;
		try {
			listCommonResponse = innerFileRemoteFeign.uploadWithFiles(new ByteUploadRequest(type, filePostfix, data));
		} catch (Exception e) {
			log.error("调用文件服务远程接口出错,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(type), e);
			throw e;
		}
		if (Objects.isNull(listCommonResponse) || !listCommonResponse.isSuccess()) {
			log.error("调用文件服务远程接口出错,返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(type), JSONUtil.toJsonStr(listCommonResponse));
			throw new BusinessException("调用文件服务远程接口出错!");
		}
		return listCommonResponse.getData();
	}

	public <T, R> R execute(Function<T, Result<R>> function, T hisApiCommonDTO) {
		log.info("调用远程接口的参数为:{}", JSONUtil.toJsonStr(hisApiCommonDTO));
		Result<R> result;
		try {
			result = function.apply(hisApiCommonDTO);
		} catch (Exception e) {
			log.error("调用远程接口出错,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(hisApiCommonDTO), e);
			throw e;
		}
		if (Objects.isNull(result) || !result.isSuccess()) {
			log.error("调用远程接口出错,返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(hisApiCommonDTO), JSONUtil.toJsonStr(result));
			throw new BusinessException("调用远程接口出错!");
		}
		return result.getData();
	}
}
