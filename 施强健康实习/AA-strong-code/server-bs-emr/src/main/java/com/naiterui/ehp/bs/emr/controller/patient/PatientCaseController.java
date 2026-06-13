/**
 *
 */
package com.naiterui.ehp.bs.emr.controller.patient;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.mvc.RequestObject;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.utils.Constants;
import com.naiterui.ehp.bs.emr.vo.PatientDiseaseParamVO;
import com.naiterui.ehp.bs.emr.vo.patient.CaseFileResultVO;
import com.naiterui.ehp.bs.emr.vo.patient.CaseFileVO;
import com.naiterui.ehp.bs.emr.vo.patient.DocumentInitVO;
import com.naiterui.ehp.bs.emr.vo.patient.DocumentResultVO;
import com.naiterui.ehp.bs.emr.vo.patient.DocumentVO;
import com.naiterui.ehp.bs.emr.vo.patient.PatientCaseDetailVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 患者病例controller
 *
 * @since 2.16
 */
@Validated
@RestController
@RequestMapping("patient/case")
@Api(tags = " PatientCaseApi", value = "患者病历相关接口")
public class PatientCaseController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PatientCaseController.class);

    @Autowired
    private IPatientCaseService patientCaseService;

    @ApiOperation(value = "初始化基本病情信息", notes = "初始化基本病情信息")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "familyId", value = "家庭成员id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "关联医生id", required = false, dataType = "long", paramType = "query") })
    @PostMapping("init")
    public ResponseVO<DocumentInitVO> initCase(@NotNull(message = "患者id不能为null") Long patientId,
                                               @NotNull(message = "家庭成员id不能为null") Long familyId, Long doctorId) throws BusinessException {
        LOGGER.info("初始化基本病情信息 请求参数：patientId = {}, familyId = {}, doctorId = {}", patientId, familyId, doctorId);
        DocumentInitVO documentInitVO = this.patientCaseService.initDocument(patientId, familyId);
        return PublicService.returnResponseVO(documentInitVO);
    }

    @ApiOperation(value = "保存基本病情信息", notes = "保存基本病情信息")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "familyId", value = "家庭成员id", required = true, dataType = "long", paramType = "query") })
    @PostMapping("saveDocument")
    public ResponseVO<DocumentResultVO> saveDocument(@NotNull(message = "患者id不能为null") Long patientId,
                                                     @NotNull(message = "家庭成员id不能为null") Long familyId,
                                                     @RequestObject @Valid DocumentVO paramVO) throws BusinessException {
        LOGGER.info("保存基本病情信息 请求参数：patientId = {}, familyId = {}, paramVO = {}", patientId, familyId, paramVO);
        String description = paramVO.getDescription();
        if (StringUtils.isNotEmpty(description)) {
            int length = description.length();
            if (length < 3 || length > 1000) {
                LOGGER.warn("病情描述长度不符合规范:{}", description);
                throw new BusinessException(ExceptionCodes.INPUT_TOO_LONG);
            }
        }
        DocumentResultVO resultVO = this.patientCaseService.saveDocument(patientId, familyId, paramVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, resultVO);
    }

    @ApiOperation(value = "保存病例信息", notes = "保存病例信息")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "familyId", value = "家庭成员id", required = true, dataType = "long", paramType = "query") })
    @PostMapping("save")
    public ResponseVO<CaseFileResultVO> saveCase(@NotNull(message = "患者id不能为null") Long patientId,
                                                 @NotNull(message = "家庭成员id不能为null") Long familyId,
                                                 @RequestObject @NotNull(message = "paramVO 不能为null") CaseFileVO paramVO) throws BusinessException {
        LOGGER.info("保存病例信息 请求参数：patientId = {}, familyId = {}, paramVO = {}", patientId, familyId, paramVO);
        CaseFileResultVO caseFileResultVO = this.patientCaseService.saveCaseFile(patientId, familyId, paramVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, caseFileResultVO);
    }

    @ApiOperation(value = "发送病例信息", notes = "发送病例信息")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "caseId", value = "病例id", required = true, dataType = "string", paramType = "query") })
    @PostMapping("send")
    public ResponseVO<CaseFileResultVO> sendCase(@NotNull(message = "患者id不能为null") Long patientId,
                                                 @NotNull(message = "医生id不能为null") Long doctorId,
                                                 @NotEmpty(message = "病例id不能为null") String caseId) throws BusinessException {
        LOGGER.info("发送病例信息 请求参数：patientId = {}, doctorId = {}, caseId = {}", patientId, doctorId, caseId);
        Integer needPay = this.patientCaseService.sendCase(patientId, doctorId, caseId);
        boolean needPayFlag = false;
        if (needPay == Constants.IM_RET_NEEDPAY) {
            needPayFlag = true;
        }
        CaseFileResultVO caseFileResultVO = new CaseFileResultVO(needPayFlag, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, caseFileResultVO);
    }

    @ApiOperation(value = "获取病例详情(2.19新增医生推送病例类型)", notes = "获取病例详情")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "caseId", value = "病例id", required = true, dataType = "string", paramType = "query") })
    @PostMapping("detail")
    public ResponseVO<PatientCaseDetailVO> detail(@NotNull(message = "患者id不能为null") Long patientId,
                                                  @NotEmpty(message = "病例id不能为null") String caseId) {
        LOGGER.info("获取病例详情 请求参数：patientId = {}, caseId = {}", patientId, caseId);
        PatientCaseDetailVO caseFileResultVO = this.patientCaseService.getCaseDetail(patientId, caseId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, caseFileResultVO);
    }

    @ApiOperation(value = "获取病例列表(2.19修改为分页 新增医生推送病例类型)", notes = "获取病例列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query") })
    @PostMapping("list")
    public ResponseVO<PageVO<PatientCaseDetailVO>> list(@NotNull(message = "患者ID不能为null") Long patientId, PageParamVO pageVO) throws BusinessException {
        LOGGER.info("获取病例列表 请求参数：patientId = {}, pageVO = {}", patientId, pageVO);
        PageVO<PatientCaseDetailVO> patientCasePageVO = this.patientCaseService.getCasePageList(patientId, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }

    @ApiOperation(value = "获取指定医生填写发送至患者的病历列表  (患者端查看病历暂时弃用 使用patientCase  ", notes = "获取医生填写病例列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query") })
    @PostMapping("listByDoctor")
    public ResponseVO<PageVO<PatientCaseDetailVO>> listByDoctor(@NotNull(message = "患者ID不能为null") Long patientId,
                                                                @NotNull(message = "医生ID不能为null") Long doctorId, PageParamVO pageVO) throws BusinessException {
        LOGGER.info("获取医生填写病例列表 请求参数：patientId = {}, doctorId = {}, pageVO = {}", patientId, doctorId, pageVO);
        PageVO<PatientCaseDetailVO> patientCasePageVO = this.patientCaseService.getCasePageListByDoctor(patientId, doctorId, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }


    @ApiOperation(value = "获取指定医生填写发送至患者的病历列表", notes = "获取医生填写病例列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query") })
    @PostMapping("patientCase")
    public ResponseVO<PageVO<PatientCaseDetailVO>> patientCaseListByDoctor(@NotNull(message = "患者ID不能为null") Long patientId,
                                                                @NotNull(message = "医生ID不能为null") Long doctorId, PageParamVO pageVO)  {

        //获取当前咨询医生
//        String hget = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, patientId.toString());

        LOGGER.info("获取医生填写病例列表 请求参数：patientId = {}, pageVO = {}", patientId,  pageVO);
        PageVO<PatientCaseDetailVO> patientCasePageVO = this.patientCaseService.getPatientCasePageListByDoctor(patientId, null, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }


    @ApiOperation(value = "获取病历详情", notes = "获取病历详情")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "病历 id", required = true, dataType = "String", paramType = "query")})
    @PostMapping("patientCaseDetail")
    public ResponseVO<PatientCaseDetailVO> patientCaseDetail(@NotNull(message = "ID不能为null") String id) {
        LOGGER.info("获取病历详情 请求参数：id = {}", id);
        PatientCaseDetailVO patientCasePageVO = this.patientCaseService.getPatientCaseDetail(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }



    @ApiOperation(value = "获取指定医生填写发送至患者的病历列表", notes = "获取医生填写病例列表")
    @PostMapping("addDisease")
    public ResponseVO<String> addPatientDisease(PatientDiseaseParamVO patientDisease) {
        LOGGER.info("患者提交病情描述 请求参数：patientDisease = {}", patientDisease);
        String patientDiseaseId = this.patientCaseService.addPatientDisease(patientDisease);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientDiseaseId);
    }

    @ApiOperation(value = "删除患者病历（后端处理数据使用）")
    @GetMapping("remove")
    public ResponseVO remove(String medicalRecordId, String patientMedicalRecordId){
        if (StringUtils.isNotEmpty(medicalRecordId)){
            patientCaseService.removeMedicalRecord(medicalRecordId);
        }
        if(StringUtils.isNotEmpty(patientMedicalRecordId)){
            patientCaseService.removePatientMedicalRecord(patientMedicalRecordId);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
