package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.SmsInfoListRequest;
import com.drstrong.health.assistant.model.request.SmsInfoPageRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.model.response.SmsResultVO;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/10/9 15:40
 */
public interface SendSmsService {

    SmsResultVO sendSms(SendSmsRequest sendSmsRequest);

    SmsResultVO checkSendSms(Long ucUserId, Integer role);

    Boolean checkSmsRead(String smsId);

    SmsResultVO cureSendSms(Long reserveId, Long workOrderId);

    List<SmsInfoResponse> smsList(SmsInfoListRequest request);
}
