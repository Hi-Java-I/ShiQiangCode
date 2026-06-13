package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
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
@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAssistantFeignClient {

    @GetMapping("inner/assistant/getAllStaffInfoByDptList")
    List<UserInfoVo> getAllStaffInfoByDptList(@RequestParam("dptIds") List<Long> dptIds);

}
