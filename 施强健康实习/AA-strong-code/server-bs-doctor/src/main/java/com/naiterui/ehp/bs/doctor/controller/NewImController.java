package com.naiterui.ehp.bs.doctor.controller;


import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.INewImService;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyGuideParamVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UsePlanParamVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UseSurveyParamVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Controller
@RequestMapping(value = "/im")
@Api(value = "v2.18版本im改造接口")
@ResponseBody
@Slf4j
public class NewImController {

    private static final Logger LOGGER = LoggerFactory.getLogger(NewImController.class);


    @Resource
    private INewImService newImService;



    /**
     * 删除患者
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     */
    @ApiOperation(value = "删除患者", notes = "删除患者")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/delete")
    public CommonResponse<String> delete(@NotNull(message = "医生ID不能为null") Long doctorId, @NotNull(message = "患者ID不能为null") Long patientId) throws BusinessException {
        LOGGER.info("删除患者 请求参数：doctorId = {}, patientId = {}", doctorId, patientId);
        return this.newImService.deletePatientRelation(doctorId, patientId);
    }

    /**
     * 恢复医患关系
     *
     * @param patientIds 患者id
     * @param doctorId   医生id
     *
     * @throws BusinessException
     */
    @GetMapping("/recover")
    @ApiOperation(value = "批量恢复患者", notes = "批量恢复患者")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientIds", value = "患者ID集合，用逗号分隔", required = true, dataType = "string", paramType = "query")}
       )
    public ResponseVO<Void> patientRecover(@NotNull(message = "医生id不能为null") Long doctorId, @NotEmpty(message = "患者id不能为null") String patientIds
                                          ) throws BusinessException {
        LOGGER.info("恢复医患关系 请求参数：doctorId = {}, patientIds = {},groupIds = {}", doctorId, patientIds);
        this.newImService.updatePatientRecover(doctorId, StringUtil.convertLongStr2List(patientIds, ","));
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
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
        newImService.saveUsePlan(param);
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
        log.info("新使用问卷， 参数 {}", param.toString());
        if (null == param || null == param.getSurveyId() || null == param.getDoctorId() || null == param.getPatientId() || null == param.getSendTime()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        newImService.saveUseSurvey(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    @ApiOperation("随访量表推送指导建议")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "surveySendId", value = "随访量表推送记录ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "guidance", value = "指导建议", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "guidance", value = "指导建议", required = true, dataType = "string", paramType = "query"),

    })
    @PostMapping("/guide")
    public ResponseVO<Void> guide(@RequestBody SurveyGuideParamVO param) throws BusinessException {
        newImService.guide(param.getSurveySendId(), param.getGuidance(),param.getGroupId());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 问卷推送回调接口
     * @param surveySendId
     */
    @PostMapping(value = "/send")
    public ResponseVO<Void> send(Long surveySendId)  {
        log.info("新问卷推送回调接口，进行实际患者模板消息发送，surveySendId {}", surveySendId);
        newImService.send(surveySendId, YesNoEnum.NO.getValue(), null, null, null, null,null,null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * v2.18医生授权医助或者禁止开关
     * @param doctorId
     * @param isAuthorize
     * @return
     * @throws Exception
     */
    @PostMapping(value = "/authorize/assistent")
    public String newDoctorAuthorizeAssistent(Long doctorId, Boolean isAuthorize) throws Exception {
        LOGGER.info("新医生授权医助或者禁止开关 ：doctorId:{},isAuthorize:{}", doctorId, isAuthorize);
        this.newImService.newDoctorAuthorizeAssistent(doctorId, isAuthorize);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }


    /**
     * 初始化打开医生授权开关
     * @return
     * @throws Exception
     */
    @PostMapping(value = "/init/allDoctor/authorize/assistant")
    public Result<Void> openAllDoctorAuthorizeAssistant(@RequestParam("key") String key, @RequestParam("doctorIds") List<Long> doctorIds) {
        if (!"xpRUrsIjSNEulpR".equals(key)) {
            return Result.failed("没有权限");
        }
        this.newImService.openAllDoctorAuthorizeAssistant(doctorIds);
        return Result.success();
    }


}
