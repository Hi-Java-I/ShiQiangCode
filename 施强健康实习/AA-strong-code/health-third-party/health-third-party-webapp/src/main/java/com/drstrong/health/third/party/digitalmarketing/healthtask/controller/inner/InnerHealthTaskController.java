package com.drstrong.health.third.party.digitalmarketing.healthtask.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.digitalmarketing.healthtask.service.IHealthTaskService;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.BuildThirdPartyUrlRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/4/7 19:24
 * @ClassName: InnerHealthTaskController
 * @Description : 内部Controller
 */
@RestController
@RequestMapping("/inner/healthtask")
@Slf4j
@Api(tags = {"施强健康内部调用的controller"})
public class InnerHealthTaskController {

    @Resource
    private IHealthTaskService healthTaskService;

    @PostMapping("/buildThirdPartyBacklogUrl")
    @ApiOperation(value = "拼接三方免登录URL")
    public Result<BuildThirdPartyUrlResponse> buildThirdPartyUrl(@RequestBody BuildThirdPartyUrlRequest request) throws Exception {
        return Result.success(healthTaskService.buildThirdPartyUrl(request.getThirdPartyType(), request.getUsername(), request.getMobile(), request.getThirdPartyUrl()));
    }

}
