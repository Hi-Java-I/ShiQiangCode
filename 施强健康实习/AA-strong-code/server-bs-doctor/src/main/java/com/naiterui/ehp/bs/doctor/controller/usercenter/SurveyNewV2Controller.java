package com.naiterui.ehp.bs.doctor.controller.usercenter;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.scale.SurveySendParamVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.SurveyListDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.reponse.CommonResponse;
import com.naiterui.ehp.bs.doctor.service.INewImService;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "用户中心-诊后随访相关")
@RestController
@RequestMapping("/cure/survey")
@Slf4j
public class SurveyNewV2Controller {
    @Autowired
    private INewImService imService;

    @ApiOperation(value = "发送随访量表", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "sendTime", value = "发送时间", required = true, dataType = "date", paramType = "query"),
            @ApiImplicitParam(name = "businessId", value = "健康管家ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "assistantId", value = "pc医助ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "surveyType", value = "量表类型 0-老量表 1-新量表（动态表单）", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sendPersonId", value = "发送人", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "sendPersonType", value = "发送人类型", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", required = false, dataType = "long", paramType = "query")
    })
    @PostMapping("/send")
    public ResponseVO<Long> send(@RequestBody UseSurveyParamVO param) throws BusinessException {
        if (null == param || null == param.getSurveyId()  || null == param.getSendTime()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        log.info("发送随访量表：{}",param);
        param.fillUseSurveyParamVO();
        Long id = imService.saveUseSurveyByUserCenter(param, null);
        return PublicService.returnResponseVO(id);
    }


    @ApiOperation(value = "批量发送随访量表", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "surveyIds", value = "问卷ID，批量发送量表使用", required = true, dataType = "list", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "sendTime", value = "发送时间", required = true, dataType = "date", paramType = "query"),
            @ApiImplicitParam(name = "businessId", value = "健康管家ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "assistantId", value = "pc医助ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "surveyType", value = "量表类型 0-老量表 1-新量表（动态表单）", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sendPersonId", value = "发送人", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "sendPersonType", value = "发送人类型", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", required = false, dataType = "long", paramType = "query")
    })
    @PostMapping("/batch/send")
    public ResponseVO<Void> batchSend(@RequestBody UseSurveyParamVO param) throws BusinessException {
        if (null == param || null == param.getSurveyIds() || param.getSurveyIds().isEmpty()
                || null == param.getPatientId() || null == param.getSendTime()) {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }
        log.info("批量发送随访量表：{}",param);
        param.fillUseSurveyParamVO();
        imService.batchSaveUseSurveyByUserCenter(param, null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "批量发送量表V2", httpMethod = "POST")
    @PostMapping("/batch/send/v2")
    public ResponseVO<Void> batchSendV2(@RequestBody SurveySendParamVO param) throws BusinessException {
        if (ObjectUtil.isNull(param) || CollectionUtil.isEmpty(param.getSurveyVOList())
                || ObjectUtil.isNull(param.getPatientId()) || ObjectUtil.isNull(param.getSendTime())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        log.info("批量发送随访量表V2：{}",param);
        param.fillSurveySendParamVO();
        imService.batchSaveUseSurveyByUserCenterV2(param);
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
        imService.guide(param.getSurveySendId(), param.getGuidance(),param.getGroupId());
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
        imService.saveUsePlan(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 结束会话随访发送逻辑--内部调试用接口
     *
     * @param sessionId
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("/session/close/send")
    public ResponseVO<Void> closeSessionSend(Long sessionId) throws BusinessException {
        log.info("结束会话，处理随访逻辑：sessionId = {}", sessionId);
        imService.saveCloseSessionSurveySend(sessionId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 医患随访量表列表
     *
     * @param surveyListDTO
     *
     * @return
     *
     * @throws BusinessException
     */
    @GetMapping("/personal/list")
    public CommonResponse personalList( SurveyListDTO surveyListDTO) throws BusinessException {
        log.info("医患随访量表列表参数{}", surveyListDTO);
        IPage<SurveyListVO> listVOList=imService.personalList(surveyListDTO);
        return CommonResponse.success(listVOList);
    }

    /**
     * 随访量表列表
     */
    @GetMapping("/page/list")
    public CommonResponse<PageResult<SurveyCommonVO>> surveyList(SurveyListDTO surveyListDTO){
        PageResult<SurveyCommonVO> pageResult = imService.surveyList(surveyListDTO);
        return CommonResponse.success(pageResult);
    }

    /**
     * 图片量表详情
     */
    @GetMapping("/detail")
    public Result<SurveyCommonVO> pictureSurveyDetail(@RequestParam("surveySendId") Long surveySendId) {
        log.info("图片随访量表详情:{}", surveySendId);
        SurveyCommonVO surveyCommonVO = imService.surveyList(surveySendId);
        return Result.success(surveyCommonVO);
    }

    /**
     * 问卷(健康和随访的动态表单)结果
     * @param businessId  问卷结果id
     * @param subBusinessType  问卷类型  3-健康新问卷(动态表单) 1-随访问卷(动态表单)
     * @return
     */
    @GetMapping("/question/result")
    public Result<QuestionnaireResultVO> getQuestionnaireResults(@RequestParam("businessId") String businessId, @RequestParam("subBusinessType") Integer subBusinessType){
        return Result.success(imService.getQuestionnaireResults(businessId, subBusinessType));
    }
}
