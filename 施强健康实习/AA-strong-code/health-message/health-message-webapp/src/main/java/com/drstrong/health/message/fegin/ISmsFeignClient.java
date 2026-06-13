package com.drstrong.health.message.fegin;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.sms.MessageResponseVO;
import com.drstrong.health.common.vo.sms.SendInfoParamVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.HEALTH_SMS)
public interface ISmsFeignClient {

    @PostMapping("/inner/api/message/singlesend")
    Result<MessageResponseVO> sendSms(@RequestBody SendInfoParamVO sendInfoParamVO);

}
