package com.drstrong.health.third.party.route.parse.impl;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.model.dto.SmsExtendDTO;
import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 华为云短信结果回调解析
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:09 2024/10/11
 * @Description：华为云短信结果回调解析
 * @Modified By：
 */
@Slf4j
@Component("HuaweiSmsResultParse")
public class HuaweiSmsResultParseImpl implements IParseStrategy {
    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if(!Objects.equals(RouteConstant.CALLBACK_TYPE_HUAWEI_SMS_RESULT, request.getCallbackType())){
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        SmsInfoCallBackRequest smsInfoCallBackRequest = (SmsInfoCallBackRequest)request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_HUAWEI_SMS_RESULT, smsInfoCallBackRequest.getExtend());
    }
}
