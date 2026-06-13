package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.followup.FollowUpMedicationScheduleVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.PrescriptionInstanceRelationReq;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.drstrong.health.common.response.prescription.PrescriptionJumpDetailsResponse;
import com.drstrong.health.common.vo.*;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.drstrong.health.followup.remote.domain.dto.FollowUpPlansDaDTO;
import com.drstrong.health.followupengine.remote.domain.dto.DoctorFollowupMedicationScheduleDTO;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.postsale.model.dto.PrescriptionPostsaleStatusDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.doctor.DoctorWorkDetailBO;
import com.naiterui.ehp.bp.bo.recommend.*;
import com.naiterui.ehp.bp.bo.recommend.param.RecomInfoParamBO;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.AmrRelationPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceServicePolicyEntity;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.ai.AIAgentService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.DoctorRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomInfoVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionCartVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;

@RequestMapping("inner")
@Controller
public class InnerRecomController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerRecomController.class);

    @Autowired
    IRecomService recomService;
    @Autowired
    IRecomDetailService recomDetailService;
    @Autowired
    IPrescriptionService prescriptionService;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;
    @Resource
    private IPrescriptionBusinessRelationService prescriptionBusinessRelationService;
    @Resource
    private IHistoryDataDealService historyDataDealService;

    @Resource
    private IPatientMedicationScheduleService patientMedicationScheduleService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private RecommendMqService recommendMqService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Resource
    private AIAgentService aiAgentService;

    @Resource
    private IPrescriptionInstanceServicePolicyService prescriptionInstanceServicePolicyService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService prescriptionServiceV2;

    @Resource
    private RecomUtil recomUtil;

    @PostMapping("/medicationSchedule/doctorFollowup/handle")
    @ResponseBody
    @ApiOperation("处理医生随访对患者用药计划的影响")
    public Boolean handleDoctorFollowupMedicationSchedule(@RequestBody @Valid DoctorFollowupMedicationScheduleDTO doctorFollowupMedicationScheduleDTO)  {
        LOGGER.info("处理医生随访对患者用药计划的影响 handleDoctorFollowupMedicationSchedule doctorFollowupMedicationScheduleDTO:{}",doctorFollowupMedicationScheduleDTO);
        return patientMedicationScheduleService.handleDoctorFollowupMedicationSchedule(doctorFollowupMedicationScheduleDTO);
    }

    @PostMapping("/medicationSchedule/getFollowUpRemindSchedule")
    @ResponseBody
    @ApiOperation("获取复诊预约的用药周期")
    public Result<List<PatientMedicationSchedule>> getFollowUpRemindSchedule(){
        List<PatientMedicationSchedule> patientMedicationScheduleList = patientMedicationScheduleService.getFollowUpRemindSchedule();
        return Result.success(patientMedicationScheduleList);
    }

    @PostMapping("/medicationSchedule/getFutureNotJudgeSchedule")
    @ResponseBody
    @ApiOperation("获取用药结束第3天未判定的用药计划")
    public Result<List<PatientMedicationSchedule>> getFutureNotJudgeSchedule(){
        List<PatientMedicationSchedule> patientMedicationScheduleList = patientMedicationScheduleService.getFutureNotJudgeSchedule();
        return Result.success(patientMedicationScheduleList);
    }


    @PostMapping("/selectOrderDeliveryDTOList")
    @ResponseBody
    @ApiOperation("通过开始时间获取线上有效用药周期")
    public ResponseVO<List<OrderDeliveryDTO>> selectOrderDeliveryDTOList(@RequestParam("dateFrom")Long dateFrom,
                                                                         @RequestParam("dateTo")Long dateTo)  {
        LOGGER.info("invoke selectOrderDeliveryDTOList dateFrom:{} dateTo:{}",dateFrom,dateTo);
        return PublicService.returnResponseVO(patientMedicationScheduleService.selectOrderDeliveryDTOList(DateUtil.date(dateFrom),DateUtil.date(dateTo)));
    }

    @PostMapping("/changeBdReminder")
    @ResponseBody
    @ApiOperation("修复脏数据")
    public ResponseVO<Void> changeBdReminder(@RequestBody PatientMedicationSchedule schedule) throws BusinessException {
        historyDataDealService.changeBdReminder(schedule);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("/selectByTime")
    @ResponseBody
    @ApiOperation("通过创建时间查询的新用药周期")
    public  List<PatientMedicationSchedule> selectByTime(@RequestParam(value = "timeFrom",required = false) @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime timeFrom,
                                         @RequestParam(value = "timeTo",required = false) @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime timeTo) throws BusinessException {

        return  historyDataDealService.selectByTime(timeFrom,timeTo);
    }
    /**
     * 获取推荐单信息
     * InnerIntegralController.getRecom()
     *
     * @param recomId
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    @RequestMapping("recom/get")
    @ResponseBody
    public ResponseVO<MedicationRecomBO> getRecom(Long recomId) throws BusinessException {
        if (null == recomId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        MedicationRecomBO recomVO = this.recomService.getRecomVO(recomId);
        return PublicService.returnResponseVO(recomVO);
    }

    @RequestMapping("recom/getRecomVOBySerialNumberList")
    @ResponseBody
    public ResponseVO<List<MedicationRecomBO>> getRecomVOBySerialNumberList(@RequestBody List<String> recomSerialNumbers) throws BusinessException {
        if (CollectionUtil.isEmpty(recomSerialNumbers)){
            PublicService.returnResponseVO(Collections.emptyList());
        }
        List<MedicationRecomBO> recomVO = this.recomService.getRecomVOBySerialNumberList(recomSerialNumbers);
        return  PublicService.returnResponseVO(recomVO);
    }

    @RequestMapping("recom/getserial")
    @ResponseBody
    public  ResponseVO<String> getserial(Long recomId,Integer recomType) throws BusinessException {
        if (null == recomId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        String serialNumber =  this.recomService.serialNumber(recomId,recomType);
        return PublicService.returnResponseVO(serialNumber);
    }

    /**
     * 批量获取推荐单信息
     * InnerIntegralController.getRecomList()
     *
     * @param recomIds
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "批量获取推荐单信息", notes = "批量获取推荐单信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "recomIds", value = "推荐ID集合", required = true, dataType = "strig", paramType = "query") })
    @RequestMapping("recom/list/get")
    @ResponseBody
    public ResponseVO<List<MedicationRecomBO>> getRecomList(String recomIds) throws BusinessException {

        if (StringUtils.isBlank(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Set<Long> recomIdSet = new HashSet<>(StringUtil.convertLongStr2List(recomIds, ","));
        List<MedicationRecomBO> recomVOList = this.recomService.getMedicationRecomByIds(recomIdSet);
        return PublicService.returnResponseVO(recomVOList);
    }

    /**
     * 批量查询处方信息
     *
     * @author liuqiuyi
     * @date 2023/2/15 15:33
     */
    @PostMapping("recom/list")
    @ResponseBody
    public ResponseVO<List<MedicationRecomExtendBO>> listRecom(@RequestBody Set<Long> recomIds) throws BusinessException {
        return PublicService.returnResponseVO(recomService.listRecom(recomIds));
    }

    /**
     * 根据orderSn查询处方IDS
     */
    @PostMapping("recom/getByOrderSn")
    @ResponseBody
    public ResponseVO<List<Long>> getRecomByOrderSn(@RequestParam("orderSn") String orderSn) throws BusinessException {
        return PublicService.returnResponseVO(prescriptionService.getRecomByOrderSn(orderSn));
    }

    /**
     * 推荐单成单状态同步
     * <p>
     * InnerIntegralController.updateOrderRecom()
     *
     * @param orderInfoBO
     * @return
     *
     * @throws BusinessException
     * @Author gongbaoqiang
     * @Date 2018年10月19日
     * @since 3.4.0
     */

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "推荐单成单状态同步", notes = "推荐单成单状态同步", httpMethod = "POST")
    @PostMapping("recom/order/update/new")
    @ResponseBody
    public ResponseVO<Void> updateOrderRecom(@RequestBody RecomOrderInfoBO orderInfoBO) throws
            BusinessException {
        if (orderInfoBO == null) {
            LOGGER.error("更新推荐购买状态参数为空。");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<RecomInfoParamBO> recominfo = orderInfoBO.getRecomInfo();
        if (CollectionUtils.isEmpty(recominfo)) {
            LOGGER.error("更新推荐购买状态参数的推荐信息为空：recominfo=null");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        LOGGER.info("更新推荐购买状态参数, orderInfoBO={}", orderInfoBO.toString());
        this.recomService.updateOrderRecom(orderInfoBO);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "售后处方状态同步", notes = "售后处方状态同步", httpMethod = "POST")
    @PostMapping("recom/order/refundUpdate")
    @ResponseBody
    public ResponseVO<Void> updateRefundRecom(@RequestBody MedicationRecomBO medicationRecomBO) throws
            BusinessException {
        if (medicationRecomBO == null) {
            LOGGER.error("更新售后处方参数为空。");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        LOGGER.info("更新售后处方状态参数, medicationRecomBO={}", medicationRecomBO.toString());
        this.recomService.updateRefundRecom(medicationRecomBO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "通过编号 售后处方状态同步-V2", notes = "通过编号 售后处方状态同步-V2", httpMethod = "POST")
    @PostMapping("recom/order/refundUpdate-v2")
    @ResponseBody
    void updatePrescriptionPostsaleStatus(@RequestBody Collection<PrescriptionPostsaleStatusDTO> dtoList){
        LOGGER.info("更新售后处方状态参数 Collection<PrescriptionPostsaleStatusDTO> :{}",dtoList);
        if (CollectionUtils.isEmpty(dtoList)) return ;
        this.recomService.updateRefundRecomBySn(dtoList);
    }

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "通过ID 售后处方状态同步-V2", notes = "通过ID 售后处方状态同步-V2", httpMethod = "POST")
    @PostMapping("recom/order/refundUpdateById-v2")
    @ResponseBody
    void updatePrescriptionPostsaleStatusById(@RequestBody Collection<PrescriptionPostsaleStatusDTO> dtoList){
        LOGGER.info("更新售后处方状态参数 Collection<PrescriptionPostsaleStatusDTO> :{}",dtoList);
        if (CollectionUtils.isEmpty(dtoList)) return ;
        this.recomService.updateRefundRecomById(dtoList);
    }


    /**
     * 获取推荐详情信息
     * InnerIntegralController.getRecomDetailList()
     *
     * @param recomIds
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */

    @ApiOperation(tags = { Tags.INNER_RECOM }, value = "获取推荐详情信息", notes = "获取推荐详情信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "recomIds", value = "推荐ID集合", required = true, dataType = "string", paramType = "query") })
    @PostMapping("recomdetail/list/get")
    @ResponseBody
    public ResponseVO<List<MedicationRecomDetailBO>> getRecomDetailList(String recomIds) throws BusinessException {

        if (StringUtils.isBlank(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Set<Long> recomIdSet = new HashSet<>(StringUtil.convertLongStr2List(recomIds, ","));
        List<MedicationRecomDetailVO> recomVOList = this.recomDetailService.getDetailsByRecomIds(recomIdSet);
        List<MedicationRecomDetailBO> recomDetailBOList = new ArrayList<>();
        BeanUtil.copyList(recomVOList, recomDetailBOList, MedicationRecomDetailBO.class);
        return PublicService.returnResponseVO(recomDetailBOList);
    }

    /**
     * 批量获取推荐详情信息
     * InnerIntegralController.getPrescriptionList()
     *
     * @param orderId
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 1.0.0
     */

    @RequestMapping("prescription/list/get")
    @ResponseBody
    public ResponseVO<List<DrPointPrescriptionBO>> getPrescriptionList(Long orderId, Long doctorId, String recomIds) throws BusinessException {

        if (null == orderId || null == doctorId || StringUtils.isBlank(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        LOGGER.info("inner批量获取推荐详情信息，recomIds={}", recomIds);
        List<DrPointPrescriptionBO> recomVOList = this.recomService.getPrescriptionList(orderId, doctorId, recomIds);
        return PublicService.returnResponseVO(recomVOList);
    }

    /**
     * 根据推荐ID获取医生列表
     * InnerIntegralController.getRecomDoctorIds()
     *
     * @param recomIds
     *
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年9月21日
     * @since 2.11.0
     */

    @RequestMapping("recom/doctor/list")
    @ResponseBody
    public ResponseVO<List<Long>> getRecomDoctorIds(String recomIds) throws BusinessException {
        if (recomIds == null || "".equals(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Set<Long> recomIdSet = StringUtil.convertLongStr2Set(recomIds, ",");
        Set<Long> doctorIdSet = this.recomService.getRecomDoctorInviter(recomIdSet);
        List<Long> doctorIdList = new ArrayList<>(doctorIdSet);

        return PublicService.returnResponseVO(doctorIdList);
    }

    /**
     * 获取医生业务基础数据
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    @RequestMapping("/doctor/business/data")
    @ResponseBody
    public ResponseVO<DrBaseBusinessDataBO> getDrBaseBusinessData(Long doctorId) throws BusinessException {
        return PublicService.returnResponseVO(recomService.getDrBaseBusinessData(doctorId));
    }

    /**
     * 获取医生当月处方通过数
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    @RequestMapping("/doctor/recommend/data")
    @ResponseBody
    public ResponseVO<DoctorWorkDetailBO> getRecommendData(Long doctorId)  {
        return PublicService.returnResponseVO(recomService.getRecommendData(doctorId));
    }


    /**
     * 待支付处方
     * @return
     */
    @GetMapping("/recom/toPay")
    @ResponseBody
    public ResponseVO<List<MedicationRecomVO>> getToPayList(Long patientId){
        LOGGER.info("------patient prescription list param; patientId={}", patientId);
        List<MedicationRecomVO> list = prescriptionService.getListByPatientAndStatus(patientId, 2);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }



    /**
     * 处方按医生分组
     * @return
     */
    @GetMapping("/recom/groupByDoctor")
    @ResponseBody
    public ResponseVO<List<DoctorRecomVO>> groupByDoctor(@RequestParam("recomIds") Set<Long> recomIds){
        LOGGER.info("------patient prescription list param; recomIds={}", recomIds);
        List<DoctorRecomVO> medicationRecomVOS = prescriptionService.groupByDoctor(recomIds);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, medicationRecomVOS);
    }


    /**
     * 处方按医生分组【健康商城使用】
     * @return
     */
    @PostMapping("/recom/mallGroupByDoctor")
    @ResponseBody
    public ResponseVO<List<MallPrescriptionCartVO>> mallGroupByDoctor(@RequestBody  Set<Long> prescriptionIds){
        LOGGER.info("【健康商城调用】获取购物车处方按医生分组,prescriptionIds={}", prescriptionIds);
        List<MallPrescriptionCartVO> mallPrescriptionCartVOS = prescriptionService.mallGroupByDoctor(prescriptionIds, true);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, mallPrescriptionCartVOS);
    }


    /**
     * 处方按医生分组【健康商城二期】
     * @return
     */
    @PostMapping("/recommend/mallGroupByDoctor")
    @ResponseBody
    public List<MallPrescriptionCartVO> mallGroupByDoctorV2(@RequestBody  Set<Long> prescriptionIds){
        LOGGER.info("【健康商城调用】获取购物车处方按医生分组,prescriptionIds={}", prescriptionIds);
        return prescriptionService.mallGroupByDoctor(prescriptionIds, true);
    }


    /**
     * 更新处方价格
     * @param skuId
     * @param price
     */
    @PostMapping("/recom/updateRecomPrice")
    @ResponseBody
    public void updateRecomPrice(@RequestParam("skuId") Long skuId, @RequestParam("price") Integer price){
        prescriptionService.updateRecomDetailPrice(skuId, price);
        return;
    }

    /**
     * 获取推荐单信息
     * @param recomId
     * @return
     * @throws BusinessException
     */
    @RequestMapping("recom/getRecomInfo")
    @ResponseBody
    public ResponseVO<MedicationRecomInfoVO> getRecomInfo(Long recomId) throws BusinessException {
        if (null == recomId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        MedicationRecomInfoVO medicationRecomInfoVO = new MedicationRecomInfoVO();
        BeanUtils.copyProperties(recomInfo,medicationRecomInfoVO);
        return PublicService.returnResponseVO(medicationRecomInfoVO);
    }


    /**
     * 恢复处方状态
     */
    @PostMapping("recom/recover")
    @ResponseBody
    public void updateRecomStatus(){
        prescriptionService.recoverRecomStatus();
        return;
    }


    /**
     * @see com.naiterui.ehp.bp.support.security.RecommendLoginInterceptor
     * @param ids
     * @return
     */
    @PostMapping("/western-prescription/list")
    @ResponseBody
    public ResponseVO<List<MallPrescriptionDTO>> getHealthPrescription(@RequestBody Set<Long> ids) {
        return PublicService.returnResponseVO(prescriptionRecommendService.getWesternPrescriptionByIds(ids));
    }


    @PostMapping("/health-prescription/list")
    @ResponseBody
    public ResponseVO<List<MallPrescriptionDTO>> getMallHealthPrescription(@RequestBody Set<Long> ids) {
        return PublicService.returnResponseVO(healthPrescriptionService.getMallHealthPrescriptionList(ids));
    }


    @PostMapping("/prescription/update")
    @ResponseBody
    @Deprecated
    public void updatePrescription(@RequestParam("ids") Set<Long> ids, @RequestParam("status") Integer status){
        prescriptionRecommendService.updatePrescription(ids,status);
    }

    /**
     * 处方状态变更，包括父处方状态变更
     *
     * @author liuqiuyi
     * @date 2025/8/11 15:09
     */
    @PostMapping("/recommend-status/update")
    @ResponseBody
    public ResponseVO<Boolean> updateRecommendStatus(@RequestBody @Valid RecommendStateRequest recommendStateRequest) {
        List<String> parentSnList = prescriptionRecommendService.updateRecommendStatus(recommendStateRequest);
        prescriptionRecommendService.updateWaitAuditRecommendMsgInfo(parentSnList, recommendStateRequest);
        return PublicService.returnResponseVO(Boolean.TRUE);
    }

    @ApiOperation("【H5-BD工作台】根据医生的id列表查询医生最新开方时间")
    @PostMapping("/prescription/instance/doctorLastPrescriptionTime")
    @ResponseBody
    public Result<Map<Long, Date>> doctorLastPrescriptionTime(@RequestBody List<Long> doctorIds) {
        return Result.success(medicationRecomService.doctorLastPrescriptionTime(doctorIds));
    }

    @ApiOperation("【H5-BD工作台】根据医生的id查询协定方上架数量")
    @PostMapping("/prescription/doctor/protocolPrescriptionNum")
    @ResponseBody
    public Result<Map<Long, Integer>> doctorProtocolPrescriptionNum(@RequestBody List<Long> doctorIds) {
        return Result.success(medicationRecomService.doctorProtocolPrescriptionNum(doctorIds));
    }

    @ApiOperation("查询有效、未过期的用药计划")
    @PostMapping("/prescription/pagingPatientMedicationSchedule")
    @ResponseBody
    public PageResult<FollowUpMedicationScheduleVO> pagingPatientMedicationSchedule(@RequestBody FollowUpPlansDaDTO dto) {
        LOGGER.info("查询有效、未过期的用药计划,dto={}", dto);
        return patientMedicationScheduleService.pagingPatientMedicationSchedule(dto);
    }

    @ApiOperation("根据id查询有效、未过期的用药计划")
    @GetMapping("/prescription/getPatientMedicationScheduleById")
    @ResponseBody
    public Result<FollowUpMedicationScheduleVO> getPatientMedicationScheduleById(@RequestParam("medicationScheduleId")Long medicationScheduleId) {
        LOGGER.info("根据id查询有效、未过期的用药计划：{}", medicationScheduleId);
        return Result.success(patientMedicationScheduleService.getPatientMedicationScheduleById(medicationScheduleId));
    }

    @ApiOperation("根据处方id、处方类型获取用药计划")
    @GetMapping("/prescription/getPatientMedicationScheduleByRecomIdAndRecomType")
    @ResponseBody
    public Result<FollowUpMedicationScheduleVO> getPatientMedicationScheduleByRecomIdAndRecomType(@RequestParam("recomId") Long recomId, @RequestParam("recomType") Integer recomType) {
        LOGGER.info("根据处方id、处方类型获取用药计划recomId：{} recomType：{}", recomId, recomType);
        return Result.success(patientMedicationScheduleService.getPatientMedicationScheduleByRecomIdAndRecomType(recomId, recomType));
    }
    @GetMapping("/recom/getRecomStatus")
    @ResponseBody
    @ApiOperation(value = "获取处方状态", httpMethod = "POST")
    Result<Integer> getRecomStatus(@RequestParam("recomId") Long recomId){
        return Result.success(medicationRecomService.getRecomStatus(recomId));

    }

    @Deprecated
    @ApiOperation("接受IM发送签收通知延迟消息的回调逻辑")
    @PostMapping("/accept/signForMsg/delay/callback-1")
    @ResponseBody
    public void acceptSignForMsgDelayFirstCallback(@RequestBody Map<String, Object> payload) {
        LOGGER.info("接受IM发送签收通知延迟消息的回调逻辑callback-1 payload：{}", payload);
        String businessJSON = (String) payload.get("businessJSON");
        String msgId = (String) payload.get("msgId");
        recommendMqService.acceptSignForMsgDelayFirstCallback(businessJSON, msgId);
    }

    @Deprecated
    @ApiOperation("接受IM发送签收通知延迟消息的回调逻辑")
    @PostMapping("/accept/signForMsg/delay/callback-2")
    @ResponseBody
    public void acceptSignForMsgDelaySecondCallback(@RequestBody Map<String, Object> payload) {
        LOGGER.info("接受IM发送签收通知延迟消息的回调逻辑callback-2 payload：{}", payload);
        String businessJSON = (String) payload.get("businessJSON");
        String msgId = (String) payload.get("msgId");
        recommendMqService.acceptSignForMsgDelaySecondCallback(businessJSON, msgId);
    }

    @PostMapping("/recommend/filterInvalid")
    @ResponseBody
    @ApiOperation(value = "过滤出已作废、失效的处方ID", httpMethod = "POST")
    Result<List<Long>> filterInvalidRecommend(@RequestBody List<Long> recomIds) {
        return Result.success(medicationRecomService.filterInvalidRecommend(recomIds));
    }

    @ApiOperation("接受IM发送订单签收系统消息的回调逻辑")
    @PostMapping("/accept/signFor/sendDelayMsgByAdmin/callback")
    @ResponseBody
    public void sendDelayMsgByAdminCallback(@RequestBody Map<String, Object> payload) {
        LOGGER.info("接受IM发送订单签收系统消息的回调逻辑 payload：{}", payload);
        String businessJSON = (String) payload.get("businessJSON");
        String msgId = (String) payload.get("msgId");
        recommendMqService.sendDelayMsgByAdminCallback(businessJSON, msgId);
    }

    @GetMapping("/recommend/selectConsultSetCancelCure")
    @ApiOperation(value = "需求跟踪-患者问诊后开具处方无复诊日期", httpMethod = "GET")
    @ResponseBody
    public Result<List<MedicationRecommendDTO>> selectConsultSetCancelCure(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime){
        return Result.success(medicationRecomService.selectConsultSetCancelCure(createTime));
    }

    @GetMapping("/recommend/selectMedicationRecommendRecentlyResponseVO")
    @ApiOperation(value = "根据医患信息查询最后一次开方", httpMethod = "GET")
    @ResponseBody
    public ResponseVO<MedicationRecommendDTO> selectMedicationRecommendRecentlyResponseVO(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return PublicService.returnResponseVO(medicationRecomService.selectMedicationRecommendRecently(ucPatientId, ucDoctorId));
    }

    @GetMapping("/recommend/selectMedicationRecommendRecently")
    @ApiOperation(value = "根据医患信息查询最后一次开方", httpMethod = "GET")
    @ResponseBody
    public Result<MedicationRecommendDTO> selectMedicationRecommendRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(medicationRecomService.selectMedicationRecommendRecently(ucPatientId, ucDoctorId));
    }


    @GetMapping("/recommend/selectOnlyHealthSetCancelCure")
    @ApiOperation(value = "需求跟踪-患者单开健康辅助方无复诊日期", httpMethod = "GET")
    @ResponseBody
    public Result<List<HealthPrescirptUnCureDTO>> selectOnlyHealthSetCancelCure(@RequestParam("localDateTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime localDateTime){
        return Result.success(healthPrescriptionService.selectOnlyHealthSetCancelCure(localDateTime));
    }

    @GetMapping("/recommend/selectHealthRecommendRecently")
    @ApiOperation(value = "根据医患信息查询最后一次单开健康辅助方", httpMethod = "GET")
    @ResponseBody
    public Result<HealthPrescirptUnCureDTO> selectHealthRecommendRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(healthPrescriptionService.selectHealthRecommendRecently(ucPatientId, ucDoctorId));
    }
    @ApiOperation(value = "根据处方Id查处方类型")
    @PostMapping("/queryPrescriptionDetails")
    @ResponseBody
    public Result<List<PrescriptionJumpDetailsResponse>> queryPrescriptionJumpDetails(@RequestParam List<Long> instanceIds) {
        List<PrescriptionJumpDetailsResponse> detailsResponses=prescriptionBusinessRelationService.getPrescriptionJumpDetails(instanceIds);
        return Result.success(detailsResponses);
    }

    @GetMapping("/recommend/prescription/queryByInstanceSn")
    @ApiOperation(value = "查询处方实例", httpMethod = "GET")
    @ResponseBody
    public Result<PrescriptionInstanceRelation> queryByInstanceSn(@RequestParam("instanceSn") String instanceSn) {
        return Result.success(prescriptionInstanceRelationService.queryByInstanceSn(instanceSn));
    }

    @PostMapping("/recommend/prescription/queryParentByInstanceSns")
    @ApiOperation(value = "查询父处方信息", httpMethod = "POST")
    @ResponseBody
    public Result<List<PrescriptionInstanceRelationResponse>> queryParentByInstanceSns(@RequestBody Set<String> instanceSns) {
        return Result.success(prescriptionInstanceRelationService.queryParentByInstanceSns(instanceSns));
    }

    @PostMapping("/recommend/prescription/batchQueryParentSnTime")
    @ApiOperation(value = "查询处方的父处方开方时间", httpMethod = "POST")
    @ResponseBody
    public Result<Map<String, Long>> batchQueryParentSnTime(@RequestBody Set<String> instanceSns) {
        return Result.success(prescriptionInstanceRelationService.batchQueryParentSnTime(instanceSns));
    }

    @PostMapping("/recommend/prescription/queryUnionPrescriptionInnerType")
    @ApiOperation(value = "查询处方的内部类型", httpMethod = "POST")
    @ResponseBody
    public Result<Map<String, Integer>> queryUnionPrescriptionInnerType(@RequestBody Set<String> parentSnList) {
        return Result.success(prescriptionInstanceRelationService.queryUnionPrescriptionInnerType(parentSnList));
    }

    @ApiOperation(value = "更新预病历关联处方信息表中患者信息")
    @PostMapping("/recommend/updateAmrPatientInfo")
    @ResponseBody
    public Result<Void> updateAmrPatientInfo(@RequestBody BdAccompanyUpdateReq req) {
        amrRelationPrescriptionService.updateAmrPatientInfo(req);
        return Result.success();
    }

    @GetMapping("/recommend/lastDiagnosisInfo/byUcPatientId")
    @ApiOperation(value = "患者最新诊断信息", httpMethod = "GET")
    @ResponseBody
    public Result<PatientDiagnosisInfoVO> getLastPatientDiagnosisInfo(@RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(drMedicationRecomDiagnosisService.getLastPatientDiagnosisInfoByUcPatientId(ucPatientId));
    }

    @ApiOperation(value = "查询已确认预病历数量")
    @PostMapping("/recommend/countConfirmedAdvanceMedicalRecord")
    @ResponseBody
    public Result<Integer> countConfirmedAdvanceMedicalRecord(@RequestBody BdAccompanyQueryReq req) {
        return Result.success(advanceMedicalRecordService.countConfirmedAdvanceMedicalRecord(req));
    }

    @PostMapping("/recommend/getAmrListByPrescriptionSns")
    @ApiOperation(value = "根据处方sn列表查询预病历关联处方列表")
    @ResponseBody
    public Result<List<AmrRelationPrescriptionVO>> getAmrListByPrescriptionSns(@RequestBody List<String> prescriptionSns) {
        List<AmrRelationPrescription> listByInstanceSnList = amrRelationPrescriptionService.getListByInstanceSnList(prescriptionSns);
        List<AmrRelationPrescriptionVO> amrRelationPrescriptionVos = new ArrayList<>();
        BeanUtil.copyList(listByInstanceSnList, amrRelationPrescriptionVos, AmrRelationPrescriptionVO.class);
        return Result.success(amrRelationPrescriptionVos);
    }

    @ApiOperation(value = "查询预病历类型")
    @GetMapping("/recommend/getAdvanceMedicalRecordTypeById")
    @ResponseBody
    public Result<Integer> getAdvanceMedicalRecordTypeById(@RequestParam("id") Long id) {
        return Result.success(advanceMedicalRecordService.getAdvanceMedicalRecordTypeById(id));
    }

    @ApiOperation(value = "合并预病历", httpMethod = "POST")
    @PostMapping("/recommend/margeAdvanceMedicalRecord")
    @ResponseBody
    public Result<Void> margeAdvanceMedicalRecord(@RequestBody List<Long> accompanyPatientsRecordIds){
        advanceMedicalRecordService.margeAdvanceMedicalRecord(accompanyPatientsRecordIds);
        return Result.success();
    }

    @ApiOperation("根据陪诊列表id获取处方编码列表")
    @PostMapping("/recommend/getPrescriptionSnListByAccompanyPatientsRecordIds")
    @ResponseBody
    public Result<List<AmrRelationPrescriptionVO>> getPrescriptionSnListByAccompanyPatientsRecordIds(@RequestBody List<Long> accompanyPatientsRecordIds) {
        return Result.success(advanceMedicalRecordService.getPrescriptionSnListByAccompanyPatientsRecordIds(accompanyPatientsRecordIds));
    }

    @ApiOperation("查询最新处方实例")
    @GetMapping("/recommend/prescription/getNewestInstance")
    @ResponseBody
    public Result<PrescriptionSimpleInstanceBO> getNewestInstance(@RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(prescriptionInstanceRelationService.getNewestInstance(ucPatientId));
    }

    @ApiOperation("联合处方详情")
    @GetMapping("/recommend/main/unite/detail")
    @ResponseBody
    public Result<UnitePrescriptionDetailVO> unitePrescriptionDetail(
            @RequestParam(value = "prescriptionSn", required = false) String prescriptionSn,
            @RequestParam(value = "recommendType", required = false) Integer recommendType,
            @RequestParam(value = "instanceId", required = false) Long instanceId) throws BusinessException {
        return Result.success(prescriptionServiceV2.unitePrescriptionDetail(prescriptionSn, recommendType, instanceId));
    }

    @ApiOperation("查询最近一次处方中的患者名称")
    @GetMapping("/recommend/lastPatientInfo")
    @ResponseBody
    public ResponseVO<LastPatientInfoVo> recommendLastPatientInfo(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                              @RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(prescriptionServiceV2.recommendLastPatientInfo(ucDoctorId, ucPatientId));
    }

    /**
     * 患者处方中的诊断统计
     *
     * @param patientDiseaseCountRequest
     * @return
     */
    @ApiOperation("患者处方中的诊断统计")
    @PostMapping("/recommend/patient/disease/count")
    @ResponseBody
    public ResponseVO<PatientDiseaseCountInfoVo> patientRecommendDiseaseCount(@RequestBody PatientDiseaseCountRequest patientDiseaseCountRequest) {
        return PublicService.returnResponseVO(recomService.patientRecommendDiseaseCount(patientDiseaseCountRequest));
    }

    @ApiOperation(value = "查询医患待购处方")
    @GetMapping("/recommend/getWaitBuyParentSnByUcDoctorIdAndUcPatientId")
    @ResponseBody
    public Result<List<String>> getWaitBuyParentSnByUcDoctorIdAndUcPatientId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(ucPatientId, ucDoctorId));
    }

    @ApiOperation(value = "关闭处方待购智能体")
    @PostMapping("/recommend/ai/stopPreWaitBuyAiAgentService")
    @ResponseBody
    public Result<Void> stopPreWaitBuyAiAgentService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg) {
        aiAgentService.stopPreWaitBuyAiAgentService(aiAgentServiceMqMsg);
        return Result.success();
    }

    @ApiOperation("联合处方服务费")
    @GetMapping("/recommend/service/fee")
    @ResponseBody
    public Result<UnitePrescriptionDetailVO> unitePrescriptionServiceFee(@RequestParam(value = "prescriptionSn") String prescriptionSn) throws BusinessException {
        return Result.success(prescriptionServiceV2.unitePrescriptionServiceFee(prescriptionSn));
    }

    @ApiOperation("待购联合处方详情")
    @GetMapping("/unite/prescriptionDetail")
    @ResponseBody
    public ResponseVO<List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail>> getUnitePrescriptionDetail(@RequestParam("prescriptionSnList") List<String> prescriptionSnList) {
        return PublicService.returnResponseVO(prescriptionServiceV2.getUnitePrescriptionDetail(prescriptionSnList));
    }

    @ApiOperation("续方提醒联合处方详情")
    @GetMapping("/xufangRemindPrescriptionInfo")
    @ResponseBody
    public ResponseVO<List<XufangRemindBacklogVO>> getXufangRemindPrescriptionInfo(@RequestParam("prescriptionSnList") List<String> prescriptionSnList) {
        return PublicService.returnResponseVO(prescriptionServiceV2.getXufangRemindPrescriptionInfo(prescriptionSnList));
    }

    @ApiOperation("疗效跟踪处方详情")
    @GetMapping("/efficacyFollowupPrescriptionInfo")
    @ResponseBody
    public ResponseVO<List<EfficacyFollowupBacklogVO>> getEfficacyFollowupPrescriptionInfo(@RequestParam("serialNumberList") List<String> serialNumberList) {
        return PublicService.returnResponseVO(prescriptionServiceV2.getEfficacyFollowupPrescriptionInfo(serialNumberList));
    }

    @ApiOperation("患者治疗方案信息")
    @GetMapping("/patientPrescriptionInfo")
    @ResponseBody
    public ResponseVO<PageResult<com.drstrong.health.common.vo.prescription.PatientPrescriptionVO>> getPatientPrescriptionInfo(
            @RequestParam(value = "doctorUcId") Long doctorUcId,
            @RequestParam(value = "pageNo") Integer pageNo,
            @RequestParam(value = "pageSize") Integer pageSize,
            @RequestParam("patientUcId") Long patientUcId) {
        return PublicService.returnResponseVO(prescriptionServiceV2.getPatientPrescriptionInfo(doctorUcId, pageNo, pageSize, patientUcId));
    }

    @ApiOperation("患者治疗方案信息V2 就诊人搜索")
    @GetMapping("/patientPrescriptionInfo/v2")
    @ResponseBody
    public ResponseVO<PageResult<com.drstrong.health.common.vo.prescription.PatientPrescriptionVO>> getPatientPrescriptionInfoV2(
            @RequestParam(value = "doctorUcId") Long doctorUcId,
            @RequestParam(value = "patientProfileSearchKey" , required = false) String patientProfileSearchKey,
            @RequestParam(value = "pageNo") Integer pageNo,
            @RequestParam(value = "pageSize") Integer pageSize,
            @RequestParam("patientUcId") Long patientUcId) {
        return PublicService.returnResponseVO(prescriptionServiceV2.getPatientPrescriptionInfoV2(doctorUcId, patientProfileSearchKey, pageNo, pageSize, patientUcId));
    }

    @ApiOperation("修复患者待支付处方待办信息")
    @PostMapping("/repairUnpaidBacklogInfo")
    @ResponseBody
    public ResponseVO<Void> repairUnpaidBacklogInfo(@RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                     @RequestParam(value = "parentSnList", required = false) List<String> parentSnList) {
        prescriptionServiceV2.repairUnpaidBacklogInfo(ucUserId, parentSnList);
        return PublicService.returnResponseVO();
    }

    @ApiOperation(value = "保存场景、发放主动任务")
    @PostMapping("/recommend/ai/saveAiAgentAndMsgSendCommonService")
    @ResponseBody
    public Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg) {
        aiAgentService.saveAiAgentAndMsgSendCommonService(aiAgentServiceMqMsg);
        return Result.success();
    }


    @ApiOperation("处方政策数据修复")
    @PostMapping("/repairRecommendPolicyData")
    @ResponseBody
    public Result<Void> repairRecommendPolicyData(@RequestParam(value = "instanceSn") String instanceSn) {
        prescriptionInstanceServicePolicyService.repairRecommendPolicyData(instanceSn);
        return Result.success();
    }

    @ApiOperation("根据处方编码批量查询关联预病历/智能处方关联信息")
    @PostMapping("/recommend/queryAmrRelationAndAdvanceRecordVOList")
    @ResponseBody
    public Result<List<AmrRelationAndAdvanceRecordVO>> queryAmrRelationAndAdvanceRecordVOList(@RequestBody Set<String> parentSnList) {
        List<AmrRelationAndAdvanceRecordVO> amrRelationAndAdvanceRecordVOS = recomUtil.queryAmrRelationAndAdvanceRecordVOList(parentSnList);
        return Result.success(amrRelationAndAdvanceRecordVOS);
    }

    @ApiOperation("批量获取治疗方案价格")
    @PostMapping("/recommend/getTreatmentPlanPrice")
    @ResponseBody
    public Result<List<PrescriptionInstanceServicePolicyVO>> getTreatmentPlanPrice(@RequestBody List<String> instanceSnList) {
        List<PrescriptionInstanceServicePolicyVO> result = prescriptionInstanceServicePolicyService.getTreatmentPlanPrice(instanceSnList);
        return Result.success(result);
    }

    @ApiOperation("批量获取治疗方案商品信息")
    @PostMapping("/recommend/getTreatmentPlanGoodsInfo")
    @ResponseBody
    public Result<Map<String,List<MedicineDetailVO>>> getTreatmentPlanGoodsInfo(@RequestBody List<String> instanceSnList) {
        Map<String,List<MedicineDetailVO>> resultMap = prescriptionService.getTreatmentPlanGoodsInfo(instanceSnList);
        return Result.success(resultMap);
    }

    @ApiOperation("指定时间内的未购买处方")
    @PostMapping("/recommend/getUnPurchasePrescription")
    @ResponseBody
    public Result<List<PrescriptionInstanceRelationResponse>> getUnPurchasePrescription(@RequestBody PrescriptionInstanceRelationReq req) {
        List<PrescriptionInstanceRelationResponse> resultList = prescriptionInstanceServicePolicyService.getUnPurchasePrescription(req);
        return Result.success(resultList);
    }

}
