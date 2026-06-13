package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.finance.model.request.policy.PlatformPolicyListSkuCodeRequest;
import com.drstrong.health.finance.model.response.policy.PlatformPolicyListResponse;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.UserUtils;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.SimpleRecomDiagnosisVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 处方笺相关
 *
 * @Author xialiang
 * @Date 2021-8-19 15:15:33
 */
@Api(tags = Tags.PRESCRIPTION)
@Controller
@RequestMapping(value = "inner/prescription")
public class InnerPrescriptionController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerPrescriptionController.class);

    @Autowired
    private IPrescriptionService prescriptionService;

    @Autowired
    private IRecomService iRecomService;

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private IPrescriptionV2Service prescriptionV2Service;

    @Resource
    private RecommendedPrescriptionService recommendedPrescriptionService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService mainPrescriptionService;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    /**
     * 查下线上处方基本信息
     * 只需要返回serialNumber字段 和 用药周期字段
     *
     * @param presId
     * @return
     */
    @GetMapping("/online/presInfo")
    @ResponseBody
    public PresActivityInfoBO getOnlinePresInfo(@RequestParam("presId") Long presId) {
        return drMedicationRecomService.getOnlinePresInfo(presId);
    }

    /**
     * 查下线上处方基本信息
     * 只需要返回serialNumber字段 和 用药周期字段
     *
     * @param presId
     * @return
     */
    @GetMapping("/online/presInfo/new")
    @ResponseBody
    public ResponseVO<PresActivityInfoBO> getOnlinePresInfoNew(@RequestParam("presId") Long presId) {
        PresActivityInfoBO onlinePresInfo = drMedicationRecomService.getOnlinePresInfo(presId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, onlinePresInfo);
    }

    /**
     * 查下线下处方基本信息
     * 只需要返回serialNumber字段 和 用药周期字段
     *
     * @param presId
     * @return
     */
    @GetMapping("/offline/presInfo")
    @ResponseBody
    public PresActivityInfoBO getOfflinePresInfo(@RequestParam("presId") Long presId) {
        return drMedicationRecomService.getOfflinePresInfo(presId);
    }

    /**
     * 未购买处方
     * @return
     */
    @GetMapping("/patient/noPay")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取未购买处方列表", notes = "患者端获取未购买处方列表",httpMethod = "GET")    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getNoPayList(@RequestHeader String token, PageParamVO pageParamVO) throws BusinessException {
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------未购买处方列表 list param; patientId={}, page={}, num={}",  patientId, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<MedicationRecomVO> list = prescriptionService.getNoPayList(patientId, pageParamVO.getPage(), pageParamVO.getNum());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    /**
     * 已购买处方
     * @return
     */
    @GetMapping("/patient/pay")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取已购买处方列表", notes = "患者端获取已购买处方列表",httpMethod = "GET")
    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getPayList(@RequestHeader String token, PageParamVO pageParamVO){
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------已购处方列表 param; patientId={}, page={}, num={}",  patientId, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<MedicationRecomVO> list = prescriptionService.getPayList(patientId, pageParamVO.getPage(), pageParamVO.getNum());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    /**
     * 获取医生给患者开具的最近一个月的处方诊断
     *
     * @param doctorId
     * @param patientId
     * @return {@link List < SimpleRecomDiagnosisVO>}
     * @author lx
     * @date 2021/12/9 15:19
     */
    @GetMapping("/recom/list")
    @ResponseBody
    public ResponseVO<List<SimpleRecomDiagnosisVO>> getRecomDiagnosisByDoctorIdAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                                            @RequestParam("patientId") Long patientId) {
        LOGGER.info("getRecomDiagnosisByDoctorIdAndPatientId，doctorId:{},patientId:{}", doctorId,patientId);
        List<SimpleRecomDiagnosisVO> result = iRecomService.getRecomByDoctorIdAndPatientId(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }


    @PostMapping("/recom/batchGetDoctorPatientArchive")
    @ResponseBody
    public ResponseVO<Map<String, Long>> batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(@RequestParam("doctorId") Long doctorId,
                                                                                                @RequestBody Set<Long> patientIds) {
        LOGGER.info("batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds, doctorId={},patientIds={}", doctorId, patientIds);
        Map<String, Long> resultMap = prescriptionV2Service.batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(doctorId, patientIds);
        LOGGER.info("batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds, result={}", resultMap);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, resultMap);
    }

    @PostMapping("/recom/getDoctorPatientArchiveByUcId")
    @ResponseBody
    public Integer getDoctorPatientArchiveByUcId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId){
        LOGGER.info("getDoctorPatientArchiveByUcId, ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
        Integer result = prescriptionV2Service.getDoctorPatientArchiveByUcId(ucDoctorId, ucPatientId);
        LOGGER.info("getDoctorPatientArchiveByUcId, result={}", result);
        return result;
    }


    /**
     * 获取中药药材信息
     * @param skuIds
     * @return
     */
    @PostMapping("/chinese-medication")
    @ResponseBody
    public ResponseVO<List<ChineseMedicationDTO>> getChineseMedication(@RequestBody List<Long> skuIds, @RequestParam("agencyId")Integer agencyId){
        LOGGER.info("getChineseMedication，skuIds:{}, agencyId：{}", skuIds, agencyId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, mallServicePlus.getChineseMedicationByIds(skuIds, agencyId));
    }

    /**
     * new
     * 线上处方列表
     *
     * @param recommendIdList
     * @return
     */
    @PostMapping("/online/list")
    @ResponseBody
    public ResponseVO<List<OnlinePrescriptionVO>> getOnlinePrescriptionList(@RequestBody List<Long> recommendIdList) {
        LOGGER.info("------线上处方列表 param; recommendIdList={}", recommendIdList);
        return PublicService.returnResponseVO(prescriptionService.getOnlinePrescriptionListByRecommendIdList(recommendIdList));
    }

    /**
     * 查询协定方名称
     * @param prescriptionSnList
     * @return
     */
    @PostMapping("/batchQueryXdfName")
    @ResponseBody
    public ResponseVO<Map<String, String>> batchQueryXdfName(@RequestBody List<String> prescriptionSnList) {
        LOGGER.info("batchQueryXdfName,prescriptionSnList:{}", prescriptionSnList);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, mainPrescriptionService.batchQueryXdfName(prescriptionSnList));
    }

    /**
     * 查询协定方图片信息
     *
     * @param prescriptionSnList
     * @return
     */
    @PostMapping("/batchQueryXdfImage")
    @ResponseBody
    public ResponseVO<Map<String, String>> batchQueryXdfImage(@RequestBody List<String> prescriptionSnList) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, mainPrescriptionService.batchQueryXdfImage(prescriptionSnList));
    }

    /**
     * 校验协定方名称是否存在
     *
     * @param name
     * @return
     */
    @GetMapping("/checkAgreementName")
    @ResponseBody
    public ResponseVO<Boolean> checkAgreementName(@RequestParam("name") String name) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, mainPrescriptionService.checkAgreementName(name));
    }

    @PostMapping("/getRecomDTOByUcDoctorIdAndUcPatientIdAndTime")
    @ResponseBody
    public ResponseVO<List<MedicationRecommendDTO>> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom")String timeFrom,
            @RequestParam("timeTo")String timeTo
    ) {
        List<MedicationRecommendDTO> recomVOList = iRecomService.getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomVOList);
    }

    @ApiOperation("【CMS】获取推荐处方排序")
    @PostMapping("/recommended/sort")
    @ResponseBody
    public Result<Integer> getRecommendedPrescriptionSort(@RequestBody @Valid QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) {
        return Result.success(recommendedPrescriptionService.getRecommendedPrescriptionSort(queryRecommendPrescriptionSortReq));
    }

    @ApiOperation("【初始化】处理初始化推荐处方和协定方的政策类型")
    @PostMapping("/init/policyType/recommendAndPrescription")
    @ResponseBody
    public Result<String> initPolicyTypeRecommendAndPrescription() {
        return Result.success(recommendedPrescriptionService.initPolicyTypeRecommendAndPrescription(), "success");
    }

    @ApiOperation("推荐处方或协定方列表搜索")
    @PostMapping("/recommend/skuCodeInfoList")
    @ResponseBody
    public Result<PageResult<PlatformPolicyListResponse>> prescriptionRecommendSkuCodeInfoList(@RequestBody PlatformPolicyListSkuCodeRequest request) {
        return Result.success(recommendedPrescriptionService.prescriptionRecommendSkuCodeInfoList(request));
    }

    @ApiOperation("根据skuCodeList查询基本信息")
    @PostMapping("/recommend/getBaseInfoBySkuCodeList")
    @ResponseBody
    public Result<List<PlatformPolicyListResponse>> getBaseInfoBySkuCodeList(@RequestBody List<String> skuCodeList) {
        return Result.success(recommendedPrescriptionService.getBaseInfoBySkuCodeList(skuCodeList));
    }


}