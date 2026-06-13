package com.naiterui.ehp.bs.recommend.controller.prescription;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.prescription.RpMatchResultResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PrescriptionUnpaidBacklogVO;
import com.drstrong.health.common.vo.UniteStatusVO;
import com.drstrong.health.common.vo.cure.RecentPrescriptionRequireCheckVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ImportChinesePrescriptionInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.RecommendedPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionAuditRecordService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionDraftService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.vo.PatientInfoAndRevisitInfo;
import com.naiterui.ehp.bs.recommend.vo.PrescriptionSimpleInfo;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 处方主表 前端控制器
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Api(tags = "处方主体相关controller")
@RestController
@RequestMapping("/prescription/main")
@Slf4j
public class PrescriptionMainController {

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private RecommendedPrescriptionService recommendedPrescriptionService;

    @Resource
    private IPrescriptionAuditRecordService prescriptionAuditRecordService;

    @Resource
    private IPrescriptionDraftService prescriptionDraftService;

    @ApiOperation("【销售端】-协定方列表、对症药品")
    @PostMapping("/protocol-prescription/queryByPage")
    public Result<PageResult<PrescriptionSimpleVO>> queryByPage(@RequestBody QueryPrescriptionRequest request) throws BusinessException {
        return Result.success(prescriptionService.queryProtocolPrescriptionPage(request));
    }

    @ApiOperation("【医生端】开方推荐药品列表")
    @PostMapping("/recommended/list")
    public Result<List<PrescriptionRecommendedVO>> recommendedList(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        return Result.success(recommendedPrescriptionService.recommendedList(prescriptionRecommendedReq));
    }

    @ApiOperation("【医生端】导入推荐处方列表")
    @PostMapping("/recommended/page")
    public Result<PageResult<PrescriptionRecommendedVO>> recommendedPage(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        return Result.success(PageUtil.newPageResult(recommendedPrescriptionService.recommendedPage(prescriptionRecommendedReq)));
    }

    @ApiOperation("【医生端】获取推荐药品详情(协定方/推荐处方/活动套餐/健康药品/单药品)")
    @GetMapping("/recommendedPrescriptionDetail")
    public Result<PrescriptionRecommendedDetailVO> recommendedPrescriptionDetail(@RequestParam("businessType") Integer businessType,
                                                                                 @RequestParam("prescriptionSn") String prescriptionSn,
                                                                                 @RequestParam(value = "quantity", required = false, defaultValue = "1") Integer quantity,
                                                                                 @RequestParam(value = "patientId", required = false) Long patientId,
                                                                                 @RequestParam(value = "queryUniteMedicineFlag", required = false, defaultValue = "false") Boolean queryUniteMedicineFlag,
                                                                                 @RequestParam(value = "associatedId", required = false) Long associatedId) {
        return Result.success(recommendedPrescriptionService.recommendedPrescriptionDetail(businessType, prescriptionSn, quantity, patientId, queryUniteMedicineFlag, null, associatedId));
    }

    @ApiOperation("【BD端】获取推荐药品详情(协定方/推荐处方/活动套餐/健康药品/单药品)")
    @GetMapping("/recommendedPrescriptionDetail/BD")
    public Result<PrescriptionRecommendedDetailVO> recommendedPrescriptionDetailForBd(@RequestParam("businessType") Integer businessType,
                                                                                 @RequestParam("prescriptionSn") String prescriptionSn,
                                                                                 @RequestParam(value = "quantity", required = false, defaultValue = "1") Integer quantity,
                                                                                 @RequestParam(value = "patientId", required = false) Long patientId,
                                                                                 @RequestParam(value = "queryUniteMedicineFlag", required = false, defaultValue = "false") Boolean queryUniteMedicineFlag,
                                                                                 @RequestParam(value = "associatedId", required = false) Long associatedId,
                                                                                 @RequestParam(value = "ucDoctorId") Long ucDoctorId) {
        return Result.success(recommendedPrescriptionService.recommendedPrescriptionDetail(businessType, prescriptionSn, quantity, patientId, queryUniteMedicineFlag, ucDoctorId, associatedId));
    }

    @ApiOperation("【医生端】-协定方列表")
    @PostMapping("/page/query")
    public Result<PageResult<QueryPagePrescriptionVO>> pageQuery(@RequestBody QueryPrescriptionReq request) {
        request.setUcDoctorId(UserUtil.getUserId());
        return Result.success(prescriptionService.pageQuery(request));
    }

