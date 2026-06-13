package com.drstrong.health.message.remote;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.message.fegin.IDoctorAssistantFeignClient;
import com.drstrong.health.message.tccc.response.CallerInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;

@Component
@Slf4j
public class DoctorAssistantFeignPlus {
    @Resource
    private IDoctorAssistantFeignClient doctorAssistantFeignClient;

    public CallerInfoVO getCalleeInfo(String phone){
        try {
            log.info("获取呼叫人信息接口开始，参数为：{}", phone);
            Result<CallerInfoVO> result = doctorAssistantFeignClient.getCalleeInfo(phone);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("获取呼叫人信息接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("获取呼叫人信息接口异常", e);
        }
        return null;
    }
}
