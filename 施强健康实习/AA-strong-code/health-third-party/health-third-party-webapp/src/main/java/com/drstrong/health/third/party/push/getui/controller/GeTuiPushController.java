package com.drstrong.health.third.party.push.getui.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.push.getui.dto.GeTuiResult;
import com.drstrong.health.third.party.push.getui.service.IPushService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.drstrong.health.third.party.remote.api.push.getui.GeTuiPushRemoteApi;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 17:36
 */
@RestController
@RequestMapping("/inner/push/getui")
@Slf4j
public class GeTuiPushController implements GeTuiPushRemoteApi {

    @Resource(name = "geTuiPushServiceImpl")
    private IPushService geTuiPushServiceImpl;

    @PostMapping("/single/cid")
    @ApiOperation(value = "执行cid单推", httpMethod = "POST")
    public Result<Void> singleCid(@RequestBody SingleCidRequest singleCidRequest) {
        return convertToResult(geTuiPushServiceImpl.singleCid(singleCidRequest));
    }

    @PostMapping("/single/batch/cid")
    @ApiOperation(value = "执行cid批量单推", httpMethod = "POST")
    public Result<Void> singleBatchCid(@RequestBody List<SingleCidRequest> singleBatchCidRequest) {
        return convertToResult(geTuiPushServiceImpl.singleBatchCid(singleBatchCidRequest));
    }

    public <T> Result<T> convertToResult(GeTuiResult<T> geTiuResult) {
        if (null == geTiuResult) {
            return Result.failed("geTuiAuthServiceImpl未获取到结果");
        }
        return geTiuResult.isSuccess() ? Result.success(geTiuResult.getData(), geTiuResult.getMsg()) : Result.failed(geTiuResult.getData(), geTiuResult.getMsg());
    }

}
