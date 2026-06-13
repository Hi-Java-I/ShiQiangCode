package com.naiterui.ehp.bs.recommend.controller.recommend;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.dto.prescription.*;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.BeanValidatorUtil;
import com.naiterui.ehp.bs.recommend.vo.DiagnosticDrugsCategoryRequest;
import com.naiterui.ehp.bs.recommend.vo.DiagnosticDrugsVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationPlanVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.prescription.DrPrescriptionRecommendVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.MedicationRecommendDTO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendPageQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@Slf4j
@Validated
@RestController
@Api(tags = Tags.PRESCRIPTION_RECOM)
@RequestMapping("recommend/prescription/recom")
public class PrescriptionRecommendController {

    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @ApiOperation(value = "处理历史数据的用法用量字段")
    @PostMapping("/cms/usageJson/init")
    public Result<Integer> cmsUsageJsonInit(@RequestBody UsageJsonInit usageJsonInit) {

        Integer number = prescriptionRecommendService.cmsUsageJsonInit(usageJsonInit);
        return Result.success(number);
    }

    @ApiOperation(value = "处理平台转医生自荐")
    @PostMapping("/transPlatformToDoctor/init")
    public Result<String> transPlatformToDoctor(@RequestBody TransPlatformToDoctorInit transPlatformToDoctorInit) {

        String result = prescriptionRecommendService.transPlatformToDoctor(transPlatformToDoctorInit);
        return Result.success(result);
    }

