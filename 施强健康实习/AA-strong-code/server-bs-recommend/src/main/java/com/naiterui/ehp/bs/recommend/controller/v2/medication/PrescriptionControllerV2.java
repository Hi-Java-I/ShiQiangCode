package com.naiterui.ehp.bs.recommend.controller.v2.medication;


import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.ApplicationRecordDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.AddPlanEndTimeForRecommendRequest;
import com.drstrong.health.common.response.bd.PatientPrescriptionInfoVO;
import com.drstrong.health.common.request.prescription.MergeRecomListRequest;
import com.drstrong.health.common.response.prescription.ReasonablePharmacyResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.recom.MergeRecomListResultVO;
import com.drstrong.health.product.model.dto.patient.MedicineDTO;
import com.drstrong.health.product.model.request.patient.RecommendSpuItemRequest;
import com.drstrong.health.product.model.response.product.RecommendProductPriceVO;
import com.drstrong.health.product.remote.api.patient.PmsPatientSpuBlacklistRemoteApi;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bo.CombinationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.controller.response.CheckPlanEndTimeForRecommendResponse;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.LastRecomServiceVO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.SendRecommendCheckRequest;
import com.naiterui.ehp.bs.recommend.dto.MedicinePriceDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionBlackListMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.BeanValidatorUtil;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PatientPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Api(tags = Tags.PRESCRIPTION)
@Controller
@RequestMapping(value = "recommend/prescription")
public class PrescriptionControllerV2 {
    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionControllerV2.class);

    @Autowired
    private IPrescriptionService prescriptionService;
    @Autowired
    private IPrescriptionV2Service prescriptionV2Service;
    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private PrescriptionBlackListMapper prescriptionBlackListMapper;

    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    @Autowired
    private IRecomCreaterService recomCreaterService;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PmsPatientSpuBlacklistRemoteApi pmsPatientSpuBlacklistRemoteApi;

    /**
     * new
     * 患者端获取处方笺详情
     *
     * @param doctorId
     * @param patientId
     * @param recommendId
     * @return
     * @throws BusinessException
     */

    @RequestMapping("/patient-detail")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "患者端获取处方笺详情", notes = "患者端获取处方笺详情", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recommendId", value = "推荐单ID", required = true, dataType = "long", paramType = "query")})
    @ResponseBody
    public ResponseVO<PatientPrescriptionVO> getPtPrescriptionDetail(Long doctorId, Long patientId, Long recommendId)
            throws BusinessException {
        LOGGER.info("------patient prescription detail param; doctorId={}, patientId={}, recommendId={}", doctorId, patientId, recommendId);
        if (recommendId == null) {
            LOGGER.info("患者端获取处方笺详情，参数错误");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PatientPrescriptionVO prescription = prescriptionService.getPrescriptionDetailForPatientByUserCenter(doctorId, patientId, recommendId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescription);
    }

    /**
     * new
     * 全部处方
     *
     * @param pageParamVO
     * @return
     */
    @GetMapping("/patient-list")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "患者端获取我的处方列表", notes = "患者端获取我的处方列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "queryType", value = "查询类型：0/未购买,1/已购买,2/已失效", required = true, dataType = "int", paramType = "query")})
    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getPtPrescriptionList(@RequestParam(name = "doctorUcId", required = false) Long doctorUcId, Integer queryType, PageParamVO pageParamVO) {
        //用户中心 患者id
        Long ucPatientId = UserUtil.getUserId();
        LOGGER.info("------patient prescription list param; patientId={}, page={}, num={}", ucPatientId, pageParamVO.getPage(), pageParamVO.getNum());
        ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder().ucPatientIds(Sets.newHashSet(ucPatientId)).build();
        if (Objects.nonNull(doctorUcId)) {
            listRecommendByParamDTO.setUcDoctorIds(Sets.newHashSet(doctorUcId));
        }
        listRecommendByParamDTO.setPage(pageParamVO.getPage());
        listRecommendByParamDTO.setNum(pageParamVO.getNum());
        listRecommendByParamDTO.setQueryType(queryType);
        listRecommendByParamDTO.setPatientProfileSearchKey(pageParamVO.getPatientProfileSearchKey());
        PageVO<MedicationRecomVO> list = prescriptionService.getListByPatientUserCenter(listRecommendByParamDTO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }
    @GetMapping("/applicationRecord")
    @ResponseBody
    public ResponseVO<PageVO<ApplicationRecordVO>> getApplicationRecordList(PageParamVO pageParamVO,String parentSn,String serialNumber) {
        //用户中心 患者id
        Long ucPatientId = UserUtil.getUserId();
        LOGGER.info("------续方申请记录接口开始param; patientId={}, page={}, num={},InstanceSn={}", ucPatientId, pageParamVO.getPage(), pageParamVO.getNum(),parentSn);
        ApplicationRecordDTO applicationRecordDTO = new ApplicationRecordDTO();
        applicationRecordDTO.setUcPatientIds(Sets.newHashSet(ucPatientId));
        applicationRecordDTO.setPage(pageParamVO.getPage());
        applicationRecordDTO.setNum(pageParamVO.getNum());
        applicationRecordDTO.setParentSn(parentSn);
        applicationRecordDTO.setSerialNumber(serialNumber);
        PageVO<ApplicationRecordVO> list = prescriptionService.getListApplicationRecord(applicationRecordDTO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }


    /*==================================================================医生端接口用户中心改造==========================================================================================*/

    @RequestMapping("/init")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "【用户中心】推药处方笺初始化", notes = "推荐用药时，处方笺页初始化", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
    @ResponseBody
    public ResponseVO<PrescriptionVO> initPrescription(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("------prescription init param; doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            LOGGER.info("推药处方笺初始化，医生ID或患者ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PrescriptionVO prescription = prescriptionService.getPrescriptionByUserCenter(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescription);
    }


    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "保存西药处方/混合处方(多种类药品)", notes = "保存西药处方/混合处方(多种类药品)", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/save")
    @ResponseBody
    public ResponseVO<RecomVO> safeSave(@RequestParam Long doctorId, @RequestBody RecomParamVO vo) throws BusinessException {
        vo.setUcDoctorId(UserUtil.getUserId());
        vo.setCurrentRoleId(UserUtil.getRole());
        RecomVO recomVO = recomCreaterService.safeSaveRecom(doctorId, vo);
        return PublicService.returnResponseVO(recomVO);
    }

    @ApiOperation(value = "保存西药处方/混合处方(多种类药品)前进行合理用药校验")
    @PostMapping(value = "/check-reasonable")
    @ResponseBody
    public ResponseVO<List<ReasonablePharmacyResponse>> checkReasonable(@RequestParam(required = false) Long doctorId, @RequestBody RecomParamVO vo) throws BusinessException {
        return PublicService.returnResponseVO(prescriptionService.checkReasonable(doctorId, vo));
    }



    @ApiOperation(value = "新增处方复诊提醒时间", notes = "新增处方复诊提醒时间", httpMethod = "POST", tags = Tags.XIE_DING_FANG)
    @PostMapping("/addPlanEndTimeForRecommend")
    @ResponseBody
    public ResponseVO<Void> addPlanEndTimeForRecommend(@RequestBody AddPlanEndTimeForRecommendRequest request) {
        recomUtil.addPlanEndTimeForRecommend(request);
        return PublicService.returnResponseVO();
    }

    @ApiOperation(value = "校验处方复诊提醒时间", notes = "校验处方复诊提醒时间", httpMethod = "POST", tags = Tags.XIE_DING_FANG)
    @PostMapping("/checkPlanEndTimeForRecommend")
    @ResponseBody
    public ResponseVO<CheckPlanEndTimeForRecommendResponse> checkPlanEndTimeForRecommend(@RequestBody AddPlanEndTimeForRecommendRequest request) {
        return PublicService.returnResponseVO(recomUtil.checkPlanEndTimeForRecommend(request));
    }

    @ApiOperation(value = "校验处方复诊提醒时间", notes = "校验处方复诊提醒时间", httpMethod = "POST",tags = Tags.XIE_DING_FANG)
    @PostMapping("/check")
    @ResponseBody
    public ResponseVO<Void> check(@RequestBody SendRecommendCheckRequest request) {
        prescriptionV2Service.check(request);
        return PublicService.returnResponseVO();
    }



    @ApiOperation(value = "保存中药处方")
    @PostMapping("/chinese/save")
    @ResponseBody
    public ResponseVO<RecomVO> add(@RequestBody @Valid ChineseMedicinePrescriptionAddVO addVO, @RequestHeader(required = false) String _v) throws BusinessException {
        log.info("中医处方开具参数：{}", JSONObject.toJSONString(addVO));
        int blackCount = prescriptionBlackListMapper.getBlackListByDoctorId(addVO.getDoctorId());
        if (blackCount > 0) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getCode(),
                    BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getValue(), null);
        }
        addVO.setUcDoctorId(UserUtil.getUserId());
        addVO.setCurrentRoleId(UserUtil.getRole());
        BeanValidatorUtil.check(addVO.getUsage());

        // 医生续方时 都会传 parentInstanceSn  取续方的就诊人id开方
        addVO.setPatientProfileId(recomUtil.getEffectPatientProfileId(addVO.getParentInstanceSn()));

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(addVO);

        BeanValidatorUtil.check(addVO.getSummation());
        List<Diagnosis> diagnoses = addVO.getDiagnoses();
        for (Diagnosis diagnosis : diagnoses) {
            BeanValidatorUtil.check(diagnosis);
        }
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        List<Long> ids = new ArrayList<>();
        Map<Long, String> medicineDetailMap = new HashMap<>();
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
            ids.add(medicineDetail.getId());
            medicineDetailMap.put(medicineDetail.getId(), medicineDetail.getName());
        }
        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIdsMall(ids, addVO.getDoctorId(), null);
        Map<Long, String> medicineDetailBOMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(medicineDetailBOList)) {
            medicineDetailBOMap = medicineDetailBOList.stream()
                    .collect(Collectors.toMap(MedicineDetailBO::getId, MedicineDetailBO::getName));
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : ids) {
            if (medicineDetailBOMap.get(id) == null) {
                sb.append(medicineDetailMap.get(id) + "、");
            }
        }
        if (sb.length() > 0) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(),
                    sb.substring(0, sb.length() - 1) + "已下架", null);
        }
        RecomEsignDTO dto = new RecomEsignDTO();
        // 开方前部分参数检查
        chineseMedicinePrescriptionService.checkAddMedicineParam(addVO, _v);
        ResponseVO<RecomVO> responseVO = chineseMedicinePrescriptionService.add(addVO, dto);
        RecomVO recomVO = responseVO.getData().get(0);
        // 判断是否需要发送用药声明日志
        if (Objects.equals(Boolean.TRUE, addVO.getNeedSaveUseMedicineStatement())) {
            chineseMedicinePrescriptionService.sendUseMedicineStatementMsg(addVO, recomVO.getRecomId());
        }
        String esignLink = chineseMedicinePrescriptionService.eSignLink(dto);
        recomVO.setESignLink(esignLink);
        return responseVO;
    }


    /**
     * new
     * 线下处方列表
     *
     * @param pageParamVO
     * @return
     */
    @GetMapping("/offline/list")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "处方记录-获取线下处方列表", notes = "处方记录-获取线下处方列表", httpMethod = "GET")
    @ResponseBody
    public CommonResponse<PageVO<OfflinePrescriptionVO>> offlinePrescriptionList(@NonNull PrescriptionDTO prescriptionDTO,
                                                                                 PageParamVO pageParamVO) {
        LOGGER.info("------offlinePrescriptionList param; prescriptionDTO={}, pageParamVO={}", prescriptionDTO, pageParamVO);
        PageVO<OfflinePrescriptionVO> list = drMedicationRecomOfflineService.getOfflinePrescriptionList(prescriptionDTO, pageParamVO);
        return CommonResponse.success(list);
    }


    /**
     * new
     * 线下处方详情
     *
     * @param serialNumber
     * @return
     */
    @GetMapping("/offline/detail")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "处方记录-获取线下处方详情", notes = "处方记录-获取线下处方详情", httpMethod = "GET")
    @ResponseBody
    public CommonResponse<OfflinePrescriptionDetailVO> offlinePrescriptionDetail(@RequestParam(value = "serialNumber", required = false) String serialNumber,
                                                                                 @RequestParam(value = "prescriptionOfflineId", required = false) Long prescriptionOfflineId,
                                                                                 @RequestParam(value = "verificationIdentity", required = false, defaultValue = "1") Integer verificationIdentity) {
        LOGGER.info("------offlinePrescriptionDetail param; serialNumber={},  prescriptionOfflineId={} , verificationIdentity={}", serialNumber, prescriptionOfflineId, verificationIdentity);

        OfflinePrescriptionDetailVO offlinePrescriptionDetail = drMedicationRecomOfflineService.getOfflinePrescriptionDetail(serialNumber, prescriptionOfflineId, verificationIdentity);
        return CommonResponse.success(offlinePrescriptionDetail);
    }

    /**
     * new
     * 线上处方列表
     *
     * @param pageParamVO
     * @return
     */
    @Deprecated
    @GetMapping("/online/list")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "处方记录-获取线上处方列表", notes = "处方记录-获取线上处方列表", httpMethod = "GET")
    @ResponseBody
    public CommonResponse<PageVO<OnlinePrescriptionVO>> getOnlinePrescriptionList(@NonNull PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        LOGGER.info("------getOnlinePrescriptionList param; prescriptionDTO={},  page={}, num={}", prescriptionDTO, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<OnlinePrescriptionVO> list = prescriptionService.getOnlinePrescriptionList(prescriptionDTO, pageParamVO);
        return CommonResponse.success(list);
    }

    /**
     * 医生端 - 患者信息 - 处方记录 - 线上处方
     *
     * @author liuqiuyi
     * @date 2024/9/12 20:38
     */
    @GetMapping("/v2/online-list")
    @ResponseBody
    public CommonResponse<PageVO<RecomLiteVO>> v2GetOnlinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        LOGGER.info("------v2GetOnlinePrescriptionList param; prescriptionDTO={},  page={}, num={}", prescriptionDTO, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<RecomLiteVO> pageVO = prescriptionService.v2GetOnlinePrescriptionList(prescriptionDTO, pageParamVO);
        return CommonResponse.success(pageVO);
    }

    /**
     * @param
     * @param
     * @return
     */
    @GetMapping("/sign-retry")
    @ResponseBody
    public ResponseVO<Void> recomSignRetry(@RequestParam("key") String key) {
        if (!"ROtkVgNLW3oLju4".equals(key)) {
            return PublicService.returnResponseVO(BaseExceptionCodes.FAILED, "没有权限", null);
        }
        prescriptionService.recomSignRetry();
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @GetMapping("/last/service")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "销售端获取医患最近一次服务【线上处方/线下处方/健康辅助方】", notes = "销售端获取医患最近一次服务【线上处方/线下处方/健康辅助方】", httpMethod = "GET")
    @ResponseBody
    public CommonResponse<LastRecomServiceVO> getDoctorPatientLastRecomService(@RequestParam("doctorId") Long doctorId,
                                                                               @RequestParam("patientId") Long patientId) {
        LOGGER.info("------getDoctorPatientLastRecomService param: doctorId={},  patientId={}", doctorId, patientId);
        LastRecomServiceVO result = prescriptionV2Service.getDoctorPatientLastRecomService(doctorId, patientId);
        return CommonResponse.success(result);
    }

    @Deprecated
    @GetMapping("/price")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "获取中药最新价格", notes = "获取中西药品最新价格", httpMethod = "GET")
    @ResponseBody
    public CommonResponse<List<MedicationPriceVO>> getMedicationPrice(@RequestParam("type") Integer type,
                                                                      @RequestParam("medicationIds") List<Long> medicationIds) {
        LOGGER.info("------getMedicationPrice param: type={},  medicationIds={}", type, medicationIds);
        return CommonResponse.success(mallServicePlus.queryPrescriptionMedicationPrice(type, medicationIds));
    }

    @PostMapping("/newestPrice")
    @ApiOperation(value = "获取中西药品+健康药品最新价格", notes = "获取中西药品最新价格", httpMethod = "POST")
    @ResponseBody
    public CommonResponse<RecommendProductPriceVO> getRecommendProductPrice(@RequestBody @Valid MedicinePriceDTO medicinePriceDTO) {
        LOGGER.info("------getMedicationPrice param:medicinePriceDTO={}", JSONUtil.toJsonStr(medicinePriceDTO));
        return CommonResponse.success(mallServicePlus.getRecommendProductPrice(medicinePriceDTO));
    }

    @PostMapping("/query/invalid")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "查询无效的处方", notes = "查询无效的处方包括西药处方、中药处方、健康辅助方", httpMethod = "POST")
    @ResponseBody
    public CommonResponse<List<MedicineDTO>> queryInvalidPrescription(@RequestBody @Validated RecommendSpuItemRequest recommendSpuItemRequest) {
        LOGGER.info("------queryInvalidPrescription param:recommendSpuItemRequest={}", JSONUtil.toJsonStr(recommendSpuItemRequest));
        return CommonResponse.success(pmsPatientSpuBlacklistRemoteApi.getPatientInvalidMedicine(recommendSpuItemRequest));
    }


    @PostMapping("/assistant/patient-prescription-list")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "医助端获取处方列表", notes = "医助端获取处方列表", httpMethod = "POST")
    @ResponseBody
    public Result<List<PatientPrescriptionInfoVO>> getPreListByParentSns(@RequestBody Set<String> parentSns) {
        LOGGER.info("医助端通过父处方编号获取处方列表,paramDTO:{}", JSONUtil.toJsonStr(parentSns));
        return Result.success(prescriptionService.getPreListByParentSns(parentSns));
    }

    @PostMapping("/merge/page")
    @ApiOperation(tags = {Tags.VERSION290, Tags.APP}, value = "合并健康辅助方和我的处方列表", notes = "合并健康辅助方和我的处方列表", httpMethod = "POST")
    @ResponseBody
    public CommonResponse<PageVO<MergeRecomListResultVO>> mergeRecomPage(@RequestBody MergeRecomListRequest mergeRecomListRequest) {
        LOGGER.info("------mergeRecomList param:mergeRecomListRequest={}", JSONUtil.toJsonStr(mergeRecomListRequest));
        mergeRecomListRequest.setUcPatientId(UserUtil.getUserId());
        PageVO<MergeRecomListResultVO> pageVO = prescriptionService.mergeRecomPage(mergeRecomListRequest);
        return CommonResponse.success(pageVO);
    }
}
