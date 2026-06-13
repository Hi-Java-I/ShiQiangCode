package com.naiterui.ehp.bs.emr.controller.usercenter;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IDrCaseService;
import com.naiterui.ehp.bs.emr.service.ILifeStyleRecordService;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.utils.Constants;
import com.naiterui.ehp.bs.emr.vo.DiseaseVO;
import com.naiterui.ehp.bs.emr.vo.DrRecordVO;
import com.naiterui.ehp.bs.emr.vo.LifeStyleRecordVO;
import com.naiterui.ehp.bs.emr.vo.SaveCaseVO;
import com.naiterui.ehp.bs.emr.vo.patient.InitPatientCaseInfoVO;
import com.naiterui.ehp.bs.emr.vo.patient.PatientCaseDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author: zkp
 * @date: 2021/9/2
 */

@Slf4j
@Api(tags = "接入用户中心病历服务 controller")
@RequestMapping("emr")
@RestController
public class UserCenterEmrController {


    @Autowired
    private IPatientCaseService patientCaseService;

    @Autowired
    private IDrCaseService drCaseService;

    @Autowired
    private ILifeStyleRecordService lifeStyleRecordService;


    @ApiOperation(value = "【用户中心】获取患者的病历列表")
    @PostMapping("/case/list")
    public ResponseVO<PageVO<PatientCaseDetailVO>> patientCaseListByUser(PageParamVO pageVO)  {
        Long ucPatientId = UserUtil.getUserId();
        log.info("获取医生填写病例列表 请求参数：patientId = {}, pageVO = {}", ucPatientId,  pageVO);
        PageVO<PatientCaseDetailVO> patientCasePageVO = this.patientCaseService.getPatientCasePageListByDoctor(ucPatientId, null, pageVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }



    @ApiOperation(value = "获取病历详情", notes = "获取病历详情")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "病历 id", required = true, dataType = "String", paramType = "query")})
    @PostMapping("/case/detail")
    public ResponseVO<PatientCaseDetailVO> patientCaseDetail(@NotNull(message = "ID不能为null") String id) {
        log.info("获取病历详情 请求参数：id = {}", id);
        PatientCaseDetailVO patientCasePageVO = this.patientCaseService.getPatientCaseDetail(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientCasePageVO);
    }


    @ApiOperation(value = "【2.1.9】上传线下病历")
    @PostMapping("/offline-medical/add")
    public ResponseVO<String> addMedicalRecord(@RequestBody DiseaseVO diseaseVO) throws BusinessException {
        Long ucPatientId = UserUtil.getUserId();
        diseaseVO.setUcPatientId(ucPatientId);
        log.info("患者提交病情描述 请求参数：diseaseVO = {}", diseaseVO);
        String patientDiseaseId = this.patientCaseService.addDisease(diseaseVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientDiseaseId);
    }

    @ApiOperation(value = "【2.1.9医生端】获取患者线下病历列表")
    @PostMapping("/offline-medical/list")
    public ResponseVO<List<DiseaseVO>> getOfflineMedicalList(@RequestParam Long patientId, @RequestParam Long doctorId) throws BusinessException {
        log.info("获取患者线下病历列表 patientId：{}, doctorId:{}", patientId, doctorId);
        List<DiseaseVO> diseaseVOS = patientCaseService.getDisease(patientId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diseaseVOS);
    }


    @ApiOperation(value = "【2.1.9医生端】获取患者线下病历详情")
    @PostMapping("/offline-medical/detail")
    public ResponseVO<DiseaseVO> getOfflineMedicalDetail(@RequestParam String id) throws BusinessException {
        log.info("获取患者线下病历详情 id：{}", id);
        DiseaseVO diseaseDetail = patientCaseService.getDiseaseDetail(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diseaseDetail);
    }

    @ApiOperation(value = "【2.1.9医生端】查询病历、处方列表", notes = "病历、处方列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "类型：1-处方 2-病历", required = true, dataType = "Long", paramType = "query")})
    @PostMapping("/doctor/record-list")
    public ResponseVO<PageResult<List<DrRecordVO>>> getEmrRecordPage(@NotNull(message = "医生ID不能为null") Long doctorId,
                                                               @NotNull(message = "患者ID不能为null") Long patientId, @NotNull(message = "类型不能为null") Integer type, PageParamVO pageVO, @RequestHeader String _v) throws BusinessException {
        log.info("病历列表请求参数:doctorId:{},patientId:{},relation:{},_v:{}", doctorId, patientId, _v);
        PageResult<List<DrRecordVO>> page = this.drCaseService.getMedicalRecordListByCaseType(doctorId, patientId, pageVO.getPage(), pageVO.getNum(), _v, type);
        return PublicService.returnResponseVO(page);
    }








    /******************************************************医生端接口用户中心改造********************************************************/


    @ApiOperation(value = "【用户中心】保存病历", notes = "【用户中心】保存病历")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add"),
            @ApiImplicitParam(name = "send", value = "是否发送病历(true是)", dataType = "boolean", paramType = "add"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", dataType = "int", paramType = "add")
    })
    @PostMapping("case/save")
    public ResponseVO<SaveCaseVO> saveDrCase(@Valid DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException {

        log.info("保存病历 请求参数：params = {}, send = {}", params, send);
        List<String> diagnosisList = params.getDiagnosisList();
        if (CollectionUtils.isEmpty(diagnosisList)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if(null == chineseMedicine){
            chineseMedicine = Constants.WESTERN_MEDICINE_RECORD;
        }
        SaveCaseVO vo = this.drCaseService.saveDrMedicalRecordByUserCenter(params, send, chineseMedicine);
        return PublicService.returnResponseVO(vo);
    }

    /******************************************************医生端接口用户中心改造********************************************************/


    @ApiOperation(value = " 20220518 处方优化【用户中心】保存病历", notes = "【用户中心】保存病历")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add"),
            @ApiImplicitParam(name = "send", value = "是否发送病历(true是)", dataType = "boolean", paramType = "add"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", dataType = "int", paramType = "add")
    })
    @PostMapping("new/case/save")
    public ResponseVO<SaveCaseVO> newSaveDrCase(@Valid @RequestBody DrCaseParams params) throws BusinessException {

        log.info("保存病历 请求参数：params = {}, send = {}", params, params.getSend());
        List<String> diagnosisList = params.getDiagnosisList();
        if (CollectionUtils.isEmpty(diagnosisList)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if(null == params.getChineseMedicine()){
            params.setChineseMedicine(Constants.WESTERN_MEDICINE_RECORD);
        }
        SaveCaseVO vo = this.drCaseService.saveDrMedicalRecordByUserCenter(params, params.getSend(), params.getChineseMedicine());
        return PublicService.returnResponseVO(vo);
    }








    @ApiOperation(value = "【2.2.0】患者上传就医记录")
    @PostMapping("/record/add")
    public ResponseVO<String> addRecord(@RequestBody DiseaseVO diseaseVO) throws BusinessException {
        Long ucPatientId = UserUtil.getUserId();
        diseaseVO.setUcPatientId(ucPatientId);
        diseaseVO.setCreateBy(String.valueOf(ucPatientId));
        log.info("患者上传就医记录 请求参数：diseaseVO = {}", diseaseVO);
        String patientDiseaseId = this.patientCaseService.addRecord(diseaseVO);
        log.info("患者上传就医记录 返回结果：patientDiseaseId = {}", patientDiseaseId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientDiseaseId);
    }

    @ApiOperation(value = "医助上传就医记录")
    @PostMapping("/record/addRecordByUserId")
    public ResponseVO<String> addRecordByUserId(@RequestBody DiseaseVO diseaseVO) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        diseaseVO.setCreateBy(String.valueOf(ucUserId));
        log.info("医助上传就医记录 请求参数：diseaseVO = {}", diseaseVO);
        String patientDiseaseId = this.patientCaseService.addRecord(diseaseVO);
        log.info("医助上传就医记录 返回结果：patientDiseaseId = {}", patientDiseaseId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientDiseaseId);
    }


    @ApiOperation(value = "【2.2.0】患者查询就医记录")
    @PostMapping("/record/list")
    public ResponseVO<PageVO<List<DiseaseVO>>> getRecord(PageParamVO pageParamVO){
        Long ucPatientId = UserUtil.getUserId();
        log.info("患者查询就医记录 请求参数：ucPatientId = {}， PageParamVO：{}", ucPatientId, pageParamVO);
        PageVO<List<DiseaseVO>> record = this.patientCaseService.getRecord(ucPatientId, pageParamVO);
        log.info("患者查询就医记录 返回结果：patientDiseaseId = {}", record);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, record);
    }

    @ApiOperation(value = "【医助】查询患者就医记录")
    @PostMapping("/record/list-by-user-id")
    public ResponseVO<PageVO<List<DiseaseVO>>> getRecordForByUserId(PageParamVO pageParamVO,
                                                              @RequestParam("ucPatientId") Long ucPatientId){
        log.info("医助查询患者就医记录 请求参数：ucPatientId = {}， PageParamVO：{}", ucPatientId, pageParamVO);
        PageVO<List<DiseaseVO>> record = this.patientCaseService.getRecord(ucPatientId, pageParamVO);
        log.info("患者查询就医记录 返回结果：patientDisease = {}", record);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, record);
    }



    @ApiOperation(value = "【2.2.0】生活方式")
    @GetMapping("/life-style/get")
    public ResponseVO<LifeStyleRecordVO> getLifeStyle(){
        Long ucPatientId = UserUtil.getUserId();
        log.info("患者查询生活方式 请求参数：ucPatientId = {}", ucPatientId);
        LifeStyleRecordVO lifeStyleRecordVO = lifeStyleRecordService.getLifeStyle(ucPatientId);
        log.info("患者查询生活方式 返回结果：lifeStyleRecordVO = {}", lifeStyleRecordVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, lifeStyleRecordVO);
    }

    @ApiOperation(value = "【2.2.0】添加生活方式")
    @PostMapping("/life-style/add")
    public ResponseVO addLifeStyle(@RequestBody LifeStyleRecordVO lifeStyleRecordVO){
        Long ucPatientId = UserUtil.getUserId();
        lifeStyleRecordVO.setUserId(ucPatientId);
        log.info("患者添加生活方式 请求参数：lifeStyleRecordVO = {} ", lifeStyleRecordVO);
        lifeStyleRecordService.saveOrUpdateLifeStyle(lifeStyleRecordVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "【医助为患者】添加生活方式")
    @PostMapping("/life-style/add-for-da")
    public ResponseVO addLifeStyleForDa(@RequestBody LifeStyleRecordVO lifeStyleRecordVO){
        log.info("医助为患者添加生活方式 请求参数：lifeStyleRecordVO = {} ", lifeStyleRecordVO);
        lifeStyleRecordService.saveOrUpdateLifeStyle(lifeStyleRecordVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }



    @ApiOperation(tags = "【2.2.0 患者账号合并】",value = "查询病历、处方列表", notes = "病历、处方列表")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "类型：1-处方 2-病历", required = true, dataType = "Long", paramType = "query")})
    @PostMapping("/patient-merge/doctor/record-list")
    public ResponseVO<PageResult<List<DrRecordVO>>> getEmrRecordPagePatientMerge(@NotNull(message = "医生ID不能为null")Long doctorId,
                                                                     @NotNull(message = "患者ID不能为null")Long patientId, @NotNull(message = "类型不能为null")Integer type, PageParamVO pageVO, @RequestHeader String _v) throws BusinessException {
        log.info("【账号合并】病历列表请求参数:doctorId:{},patientId:{},relation:{},_v:{}", doctorId, patientId, _v);
        PageResult<List<DrRecordVO>> page = this.drCaseService.getMedicalRecordListPatientMerage(doctorId, patientId, pageVO.getPage(), pageVO.getNum(), _v, type);
        return PublicService.returnResponseVO(page);
    }



    @ApiOperation(value = "【2.2.1】开方初始化患者信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "ifChinese", value = "是否中药 1-是 0-否", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "businessType", value = "业务类型", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "instanceSnDoctor", value = "医生续方传处方编号", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "originInstanceSn", value = "续方来源实例编号", required = false, dataType = "String", paramType = "query")
    })
    @GetMapping("/case/patientInfo")
    public ResponseVO<InitPatientCaseInfoVO> getPatientInitInfo(Long patientId, Long doctorId, Integer ifChinese,
                                                                @RequestParam(value = "businessType", required = false) Integer businessType,
                                                                @RequestParam(value = "instanceSnDoctor", required = false) String instanceSnDoctor,
                                                                @RequestParam(value = "originInstanceSn", required = false) String originInstanceSn) throws BusinessException{
        log.info("发送处方初始化患者信息,patientId:{},doctorId:{},ifChinese:{}, businessType:{}, originInstanceSn:{}, instanceSnDoctor={}", patientId, doctorId, ifChinese, businessType, originInstanceSn, instanceSnDoctor);
        InitPatientCaseInfoVO initPatientCaseInfoVO = this.patientCaseService.getPatientCaseInfo(patientId, doctorId, ifChinese, businessType, originInstanceSn, instanceSnDoctor);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, initPatientCaseInfoVO);
    }
}
