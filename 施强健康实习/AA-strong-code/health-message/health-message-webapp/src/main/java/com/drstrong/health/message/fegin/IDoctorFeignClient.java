package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * doctor服务调用
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/29
 */
@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface IDoctorFeignClient {

    @PostMapping("/inner/doctor/valid/get")
    Result<PageResult<Long>> getValid(@RequestBody PageRequestDTO pageRequestDTO);

    @ApiOperation(value = "发送医生系统通知", notes = "发送系统通知", httpMethod = "POST")
    @PostMapping(value = "/inner/notify/doctor/system/send")
    Result<Void> sendDoctorNotice(@RequestBody NoticePushMqRequest noticePushMqRequest);

    @ApiOperation(value = "发送医生系统通知(对接中台)", notes = "发送系统通知", httpMethod = "POST")
    @PostMapping(value = "/inner/notify/doctor/system/send/to/middleGround")
    Result<Long> sendDoctorNoticeToMiddleGround(@RequestBody NoticePushMqRequest noticePushMqRequest);
}
