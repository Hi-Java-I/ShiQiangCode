package com.drstrong.health.third.party.payment.service;

import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.payment.model.request.third.MpRefundCallbackRequest;

import javax.servlet.http.HttpServletRequest;

/**
 * @author zkp
 */
public interface IPaymentService {

    String wxPayCallback(String channelSn, HttpServletRequest request);

    String wxRefundCallback(String channelSn, HttpServletRequest request);

    String mpPayCallback(MpPayCallbackRequest request);

    String mpRefundCallback(MpRefundCallbackRequest request);

    String zfbPayCallback(String channelSn, HttpServletRequest request);
}
