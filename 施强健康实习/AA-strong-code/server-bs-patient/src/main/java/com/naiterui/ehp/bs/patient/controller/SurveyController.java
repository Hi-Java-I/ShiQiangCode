package com.naiterui.ehp.bs.patient.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.SurveyInfoResponse;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.CureFeignClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.patient.service.ISurveyService;
import com.naiterui.ehp.bs.patient.vo.scale.SurveyResultVO;
import com.naiterui.ehp.bs.patient.vo.scale.SurveySendVO;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyAnswerParam;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyDetailVO;
import com.naiterui.ehp.bs.patient.vo.survey.SurveySendDetailVO;
import com.naiterui.ehp.bs.wechat.service.IWebAuthorizeApiService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 诊后随访相关接口
 *
 * @author gaoliangliang
 */
@Slf4j
@Api(tags = "V2.1.3 诊后随访相关")
@RestController
@RequestMapping("survey")
public class SurveyController {

    private static final int DEFAULT_CODE_EXPIRE = 15;

    @Autowired
    private DoctorFeignClient doctorFeignClient;
    @Autowired
    private IWebAuthorizeApiService webAuthorizeApiService;
    @Autowired
	private ISurveyService surveyService;

    @Autowired
    private CureFeignClient cureFeignClient;

    @PostMapping("result")
    @ApiOperation(value = "问卷结果详情", notes = "问卷结果详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recordId", value = "问卷发送记录ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<SurveyResultVO> resultQaDetails(@NotNull(message = "问卷ID不能为null") @RequestParam(name = "recordId") Long recordId) {
        log.info("患者端获取量表填写问卷 请求参数：recordId = {}", recordId);
        SurveyResultVO surveyResultVO = doctorFeignClient.surveyResult(recordId);
        return PublicService.returnResponseVO(surveyResultVO);
    }

    @RequestMapping("redirect/{recordId}")
    public void surveyRedirect(HttpServletResponse response, String code, String state, @PathVariable Long recordId, Integer agencyId) throws IOException {
        String openId = webAuthorizeApiService.codeForOpenId(agencyId, code);
        if (openId != null) {
            String md5Code = MD5.md5(code);
            RedisUtil.valueOps().setEx(md5Code, openId, DEFAULT_CODE_EXPIRE);

            SurveySendVO surveySendVO = doctorFeignClient.surveyInfo(recordId);
            log.info("surveyRedirect INFO ; recordId={},surveySendVO={}", recordId, surveySendVO);
            
            String aimUrl = PatientJumperEnum.EMPTY.encodeCodeUrl(null, md5Code);
            if (surveySendVO != null) {
            	if (surveySendVO.getSurveyNew()) {
            		aimUrl = StringUtils.defaultString(surveySendVO.getAimUrl(), aimUrl);
            	} else {
            		if (surveySendVO.getAnswered()) {
                        aimUrl = PatientJumperEnum.SUVERY_RESULT.encodeCodeUrl(recordId + "", md5Code);
                    } else {
                        aimUrl = StringUtils.defaultString(surveySendVO.getAimUrl(), aimUrl);
                    }
            	}
            }
            response.sendRedirect(aimUrl);
        }
    }
    
    @ApiOperation("随访量表详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/detail")
    public ResponseVO<SurveyDetailVO> detail(@NotNull(message = "随访量表ID不能为空") @RequestParam Long surveyId) throws BusinessException {
        return PublicService.returnResponseVO(doctorFeignClient.surveyDetail(surveyId));
    }
    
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
    public ResponseVO<Void> answer(@RequestBody SurveyAnswerParam param) throws BusinessException {
    	surveyService.answer(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation("随访量表推送详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveyId", value = "随访量表推送记录ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/sendDetail")
    public ResponseVO<SurveySendDetailVO> sendDetail(@NotNull(message = "随访量表推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
        SurveySendDetailVO sendDetailVO = doctorFeignClient.surveySendDetail(surveySendId);
        //查询复诊提醒内容，方便前端复用页面，后端用一个接口
        String remindContent = cureFeignClient.getRemindContentBySurveySendId(surveySendId);
        sendDetailVO.setReConsultRemindContent(remindContent);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, sendDetailVO);
    }

    @ApiOperation("患者点击卡片消息选择疾病")
    @PostMapping("/selectIllness")
    public ResponseVO<Void> selectIllness(@NotNull(message = "消息id不能为空")  @RequestParam("msgId") Long msgId, @NotNull(message = "选择疾病不能为空") @RequestParam("illnessName") String illnessName) {
        surveyService.selectIllness(msgId, illnessName);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @ApiOperation("查询健康旧问卷url")
    @GetMapping("/old/answer")
    public Result<Map<Long, SurveyInfoResponse>> selectOldAnswer(@NotNull(message = "旧问卷填充ID不能为空")  @RequestParam("surveyIdList") List<Long> surveyIdList) {
        return Result.success(surveyService.selectOldAnswer(surveyIdList));
    }
}
