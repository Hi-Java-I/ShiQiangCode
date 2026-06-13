package com.naiterui.ehp.bs.emr.controller.doctor;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IDrCaseService;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.vo.DiagnosisVO;
import com.naiterui.ehp.bs.emr.vo.DrRecordVO;
import com.naiterui.ehp.bs.emr.vo.PatientOrDoctorCaseVO;
import com.naiterui.ehp.bs.emr.vo.RecordTemplateVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 诊疗记录
 *
 * @author lichaopi
 * @since 1.0.0
 */
@Validated
@RestController
@RequestMapping("record")
@Api(tags = "DrRecordApi", description = "诊疗记录相关")
public class MedicalRecordController {

    public static final Logger LOGGER = LoggerFactory.getLogger(MedicalRecordController.class);

    @Autowired
    private IDrCaseService drCaseService;
    @Autowired
    private IPatientCaseService patientCaseService;

    /**
     * 病历记录分页
     * DrRecordController.getRecordPage()
     *
     * @param doctorId
     * @param patientId
     * @param pageVO
     * @param relation
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月28日
     * @since 1.0.0
     */
    @ApiOperation(value = "诊疗记录列表", notes = "诊疗记录列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "relation", value = "筛选条件(0,1,2)", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "筛选种类(1病历 2处方)", required = true, dataType = "integer", paramType = "query") })
    @PostMapping("list")
    public ResponseVO<PageVO<DrRecordVO>> getRecordPage(@NotNull(message = "医生ID不能为null") Long doctorId,
                                                        @NotNull(message = "患者ID不能为null") Long patientId, PageParamVO pageVO, Integer relation,Integer type,@RequestHeader String _v) throws BusinessException {
        LOGGER.info("病历列表请求参数:doctorId:{},patientId:{},relation:{},_v:{}", doctorId, patientId, relation,_v);

        PageVO<DrRecordVO> page = this.drCaseService.getMedicalRecordList(doctorId, patientId, pageVO.getPage(), pageVO.getNum(), relation,_v,type);

        return PublicService.returnResponseVO(page);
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
    @ApiOperation(value = "查询患者病历祥情（原名称：患者最近病历祥情,因为2。19需要这个名称）", notes = "查询患者病历祥情（原名称：患者最近病历祥情,因为2。19需要这个名称）")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "recoreId", value = "病历id", required = true, dataType = "String", paramType = "query") })
    @PostMapping("medicalRecord")
    public ResponseVO<PatientOrDoctorCaseVO> getMedicalRecord(@NotEmpty(message = "病历ID不能为null") String recoreId) throws BusinessException {
        LOGGER.info("患者病历祥情请求参数:recoreId:{}", recoreId);
        PatientOrDoctorCaseVO vo = this.drCaseService.getPtOrDrMedicalRecord(recoreId);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 患者最近病历祥情
     * MedicalRecordController.getLatelyMedicalRecord()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月25日
     * @since 1.0.0
     */
    @ApiOperation(value = "患者最近病历祥情(2.19新加)", notes = "患者最近病历祥情(2.19新加)")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query") })
    @PostMapping("latelyMedicalRecord")
    public ResponseVO<PatientOrDoctorCaseVO> getLatelyMedicalRecord(@NotNull(message = "医生ID不能为null") Long doctorId,
                                                                    @NotNull(message = "患者ID不能为null") Long patientId,Integer num) throws BusinessException {
        LOGGER.info("查询最近病历,doctorId:{},patientId:{}", doctorId, patientId);
        PatientOrDoctorCaseVO vo = this.drCaseService.getLateRecord(doctorId, patientId,num);
        return PublicService.returnResponseVO(vo);
    }


    /**
     * 病历模板列表
     * MedicalRecordController.getRecordTempList()
     *
     * @return
     *
     * @Author yingsu
     * @Date 2018年11月14日
     * @since 3.5.0
     */
    @ApiOperation(value = "病历模板列表", notes = "病历模板列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add") })
    @PostMapping("template")
    public ResponseVO<List<RecordTemplateVO>> getRecordTempList() throws BusinessException {
        LOGGER.info("获取病历模板列表");
        List<RecordTemplateVO> list = this.drCaseService.getTemplateList();
        return PublicService.returnResponseVO(list);
    }

    @ApiOperation(value = "获取医生是否给指定患者填写过病历", notes = "获取医生是否给指定患者填写过病历")
    @PostMapping("patient/count")
    public ResponseVO<Integer> getMedicalRecordCount(Long doctorId, Long patientId,Boolean isAddRecommed) throws BusinessException {
        LOGGER.info("获取医生是否给指定患者填写过病历,doctorId={},patientId={}", doctorId, patientId);
        boolean exist = this.drCaseService.getCaseExist(patientId, doctorId, isAddRecommed);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, exist ? 1 : 0);
    }

    @ApiOperation(value = "是否开过中医病历", notes = "是否开过中医病历")
    @RequestMapping("patient/if/chinese")
    public ResponseVO<Boolean> ifChinese(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("获取医生是否给指定患者填写过病历,doctorId={},patientId={}", doctorId, patientId);
        Boolean exist = this.drCaseService.getChineseCaseExist(patientId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, exist);
    }

    @ApiOperation(value = "从最新病历中获取临床诊断", notes = "从最新病历中获取临床诊断")
    @RequestMapping("diagnosisList")
    public ResponseVO<List<DiagnosisVO>> diagnosisList(Long doctorId, Long patientId, Integer ifChinese) {
        LOGGER.info("从最新病历中获取临床诊断,doctorId={},patientId={},ifChinese={}", doctorId, patientId, ifChinese);
        List<DiagnosisVO> diagnosisList = this.drCaseService.diagnosisList(patientId, doctorId, ifChinese);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisList);
    }

    @ApiOperation(value = "推荐处方获取临床诊断", notes = "推荐处方获取临床诊断")
    @RequestMapping("recomDiagnosisList")
    public ResponseVO<List<DiagnosisVO>> recomDiagnosisList(Long doctorId, Long patientId, Integer ifChinese) {
        LOGGER.info("推荐处方获取临床诊断,doctorId={},patientId={},ifChinese={}", doctorId, patientId, ifChinese);
        List<DiagnosisVO> diagnosisList = this.drCaseService.recomDiagnosisList(patientId, doctorId, ifChinese);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisList);
    }

    @ApiOperation(tags = "【2.2.0 患者账号合并】",value = "推荐处方获取临床诊断", notes = "推荐处方获取临床诊断")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者Id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "ifChinese", value = "是否中药 1-是 0-否", required = true, dataType = "int", paramType = "query")})
    @GetMapping("patient-merge/diagnosis/list")
    public ResponseVO<List<DiagnosisVO>> recomDiagnosisListPatientMerge(@NotNull(message = "医生ID不能为null")Long doctorId, @NotNull(message = "患者用户ID不能为null")Long patientId, @NotNull(message = "ifChinese不能为null")Integer ifChinese) throws BusinessException {
        LOGGER.info("推荐处方获取临床诊断,doctorId={},patientId={},ifChinese={}", doctorId, patientId, ifChinese);
        List<DiagnosisVO> diagnosisList = this.drCaseService.recomDiagnosisListPatientMerge(patientId, doctorId, ifChinese);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisList);
    }

    @ApiOperation(value = "电子病历卡片详情", notes = "电子病历卡片详情")
    @ApiImplicitParams({@ApiImplicitParam(name = "id", value = "病历 id", required = true, dataType = "String", paramType = "query")})
    @GetMapping("/case/detail")
    public CommonResponse<DrRecordVO> getEmrRecordCaseDetail(@NotNull(message = "ID不能为null") String id) throws BusinessException {
        LOGGER.info("获取病历详情 请求参数：id = {}", id);
        DrRecordVO vo =  this.drCaseService.getEmrRecordCaseDetail(id);
        return CommonResponse.success(vo);
    }


    @ApiOperation(value = "获取患者问诊id")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/doctor/patient/consult-id")
    public CommonResponse<String> getConsultId(Long doctorId, Long patientId) throws BusinessException{
        return CommonResponse.success(this.drCaseService.getConsultIdByDoctorIdAndPatientId(doctorId, patientId));
    }

    /**
     * 病例图片路径规则变化， 修改mongo中的数据
     *
     * @param key
     * @return {@link CommonResponse< String>}
     * @author lx
     * @date 2022/3/18 18:23
     */
    @GetMapping("/case/repair")
    public CommonResponse<String> repairMedicalRecord(@RequestParam String key,
                                                      @RequestParam(required = false) String id) throws BusinessException {
        if (!"20220318".equals(key)){
            return CommonResponse.fail("no way");
        }
        this.drCaseService.repairMedicalRecord(id);
        return CommonResponse.success("success");
    }

    @GetMapping("/case/repair2")
    public CommonResponse<String> repairMedicalRecord2(@RequestParam String key,
                                                      @RequestParam(required = false) String id,@RequestParam(required = false) String threadPoolSize,@RequestParam(required = true) int limit,@RequestParam(required = true) int queryFlag) throws BusinessException {
        if (!"20220318".equals(key)){
            return CommonResponse.fail("no way");
        }
        int poolSize = 1;
        if(threadPoolSize == null){
            poolSize = Integer.parseInt(threadPoolSize);
        }
        this.drCaseService.repairMedicalRecord2(id,poolSize,limit,queryFlag);
        return CommonResponse.success("success");
    }

    @GetMapping("/case/repair/agency")
    public CommonResponse<String> repairMedicalRecordAgency(@RequestParam String key,
                                                            @RequestParam(required = false) String id,
                                                            @RequestParam(required = true) int limit) {
        if (!"20220527".equals(key)){
            return CommonResponse.fail("no way");
        }
        this.drCaseService.repairMedicalRecordAgency(id, limit);
        return CommonResponse.success("success");
    }


}
