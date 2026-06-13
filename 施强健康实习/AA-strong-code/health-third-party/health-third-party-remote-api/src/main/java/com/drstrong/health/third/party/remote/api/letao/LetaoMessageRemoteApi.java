package com.drstrong.health.third.party.remote.api.letao;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.MessageReadRequest;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 19:44
 */
@Api(tags = "乐桃API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/letao/api/message")
public interface LetaoMessageRemoteApi {

    @ApiOperation(value = "批量发送消息", notes = "批量发送消息", httpMethod = "POST")
    @PostMapping("/sendBatch")
    Result<String> sendBatch(@RequestBody MessageSendBatchRequest messageSendBatchRequest);

    @ApiOperation(value = "已读", notes = "已读", httpMethod = "POST")
    @PostMapping("/read")
    Result<Boolean> read(@RequestBody MessageReadRequest messageReadRequest);

}