    @ApiOperation("【BD端】-协定方列表")
    @PostMapping("/page/query/BD")
    public Result<PageResult<QueryPagePrescriptionVO>> pageQueryForBd(@RequestBody QueryPrescriptionReq request) {
        return Result.success(prescriptionService.pageQuery(request));
    }

    @ApiOperation(value = "【医生端、销售端】-处方详情")
    @PostMapping("/detail-info")
    public Result<PrescriptionVO> prescriptionDetailInfo(@RequestBody QueryPrescriptionRequest request) throws BusinessException {
        return Result.success(prescriptionService.prescriptionDetailInfo(request));
    }

    @ApiOperation(value = "获取医生合作协定方列表")
    @GetMapping("/doctorPrescriptionList")
    public Result<List<PrescriptionVO>> doctorPrescriptionList(@RequestParam("ucDoctorId") long ucDoctorId) throws BusinessException {
        return Result.success(prescriptionService.doctorPrescriptionList(ucDoctorId));
    }

    @ApiOperation(value = "获取医生合作协定方信息")
    @GetMapping("/doctorPrescriptionDetail")
    public Result<DaPrescriptionDetailVO> doctorPrescriptionDetail(@RequestParam("ucDoctorId") long ucDoctorId) throws BusinessException {
        return Result.success(prescriptionService.doctorPrescriptionDetail(ucDoctorId));
    }

    @ApiOperation(value = "【医生端】-导入中药处方信息【中药协定方、中药历史处方、中药常用方】")
    @PostMapping("/import/chinese/prescription/info")
    public Result<ImportChinesePrescriptionInfoVO> importChinesePrescriptionInfo(@RequestBody @Valid ImportPrescriptionRequest request) throws BusinessException {
        request.setUcDoctorId(UserUtil.getUserId());
        request.setRoleId(UserUtil.getRole());
        return Result.success(prescriptionService.importChinesePrescriptionInfo(request));
    }

    @ApiOperation(value = "【BD端】-导入中药处方信息【中药协定方、中药历史处方、中药常用方】")
    @PostMapping("/import/chinese/prescription/info/BD")
    public Result<ImportChinesePrescriptionInfoVO> importChinesePrescriptionInfoForBd(@RequestBody @Valid ImportPrescriptionRequest request) throws BusinessException {
        return Result.success(prescriptionService.importChinesePrescriptionInfo(request));
    }

    @ApiOperation("【医生端】-处方模板使用校验")
    @GetMapping("/checkUsePrescription")
    public Result<Boolean> checkUsePrescription(@RequestParam("businessType") Integer businessType, @RequestParam("prescriptionSn") String prescriptionSn) throws BusinessException {
        recommendedPrescriptionService.checkUsePrescription(businessType, prescriptionSn);
        return Result.success();
    }

    @ApiOperation(value = "根据协定方编码获取发货+起做单数信息")
    @GetMapping("/getPrescriptionDeliveryInfoVO")
    public Result<PrescriptionDeliveryInfoVO> getPrescriptionDeliveryInfoVO(@RequestParam(value = "prescriptionSn", required = false) String prescriptionSn, @RequestParam(value = "serialNumber", required = false) String serialNumber) {
        return Result.success(prescriptionService.getPrescriptionDeliveryInfoVO(prescriptionSn, serialNumber));
    }

