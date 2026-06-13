package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.scale.SurveySendCheckParamVO;
import com.drstrong.health.common.vo.scale.SurveySendParamVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.OrderRecommendBO;
import com.naiterui.ehp.bp.bo.survey.SurveyBO;
import com.naiterui.ehp.bp.bo.survey.SurveyDepartmentListBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.controller.SurveyNewController;
import com.naiterui.ehp.bs.doctor.controller.usercenter.SurveyNewV2Controller;
import com.naiterui.ehp.bs.doctor.dao.ISurveyDepartmentDao;
import com.naiterui.ehp.bs.doctor.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyAdminSendDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.survey.IDrSurveyDoctorService;
import com.naiterui.ehp.bs.doctor.service.INewImService;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.service.ISurveyService;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.text.ParseException;
import java.util.List;

/**
 * <pre>
 * 随访相关内部接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/30 上午11:30
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/inner/survey")
public class InnerSurveyController {

    @Autowired
    private IPlanService planService;
    @Autowired
    private ISurveyService surveyService;
    @Autowired
    private SurveyNewController surveyNewController;

    @Autowired
    private SurveyNewV2Controller surveyNewV2Controller;
    @Autowired
    private INewImService imService;
    @Autowired
    private IDrSurveyDoctorService drSurveyDoctorService;

    @Resource
    private ISurveyDepartmentDao surveyDepartmentDao;

    @PostMapping(value = "/saveOrUpdate")
    public ResponseVO<Long> saveOrUpdate(@RequestBody SurveyBO param) throws BusinessException {
        log.info("保存/更新问卷， {}", param.toString());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, planService.saveOrUpdate(param));
    }

    @PostMapping(value = "/saveDepartments")
    public ResponseVO<Void> saveDepartments(@RequestBody SurveyDepartmentListBO param) throws BusinessException {
        log.info("保存问卷科室信息， {}", param.toString());
        planService.saveSurveyDepartmentBatch(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    
    @GetMapping("/list")
    public ResponseVO<List<SurveyVO>> list(@NotNull(message = "医生id不能为空") Long doctorId, String keyword, String projectCode) throws BusinessException {
        log.info("获取问卷列表， doctorId {}, keyword {}", doctorId, keyword);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.surveyList(doctorId, keyword, projectCode));
    }

    @GetMapping("/list/v2")
    public ResponseVO<List<SurveyVO>> listV2(@NotNull(message = "医生id不能为空") Long doctorId, String keyword, String projectCode) throws BusinessException {
        log.info("获取问卷列表V2， doctorId {}, keyword {}", doctorId, keyword);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.planService.surveyListV2(doctorId, keyword, projectCode, null));
    }
    
    @PostMapping("/sendCheck")
    public ResponseVO<SendCheckResponse> sendCheck(@RequestBody UseSurveyParamVO param) throws BusinessException {
    	ResponseVO<Void> response = surveyNewController.sendCheck(param);
    	SendCheckResponse checkResponse = SendCheckResponse.builder().code(response.getCode()).msg(response.getMsg()).build();
    	return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, checkResponse);
    }

    @PostMapping("/sendCheck/v2")
    public ResponseVO<SendCheckResponse> sendCheckV2(@RequestBody SurveySendCheckParamVO param) throws BusinessException {
        ResponseVO<Void> response = surveyNewController.sendCheckV2(param);
        SendCheckResponse checkResponse = SendCheckResponse.builder().code(response.getCode()).msg(response.getMsg()).build();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, checkResponse);
    }
    
    @PostMapping("/newsend")
    public ResponseVO<Void> newsend(@RequestBody UseSurveyParamVO param) throws BusinessException {
    	return surveyNewController.send(param);
    }

    @PostMapping("/newsend-v2")
    public ResponseVO<Void> newsendV2(@RequestBody UseSurveyParamVO param) throws BusinessException {
        if (null == param || null == param.getSurveyId()  || null == param.getSendTime()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        log.info("发送随访量表：{}",param);
        imService.saveUseSurveyByUserCenter(param, null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("/newsend-v3")
    public ResponseVO<Void> newsendV3(@RequestBody SurveySendParamVO param) throws BusinessException {
        if (null == param || null == param.getSurveyVOList()  || null == param.getSendTime()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        log.info("发送随访量表：{}",param);
        imService.saveUseSurveyByUserCenterV2(param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 提供给医助端调用
     */
    @GetMapping("/patientSendList")
    public ResponseVO<PageVO<PatientSurveySendVO>> patientSendList(
    		@RequestParam Long patientId, PageParamVO pageParamsVO) throws BusinessException {
        log.info("医助端调用量表列表");
    	return surveyNewController.patientSendList(null, patientId, pageParamsVO);
    }

    /**
     * 问卷推送回调接口
     * @param surveySendId
     */
    @PostMapping(value = "/send")
    public ResponseVO<Void> send(Long surveySendId) throws BusinessException {
        log.info("问卷推送回调接口，进行实际患者模板消息发送，surveySendId {}", surveySendId);
        planService.send(surveySendId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("result")
    public ResponseVO<SurveyResultVO> resultQaDetails(@NotNull(message = "问卷ID不能为null") @RequestParam(name = "recordId") Long recordId) {
        log.info("患者填写问卷 请求参数：recordId = {}", recordId);
        SurveyResultVO surveyResultVO = planService.surveyResult(recordId);
        return PublicService.returnResponseVO(surveyResultVO);
    }

    @PostMapping("info")
    public ResponseVO<SurveySendVO> surveyInfo(@RequestParam(name = "recordId") Long recordId) {
        log.info("随访问卷信息 请求参数：recordId = {}", recordId);
        return PublicService.returnResponseVO(planService.surveyInfo(recordId));
    }
    
    @GetMapping("/detail")
    public ResponseVO<SurveyDetailVO> detail(@NotNull(message = "随访量表ID不能为空") @RequestParam Long surveyId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, surveyService.getDetail(surveyId));
    }
    
    @GetMapping("/sendDetail")
    public ResponseVO<SurveySendDetailVO> sendDetail(@NotNull(message = "随访量表推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
        log.info("内部调用发送详情");
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, surveyService.getSendDetail(surveySendId));
    }
    
    @PostMapping("/followUpNotice")
    public ResponseVO<Void> followUpNotice(@NotNull(message = "随访量表推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
    	planService.followUpNotice(surveySendId, null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 订单妥投随访发送逻辑处理
     *
     * @param orderRecommend
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("/order/receive/send")
    public ResponseVO<Void> orderReceiveSend(@RequestBody OrderRecommendBO orderRecommend) throws BusinessException, ParseException {
        log.info("订单签收，处理随访逻辑：orderRecommend = {}", orderRecommend.toString());
        planService.saveOrderReceivedSurveySend(orderRecommend);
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
        planService.saveCloseSessionSurveySend(sessionId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 随访量表
     */
    @GetMapping("/card")
    public ResponseVO<SurveyCommonVO> surveyCard(@RequestParam("id") Long id) {
        log.info("随访量表id:{}", id);
        SurveyCommonVO surveyCommonVO = imService.surveyList(id);
        return PublicService.returnResponseVO(surveyCommonVO);
    }

    /**
     * 新增随访图片量表，图片量表目前没有im，直接增加记录
     */
    @PostMapping("/saveOrUpdate/picture/survey")
    public ResponseVO<PictureSurveySendDTO> saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO pictureSurveySendDto) {
        log.info("图片量表发送记录:{}", pictureSurveySendDto);
        return PublicService.returnResponseVO(imService.saveOrUpdatePictureSurvey(pictureSurveySendDto));
    }

    @ApiOperation("删除图片量表")
    @GetMapping("/delete/picture/survey")
    public ResponseVO<Void> deletePictureSurvey(@RequestParam("surveySendId") Long surveySendId) {
        log.info("删除图片量表:{}", surveySendId);
        imService.deletePictureSurvey(surveySendId);
        return PublicService.returnResponseVO();
    }

    @ApiOperation(value = "批量发送系统随访量表", httpMethod = "POST")
    @PostMapping("/admin/batch/send")
    public Result<Void> batchSendByAdmin(@RequestBody SurveyAdminSendDTO surveyAdminSendDTO) {
        log.info("系统批量发送随访量表：{}", surveyAdminSendDTO);
        imService.batchSaveUseSurveyByAdmin(surveyAdminSendDTO);
        return Result.success();
    }

    @ApiOperation(value = "发送系统随访量表", httpMethod = "POST")
    @PostMapping("/admin/send")
    public Result<Long> sendSurveyByAdmin(@RequestBody SurveyAdminSendDTO surveyAdminSendDTO) {
        log.info("发送随访量表：{}", surveyAdminSendDTO);
        return Result.success(imService.saveUseSurveyByAdmin(surveyAdminSendDTO));
    }

    @ApiOperation(value = "查询医生是否配置量表", httpMethod = "GET")
    @GetMapping("/checkDoctorSurveyByDoctorId")
    public ResponseVO<Boolean> checkDoctorSurveyByDoctorId(@RequestParam("doctorId") Long doctorId) {
        log.info("查询医生是否配置量表:{}", doctorId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, drSurveyDoctorService.checkDoctorSurveyByDoctorId(doctorId));
    }

    @ApiOperation(value = "获取医生设置的量表", httpMethod = "GET")
    @GetMapping("/getDoctorSurveyListByDoctorId")
    public ResponseVO<List<DoctorSurveyVO>> getDoctorSurveyListByDoctorId(@RequestParam("doctorId") Long doctorId
            ,@RequestParam(value = "defaultType",required = false,defaultValue = "0") Integer defaultType
            ,@RequestParam(value = "defaultValue",required = false,defaultValue = "0") Integer defaultValue
            ,@RequestParam(value = "onlyFirstCure",required = false) Integer onlyFirstCure) {
        log.info("获取医生设置的量表:{}", doctorId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, drSurveyDoctorService.getDoctorSurveyListByDoctorId(doctorId,defaultType,defaultValue,onlyFirstCure));
    }


    /**
     * 优化了响应类型
     */
    @ApiOperation(value = "获取医生设置的量表", httpMethod = "GET")
    @GetMapping("/getDoctorSurveyListByDoctorIdV2")
    public Result<List<DoctorSurveyVO>> getDoctorSurveyListByDoctorIdV2(@RequestParam("doctorId") Long doctorId
            ,@RequestParam(value = "defaultType",required = false,defaultValue = "0") Integer defaultType
            ,@RequestParam(value = "defaultValue",required = false,defaultValue = "0") Integer defaultValue
            , @RequestParam(value = "onlyFirstCure",required = false) Integer onlyFirstCure) {
        log.info("获取医生设置的量表:{}", doctorId);
        return Result.success(drSurveyDoctorService.getDoctorSurveyListByDoctorId(doctorId,defaultType,defaultValue,onlyFirstCure));
    }

    @ApiOperation(value = "批量发送随访量表", httpMethod = "POST")
    @PostMapping("/batch/send")
    public Result<BatchSurveySendDTO> batchSendSurvey(@RequestBody @Valid BatchSurveySendDTO batchSurveySendDTO) {
        log.info("开始批量发送随访量表：{}", batchSurveySendDTO);
        return Result.success(imService.batchSurveySendDTO(batchSurveySendDTO));
    }

    @ApiOperation(value = "批量发送随访量表V2", httpMethod = "POST")
    @PostMapping("/batch/send/v2")
    public Result<BatchSurveySendDTO> batchSendSurveyV2(@RequestBody @Valid BatchSurveySendDTO batchSurveySendDTO) {
        log.info("开始批量发送随访量表V2：{}", batchSurveySendDTO);
        return Result.success(imService.batchSurveySendDTOV2(batchSurveySendDTO));
    }

    @ApiOperation(value = "查询所有的量表关联的科室ID", httpMethod = "GET")
    @GetMapping("/findAllSurveyDepartmentIds")
    public Result<List<Integer>> findAllSurveyDepartmentIds() {
        return Result.success(surveyDepartmentDao.findAllSurveyDepartmentIds());
    }
}
