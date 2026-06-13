package com.naiterui.ehp.bs.doctor.controller;

import java.util.List;

import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientPlanFinishDetailVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientSurveyInfoVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PlanDetailVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PlanVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyResultVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UsePlanParamVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UseSurveyParamVO;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * <pre>
 * 问卷调查相关接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午2:54
 * @since 1.0.0
 */
@Slf4j
@Api(tags = "V2.0 诊后随访相关")
@RestController
@RequestMapping("/survey")
public class SurveyController {

    @Autowired
    private IPlanService planService;

    /**
     * 医生随访计划列表
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "医生随访计划列表", notes = "医生随访计划列表", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    @GetMapping(value = "/plan/list")
    @ResponseBody
    public ResponseVO<List<PlanVO>> planList(Long doctorId) throws BusinessException {
        log.info("获取医生随访计划列表， {}", doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.planList(doctorId));
    }

    /**
     * 新增/编辑随访计划
     *
     * @param param
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "新增/编辑随访计划", notes = "新增/编辑随访计划", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    @PostMapping(value = "/plan/saveOrUpdate")
    @ResponseBody
    public ResponseVO<Void> saveOrUpdatePlan(@RequestBody PlanDetailVO param) throws BusinessException {
        log.info("新增/编辑 随访计划, {}", param.toString());
        planService.saveOrUpdatePlan(param, param.getDoctorId());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 计划详情
     *
     * @param id
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "计划详情", notes = "计划详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "计划ID", required = true, dataType = "long", paramType = "query") })
    @GetMapping(value = "/plan/detail")
    @ResponseBody
    public ResponseVO<PlanDetailVO> planDetail(@RequestParam Long id) throws BusinessException {
        log.info("获取计划详情， {}", id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.planDetail(id));
    }

    /**
     * 问卷列表
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "问卷列表", notes = "问卷列表", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "keyword", value = "搜索关键字", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "projectCode", value = "项目编码", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "departmentId", value = "科室ID", required = false, dataType = "long", paramType = "query")
    })
    @GetMapping(value = "/list")
    @ResponseBody
    public ResponseVO<List<SurveyVO>> list(@RequestParam("doctorId") @NotNull(message = "医生id不能为空") Long doctorId,
                                           @RequestParam(value = "keyword", required = false) String keyword,
                                           @RequestParam(value = "projectCode", required = false) String projectCode) throws BusinessException {
        log.info("获取问卷列表， doctorId {}, keyword {}, projectCode:{}", doctorId, keyword, projectCode);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.surveyList(doctorId, keyword, projectCode));
    }

    @GetMapping(value = "/list/v2")
    @ResponseBody
    public ResponseVO<List<SurveyVO>> listV2(@RequestParam("doctorId") @NotNull(message = "医生id不能为空") Long doctorId,
                                           @RequestParam(value = "keyword", required = false) String keyword,
                                           @RequestParam(value = "projectCode", required = false) String projectCode,
                                           @RequestParam(value = "departmentId", required = false) Long departmentId) throws BusinessException {
        log.info("获取问卷列表， doctorId {}, keyword {}, projectCode:{}, departmentId:{}", doctorId, keyword, projectCode, departmentId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.surveyListV2(doctorId, keyword, projectCode, departmentId));
    }

    @ApiOperation(value = "常用量表列表", notes = "问卷列表", httpMethod = "GET")
    @GetMapping("/common/list")
    @ResponseBody
    public ResponseVO<List<SurveyVO>> commonList(@RequestParam(value = "doctorId", required = false) Long doctorId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.commonList(doctorId));
    }

    /**
     * 使用计划
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "使用计划", notes = "使用计划", httpMethod = "POST")
    @ApiImplicitParams({})
    @PostMapping(value = "/usePlan")
    @ResponseBody
    public ResponseVO<Void> usePlan(@RequestBody UsePlanParamVO param) throws BusinessException {
        log.info("使用计划， 参数 {}", param.toString());
        planService.saveUsePlan(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 使用问卷
     *
     * @return
     *
     * @throws BusinessException
     */
    @ApiOperation(value = "使用问卷", notes = "使用问卷", httpMethod = "POST")
    @ApiImplicitParams({})
    @PostMapping(value = "/useSurvey")
    @ResponseBody
    public ResponseVO<Void> useSurvey(@RequestBody UseSurveyParamVO param) throws BusinessException {
        log.info("使用问卷， 参数 {}", param.toString());
    if (null == param || null == param.getSurveyId() || null == param.getDoctorId() || null == param.getPatientId() || null == param.getSendTime()) {
        throw new BusinessException(ExceptionCodes.PARAM_ERROR);
    }
        planService.saveUseSurvey(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "患者详情问卷随访信息", notes = "患者详情问卷随访信息", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    @GetMapping(value = "/patientSurveyInfo")
    @ResponseBody
    public ResponseVO<PageVO<PatientSurveyInfoVO>> patientSurveyInfo(Long doctorId, Long patientId, PageParamVO pageParamsVO) throws BusinessException {
        log.info("获取患者详情问卷随访信息，patientId {}, doctorId {}", patientId, doctorId);
        if(null == doctorId || null == patientId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.getPatientSurveyInfo(doctorId, patientId, pageParamsVO));
    }

    @ApiOperation(value = "患者详情问卷随访信息计划详情", notes = "患者详情问卷随访信息计划详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "planId", value = "计划ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "sessionId", value = "会话ID", required = true, dataType = "long", paramType = "query") })
    @GetMapping(value = "/patientPlanDetail")
    @ResponseBody
    public ResponseVO<PatientPlanFinishDetailVO> patientPlanDetail(Long patientId, Long planId, Long sessionId) throws BusinessException {
        log.info("获取患者详情问卷随访信息计划详情， patientId {}, planId {}, sessionId {}", patientId, planId, sessionId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.patientPlanDetail(patientId, planId, sessionId));
    }

    @PostMapping("result")
    @ApiOperation(value = "问卷结果详情", notes = "问卷结果详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recordId", value = "问卷发送记录ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<SurveyResultVO> resultQaDetails(@NotNull(message = "问卷ID不能为null") @RequestParam(name = "recordId") Long recordId) {
        log.info("医生端获取患者填写问卷 请求参数：recordId = {}", recordId);
        SurveyResultVO surveyResultVO = planService.surveyResult(recordId);
        return PublicService.returnResponseVO(surveyResultVO);
    }

    @PostMapping("removePlan")
    @ApiOperation(value = "删除计划", notes = "删除计划")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "planId", value = "计划ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> removePlan(Long doctorId, Long planId) throws BusinessException {
        log.info("删除计划，planId {}, doctorId {}", planId, doctorId);
        planService.removePlan(doctorId, planId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}
