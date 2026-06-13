package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.SurveyAnswerParam;
import com.drstrong.health.user.vo.survery.SurveyDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author: zkp
 * @date: 2021/9/7
 */

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/survey")
@Api(tags = "随访问卷API")
public interface SurveyFacade {


    @ApiOperation(value = "随访量表详情", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "surveySendId", value = "随访量表发送ID", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/detail")
    Result<SurveyDetailVO> getSurveyDetail(@RequestParam Long surveyId, @RequestParam Long surveySendId);


    @ApiOperation(value = "随访量表回答", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "surveySendId", value = "随访量表推送记录ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "writingStartTime", value = "填写随访量表开始时间", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "items.questionId", value = "问题ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "items.answerOrder", value = "选项排序号", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "items.answerDetail", value = "答案详情", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "items.answerScore", value = "答案得分", required = true, dataType = "int", paramType = "query"),
    })
    @PostMapping("/answer")
    Result<Void> answer(@RequestBody SurveyAnswerParam param);
}
