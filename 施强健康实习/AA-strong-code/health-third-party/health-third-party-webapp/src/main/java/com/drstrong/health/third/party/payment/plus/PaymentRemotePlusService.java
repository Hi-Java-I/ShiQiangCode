package com.drstrong.health.third.party.payment.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.payment.model.request.third.MpRefundCallbackRequest;
import com.drstrong.health.payment.model.request.zfb.AliPayCallbackRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.payment.remote.PaymentRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

@Service
@Slf4j
public class PaymentRemotePlusService {

	@Autowired
	private PaymentRemoteApi paymentRemoteApi;

	public String wxPayCallback(String channelSn, HttpServletRequest request){
		log.info("invoke PaymentRemoteService.wxPayCallback() channelSn:{}", channelSn);
		String result;
		try {
			result = paymentRemoteApi.wxPayCallback(channelSn, request);
		} catch (Exception e){
			log.error("invoke PaymentRemoteService.wxPayCallback() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		return result;
	}


	public String wxRefundCallback(String channelSn, HttpServletRequest request){
		log.info("invoke PaymentRemoteService.wxRefundCallback() channelSn:{}", channelSn);
		String result;
		try {
			result = paymentRemoteApi.wxRefundCallback(channelSn, request);
		} catch (Exception e){
			log.error("invoke PaymentRemoteService.wxRefundCallback() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		return result;
	}


	public String mpPayCallback(MpPayCallbackRequest request){
		log.info("invoke PaymentRemoteService.mpPayCallback() request:{}", request);
		String result;
		try {
			RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
			routeCallbackRequest.setRequest(request);
			routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_MIDDLE_PLATFORM_PAY);
			result = paymentRemoteApi.mpPayCallback(routeCallbackRequest);
		} catch (Exception e){
			log.error("invoke PaymentRemoteService.mpPayCallback() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		return result;
	}


	public String mpRefundCallback(MpRefundCallbackRequest request){
		log.info("invoke PaymentRemoteService.mpRefundCallback() MpRefundCallbackRequest:{}", request);
		String result;
		try {
			RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
			routeCallbackRequest.setRequest(request);
			routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_MIDDLE_PLATFORM_REFUND);
			result = paymentRemoteApi.mpRefundCallback(routeCallbackRequest);
		} catch (Exception e){
			log.error("invoke PaymentRemoteService.mpRefundCallback() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		return result;
	}

	public String zfbPayCallback(AliPayCallbackRequest aliPayCallbackRequest) {
		log.info("invoke PaymentRemoteService.zfbPayCallback() request:{}", aliPayCallbackRequest);
		String result;
		try {
			RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
			routeCallbackRequest.setRequest(aliPayCallbackRequest);
			routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_ALI_PAY);
			result = paymentRemoteApi.zfbPayCallback(routeCallbackRequest);
		} catch (Exception e){
			log.error("invoke PaymentRemoteService.zfbPayCallback() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		return result;
	}
}
