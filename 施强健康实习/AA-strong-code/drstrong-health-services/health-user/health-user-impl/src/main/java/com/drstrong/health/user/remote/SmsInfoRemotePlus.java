package com.drstrong.health.user.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.remote.api.sms.SmsInfoRemoteApi;
import com.drstrong.health.assistant.remote.api.sms.SmsInfoRemoteInnerApi;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 短信发送信息 feign plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 21:18 2025/3/18
 * @description ：短信发送信息 feign plus
 */
@Component
@Slf4j
public class SmsInfoRemotePlus {

    @Resource
    private SmsInfoRemoteApi smsInfoRemoteApi;

    @Resource
    private SmsInfoRemoteInnerApi smsInfoRemoteInnerApi;

    public List<SmsInfoResponse> getSmsInfoByDp(Long sendPersonId, Long doctorId, Long patientId, Date startTime, Date endTime, String templateId) {
        try {
            Result<List<SmsInfoResponse>> result = smsInfoRemoteApi.getSmsInfoByDp(sendPersonId, doctorId, patientId, startTime, endTime, templateId);
            if (!result.getSuccess()) {
                log.error("查询短信记录接口错误，sendUser={},doctorId={},patientId={},startTime={},endTime={},templateId:{},result:{}", sendPersonId, doctorId, patientId, startTime, endTime, templateId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("查询短信记录接口成功，sendUser={},doctorId={},patientId={},startTime={},endTime={},templateId:{},result:{}", sendPersonId, doctorId, patientId, startTime, endTime, templateId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("查询短信记录接口错误，sendUser={},doctorId={},patientId={},startTime={},endTime={},templateId:{}, error:{}", sendPersonId, doctorId, patientId, startTime, endTime, templateId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public SmsResultVO sendSms(SendSmsRequest sendSmsRequest) {
        try {
            com.drstrong.health.common.model.Result<SmsResultVO> result = smsInfoRemoteInnerApi.sendSms(sendSmsRequest);
            if (!result.isSuccess()) {
                log.error("[DoctorAssistant服务调用异常:smsInfoRemoteInnerApi.sendSms] request :{},result:{}", sendSmsRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("[DoctorAssistant服务调用成功:smsInfoRemoteInnerApi.sendSms] request :{},result:{}", sendSmsRequest, result);
            return result.getData();
        }catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:smsInfoRemoteInnerApi.sendSms] request :{},error:{}", sendSmsRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