    @ApiOperation(value = "【历史数据处理】-中宝成品编码更新")
    @PostMapping("/update/zbProductCode")
    public ResponseVO<String> updateZbProductCode(String sign, @RequestParam("file") MultipartFile file) throws Exception {
        log.info("updateZbProductCode,file names {} ", file.getOriginalFilename());
        if (!"updateZbProductCode".equals(sign)) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, null);
        }
        return PublicService.returnResponseVO(prescriptionService.updateZbProductCode(file));
    }

    @ApiOperation("【医生端】开方pr区药品匹配推荐")
    @PostMapping("/query/rpMatchRecommend")
    public Result<RpMatchResultResponse> queryRpMatchRecommend(@RequestBody RpMatchRecommendRequest rpMatchRecommendRequest) throws BusinessException {
        return Result.success(prescriptionService.drugMatchRecommend(rpMatchRecommendRequest));
    }

    @ApiOperation("【医生端】参加真实世界研究列表")
    @PostMapping("/join/recommendPrescriptionList")
    public Result<List<PrescriptionRecommendedVO>> joinRecommendPrescriptionList(@RequestBody PrescriptionRecommendedReq recommendedReq) throws BusinessException {
        return Result.success(prescriptionService.joinRecommendPrescriptionList(recommendedReq));
    }

    /**
     * 查看联合处方详情,如果是新的联合处方数据,传prescriptionSn,历史处方数据传recommendType和instanceId
     *
     * @author liuqiuyi
     * @date 2024/9/5 14:47
     */
    @ApiOperation("联合处方详情")
    @GetMapping("/unite/detail")
    public Result<UnitePrescriptionDetailVO> unitePrescriptionDetail(
            @RequestParam(value = "prescriptionSn", required = false) String prescriptionSn,
            @RequestParam(value = "recommendType", required = false) Integer recommendType,
            @RequestParam(value = "instanceId", required = false) Long instanceId) throws BusinessException {
        return Result.success(prescriptionService.unitePrescriptionDetail(prescriptionSn, recommendType, instanceId));
    }

    @ApiOperation("医患最近三个处方详情")
    @GetMapping("/recentPrescriptionInfo")
    public Result<List<PrescriptionSimpleInfo>> getRecentPrescriptionInfo(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("patientUcId") Long patientUcId) throws BusinessException {
        return Result.success(prescriptionService.getRecentPrescriptionInfo(doctorUcId, patientUcId));
    }
    @GetMapping("/recentPrescriptionRequireFlag")
    @ApiOperation("根据医患查询最近一条购买处方和最近一次处方")
    public Result<RecentPrescriptionRequireCheckVO> getRecentPrescriptionRequireFlag(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("patientUcId") Long patientUcId) throws BusinessException {

        return Result.success(prescriptionService.checkRecentPrescriptionRequireFlag(doctorUcId, patientUcId));
    }

    @ApiOperation("查看联合处方详情检查")
    @GetMapping("/unite/detail/check")
    public Result<UniteStatusVO> unitePrescriptionDetailCheck(@RequestParam(value = "prescriptionSn") String prescriptionSn, @RequestParam(value = "source") Integer source) {
        return prescriptionService.unitePrescriptionDetailCheck(prescriptionSn, source, UserUtil.getUserId());
    }

    @ApiOperation("治疗方案回显患者信息和复诊信息")
    @GetMapping("/union/getPatientInfoAndRevisitInfo")
    public Result<PatientInfoAndRevisitInfo> getPatientInfoAndRevisitInfo(@RequestParam(value = "prescriptionSn", required = false) String prescriptionSn) {
        return Result.success(prescriptionService.getPatientInfoAndRevisitInfo(prescriptionSn));
    }

    @ApiOperation("协定方审核")
    @PostMapping("/audit")
    public Result<Void> auditPrescription(@RequestBody AuditPrescriptionReq auditPrescriptionReq) {
        String synOldPolicyPrescriptionSn = prescriptionAuditRecordService.auditPrescription(auditPrescriptionReq);
        prescriptionDraftService.synOldPolicy(synOldPolicyPrescriptionSn);
        return Result.success();
    }

    @ApiOperation("协定方快照信息")
    @GetMapping("/draft/datail")
    public Result<PrescriptionDraftVO> prescriptionDraftDatail(@RequestParam(value = "prescriptionSn", required = false) String prescriptionSn,
                                                               @RequestParam(value = "recordId", required = false) Long recordId) {
        return Result.success(prescriptionDraftService.prescriptionDraftDatail(prescriptionSn, recordId));
    }

    //================================废弃===============================
    @Deprecated
    @ApiOperation(value = "【医生端】-获取推荐处方")
    @PostMapping("/recommend-prescription/list")
    public Result<List<RecommendPrescriptionVO>> recommendPrescriptionList(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException {
        return Result.success(prescriptionService.recommendPrescriptionList(queryVO));
    }

    @Deprecated
    @ApiOperation(value = "【医生端】-获取推荐处方 新版 2+2+1")
    @PostMapping("/recommend-prescription/list/v2")
    public Result<List<RecommendPrescriptionVO>> recommendPrescriptionListNew(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException {
        return Result.success(prescriptionService.recommendPrescriptionListV2(queryVO));
    }

    @Deprecated
    @ApiOperation(value = "【医生端】-获取推荐处方 导入处方新版 4+4+2")
    @PostMapping("/recommend-prescription/list/import/v2")
    public Result<List<RecommendPrescriptionVO>> recommendPrescriptionListImportNew(@RequestBody PrescriptionRecommendSumQueryVO queryVO) throws BusinessException {
        return Result.success(prescriptionService.recommendPrescriptionListImportNew(queryVO));
    }

    @ApiOperation(value = "【医生端】校验手机号格式")
    @GetMapping("/verifyPhoneFormat")
    public Result<Boolean> verifyPhoneFormat(@RequestParam("phone") String phone) {
        return Result.success(prescriptionService.verifyPhoneFormat(phone));
    }


}

