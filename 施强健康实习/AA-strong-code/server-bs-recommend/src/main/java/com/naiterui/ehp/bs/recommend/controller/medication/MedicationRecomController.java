package com.naiterui.ehp.bs.recommend.controller.medication;

import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.RecomInvalidResultBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.controller.request.DoctorRecommendListRequest;
import com.naiterui.ehp.bs.recommend.controller.request.RecommendRepealVerifyRequest;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecommendRepealVerifyDTO;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionBlackListMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.OrderRemoteService;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.draft.DraftBoxParamVO;
import com.naiterui.ehp.bs.recommend.vo.draft.DraftBoxVO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Api(tags = Tags.RECOM)
@RequestMapping("recom")
@RestController
public class MedicationRecomController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationRecomController.class);

    @Autowired
    private IPrescriptionService prescriptionService;
    @Autowired
    private IRecomService recomService;
    @Autowired
    private IRecomCreaterService recomCreaterService;
    @Autowired
    private IRecomDraftService recomDraftService;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private IMedicationRequireService medicationRequireService;
    @Autowired
    private PrescriptionBlackListMapper prescriptionBlackListMapper;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    /**
     * 医生端(3.4.0 以后弃用)
     * 创建推荐单
     * RecomController.save()
     *
     * @param vo
     *
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年7月28日
     * @since 2.9.0
     */

    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "保存推荐记录", notes = "创建推荐单", httpMethod = "POST")
    @RequestMapping("save")
    public ResponseVO<RecomVO> save(Long doctorId, @RequestBody RecomParamVO vo, @RequestHeader String _v) throws BusinessException {
        LOGGER.info("[recom]保存处方单start. doctorId:{}, patientId:{}, vo: {}", doctorId, vo.getPatientId(), vo);
        long start = System.currentTimeMillis();
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        RecomVO recomVO = this.recomCreaterService.saveRecom(doctorId, vo, recomEsignDTO, UserUtil.getUserId());
        LOGGER.info("[recom]保存处方单end. cost:{}", System.currentTimeMillis() - start);
        return PublicService.returnResponseVO(recomVO);
    }

    /**
     * 创建推荐单--在原来基础上新增医生黑名单校验
     */
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "保存推荐记录--在原来基础上新增医生黑名单校验", notes = "创建推荐单", httpMethod = "POST")
    @ApiImplicitParams({ 
    	@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") 
    })
    @RequestMapping("safe/save")
    public ResponseVO<RecomVO> safeSave(@RequestParam Long doctorId, @RequestBody RecomParamVO vo, @RequestHeader String _v) throws BusinessException {
        LOGGER.info("[recom]保存处方单start. doctorId:{}, patientId:{}, vo: {} ", doctorId, vo.getPatientId(), vo);
        int blackCount = prescriptionBlackListMapper.getBlackListByDoctorId(doctorId);
        if (blackCount > 0){
            return PublicService.returnResponseVO(BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getCode(),
                    BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getValue(), null);
        }
        return save(doctorId, vo, _v);
    }
    
    /**
     * 发送推荐单
     * RecomController.confirm()
     *
     * @param doctorId
     * @param recomId
     * @param force
     *
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年7月28日
     * @since 2.9.0
     */

    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "确认推荐", notes = "发送推荐单", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recomId", value = "推荐ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recordId", value = "病历ID", dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "force", value = "是否强制推荐", required = true, dataType = "boolean", paramType = "query"),
            @ApiImplicitParam(name = "uniqueId", value = "预签名id", required = true, dataType = "string", paramType = "query"), })
    @RequestMapping("confirm")
    public ResponseVO<RecomResultVO> confirm(Long doctorId, Long recomId, String recordId, Boolean force, String uniqueId) throws BusinessException {
        LOGGER.info("[recom]发送推荐start. doctorId:{}, recomId:{}, force:{},recordId:{}", doctorId, recomId, force, recordId);
        long start = System.currentTimeMillis();

        if (null == doctorId || null == recomId) {
            LOGGER.warn("[recom]发送推荐 recom/confirm ERROR ; param error : doctorId={},recomId={},force={}", doctorId, recomId, force);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (force == null) {
            force = false;
        }
        RecomResultVO vo = this.recomCreaterService.saveRecomConfirm(doctorId, recomId, force, recordId, uniqueId);

        LOGGER.info("[recom]发送推荐end. cost:{}, recomId:{}", System.currentTimeMillis() - start, recomId);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 再次推荐用药(推药详情)
     */
    @ApiOperation(value = "一键续方", notes = "医生针对已成功推荐的单子进行二次推荐操作", httpMethod = "POST")
    @ApiImplicitParams({ 
    	@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "id", value = "推荐单/求药单ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "type", value = "类型(1，处方单；2，求药单)", required = true, dataType = "int", paramType = "query") 
    })
    @RequestMapping("repeat")
    public ResponseVO<MedicationPrescriptionVO> repeat(@RequestParam Long doctorId, @RequestParam Long patientId, 
    		@RequestParam Long id, @RequestParam Integer type) throws BusinessException {
        LOGGER.info("------recom repeat  param; doctorId={}, patientId={}, id={}, type={}", doctorId, patientId, id, type);
        Long recommendId = id;
        MedicationRecom medicationRecom = null;
        if (PrescriptionVO.REPEAT_TYPE_REQUIRE.equals(type)) {
            MedicationRequire require = medicationRequireService.get(id);
            if (require == null) {
                throw new BusinessException(ExceptionCodes.REQUIRE_RECORD_NOT_EXIST);
            }
            if (require.getApplyStatus() != MedicationRequire.APPLY_STATUS_DEFAULT) {
                throw new BusinessException(ExceptionCodes.REQUIRE_ALREADY_HANDLE);
            }
            Long formerRecommendId = require.getFormerRecommendId();
            if(ObjectUtil.isNotNull(formerRecommendId) && formerRecommendId > 0){
                recommendId = formerRecommendId;
                medicationRecom = medicationRecomDao.getMedicationRecomById(recommendId);
            } else {
                String parentInstanceSn = require.getParentInstanceSn();
                if (StrUtil.isEmpty(parentInstanceSn)) {
                    throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
                }
                if (parentInstanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                    List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByParentInstanceSn(parentInstanceSn);
                    if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                        throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
                    }
                    PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelations.stream().findFirst().get();
                    medicationRecom = medicationRecomDao.get(prescriptionInstanceRelation.getInstanceId());
                } else {
                    medicationRecom = medicationRecomDao.getRecomBySerial(parentInstanceSn);
                }
            }
            recommendId = medicationRecom.getId();
        } else {
            medicationRecom = medicationRecomDao.get(recommendId);
        }

        MedicationPrescriptionVO medicationPrescription = this.recomService.getRepeatPrescription(doctorId, recommendId);
        // 处方笺初始化信息
        PrescriptionVO prescription = this.prescriptionService.getPrescription(doctorId, patientId);
        //增加续方来源
        prescription.setOriginRecom(medicationRecom.getOriginRecom());
        prescription.setPrescriptionId(recommendId);
        prescription.setMainComplaint(prescription.getMainComplaint());
        medicationPrescription.setPrescription(prescription);

        // 智能处方优化迭代，续方的患者信息取上一次的处方中的信息，由于 prescriptionService.getPrescription 有多个地方调用，所以重新写一个方法设值
        PrescriptionVO recommendPrescriptionVO = prescriptionService.getPrescriptionByRecommendId(recommendId);
        if (Objects.nonNull(recommendPrescriptionVO)) {
            PrescriptionVO prescriptionVO = medicationPrescription.getPrescription();
            prescriptionVO.setPatientName(recommendPrescriptionVO.getPatientName());
            prescriptionVO.setPatientAge(recommendPrescriptionVO.getPatientAge());
            prescriptionVO.setPatientAgeUnit(recommendPrescriptionVO.getPatientAgeUnit());
            prescriptionVO.setPatientGender(recommendPrescriptionVO.getPatientGender());
        }

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, medicationPrescription);
    }

    /**
     * 查看用药记录
     * MedicationRecomController.medicationList()
     *
     * @param doctorId
     * @param key
     * @param pageVO
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年3月21日
     * @since 2.16
     */

    @RequestMapping("medication/list")
    @ApiOperation(value = "查询用药记录", notes = "查询用药记录", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PageVO<RecomLiteVO>> medicationList(Long doctorId, String key, PageParamVO pageVO) throws BusinessException {

        if (null == doctorId) {
            LOGGER.error("[查询推荐记录] recomSearch ERROR ; param error : doctorId={},key={},pageVO={}", doctorId, key, pageVO);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PageVO<RecomLiteVO> recomLiteVO = this.recomService.getRecomSearchPage(doctorId, key, pageVO, true);
        return PublicService.returnResponseVO(recomLiteVO);
    }


    /**
     * 【2.1.9 区分已购未购列表】
     * @param doctorId
     * @param key
     * @param buyStatus
     * @param pageVO
     * @return
     * @throws BusinessException
     */
    @Deprecated
    @RequestMapping("medication/newList")
    @ApiOperation(value = "查询用药记录", notes = "查询用药记录", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "buyStatus", value = "购买状态1-已购 0-未购", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PageVO<RecomLiteVO>> medicationNewList(Long doctorId, String key, Integer buyStatus,PageParamVO pageVO) throws BusinessException {

        if (null == doctorId || buyStatus == null) {
            LOGGER.error("[查询推荐记录] recomSearch ERROR ; param error : doctorId={},key={},pageVO={}", doctorId, key, pageVO);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PageVO<RecomLiteVO> recomLiteVO = this.recomService.getRecomSearchPageByBuyStatus(doctorId, key, pageVO, buyStatus, true);
        return PublicService.returnResponseVO(recomLiteVO);
    }

    /**
     * 医生端 - 处方记录
     *
     * @author liuqiuyi
     * @date 2024/9/12 20:38
     */
    @PostMapping("/doctor-recommend-list")
    public Result<PageVO<RecomLiteVO>> doctorRecommendList(@RequestBody DoctorRecommendListRequest doctorRecommendListRequest) {
        List<Integer> recomStatusList = null;
        if (Objects.equals(0, doctorRecommendListRequest.getQueryType())) {
            recomStatusList = Lists.newArrayList(0, 2);
        } else if (Objects.equals(1, doctorRecommendListRequest.getQueryType())) {
            recomStatusList = Lists.newArrayList(1, 3, 4);
        }
        ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder()
                .searchName(doctorRecommendListRequest.getKey())
                .ucDoctorIds(Sets.newHashSet(UserUtil.getUserId()))
                .auditStatus(doctorRecommendListRequest.getAuditStatus())
                .recomStatusList(recomStatusList)
                .build();
        listRecommendByParamDTO.setPage(doctorRecommendListRequest.getPage());
        listRecommendByParamDTO.setNum(doctorRecommendListRequest.getNum());
        listRecommendByParamDTO.setPatientProfileSearchKey(doctorRecommendListRequest.getPatientProfileSearchKey());
        PageVO<RecomLiteVO> medicationNewList = recomService.doctorRecommendList(listRecommendByParamDTO);
        return Result.success(medicationNewList);
    }


    /**
     * 查看用药详情
     * MedicationRecomController.medicationDetail()
     *
     * @param id
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年3月21日
     * @since 2.16
     */

    @RequestMapping("medication/detail")
    @ApiOperation(value = "根据推荐ID查详情", notes = "查看用药详情", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "推荐单ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = false, dataType = "long", paramType = "query") })
    public ResponseVO<RecomDetailVO> medicationDetail(Long id, Long doctorId) throws BusinessException {

        if (null == id) {
            LOGGER.error("[根据推荐ID查详情] recomDetail ERROR ; param error : recomId={},doctorId={}", id, doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        RecomDetailVO detail = this.recomService.getRecomSearchDetail(id, doctorId, false);

        return PublicService.returnResponseVO(detail);
    }



    @RequestMapping("health/list")
    @ApiOperation(value = "【2.1.9】查询健康辅助方开方记录", notes = "查询健康辅助方开方记录", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "key", value = "关键字", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "buyStatus", value = "购买状态1-已购 0-未购", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "_v", value = "版本号", dataType = "String", paramType = "query")
    })
    public ResponseVO<PageVO<HealthLiteVO>> healthList(Long doctorId, String key, Integer buyStatus, PageParamVO pageVO, @RequestHeader String _v) throws BusinessException {
        if (null == doctorId || buyStatus == null) {
            LOGGER.error("[查询健康辅助方开方记录] recomSearch ERROR ; param error : doctorId={},key={},pageVO={}, buyStatus:{},_v:{}", doctorId, key, pageVO, buyStatus, _v);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<HealthLiteVO> healthSearchPage = this.recomService.getHealthSearchPage(doctorId, key, buyStatus, pageVO, _v);
        return PublicService.returnResponseVO(healthSearchPage);
    }

    @RequestMapping("health/detail")
    @ApiOperation(value = "【2.1.9】根据健康辅助方ID查详情", notes = "根据健康辅助方ID查详情", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "健康辅助方ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生ID", required = false, dataType = "long", paramType = "query") })
    public ResponseVO<RecomDetailVO> healthDetail(Long id, Long doctorId) throws BusinessException {
        if (null == id) {
            LOGGER.error("[根据健康辅助方ID查详情] recomDetail ERROR ; param error : recomId={},doctorId={}", id, doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        RecomDetailVO detail = this.recomService.getHealthSearchDetail(id, doctorId);
        return PublicService.returnResponseVO(detail);
    }


    /**
     * 校验备案状态
     * MedicationRecomController.checkRecord()
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年3月23日
     * @since 2.16
     */
    @RequestMapping("record/check")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "发送处方前提醒备案医生校验推药权限", notes = "发送处方前提醒备案医生校验推药权限", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<RecomRecordVO> checkRecord(Long doctorId) throws BusinessException {
        if (doctorId == null) {
            LOGGER.info("发送处方前校验备案状态:doctorId={}", doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        RecomRecordVO vo = this.recomService.getDoctorRecord(doctorId);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 获取草稿箱信息
     *
     * @param doctorId
     * @param draftBoxParamVO
     *
     * @return
     *
     * @throws BusinessException
     */

    @RequestMapping("/draft/info")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "获取草稿箱信息", notes = "获取草稿箱信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query") })
    public ResponseVO<DraftBoxVO> getDraftInfo(Long doctorId, @RequestBody DraftBoxParamVO draftBoxParamVO)
            throws BusinessException {
        LOGGER.info("getDraftInfo param; doctorId={}, draftBoxParamVO={}", doctorId, draftBoxParamVO);
        if (doctorId == null || draftBoxParamVO == null) {
            LOGGER.info("获取草稿箱信息参数错误");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DraftBoxVO draftBoxVO = recomDraftService.getDraftInfo(doctorId, draftBoxParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, draftBoxVO);
    }

    @ApiOperation(tags = {Tags.APP}, value = "查询订单物流", notes = "查询订单物流信息", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderId", value = "订单ID", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", dataType = "long", paramType = "query")
    })
    @PostMapping("shipping")
    @Deprecated
    public ResponseVO<ShippingInfoVO> shipping(Long orderId, Long patientId) throws BusinessException {
        ShippingInfoVO shippingInfoVO = this.b2cFeignClient.shipping(orderId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, shippingInfoVO);
    }

    @ApiOperation(tags = {Tags.APP}, value = "查询订单物流", notes = "查询订单物流信息", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderIdList", value = "订单ID", dataType = "long", paramType = "query")
    })
    @GetMapping("shippingList")
    public ResponseVO<List<OrderLogisticsInfoVO>> shippingList(@RequestParam(value = "prescriptionSn", required = false) String prescriptionSn,
                                                               @RequestParam(value = "orderIdList", required = false) List<Long> orderIdList) throws BusinessException {
        List<OrderLogisticsInfoVO> orderlogisticsDetailInfoList = recomService.shippingList(prescriptionSn, orderIdList);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, orderlogisticsDetailInfoList);
    }

    /**
     * 处方作废
     * @return
     */
    @PostMapping("/invalid")
    @ApiOperation(tags = {Tags.APP }, value = "处方作废", notes = "处方作废", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recomId", value = "处方ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "messageId", value = "消息ID", required = true, dataType = "string", paramType = "query")
    })
    public ResponseVO<RecomInvalidResultBO> cancelRecom(@RequestParam("recomId") Long recomId, @RequestParam("messageId") String messageId) throws BusinessException{
        LOGGER.info("处方作废：recomId:{}, messageId：{}", recomId, messageId);
        return recomService.cancelRecomById(recomId,messageId);
    }

    /**
     * 处方作废校验
     * 已作废，最新的请用：com.naiterui.ehp.bs.recommend.controller.medication.MedicationRecomController#recommendRepealVerify(com.naiterui.ehp.bs.recommend.controller.request.RepealVerifyRecommendRequest)
     *
     * @param recomId
     * @return
     * @throws BusinessException
     */
    @Deprecated
    @GetMapping("/verifyRecom")
    @ApiOperation(tags = {Tags.APP }, value = "处方作废校验", notes = "处方作废校验")
    @ApiImplicitParams({@ApiImplicitParam(name = "recomId", value = "处方ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<Void> verifyRecom(@RequestParam("recomId") Long recomId) throws BusinessException {
        LOGGER.info("处方作废前校验：recomId:{}", recomId);
        recomService.verifyRecomByRecomId(recomId, Boolean.TRUE);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 处方作废的校验,兼容联合处方或中西药处方,健康辅助方
     *
     * @param recommendRepealVerifyRequest 联合处方的实例sn
     * @author liuqiuyi
     * @date 2024/8/28 21:30
     */
    @PostMapping("/recommend-invalid-verify")
    public Result<String> recommendRepealVerify(@RequestBody RecommendRepealVerifyRequest recommendRepealVerifyRequest) {
        RecommendRepealVerifyDTO recommendRepealVerifyDTO = recomService.recommendRepealVerify(recommendRepealVerifyRequest);
        return Result.success(recommendRepealVerifyDTO.getMessage());
    }

    @ApiOperation("【BD工作台】-处方列表(中西医处方、健康辅助方分页)")
    @PostMapping("/workBench/patientPrescription/List")
    public Result<PageResult<UnifiedPrescriptionInstanceInfoVO>> patientPrescriptionList(@RequestBody QueryPrescriptionRequest request) {
        return Result.success(recomService.patientPrescriptionList(request));
    }

    @ApiOperation(value = "根据续方申请查询处方信息")
    @GetMapping("/getPrescriptionByRequireId")
    public Result<MedicationRecommendDTO> getPrescriptionByRequireId(@RequestParam(value = "requireId") Long requireId) {
        return Result.success(recomService.getPrescriptionByRequireId(requireId));
    }

    @ApiOperation(value = "根据处方号查处方")
    @GetMapping("/getRecommendBySerialNumbers")
    public Result<List<MedicationRecommendDTO>> getRecommendBySerialNumbers(@RequestParam(value = "serialNumbers") List<String> serialNumbers) {
        return Result.success(recomService.getRecommendBySerialNumbers(serialNumbers));
    }
}
