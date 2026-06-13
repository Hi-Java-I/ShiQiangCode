package com.naiterui.ehp.bs.emr.controller.inner;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.emr.MedicalRecordListRequest;
import com.drstrong.health.common.response.emr.MedicalRecordResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.bo.emr.DrRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordScreenBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.emr.params.RevisitNoticeParamBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IDrCaseService;
import com.naiterui.ehp.bs.emr.vo.DrRecordVO;

import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Validated
@RestController
@RequestMapping("/inner/medicalRecord")
public class InnerMedicalRecordController {
    public static final Logger LOGGER = LoggerFactory.getLogger(InnerMedicalRecordController.class);

    @Autowired
    private IDrCaseService drCaseService;

    /**
     * 查询患者最近本人病历id（医生填写病历或患者发送病历）
     * InnerMedicalRecordController.getMedicalRecordId()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    @RequestMapping("getId")
    public ResponseVO<MedicalRecordIdBO> getMedicalRecordId(@NotNull(message = "医生id不能为null") Long doctorId,
                                                            @NotNull(message = "患者id不能为null") Long patientId) {
        LOGGER.info("查询患者最近病历id,doctorId:{},patientId:{}", doctorId, patientId);
        MedicalRecordIdBO bo = this.drCaseService.getMedicalRecordId(doctorId, patientId);
        return PublicService.returnResponseVO(bo);
    }
    
    @RequestMapping("/get")
    public ResponseVO<MedicalRecordBO> getMedicalRecord(@RequestParam Long doctorId, @RequestParam Long patientId, Integer chineseMedicine) {
    	return PublicService.returnResponseVO(drCaseService.getMedicalRecord(doctorId, patientId, chineseMedicine));
    }

    /**
     * 添加处方、诊疗记录
     * InnerMedicalRecordController.addMedicalRecord()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月31日
     * @since 1.0.0
     */
    @RequestMapping("addMedicalRecord")
    public ResponseVO<Void> addMedicalRecord(@NotNull(message = "添加诊记录或处方不能为null") @RequestBody MedicalRecordBO bo) {
        LOGGER.info("添加处方、诊疗记录, MedicalRecordBO={}", bo);
        this.drCaseService.addMedicalRecordByBO(bo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 病历页筛选条件
     * InnerMedicalRecordController.getScreenList()
     */
    @RequestMapping("screenList")
    public ResponseVO<List<MedicalRecordScreenBO>> getScreenList(@NotNull(message = "医生id不能为null") Long doctorId,
                                                                 @NotNull(message = "患者id不能为null") Long patientId) {
        LOGGER.info("病历页筛选条件,doctorId:{},patientId:{}", doctorId, patientId);
        return PublicService.returnResponseVO(this.drCaseService.getScreenList(doctorId, patientId));
    }

    /**
     * 提醒患者和医生复诊
     * InnerMedicalRecordController.notifyRevisit()
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    @RequestMapping("notifyRevisit")
    public ResponseVO<Void> notifyRevisit(Long dId) {
        LOGGER.info("患者和医生复诊提醒开始,dId:{}", dId);
        this.drCaseService.notifyRevisit(dId);
        LOGGER.info("患者和医生复诊提醒结束");
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 保存病历
     * InnerMedicalRecordController.saveDrCase()
     *
     * @param params
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    @RequestMapping("saveDrCase")
    public ResponseVO<DrRecordIdBO> saveDrCase(@RequestBody @Valid DrCaseParams params) throws BusinessException {
        LOGGER.info("处方保存病历请求参数,params:{}", params.toString());
        DrRecordIdBO bo = this.drCaseService.saveDrRecordTemporary(params);
        return PublicService.returnResponseVO(bo);
    }

    /**
     * 查询医生填写病历Bo,判断推荐是否包含病历
     * InnerMedicalRecordController.getDrCaseByRecomId()
     *
     * @param recommendId
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    @RequestMapping("getDrCaseByRecomId")
    public ResponseVO<MedicalRecordDoctorBO> getDrCaseByRecomId(@NotNull(message = "推荐id不能为null") Long recommendId) {
        LOGGER.info("查询医生填写病历Bo,传参recommendId:{}", recommendId);
        MedicalRecordDoctorBO medicalRecordDoctorBO = this.drCaseService.getDrRecordBOMessage(recommendId);
        return PublicService.returnResponseVO(medicalRecordDoctorBO);
    }

    /**
     * 更新病历状态
     * InnerMedicalRecordController.updateDrCase()
     *
     * @param recordId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    @RequestMapping("updateDrCase")
    public ResponseVO<Void> updateDrCase(@NotEmpty(message = "病历ID不能为null") String recordId) throws BusinessException {
        LOGGER.info("更新医生填写病历，传参：recordId:{}", recordId);
        this.drCaseService.updateDrCase(recordId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 校验指定时间内是否存在患者医嘱提醒
     * InnerMedicalRecordController.checkRevisitInfo()
     *
     * @param revisitNoticeParamBO
     *
     * @Date 2018年6月28日
     * @since 2.19
     */
    @RequestMapping("checkRevisitInfo")
    public ResponseVO<Boolean> checkRevisitInfo(@Valid RevisitNoticeParamBO revisitNoticeParamBO) {
        LOGGER.info("校验指定时间内是否存在患者医嘱提醒 请求参数：revisitNoticeParamBO = {}", revisitNoticeParamBO);
        boolean existFlag = this.drCaseService.getRevisitInfo(revisitNoticeParamBO);
        return PublicService.returnResponseVO(existFlag);
    }

    /**
     * 获取主诉既往史必填标识
     * InnerMedicalRecordController.getRequiredFlag()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月29日
     * @since 1.0.0
     */
    @RequestMapping("requiredFlag")
    public ResponseVO<Integer> getRequiredFlag() {
        Integer requiredFlag = Integer.parseInt(ConfigUtil.getString("main.complaint.flag"));
        return PublicService.returnResponseVO(requiredFlag);
    }

    /**
     * 根据推荐id列表获取病历id列表
     * InnerMedicalRecordController.getRecordRecomIdList()
     *
     * @param recomIds
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    @RequestMapping("getRecordRecomIdList")
    public ResponseVO<List<RecordRecomIdBO>> getRecordRecomIdList(@NotEmpty(message = "根据推荐id列表获取病历id列表参数不能为null") String recomIds) {
        LOGGER.info("根据推荐id列表获取病历id列表,recomIds:{}", recomIds);
        List<Long> recomIdList = StringUtil.convertLongStr2List(recomIds, ",");
        List<RecordRecomIdBO> list = this.drCaseService.getRecordRecomIdBO(recomIdList);
        return PublicService.returnResponseVO(list);
    }

    /**
     * 获取患者首聊：病情描述、病历描述文案
     *
     * @param doctorId
     * @param patientId
     * @param type
     *
     * @return
     */
    @RequestMapping("getDiseaseContent")
    public ResponseVO<String> getDiseaseContent(
            @NotNull(message = "医生ID不可为空") Long doctorId,
            @NotNull(message = "患者ID不可为空") Long patientId,
            @NotNull(message = "患者病历类型不可为空") Integer type,
            @NotNull(message = "记录ID不可为空") String recordId) {
        LOGGER.info("获取患者首聊：病情描述、病历描述文案 , doctorId={},patientId={},type={},recordId={}", doctorId, patientId, type, recordId);
        String result = this.drCaseService.getDiseaseContent(doctorId, patientId, type, recordId);
        return PublicService.returnResponseVO(result);
    }

    /**
     * 获取医生是否给指定患者填写过病历(0: 无，1：有)
     */
    @PostMapping("exist")
    public ResponseVO<Integer> existMedicalRecord(
            @NotNull(message = "医生ID不可为空") Long doctorId,
            @NotNull(message = "患者ID不可为空") Long patientId) throws BusinessException {
        LOGGER.info("获取医生是否给指定患者填写过病历,doctorId={},patientId={}", doctorId, patientId);
        boolean exist = this.drCaseService.getCaseExist(patientId, doctorId,false);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, exist ? 1 : 0);
    }
    
    /**
     * 获取患者刚刚发送给医生的病情
     */
    @GetMapping("getLastCondition")
    public ResponseVO<PatientDisease> getLastCondition(
            @NotNull(message = "医生ID不可为空") Long doctorId,
            @NotNull(message = "患者ID不可为空") Long patientId) {
        LOGGER.info("获取患者刚刚发送给医生的病情,doctorId={},patientId={}", doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.drCaseService.getLastCondition(doctorId, patientId));
    }

    /**
     * 查询患者病历祥情
     * DrRecordController.getMedicalRecord()
     *
     * @param recoreId
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月29日
     * @since 1.0.0
     */
    @ApiOperation(value = "查询医生端展示病历祥情")
    @ApiImplicitParams(@ApiImplicitParam(name = "recoreId", value = "病历id", required = true, dataType = "String", paramType = "query"))
    @GetMapping("getDrMedicalRecord")
    public ResponseVO<DrRecordVO> getDrMedicalRecord(@NotEmpty(message = "病历ID不能为null") String recoreId) throws BusinessException {
        LOGGER.info("患者病历祥情请求参数:recoreId:{}", recoreId);
        DrRecordVO vo = this.drCaseService.getDrMedicalRecord(recoreId);
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "患者是否存在病历")
    @GetMapping("/checkExistRecord")
    public ResponseVO<Boolean> getPatientIfExistRecord(Long ucPatientId, Long doctorId, Integer chineseMedicine) throws BusinessException {
        LOGGER.info("患者病历祥情请求参数:ucPatientId:{},doctorId:{},chineseMedicine:{}", ucPatientId, doctorId, chineseMedicine);
        return PublicService.returnResponseVO(drCaseService.getPatientIfExistRecord(ucPatientId, doctorId, chineseMedicine));
    }


    @ApiOperation(value = "[v2.2.1]新患者保存病历")
    @PostMapping("/case/save")
    public ResponseVO<Boolean> saveDrCase(@RequestBody DrCaseParams params, Integer chineseMedicine) throws BusinessException {
        LOGGER.info("极速开方新患者保存病历 请求参数：params = {}, chineseMedicine = {}", params,chineseMedicine);
        List<String> diagnosisList = params.getDiagnosisList();
        if (CollectionUtils.isEmpty(diagnosisList)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        this.drCaseService.saveFastDrMedicalRecordByUserCenter(params, true, chineseMedicine);
        return PublicService.returnResponseVO(true);
    }


    @ApiOperation(value = "[v2.2.1]作废处方")
    @GetMapping("/invalidByRecomId")
    public ResponseVO<Boolean> invalidByRecomId(Long recomId) throws BusinessException {
        return PublicService.returnResponseVO(drCaseService.invalidMedicalRecord(recomId));
    }

    @PostMapping("/getMedicalRecordListByCondition")
    @ApiOperation(value = "根据条件查询线上病历")
    public Result<List<MedicalRecordResponse>> getMedicalRecordListByCondition(@RequestBody MedicalRecordListRequest listRequest) {
        return Result.ok(drCaseService.getMedicalRecordListByCondition(listRequest));
    }
}
