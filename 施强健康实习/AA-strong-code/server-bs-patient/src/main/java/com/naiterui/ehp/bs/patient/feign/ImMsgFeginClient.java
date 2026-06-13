package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author huangpeng
 * @description ImGroupFeginClient
 * @since 2025/8/13
 */
@FeignClient(name = ServiceNameConstants.HEALTH_IM)
public interface ImMsgFeginClient {

    @PostMapping("/im/inner/messages/getChatRecordByMsgIds")
    @ApiOperation(value = "批量获取im消息", httpMethod = "POST")
     CommonResponse<List<ImMsgRecordVO>> getChatRecordByMsgIds(@RequestBody List<Long> msgIds);
}