    @ApiOperation(value = "医生提报推荐处方")
    @PostMapping("/doctor/add")
    public Result<Void> addDoctorPrescriptionRecom(@RequestBody @Valid DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {

        prescriptionRecommendService.addDoctorPrescriptionRecom(drPrescriptionRecommendDTO);
        return Result.success();
    }

    @ApiOperation(value = "医生编辑推荐处方")
    @PostMapping("/doctor/update")
    public Result<Void> updateDoctorPrescriptionRecom(@RequestBody @Valid DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {

        prescriptionRecommendService.updateDoctorPrescriptionRecom(drPrescriptionRecommendDTO);
        return Result.success();
    }

    @ApiOperation(value = "医生删除推荐处方")
    @PostMapping("/doctor/delete")
    public Result<Void> deleteDoctorPrescriptionRecom(@RequestBody @Valid DrPrescriptionRecommendDeleteDTO drPrescriptionRecommendDeleteDTO) {

        prescriptionRecommendService.deleteDoctorPrescriptionRecom(drPrescriptionRecommendDeleteDTO);
        return Result.success();
    }

    @ApiOperation(value = "医生推荐处方详情")
    @PostMapping("/doctor/detail")
    public Result<DrPrescriptionRecommendVO> doctorPrescriptionRecomDetail(@RequestParam("prescriptionRecommendId") Long prescriptionRecommendId) {

        return Result.success(prescriptionRecommendService.doctorPrescriptionRecomDetail(prescriptionRecommendId));
    }

    @ApiOperation(value = "医生推荐处方列表查询")
    @PostMapping("/doctor/list")
    public Result<PageVO<DrPrescriptionRecommendVO>> doctorPrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {

        return Result.success(prescriptionRecommendService.doctorPrescriptionRecomList(drPrescriptionRecommendListDTO));
    }

    @ApiOperation(value = "平台推荐处方列表查询")
    @PostMapping("/platform/list")
    public Result<PageVO<DrPrescriptionRecommendVO>> platformPrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {

        return Result.success(prescriptionRecommendService.platformPrescriptionRecomList(drPrescriptionRecommendListDTO));
    }

    @ApiOperation(value = "智能处方药品推荐")
    @PostMapping("/intelligent")
    public ResponseVO<List<MedicationSkuVO>> intelligentRecommend(@RequestBody @Valid MedicationRecommendDTO medicationRecommendDTO) {

        return PublicService.returnResponseVO(prescriptionRecommendService.intelligentRecommend(medicationRecommendDTO));
    }

    @ApiOperation(value = "获取西药处方列表总接口")
    @PostMapping("/westernSumList")
    public ResponseVO<PrescriptionRecommendSumVO> westernSumList(@RequestBody PrescriptionRecommendSumQueryVO queryVO) {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        PrescriptionRecommendSumVO vo = prescriptionRecommendService.westernSumList(queryVO);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 导入处方
     *
     * @param queryVO
     * @return
     * @throws BusinessException
     */
    @ApiOperation(value = "【2.2.0患者账号合并】获取西药处方列表总接口")
    @PostMapping("/patient-merge/western-sum-list")
    public ResponseVO<PrescriptionRecommendSumVO> westernSumListPatientMerge(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException{
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        PrescriptionRecommendSumVO vo = prescriptionRecommendService.westernSumListPatientMerge(queryVO);
        return PublicService.returnResponseVO(vo);
    }



    @ApiOperation(value = "获取中药处方列表总接口")
    @PostMapping("/chineseSumList")
    public ResponseVO<ChinesePrescriptionSumVO> chineseSumList(@RequestBody PrescriptionRecommendSumQueryVO queryVO) {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        ChinesePrescriptionSumVO vo = prescriptionRecommendService.chineseSumList(queryVO);
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "【2.2.0患者账号合并】获取中药处方列表总接口")
    @PostMapping("/patient-merge/chinese-sum-list")
    public ResponseVO<ChinesePrescriptionSumVO> chineseSumListPatientMerge(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException{
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        ChinesePrescriptionSumVO vo = prescriptionRecommendService.chineseSumListPatientMerge(queryVO);
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "西药推荐处方、历史处方、常用处方分页接口")
    @PostMapping("/westernPageList")
    public ResponseVO<PageVO<PrescriptionVO>> westernPageList(@RequestBody PrescriptionRecommendPageQueryVO queryVO) {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        PageVO<PrescriptionVO> pageVO = prescriptionRecommendService.westernPageList(queryVO);
        return PublicService.returnResponseVO(pageVO);
    }

    @ApiOperation(value = "【2.2.0患者账号合并】西药推荐处方、历史处方、常用处方分页接口")
    @PostMapping("/patient-merge/western-list")
    public ResponseVO<PageVO<PrescriptionVO>> westernPageListPatientMerge(@RequestBody PrescriptionRecommendPageQueryVO queryVO) throws BusinessException {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        PageVO<PrescriptionVO> pageVO = prescriptionRecommendService.westernPageListPatientMerge(queryVO);
        return PublicService.returnResponseVO(pageVO);
    }

    @ApiOperation(value = "中药推荐处方、历史处方、常用处方分页接口")
    @PostMapping("/chinesePageList")
    public ResponseVO<PageVO<ChineseHistoryPrescriptionVO>> chinesePageList(@RequestBody PrescriptionRecommendPageQueryVO queryVO) {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
        }
        PageVO<ChineseHistoryPrescriptionVO> pageVO = prescriptionRecommendService.chinesePageList(queryVO);
        return PublicService.returnResponseVO(pageVO);
    }

    @ApiOperation(value = "【2.2.0患者账号合并】中药推荐处方、历史处方、常用处方分页接口")
    @PostMapping("/patient-merge/chinese-list")
    public ResponseVO<PageVO<ChineseHistoryPrescriptionVO>> chinesePageListPatientMerge(@RequestBody PrescriptionRecommendPageQueryVO queryVO) throws BusinessException {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {

                BeanValidatorUtil.check(diagnosis);
            }
        }
        PageVO<ChineseHistoryPrescriptionVO> pageVO = prescriptionRecommendService.chinesePageListPatientMerge(queryVO);
        return PublicService.returnResponseVO(pageVO);
    }

    @Deprecated
    @ApiOperation(value = "西药推荐处方、历史处方、常用处方详情")
    @GetMapping("/westernDetail")
    @ApiImplicitParams({@ApiImplicitParam(name = "id", value = "处方ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "处方类型：1 推荐处方, 2 历史处方, 3 常用处方, 4 推荐套餐", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<RecommendPrescriptionDetailVO> westernDetail(@NotNull(message = "处方ID不能为空") Long id, @NotNull(message = "处方类型不能为空") Integer type,
                                                                   @NotNull(message = "医生ID不能为空") Long doctorId, Long patientId) {
        if (type < 1 || type > 4) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, null);
        }
        if (type == 2 && patientId == null) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, "患者ID不能为空", null);
        }
        RecommendPrescriptionDetailVO vo = prescriptionRecommendService.westernDetail(id, type, doctorId, patientId);
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "中药推荐处方、历史处方、常用处方详情")
    @GetMapping("/chineseDetail")
    @ApiImplicitParams({@ApiImplicitParam(name = "id", value = "处方ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "处方类型：1 推荐处方, 2 历史处方, 3 常用处方", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<ChinesePrescriptionDetailVO> chineseDetail(@NotNull(message = "处方ID不能为空") Long id, @NotNull(message = "处方类型不能为空") Integer type,
                                                                 @NotNull(message = "医生ID不能为空") Long doctorId, @NotNull(message = "患者ID不能为空") Long patientId) {
        if (type < 1 || type > 3) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, null);
        }
        ChinesePrescriptionDetailVO vo = prescriptionRecommendService.chineseDetail(id, type, doctorId, patientId);
        return PublicService.returnResponseVO(vo);
    }


    @GetMapping("medication/plan/detail")
    @ApiOperation(value = "患者用药计划查询", notes = "患者用药计划查询")
    @ApiImplicitParams({@ApiImplicitParam(name = "prescriptionType", value = "处方类型:1西药处方，2中药处方，3线下处方", required = true, dataType = "Integer", paramType = "query")
            , @ApiImplicitParam(name = "ucPatientId", value = "ucPatientId", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "ucDoctorId", value = "ucDoctorId", required = true, dataType = "Long", paramType = "query")})
    public CommonResponse<MedicationPlanVO> medicationPlan(@NotNull(message = "处方类型不能为null") @Pattern(regexp = "^\\s*|[1-3]*$", message = "处方类型不正确") String prescriptionType,
                                                           @NotNull(message = "患者id不能为null") String ucPatientId,
                                                           Long patientProfileId,
                                                           @NotNull(message = "医生id不能为null") Long ucDoctorId) {

        log.info("查询患者用药计划，请求入参为:prescriptionType={},ucPatientId={},ucDoctorId={},patientProfileId={}", prescriptionType, ucPatientId, ucDoctorId,patientProfileId);
        MedicationPlanVO medicationPlanVO = prescriptionRecommendService.medicationPlan(Integer.valueOf(prescriptionType), UserUtil.getUcUserIdByEmUserId(ucPatientId), ucDoctorId, patientProfileId);
        return CommonResponse.success(medicationPlanVO);
    }

    @ApiOperation(value = "获取排序权值最大的西药推荐处方")
    @PostMapping("/getSuggestWestern")
    @Deprecated
    public ResponseVO<RecommendPrescriptionVO> getSuggestWestern(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException{
        RecommendPrescriptionVO vo = prescriptionRecommendService.getSuggestWestern(queryVO);
        if (null == vo) {
            return PublicService.returnResponseVO();
        }
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "获取西药推荐处方")
    @PostMapping("/getSuggestWesternList")
    @Deprecated
    public ResponseVO<List<RecommendPrescriptionVO>> getSuggestWesternList(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException{
        List<RecommendPrescriptionVO> suggestWesternList = prescriptionRecommendService.getSuggestWesternList(queryVO, true);
        if (CollUtil.isEmpty(suggestWesternList)) {
            return PublicService.returnResponseVO();
        }
        return PublicService.returnResponseVO(suggestWesternList);
    }


    @ApiOperation(value = "对症下药标签", notes = "对症下药标签", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "newVersion", value = "是否新版本：0或不传-否，1-是", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "productType", value = "分类类型：1或不传-中西药品，2-健康商品（保健品等）", required = false, dataType = "int", paramType = "query")
    })
    @PostMapping("diagnosticDrugs/category")
    public Result<DiagnosticDrugsVO> diagnosticDrugsCategory(@RequestBody DiagnosticDrugsCategoryRequest diagnosisList) throws BusinessException {
        log.info("查询对症药品 diagnosisList={}", diagnosisList);
        return Result.success(prescriptionRecommendService.diagnosticDrugsCategory(diagnosisList));
    }


    @ApiOperation(value = "获取西药推荐处方服务记录")
    @PostMapping("/getSuggestWesternServiceRecord")
    public Result<PageResult<RecommendPrescriptionVO>> getSuggestWesternServiceRecord(PageRequestDTO pageParamVO, @RequestParam("recommendId") Long recommendId, @RequestParam("patientId") Long patientId) throws BusinessException{
        return Result.success(prescriptionRecommendService.getSuggestWesternServiceRecord(pageParamVO,recommendId,patientId));
    }


    @ApiOperation(value = "获取西药推荐处方服务记录",tags = Tags.XIE_DING_FANG)
    @PostMapping("/getSuggestWesternServiceRecordV2")
    public Result<PageResult<RecommendPrescriptionVO>> getSuggestWesternServiceRecordV2(PageRequestDTO pageParamVO, @RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("patientId") Long patientId) throws BusinessException{
        return Result.success(prescriptionRecommendService.getSuggestWesternServiceRecordV2(pageParamVO,prescriptionSn,patientId));
    }

}
