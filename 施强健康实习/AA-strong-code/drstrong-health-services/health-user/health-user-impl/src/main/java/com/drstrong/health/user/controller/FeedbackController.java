package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.FeedbackFacade;
import com.drstrong.health.user.service.feedback.IFeedbackService;
import com.drstrong.health.user.vo.FeedbackVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: zkp
 * @date: 2021/9/4
 */


@Slf4j
@RestController
@RequestMapping(value = "/user/feedback")
@Api(tags = "用户反馈 API")
public class FeedbackController implements FeedbackFacade {

    @Autowired
    IFeedbackService feedbackService;


    @Override
    public Result<Void> addFeedback(@RequestBody FeedbackVO feedbackVO) {
        log.info("新增用户反馈:{}", feedbackVO);
        return feedbackService.add(feedbackVO);
    }
}
