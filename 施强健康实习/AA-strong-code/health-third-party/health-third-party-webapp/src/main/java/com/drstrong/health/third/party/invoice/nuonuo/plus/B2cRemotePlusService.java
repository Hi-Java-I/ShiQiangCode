package com.drstrong.health.third.party.invoice.nuonuo.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.third.party.invoice.nuonuo.remote.B2CRemoteApi;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Slf4j
public class B2cRemotePlusService {

	@Autowired
	private B2CRemoteApi b2CRemoteApi;

	public NuonuoResponse nuonuoInvoiceCallback(InvoiceCallbackRequest request){
		if (Objects.isNull(request)) {
			return new NuonuoResponse();
		}
		log.info("invoke b2cRemoteService.sendNuoNuo() param:{}", request);
		Result<NuonuoResponse> result;
		try {
			RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
			routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_NUONUO_INVOICE);
			routeCallbackRequest.setRequest(request);
			result = b2CRemoteApi.nuonuoInvoiceCallback(routeCallbackRequest);
		} catch (Exception e){
			log.error("invoke b2CRemoteApi.nuonuoInvoiceCallback(request) an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		if (Objects.isNull(result) || !result.isSuccess()) {
			log.error("invoke b2CRemoteApi.nuonuoInvoiceCallback(request) result is error! result:{}", result);
			throw new BusinessException(result.getMsg());
		}
		return result.getData();
	}




}
