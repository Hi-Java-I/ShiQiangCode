package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.tccc.response.CallerInfoVO;
import com.drstrong.health.message.tccc.response.UserInfoVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Assistant服务调用
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/29
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface IDoctorAssistantFeignClient {

    @GetMapping("/inner/tccc/get-caller-info")
    Result<CallerInfoVO> getCalleeInfo(@RequestParam("phone") String phone);

}
