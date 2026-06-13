package com.naiterui.ehp.bs.doctor.controller;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.vo.scale.SurveySendCheckParamVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectScaleRecordFeignPlus;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.service.ISurveyService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 随访量表相关接口
 */
@Api(tags = "V2.1.3 诊后随访相关")
@RestController
@RequestMapping("/surveynew")
@Slf4j
public class SurveyNewController {
    
	@Autowired
	private IPlanService planService;
    @Autowired
    private ISurveyService surveyService;

    
    @ApiOperation("随访量表详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/detail")
    public ResponseVO<SurveyDetailVO> detail(@NotNull(message = "随访量表ID不能为空") @RequestParam Long surveyId) throws BusinessException {
        return PublicService.returnResponseVO(surveyService.getDetail(surveyId));
    }
    
    @ApiOperation(value = "发送前检查", httpMethod = "POST")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "surveyIds", value = "随访量表IDList", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "sendTime", value = "发送时间", required = true, dataType = "date", paramType = "query"),
            @ApiImplicitParam(name = "surveyType", value = "随访量表类型", required = false, dataType = "int", paramType = "query")
    })
    @PostMapping("/sendCheck")
    public ResponseVO<Void> sendCheck(@RequestBody UseSurveyParamVO param) throws BusinessException {
        if (null != param && param.getSurveyId() != null) {
            List<Long> surveyIdList = Optional.ofNullable(param.getSurveyIds()).orElse(new ArrayList<>());
            param.setSurveyIds(surveyIdList);
            surveyIdList.add(param.getSurveyId());
        }
    	if (null == param || CollUtil.isEmpty(param.getSurveyIds()) || null == param.getDoctorId()
    			|| null == param.getPatientId() || null == param.getSendTime()) {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }

        if (surveyService.isSendInWeek(param.getPatientId(), param.getDoctorId(), param.getSurveyIds(), param.getSurveyType(), param.getSendTime())) {
                log.info("提示：最近一周内，已经发送过该随访量表，您可以在患者随访记录中查看详情：{}", param);
                return PublicService.returnResponseVO(ExceptionCodes.SURVEY_NEW_SEND_IN_WEEK_HINT,
                        "提示：最近一周内，已经发送过该随访量表，您可以在患者随访记录中查看详情", null);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "发送量表前检查V2", httpMethod = "POST")
    @PostMapping("/sendCheck/v2")
    public ResponseVO<Void> sendCheckV2(@RequestBody SurveySendCheckParamVO param) throws BusinessException {
        if (surveyService.isSendInWeekV2(param)) {
            log.info("提示：最近一周内，已经发送过该随访量表，您可以在患者随访记录中查看详情：{}", param);
            return PublicService.returnResponseVO(ExceptionCodes.SURVEY_NEW_SEND_IN_WEEK_HINT, "提示：最近一周内，已经发送过该随访量表，您可以在患者随访记录中查看详情", null);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    
    @ApiOperation(value = "发送随访量表", httpMethod = "POST")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "sendTime", value = "发送时间", required = true, dataType = "date", paramType = "query"),
    	@ApiImplicitParam(name = "businessId", value = "健康管家ID", required = false, dataType = "long", paramType = "query")
    })
    @PostMapping("/send")
    public ResponseVO<Void> send(@RequestBody UseSurveyParamVO param) throws BusinessException {
    	if (null == param || null == param.getSurveyId() || null == param.getDoctorId() 
    			|| null == param.getPatientId() || null == param.getSendTime()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
    	planService.saveUseSurvey(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    
    @ApiOperation(value = "健康管家发起的推送列表", httpMethod = "GET")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "status", value = "推送记录状态", required = false, dataType = "int", paramType = "query"), 
    	@ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
    	@ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query") 
    })
    @GetMapping("/sendlist")
    public ResponseVO<PageVO<SurveySendInfo>> sendList(@NotNull(message = "医生ID不能为空") Long doctorId, Integer status,
    		PageParamVO pageParamsVO) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, surveyService.getBusinessSendPage(doctorId, status, pageParamsVO));
    }
    
    @ApiOperation(value = "指定患者的随访量表推送列表", httpMethod = "GET")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
    	@ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("/patientSendList")
    public ResponseVO<PageVO<PatientSurveySendVO>> patientSendList(@RequestParam Long doctorId, 
    		@RequestParam Long patientId, PageParamVO pageParamsVO) throws BusinessException {
        log.info("医助端调用量表列表");
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, 
        		surveyService.getPatientSurveySendPage(doctorId, patientId, pageParamsVO));
    }

    @ApiOperation(tags = "【2.2.0 患者账号合并】",value = "指定患者的随访量表推送列表", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("patient-merge/list")
    public ResponseVO<PageVO<PatientSurveySendVO>> patientSendListPatientMerge(@NotNull(message = "医生ID不能为空") @RequestParam Long doctorId,
                                                                               @NotNull(message = "患者用户中心ID不能为空")@RequestParam Long patientId, PageParamVO pageParamsVO) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,
                surveyService.getPatientSurveySendPageMerge(doctorId, patientId, pageParamsVO));
    }

    @ApiOperation(tags = "【2.2.0 患者账号合并】",value = "活动相关的随访量表推送列表", httpMethod = "POST")
    @PostMapping("patient-merge/activitylist")
    public ResponseVO<PageVO<PatientSurveySendVO>> activityPatientSendList( GaugeQueryVO gaugeQueryVO,
                                                                                PageParamVO pageParamsVO) throws BusinessException {
        pageParamsVO.setNum(100);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,
                surveyService.getPatientSurveySendPagePatientMerge(gaugeQueryVO, pageParamsVO));
    }

    
    @ApiOperation("随访量表推送详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveySendId", value = "推送记录ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/sendDetail")
    public ResponseVO<SurveySendDetailVO> sendDetail(@NotNull(message = "推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, surveyService.getSendDetail(surveySendId));
    }
    
    @ApiOperation("随访量表推送状态")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveySendId", value = "推送记录ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/sendStatus")
    public ResponseVO<Integer> sendStatus(@NotNull(message = "推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, surveyService.getSendStatus(surveySendId));
    }
    
    @ApiOperation("随访量表推送指导建议")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveySendId", value = "随访量表推送记录ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "guidance", value = "指导建议", required = true, dataType = "string", paramType = "query")
    })
    @PostMapping("/guide")
    public ResponseVO<Void> guide(@RequestBody SurveyGuideParamVO param) throws BusinessException {
    	surveyService.guide(param.getSurveySendId(), param.getGuidance());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
