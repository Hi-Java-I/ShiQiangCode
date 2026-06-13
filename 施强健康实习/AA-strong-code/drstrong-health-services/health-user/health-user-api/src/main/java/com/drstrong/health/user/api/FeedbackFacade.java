package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.FeedbackVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author: zkp
 * @date: 2021/9/7
 */

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/feedback")
@Api(tags = " 用户反馈API")
public interface FeedbackFacade {

    @ApiOperation(value = "新增用户反馈", notes = "新增用户反馈", httpMethod = "POST")
    @PostMapping("/add")
    Result<Void> addFeedback(@RequestBody FeedbackVO feedbackVO);
}
