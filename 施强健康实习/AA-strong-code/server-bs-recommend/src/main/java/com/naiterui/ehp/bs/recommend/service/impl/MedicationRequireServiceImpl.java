package com.naiterui.ehp.bs.recommend.service.impl;
import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.UserTypeEnum;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.RemainRecommendApplyMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.RequireMedicationWorkOrderMsg;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import com.drstrong.health.common.mq.workOrder.base.CommonCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.request.*;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.prescription.RpMatchResultResponse;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.RequestAttributesCopyUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.ImportHistoryPreInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.product.enums.UseStateEnum;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.SimpleProductMedicineBO;
import com.naiterui.ehp.bp.bo.b2c.SkuStatusBO;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.im.RequireDrugBO.RequireDrugItemBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.constants.DoctorPatientRelation;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.controller.request.HistoryPrescriptionInfoRequest;
import com.naiterui.ehp.bs.recommend.controller.v2.util.PatientUtil;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.MedicationRequireExpireVO;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.MedicationRequireInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RequireMedicineStockDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.enums.MedicationRequireStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.ImMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRequireMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendationRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRequireDetailVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireDetailVO;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireVO;
import com.naiterui.ehp.bs.recommend.vo.require.InMedicationRequireVO;
import com.naiterui.ehp.bs.recommend.vo.require.MedicationRecomDetailRequireVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
public class MedicationRequireServiceImpl implements IMedicationRequireService {
    private static Logger LOGGER = LoggerFactory.getLogger(MedicationRequireServiceImpl.class);
    private static final int DEFAULT_COUNT = 0;

    @Autowired
    private IMedicationRequireDao medicationRequireDao;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRequireDetailDao medicationRequireDetailDao;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private HealthMallConfig healthMallConfig;

    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private IRemoter remoter;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private BacklogHandler backlogHandler;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Autowired
    private IRecomService recomService;

    @Autowired
    private OrderRemoteService orderRemoteService;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private IDrHealthPrescriptionDao healthPrescriptionDao;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Resource
    private IRecomCreaterService recomCreaterService;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Resource
    private ImportPrescriptionManage importPrescriptionManage;

    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private RecommendConfigProperties recommendConfigProperties;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ImMessageHandler imMessageHandler;

    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Resource
    private PrescriptionRecommendationRelationMapper prescriptionRecommendationRelationMapper;

    @Autowired
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private OrderRemotePlus orderRemotePlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.IPrescriptionService prescriptionServiceV2;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private EmrFeignPlus emrFeignPlus;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Autowired
    private CureConsultFeignClient cureConsultFeignClient;

    @Autowired
    private RecomUtil recomUtil;

    /**
     * 处理续方申请到待办临时redisKey
     */
    private static final String redisKeyPreRequire = "RECOMMEND:REQUIRE:TEMP:";


    @Value("${health.rocketmq.topic.medicationRequire}")
    private String medicationRequireMqTopic;

    @Value("${health.rocketmq.delaySeconds.medicationRequire}")
    private Long medicationRequireDelaySeconds;

    @Value(value = "${bs.recommend.rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value("${doctor.assistant.biz.complete.event.tag}")
    private String workOrderBizCompleteTag;

    @Value(value = "${bs.recommend.rocketmq.tag.tagId_require_medication_work_order_generate}")
    private String requireMedicationCreatTag;

    @Value(value = "${bs.recommend.require_medication_work_order_generate.enable:true}")
    private boolean require_medication_work_order_generate_enable;

    @Value("${sunshine_settlement.work.order.switch:false}")
    private Boolean sunshineSettlementWorkOrderSwitch;

    /**
     * 医生端授权续方总开关
     */
    @Value("${xufang.global.control.switch:true}")
    private Boolean xufangGlobalControlSwitch;

    @Value("${patient.pay.txt:患者已支付咨询费%s元}")
    private String patientPayText;
    @Resource
    private MedicationRequireMapper medicationRequireMapper;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    IPrescriptionService prescriptionService;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Autowired
    private PlatformTransactionManager transactionManager;

    //西药库存不足文案
    private static final String WESTERN_STOCK_NOT_ENOUGH = "患者发起续方申请，有药品库存不足（{}），请提醒医生更换药品。";
    //中药库存不足文案
    private static final String CHINESE_STOCK_NOT_ENOUGH = "患者发起续方申请，有药材库存不足（{}），请提醒医生更换药品。";

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Override
    public PageVO<DrRequireVO> getDrRequireList(Long doctorId, Integer status, PageParamVO pageParamVO) throws BusinessException {
        Page<MedicationRequire> page;
        if (status == DrRequireVO.REQUIRE_HANDLE_STATUS_DEFAULT) {
            page = medicationRequireDao.findByDoctorIdAndApplyStatusOrderByIdDesc(
                    doctorId, MedicationRequire.APPLY_STATUS_DEFAULT, pageParamVO);
        } else if (status == DrRequireVO.REQUIRE_HANDLE_STATUS_ALREADY) {
            page = medicationRequireDao.findByDoctorIdAndApplyStatusGreaterThanOrderByIdDesc(
                    doctorId, MedicationRequire.APPLY_STATUS_DEFAULT, pageParamVO);
        } else {
            page = medicationRequireDao.findByDoctorIdOrderByIdDesc(doctorId, pageParamVO);
        }

        //关联推荐集合
        List<Long> recommendIds = new ArrayList<>();
        List<Long> requireIds = new ArrayList<>();
        List<DrRequireVO> result = page.getResult().stream().map(s -> {
            DrRequireVO vo = new DrRequireVO();
            vo.setRequireId(s.getId());
            vo.setRecommendId(s.getFormerRecommendId());
            vo.setRequiredTime(s.getCreatedAt().getTime());
            vo.setHandleStatus(s.getApplyStatus() == 0 ? DrRequireVO.REQUIRE_HANDLE_STATUS_DEFAULT : DrRequireVO.REQUIRE_HANDLE_STATUS_ALREADY);
            vo.setApplyStatus(s.getApplyStatus());
            vo.setRemark(s.getRemark());

            recommendIds.add(s.getFormerRecommendId());
            requireIds.add(s.getId());
            return vo;
        }).collect(Collectors.toList());

        //求药关联推荐信息
        List<MedicationRecom> recomList = medicationRecomDao.getMedicationRecomByIds(recommendIds.stream().collect(Collectors.toSet()));
        Map<Long, MedicationRecom> recomMap = recomList.stream()
                                                       .collect(Collectors.toMap(MedicationRecom::getId, s -> s));

        //推荐关联患者信息
        List<DrMedicationRecomInfo> recomInfoList = medicationRecomInfoDao.getRecomInfoByRecomIds(recommendIds.stream().collect(Collectors.toSet()));
        Map<Long, DrMedicationRecomInfo> recomInfoMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(recomInfoList)) {
            recomInfoMap = recomInfoList.stream()
                                        .collect(Collectors.toMap(DrMedicationRecomInfo::getRecommendId, s -> s));
        }


        //拼装处方关联诊断信息
        Map<Long, List<String>> diagnosisMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(recommendIds)) {
            List<DrMedicationRecomDiagnosis> diagnosisList = medicationRecomDiagnosisDao.findByRecommendIdIn(recommendIds);
            diagnosisMap = diagnosisList.stream().collect(
                    Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId, Collectors.mapping(s -> s.getName(), Collectors.toList())));
        }

        Map<Long, MedicationRequireDetailVO> requireDetailMap = new HashMap<>();
        Map<Long, Long> newRecomMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(requireIds)) {
            //求药申请的第一个药品信息
            List<MedicationRequireDetail> requireDetailList = medicationRequireDetailDao.findByRequireIdIn(requireIds);
            for (MedicationRequireDetail detail : requireDetailList) {
                MedicationRequireDetailVO detailVO = new MedicationRequireDetailVO();
                BeanUtils.copyProperties(detail, detailVO);
                detailVO.setQuantityUnit(StringUtils.isBlank(detail.getQuantityUnit()) ? "" : detail.getQuantityUnit());
                requireDetailMap.putIfAbsent(detail.getRequireId(), detailVO);
            }

            //求药关联的新处方
            List<MedicationRecom> newRecomList = medicationRecomDao.findByRequireIdInAndForceRecom(requireIds, MedicationRecom.FORCE_RECOM_STATUS_SEND);
            newRecomMap = newRecomList.stream().collect(Collectors.toMap(MedicationRecom::getRequireId, MedicationRecom::getId));
        }

        for (DrRequireVO s : result) {
            //处方
            MedicationRecom recom = recomMap.get(s.getRecommendId());
            s.setRecomTime(recom.getCreatedAt().getTime());
            s.setSerialNumber(recom.getSerialNumber());

            //患者
            DrMedicationRecomInfo recomInfo = recomInfoMap.get(s.getRecommendId());
            s.setPatientName(recomInfo.getPatientName());
            s.setPatientAge(recomInfo.getPatientAge());
            s.setPatientAgeUnit(recomInfo.getPatientAgeUnit());
            s.setPatientGender(recomInfo.getPatientGender());
            s.setPatientId(recomInfo.getPatientId());

            //诊断
            s.setDiagnosis(diagnosisMap.get(s.getRecommendId()));

            //药品
            s.setDetailVO(requireDetailMap.get(s.getRequireId()));

            //关联新处方
            s.setNewRecomId(newRecomMap.get(s.getRequireId()));
        }

        if(!CollectionUtils.isEmpty(recomList)){
            List<Long> records = recomList.stream().map(e -> e.getId()).collect(Collectors.toList());
            //获取诊断及备注
            List<DiagnosisRecomVO>list=this.medicationRecomMapper.getDiagnosisInfo(records);
            //设置相同处方的诊断及备注
            for (DrRequireVO record : result) {
                List<DiagnosisRecomVO> recomVOList = new ArrayList<>();
                for (DiagnosisRecomVO diagnosisRecomVO : list) {
                    if(record.getRecommendId().equals(diagnosisRecomVO.getRecommendId())){
                        recomVOList.add(diagnosisRecomVO);
                    }
                }
                record.setDiagnosisInfoList(recomVOList);
            }
        }

        return PageVO.newBuilder()
                     .result(result)
                     .pageSize(pageParamVO.getNum())
                     .pageNo(pageParamVO.getPage())
                     .totalCount((int) page.getTotalCount())
                     .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void requireSuspend(Long requireId, String remark, Long doctorId) throws BusinessException {
        //v2.18新增医生账号是否停用校验
        try {
            RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ENABLE);
        }
        MedicationRequire require = handleRequire(requireId, MedicationRequire.APPLY_STATUS_SUSPEND, remark);
        try {
            log.info("医生暂停续方成功 完成续方工单 requireId:{}", requireId);
            adAssistantFeignClient.completeWorkerOrderByRequireMedicationId(requireId);
        } catch (Exception e) {
            log.error("医生暂停续方成功 完成续方工单失败 requireId:{} e:{}", requireId, e.toString());
        }

        DrMedicationRecomInfo recomInfo = null;
        if (ObjectUtil.isNotNull(require.getFormerRecommendId()) && require.getFormerRecommendId() > 0) {
            recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(require.getFormerRecommendId());
        } else if (StrUtil.isNotEmpty(require.getParentInstanceSn())) {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.listByParentSn(require.getParentInstanceSn());
            if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                throw new BusinessException(BaseExceptionCodes.DATA_ERR, "处方实例不存在");
            }
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelations.stream()
                    .filter(i -> ObjectUtil.notEqual(i.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .findFirst()
                    .orElse(null);
            if (Objects.nonNull(prescriptionInstanceRelation)){
                recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(prescriptionInstanceRelation.getInstanceId());
            }
        } else {
            throw new BusinessException(BaseExceptionCodes.DATA_ERR, "续方申请不存在");
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);

        DrMedicationRecomInfo finalRecomInfo = recomInfo;
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(String.valueOf(require.getUcDoctorId()));
                setFromType(UserTypeEnum.DOCTOR);
                setDoctorId(require.getUcDoctorId());
                setPatientId(require.getUcPatientId());
                setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_FAILED.getBusinessType());
                RequireReplyTemplateMsgBO requireReplyTemplateMsgBO = RequireReplyTemplateMsgBO.builder()
                        .doctorName(doctorVO.getName())
                        .patientId(require.getUcPatientId())
                        .processRemark(remark)
                        .processTime(DateUtil.formatDate(require.getChangedAt(), DateUtil.DATE_TIME_FORMAT))
                        .processStaus(MedicationRequire.APPLY_STATUS_SUSPEND_NAME)
                        .build();
                Map paramData = JSON.parseObject(JSON.toJSONString(requireReplyTemplateMsgBO), Map.class);
                setData(paramData);
            }
        };
        //新-向患者发送暂停用药通知
        imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);

        // 医生不同意续方(暂停用药)，关闭医生的续方待办
        backlogHandler.closePatientApplyXuFangBacklog(requireId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MedicationRequire handleRequire(Long requireId, Integer status, String remark) throws BusinessException {
        MedicationRequire require = get(requireId);
        if (require.getApplyStatus() != MedicationRequire.APPLY_STATUS_DEFAULT) {
            throw new BusinessException(ExceptionCodes.REQUIRE_ALREADY_HANDLE);
        }
        Integer applySubStatus = ApplyStatusSwapUtil.convertToSubStatus(status);
        require.setApplyStatus(status);
        require.setApplySubStatus(applySubStatus);
        require.setRemark(remark);
        require.setChangedAt(new Date());
        medicationRequireDao.update(require);
        return require;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MedicationRequire handleRequireV2(Long requireId, Integer status, Boolean isAutoRequire, String newInstanceSn) throws BusinessException {
        MedicationRequire require = get(requireId);
        require.setApplyStatus(status);
        require.setApplySubStatus(Boolean.TRUE.equals(isAutoRequire) ? MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue() : ApplyStatusSwapUtil.convertToSubStatus(status));
        require.setChangedAt(new Date());
        if (StrUtil.isNotBlank(newInstanceSn)) {
            require.setNewParentInstanceSn(newInstanceSn);
        }
        medicationRequireDao.update(require);
        return require;
    }

    /**
     * 药方失效后患者再次求药
     *
     * @param patientId
     * @param recommendId 上次推荐的推荐ID
     *
     * @return
     *
     * @throws BusinessException
     * @Author Ldl
     * @Date 2018年1月9日
     * Long, Long)
     * @since 1.0.0
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addAgainRequire(Long patientId, Long recommendId) throws BusinessException {
        // 根据推荐id查询原来的求药信息
        MedicationRecom recom = medicationRecomDao.get(recommendId);
        if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE){
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }
        Long doctorId = recom.getDoctorId();
        // 这里要先校验医患关系
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }
        Date lastRequireDate = recom.getLastRequireAt();
        // 已经申请过一次，则不能再次申请
        if (lastRequireDate != null) {
            throw new BusinessException(ExceptionCodes.REQUIRE_NOT_REPEAT);
        }
        recom.setLastRequireAt(new Date());
        medicationRecomDao.update(recom);

        // 保存新的购药消息
        long extId = System.currentTimeMillis();

        // 1.校验求药单外部ext_id是否重复
        long count = medicationRequireDao.countByDoctorIdAndPatientIdAndExtId(doctorId, patientId, extId + "");
        if (count > 0) {
            LOGGER.warn("[require]再次求药单外部求药号已存在,extId:{},doctorId:{},patientId:{}", extId, doctorId, patientId);
            throw new BusinessException(ExceptionCodes.DOCTOR_REQUIRE_CREATE_FAIL);
        }

        // 2.创建求药单
        long expiration = ConfigUtil.getInt("medication_require_expiration_min") * 60 * 1000;
        long spaceTime = ConfigUtil.getInt("medication_submit_require_space_min") * 60 * 1000;

        MedicationRequire againRequire = new MedicationRequire(doctorId, patientId, extId + "", expiration, spaceTime);
        againRequire.setFormerRecommendId(recommendId);
        againRequire.setApplyStatus(MedicationRequire.APPLY_STATUS_DEFAULT);
        againRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue());
        againRequire.setPatientProfileId(recom.getPatientProfileId());
        this.saveAndSendWorkOrder(againRequire);

        // 3.创建求药单商品详情
        List<MedicationRecomDetail> lastRecomItems = medicationRecomDetailDao.findByRecommendId(recommendId);
        List<Long> pidList = new ArrayList<>();
        List<RequireDrugItemBO> items = new ArrayList<>();
        for (MedicationRecomDetail item : lastRecomItems) {
            MedicationRequireDetail detail = new MedicationRequireDetail(againRequire.getId(), item.getPid(),
                    item.getSkuId(), item.getName(), item.getCommonName(), item.getQuantity());
            detail.setQuantityUnit(item.getQuantityUnit());

            RequireDrugItemBO requireItem = new RequireDrugItemBO(null, null, detail.getPid(),
                    detail.getSkuId(), detail.getName(), detail.getQuantity(),
                    detail.getCommonName());
            items.add(requireItem);
            pidList.add(item.getPid());
            medicationRequireDetailDao.save(detail);
        }

        //通知医生刷新首页接口
        AppNoticeUtil.NewRequire noticeInfo = new AppNoticeUtil.NewRequire(ConfigUtil.getString("doctor.require.message"));
        // amp服务地址
        String ampHost = ConfigUtil.getString("amp.host.url");
        AppNoticeUtil.sendSingleNotice(ampHost, doctorId, AppNoticeUtil.NoticeType.DR_NEW_REQUIRE, noticeInfo);

        //已申请处方从购物车删除
        //b2cFeignClient.cleanCart(recommendId);
        cleanCart(recommendId);

    }

    private void cleanCart(Long recomId) {
        if (!healthMallConfig.getRecommendAddToMallCart()) {
            //兼容老架构
            cleanCart(recomId);
            return;
        }
        if (Objects.isNull(recomId)) {
            return;
        }
        MedicationRecomBO recomVO = recomService.getRecomVO(recomId);
        if (recomVO.getExpireAt().after(new Date())) {
            //未过期,不能清理
            log.info("清除购物车已过期且已求药的处方,未过期不能清理,recomId:{}", recomId);
            return;
        }
        orderRemoteService.deleteCartItemByRecomId(recomId);
    }

    private void cleanHealthCart(List<Long> healthRecomIds) {
        if (CollUtil.isEmpty(healthRecomIds)) {
            return;
        }
        List<DrHealthPrescription> healthRecomByIds = healthPrescriptionDao.getHealthRecomByIds(healthRecomIds);
        //过滤掉已过期的
        List<Long> expiredRecomIds = healthRecomByIds.stream()
                .filter(prescription -> prescription.getExpireAt() != null &&
                        prescription.getExpireAt().before(new Date()))
                .map(DrHealthPrescription::getId)
                .collect(Collectors.toList());
        orderRemoteService.batchDeleteCartItem(expiredRecomIds, MedicationRecom.RECOM_TYPE_HEALTH, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addAgainRequireRecom(Long patientId, Long recommendId) throws BusinessException {
        // 根据推荐id查询原来的求药信息
        MedicationRecom recom = medicationRecomDao.get(recommendId);
        if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE){
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }
        // 校验该处方是否重复申请
        List<MedicationRequire> requireList = medicationRequireDao.getNotExpireMedicationRequireByFormerRecommendId(recommendId);
        if (!CollectionUtils.isEmpty(requireList)) {
            throw new BusinessException(ExceptionCodes.REQUIRE_NOT_REPEAT);
        }
        Long doctorId = recom.getDoctorId();
        // 这里要先校验医患关系
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }
//        Date lastRequireDate = recom.getLastRequireAt();
//        // 已经申请过一次，则不能再次申请
//        if (lastRequireDate != null) {
//            throw new BusinessException(ExceptionCodes.REQUIRE_NOT_REPEAT);
//        }

        recom.setLastRequireAt(new Date());
        medicationRecomDao.update(recom);

        // 保存新的购药消息
        long extId = System.currentTimeMillis();

        // 1.校验求药单外部ext_id是否重复
        long count = medicationRequireDao.countByDoctorIdAndPatientIdAndExtId(doctorId, patientId, extId + "");
        if (count > 0) {
            LOGGER.warn("[require]再次求药单外部求药号已存在,extId:{},doctorId:{},patientId:{}", extId, doctorId, patientId);
            throw new BusinessException(ExceptionCodes.DOCTOR_REQUIRE_CREATE_FAIL);
        }

        // 2.创建求药单
        long expiration = ConfigUtil.getInt("medication_require_expiration_min") * 60 * 1000;
        long spaceTime = ConfigUtil.getInt("medication_submit_require_space_min") * 60 * 1000;

        MedicationRequire againRequire = new MedicationRequire(doctorId, patientId, extId + "", expiration, spaceTime);
        againRequire.setFormerRecommendId(recommendId);
        againRequire.setApplyStatus(MedicationRequire.APPLY_STATUS_DEFAULT);
        againRequire.setApplySubStatus(ApplyStatusSwapUtil.convertToSubStatus(MedicationRequire.APPLY_STATUS_DEFAULT));
        againRequire.setUcDoctorId(recom.getUcDoctorId());
        againRequire.setUcPatientId(recom.getUcPatientId());
        againRequire.setPatientProfileId(recom.getPatientProfileId());
        this.saveAndSendWorkOrder(againRequire);

        // 3.创建求药单商品详情
        List<MedicationRecomDetail> lastRecomItems = medicationRecomDetailDao.findByRecommendId(recommendId);
        List<Long> pidList = new ArrayList<>();
        List<RequireDrugItemBO> items = new ArrayList<>();
        for (MedicationRecomDetail item : lastRecomItems) {
            MedicationRequireDetail detail = new MedicationRequireDetail(againRequire.getId(), item.getPid(),
                    item.getSkuId(), item.getName(), item.getCommonName(), item.getQuantity());
            detail.setQuantityUnit(item.getQuantityUnit());

            RequireDrugItemBO requireItem = new RequireDrugItemBO(null, null, detail.getPid(),
                    detail.getSkuId(), detail.getName(), detail.getQuantity(),
                    detail.getCommonName());
            items.add(requireItem);
            pidList.add(item.getPid());
            medicationRequireDetailDao.save(detail);
        }

        //通知医生刷新首页接口
        AppNoticeUtil.NewRequire noticeInfo = new AppNoticeUtil.NewRequire(ConfigUtil.getString("doctor.require.message"));
        // amp服务地址
        String ampHost = ConfigUtil.getString("amp.host.url");
        AppNoticeUtil.sendSingleNotice(ampHost, doctorId, AppNoticeUtil.NoticeType.DR_NEW_REQUIRE, noticeInfo);

        //已申请处方从购物车删除
        //b2cFeignClient.cleanCart(recommendId);
        cleanCart(recommendId);

        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(String.valueOf(recom.getUcPatientId()));
                setFromType(UserTypeEnum.PATIENT);
                setDoctorId(recom.getUcDoctorId());
                setPatientId(recom.getUcPatientId());
                setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
                RemainRecommendApplyMessage remainRecommendApplyMessage = RemainRecommendApplyMessage.builder()
                        .oldRecommendId(String.valueOf(recom.getId()))
                        .build();
                Map<String, Object> paramData = JSON.parseObject(JSON.toJSONString(remainRecommendApplyMessage), Map.class);
                setData(paramData);
            }
        };
        //将续方记录塞入缓存，当再次发起问诊时会将生成的续方工单完成
        //患者发起续方申请通知
        imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);

        // 生成医生的续方待办
        sendBackLog(againRequire.getId(), recom, Boolean.FALSE);
        // 续方申请待申请工单生成
        sendWorkOrder(doctorId, patientId, againRequire, recom.getSerialNumber());
    }

    private void sendWorkOrder(Long doctorId, Long patientId, MedicationRequire againRequire, String serialNumber) {
        // 避免客户端兼容问题
        if (!require_medication_work_order_generate_enable) {
            log.info("生成续方待确认工单MQ为避免客户端兼容问题暂时不生成 againRequire:{}", JSONUtil.toJsonStr(againRequire));
            return;
        }
        log.info("生成续方待确认工单MQ againRequire:{}", JSONUtil.toJsonStr(againRequire));
        // 获取医生患者ucId
        patientFacade.selectById(patientId);
        // 构建MQ
        RequireMedicationWorkOrderMsg msg = new RequireMedicationWorkOrderMsg();
        msg.setDoctorId(doctorId);
        msg.setPatientId(patientId);
        msg.setMedicationRequireId(againRequire.getId());
        msg.setSerialNumber(serialNumber);
        msg.setParentInstanceSn(againRequire.getParentInstanceSn());
        // 发送MQ
        mqMessageHandler.sendMsg(workOrderEventTopic, requireMedicationCreatTag, msg);
        log.info("生成续方待确认工单MQ success msg:{}", JSONUtil.toJsonStr(msg));
    }

    /**
     * 续方申请
     * 发送复诊提醒完成事件
     * @param medicationRequire
     */
    private void saveAndSendWorkOrder(MedicationRequire medicationRequire){
        medicationRequireMapper.insert(medicationRequire);
        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
            bizCompleteWorkOrderMqMsg.setEventName("bizCompleteEvent");
            //WorkOrderBusinessType#REMINDER REMINDER(6, "复诊提醒工单")
            bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(6);
            //WorkOrderType#BD_REPLY(1001, "回复工单", 1001, "医助系统工单ID")
            bizCompleteWorkOrderMqMsg.setWorkOrderType(1001);
            bizCompleteWorkOrderMqMsg.setCompleteType(CommonCompleteWorkOrderMqMsg.REMINDER_BC_COMPLETE_TYPE_$_CREATE_REQUIRE_MEDICATION);
            bizCompleteWorkOrderMqMsg.setUcPatientId(medicationRequire.getUcPatientId());
            bizCompleteWorkOrderMqMsg.setUcDoctorId(medicationRequire.getUcDoctorId());
            bizCompleteWorkOrderMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.RENEWAL_DOCTOR_RESPONSE_APPLY);
            mqMessageHandler.sendMsg(workOrderEventTopic,workOrderBizCompleteTag,bizCompleteWorkOrderMqMsg);
        } catch (Exception e) {
            log.error("续方申请发送完成复诊提醒工单失败!medicationRequireId{}", medicationRequire.getId(), e);
        }
    }

    @Override
    public MedicationRequire get(Long requireId) throws BusinessException {
        MedicationRequire require = medicationRequireDao.get(requireId);
        if (require == null) {
            throw new BusinessException(ExceptionCodes.REQUIRE_RECORD_NOT_EXIST);
        }
        return require;
    }

    @Override
    public Result<DrRequireDetailVO> getPreRecommendInfoByRequireId(Long requireId) {
        MedicationRequire medicationRequire = this.get(requireId);
        Long recommendId = medicationRequire.getFormerRecommendId();
        MedicationRecom medicationRecom = null;
        String parentInstanceSn = medicationRequire.getParentInstanceSn();
        if (ObjectUtil.isNotNull(recommendId) && recommendId > 0) {
            // 原处方信息
            medicationRecom = medicationRecomDao.get(recommendId);
        } else if (StrUtil.isNotEmpty(parentInstanceSn)) {
            if (parentInstanceSn.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)) {
                medicationRecom = medicationRecomDao.getRecomBySerial(parentInstanceSn);
            } else if (parentInstanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                //调这个老接口时只实例只会存在一个
                List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.listByParentSn(parentInstanceSn);
                if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                    throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
                }
                PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelations.stream().findFirst().get();
                medicationRecom = medicationRecomDao.get(prescriptionInstanceRelation.getInstanceId());
            }
        } else {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }
        recommendId = medicationRecom.getId();

        DrRequireDetailVO resultVO = new DrRequireDetailVO();
        resultVO.setRequireId(requireId);
        resultVO.setRequiredTime(medicationRequire.getCreatedAt().getTime());
        fillMedicationRecomInfo(medicationRecom, resultVO);

        // 患者信息
        DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recommendId);
        fillPatientInfo(medicationRecomInfo, resultVO);

        //诊断备注信息
        List<DiagnosisRecomVO> diagnosisRemarkList =this.medicationRecomMapper.getDiagnosisInfo(Arrays.asList(recommendId));
        resultVO.setDiagnosis(diagnosisRemarkList.stream().map(DiagnosisRecomVO::getDiagnosisName).collect(Collectors.toList()));
        resultVO.setDiagnosisInfoList(diagnosisRemarkList);

        // 原处方药品信息
        List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailDao.findByRecommendId(recommendId);
        List<MedicationRecomDetailRequireVO> detailRequireVOList = BeanMapper.mapList(medicationRecomDetailList, MedicationRecomDetail.class, MedicationRecomDetailRequireVO.class);
        Set<Long> productIds = detailRequireVOList.stream().map(MedicationRecomDetailRequireVO::getPid).collect(Collectors.toSet());
        if (healthMallConfig.getRecommendAddToMallCart()) {
            Set<Long> skuIds = detailRequireVOList.stream().map(MedicationRecomDetailRequireVO::getSkuId).collect(Collectors.toSet());
            Map<Long, List<SkuLabelInfoVO>> data = productBussinessRemoteApi.getSkuLabelInfo(skuIds, Boolean.TRUE, medicationRecom.getAgencyId().longValue()).getData();
            if (CollectionUtil.isNotEmpty(data)) {
                for (MedicationRecomDetailRequireVO vo : detailRequireVOList) {
                    List<SkuLabelInfoVO> skuLabelInfoVOList = data.getOrDefault(vo.getSkuId(), Lists.newArrayList());
                    vo.setSkuLabelInfoVOList(skuLabelInfoVOList);
                }
            }
        } else {
            for (MedicationRecomDetailRequireVO vo : detailRequireVOList) {
                //设置商品的特效标志
                vo.setMedicineAttribute(getMedicineAttributeMap(productIds).get(vo.getPid()));
            }
        }


        resultVO.setDetailVO(detailRequireVOList);
        Long sumPrice = detailRequireVOList.stream().mapToLong(vo -> vo.getQuantity() * vo.getSalePrice()).sum();
        resultVO.setPrice(BigDecimal.valueOf(sumPrice));

        return Result.success(resultVO);
    }

    @Override
    public MedicationRequireInfoDTO getMedicationRequireInfoDTOByRecommendId(Long recommendId) {
        MedicationRequire medicationRequire = medicationRequireDao.getLatestMedicationRequireByFormerRecommendId(recommendId);
        return buildMedicationRequireInfoDTO(medicationRequire);
    }

    @Override
    public List<MedicationRequireInfoDTO> listMedicationRequireInfoByIdOrSnList(Set<Long> recommendIds, Set<String> parentInstanceSnList) {
        log.info("获取最后一次续方信息的参数为：recommendIds：{}，parentInstanceSnList：{}", JSONUtil.toJsonStr(recommendIds), JSONUtil.toJsonStr(parentInstanceSnList));
        // 1.批量查询并分组，取id最大的
        List<MedicationRequire> allMedicationRequireList = Lists.newArrayList();
//        List<MedicationRequire> medicationRequires = medicationRequireDao.listMedicationRequireByRecommendIds(recommendIds);
        List<MedicationRequire> medicationRequires = new ArrayList<>();
        if (CollUtil.isNotEmpty(recommendIds)) {
            medicationRequires = medicationRequireMapper.listMedicationRequireByRecommendIds(recommendIds);
        }
        if (CollUtil.isNotEmpty(medicationRequires)) {
            Map<Long, List<MedicationRequire>> recommendIdRequireMap = medicationRequires.stream().collect(Collectors.groupingBy(MedicationRequire::getFormerRecommendId));
            recommendIdRequireMap.forEach((recommendId, medicationRequiresList) -> {
                medicationRequiresList.sort(Comparator.comparing(MedicationRequire::getId).reversed());
                allMedicationRequireList.add(medicationRequiresList.get(0));
            });
        }
        List<MedicationRequire> requireByParentInstanceSnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(parentInstanceSnList)) {
            requireByParentInstanceSnList = medicationRequireMapper.listMedicationRequireByParentInstanceSnList(parentInstanceSnList);
        }
        if (CollUtil.isNotEmpty(requireByParentInstanceSnList)) {
            Map<String, List<MedicationRequire>> recommendIdRequireMap = requireByParentInstanceSnList.stream().collect(Collectors.groupingBy(MedicationRequire::getParentInstanceSn));
            recommendIdRequireMap.forEach((recommendId, medicationRequiresList) -> {
                medicationRequiresList.sort(Comparator.comparing(MedicationRequire::getId).reversed());
                allMedicationRequireList.add(medicationRequiresList.get(0));
            });
        }
        if (CollUtil.isEmpty(allMedicationRequireList)) {
            return Lists.newArrayList();
        }
        // 2.设值，参照之前的方法
        return allMedicationRequireList.stream().map(this::buildMedicationRequireInfoDTO).collect(Collectors.toList());
    }

    private MedicationRequireInfoDTO buildMedicationRequireInfoDTO(MedicationRequire medicationRequire) {
        MedicationRequireInfoDTO resultDTO = new MedicationRequireInfoDTO();
        if (Objects.isNull(medicationRequire)) {
            resultDTO.setRequire(Constants.STATUS_NO);
            return resultDTO;
        }
        resultDTO.setRecommendId(medicationRequire.getFormerRecommendId());
        resultDTO.setParentInstanceSn(medicationRequire.getParentInstanceSn());
        Integer applyStatus = medicationRequire.getApplyStatus();
        resultDTO.setApplyStatus(applyStatus);
        if (Objects.equals(applyStatus, MedicationRequire.APPLY_STATUS_EXPIRE)) {
            resultDTO.setRequire(Constants.STATUS_NO);
            return resultDTO;
        }
        resultDTO.setRequire(Constants.STATUS_YES);
        if (MedicationRequire.APPLY_STATUS_DEFAULT == applyStatus) {
            resultDTO.setRequireButton("申请已提交，请耐心等待");
        } else if (MedicationRequire.APPLY_STATUS_REPEAT == applyStatus) {
            resultDTO.setRequireButton("医生已为您开具新的处方");
        } else if (MedicationRequire.APPLY_STATUS_SUSPEND == applyStatus) {
            resultDTO.setRequireButton("续方失败");
            resultDTO.setFailReason(medicationRequire.getRemark());
        }
        return resultDTO;
    }


    @Override
    public List<InMedicationRequireVO> getMedicationRequireByDoctorIdList(List<Long> ucDoctorIdList) {
        List<MedicationRequire> requireList = medicationRequireDao.getMedicationRequireByDoctorIdList(ucDoctorIdList, MedicationRequire.APPLY_STATUS_DEFAULT);
        if (requireList.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> recomIdList = requireList.stream().map(MedicationRequire::getFormerRecommendId).collect(Collectors.toSet());
        List<MedicationRecom> recomList = medicationRecomDao.getMedicationRecomByIds(recomIdList);
        List<InMedicationRequireVO> list;
        list = requireList.stream().map(l -> {
            InMedicationRequireVO vo = new InMedicationRequireVO();
            vo.setRecomId(l.getId());
            vo.setUcDoctorId(l.getUcDoctorId());
            vo.setUcPatientId(l.getUcPatientId());
            vo.setContinueDateStr(DateTimeUtil.dateFormatter(l.getCreatedAt()));
            vo.setRecomDateStr(DateTimeUtil.dateFormatter(getRecomCreatedAt(l.getFormerRecommendId(), recomList)));
            vo.setFormerRecommendId(l.getFormerRecommendId());
            return vo;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<InMedicationRequireVO> getMedicationRequireListByDoctorIdList(List<Long> ucDoctorIdList) {
        List<MedicationRequire> requireList = medicationRequireDao.getMedicationRequireByDoctorIdList(ucDoctorIdList, MedicationRequire.APPLY_STATUS_DEFAULT);
        if (requireList.isEmpty()) {
            return new ArrayList<>();
        }
        List<InMedicationRequireVO> list;
        list = requireList.stream().map(l -> {
            InMedicationRequireVO vo = new InMedicationRequireVO();
            vo.setRecomId(l.getId());
            return vo;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public Result<MedicationRequireExpireVO> checkBeforeDoctorProcessMedicationRequire(Long requireId) {
        MedicationRequire medicationRequire = medicationRequireDao.get(requireId);
        if (medicationRequire == null) {
            return Result.success(new MedicationRequireExpireVO(YesNoEnum.YES.getValue(), "该续方申请不存在"));
        }
        if (Objects.equals(medicationRequire.getApplyStatus(), MedicationRequireStatusEnum.EXPIRE.getValue())) {
            return Result.success(new MedicationRequireExpireVO(YesNoEnum.YES.getValue(), "该续方申请时效已过无法处理"));
        }
        if (Objects.equals(medicationRequire.getApplyStatus(), MedicationRequireStatusEnum.PROCESSED.getValue())
                || Objects.equals(medicationRequire.getApplyStatus(), MedicationRequireStatusEnum.SUSPEND.getValue())) {
            return Result.success(new MedicationRequireExpireVO(YesNoEnum.YES.getValue(), "该续方申请已处理，请勿重复处理"));
        }
        //医生工作台 BD处理工单的两种情况
        if (Objects.equals(medicationRequire.getApplyStatus(), MedicationRequireStatusEnum.BD_OTHER_CANCEL.getValue())) {
            return Result.success(new MedicationRequireExpireVO(YesNoEnum.YES.getValue(), "BD已处理另开续方，请勿重复处理"));
        }
        if (Objects.equals(medicationRequire.getApplyStatus(), MedicationRequireStatusEnum.BD_UN_NEED_CANCEL.getValue())) {
            return Result.success(new MedicationRequireExpireVO(YesNoEnum.YES.getValue(), "BD已处理无需续方，请勿重复处理"));
        }
        return Result.success(new MedicationRequireExpireVO(YesNoEnum.NO.getValue(), StringUtils.EMPTY));
    }

    private Date getRecomCreatedAt(Long formerRecommendId, List<MedicationRecom> list) {
        Optional<MedicationRecom> first = list.stream().filter(item -> Objects.equals(item.getId(), formerRecommendId)).findFirst();
        return first.get().getCreatedAt();
    }

    private Map<Long, Integer> getMedicineAttributeMap(Set<Long> productIds) {
        LOGGER.info("batchGetPMedicineInfo获取商品的特效标志，param={}", productIds);
        List<SimpleProductMedicineBO> resultList = b2cFeignClient.batchGetPMedicineInfo(productIds);
        LOGGER.info("batchGetPMedicineInfo获取商品的特效标志，result={}", resultList);
        if (CollectionUtils.isEmpty(resultList)) {
            return Maps.newHashMap();
        }
        return resultList.stream().collect(Collectors.toMap(SimpleProductMedicineBO::getProductId, SimpleProductMedicineBO::getMedicineAttribute));
    }

    private void fillPatientInfo(DrMedicationRecomInfo medicationRecomInfo, DrRequireDetailVO resultVO) {
        Long patientId = medicationRecomInfo.getPatientId();
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        String patientHeadUrl = Optional.ofNullable(patientVOResult).map(Result::getData).map(PatientVO::getHeadUrl).orElse("");

        resultVO.setPatientName(medicationRecomInfo.getPatientName());
        resultVO.setPatientAge(medicationRecomInfo.getPatientAge());
        resultVO.setPatientAgeUnit(medicationRecomInfo.getPatientAgeUnit());
        resultVO.setPatientGender(medicationRecomInfo.getPatientGender());
        resultVO.setPatientId(patientId);
        resultVO.setPatientHeadUrl(patientHeadUrl);
    }

    private void fillMedicationRecomInfo(MedicationRecom medicationRecom, DrRequireDetailVO resultVO) {
        resultVO.setRecomTime(medicationRecom.getCreatedAt().getTime());
        resultVO.setRecommendId(medicationRecom.getId());
        resultVO.setSerialNumber(medicationRecom.getSerialNumber());
    }

    @Override
    public Result<Void> initXufangBacklogData() {
        String repeatKey = "initXufangBacklogData";
        if (RedisUtils.existsKey(repeatKey)) {
            return Result.failed("当前正在处理中，请勿重复提交");
        }
        RedisUtils.set(repeatKey, 1, 600);
        try {
            List<MedicationRequire> list = medicationRequireDao.findToHandleData();
            log.info("initXufangBacklogData 查询出{}条待处理数据,开始循环发送mq处理", list.size());
            int existCount = 0;
            int sendSuccessCount = 0;
            List<Long> sendFailList = new ArrayList<>();
            long begin = System.currentTimeMillis();

            for (MedicationRequire medicationRequire : list) {
                String key = redisKeyPreRequire + medicationRequire.getId();
                boolean existsKey = RedisUtils.existsKey(key);
                if (existsKey) {
                    existCount++;
                    continue;
                }
                // 生成医生的续方待办
                MedicationRecom medicationRecom = new MedicationRecom();
                medicationRecom.setId(medicationRequire.getFormerRecommendId());
                medicationRecom.setUcDoctorId(medicationRequire.getUcDoctorId());
                medicationRecom.setDoctorId(medicationRequire.getDoctorId());
                medicationRecom.setUcPatientId(medicationRequire.getUcPatientId());
                medicationRecom.setPatientId(medicationRequire.getPatientId());
                boolean result = backlogHandler.generatePatientApplyXuFangBacklog(medicationRequire.getId(), medicationRecom, Boolean.FALSE);

                if (result) {
                    // 发送mq成功后设置redisKey  设置过期时间 7天  单位 秒
                    sendSuccessCount++;
                    RedisUtils.set(key, "1", 7 * 24 * 3600);
                } else {
                    sendFailList.add(medicationRequire.getId());
                }
                if ((existCount + sendSuccessCount + sendFailList.size()) % 500 == 0) {
                    log.info("initXufangBacklogData 处理中，其中无需重复处理的数据 existCount={}，sendSuccessCount={}，发送mq失败的数据{}条，sendFailList：{}, 耗时cost={}ms"
                            , existCount, sendSuccessCount, sendFailList.size(), sendFailList, System.currentTimeMillis() - begin);
                }
            }

            log.info("initXufangBacklogData 已处理完{}条数据，其中无需重复处理的数据 existCount={}，sendSuccessCount={}，发送mq失败的数据{}条，sendFailList：{}, 耗时cost={}ms"
                    , list.size(), existCount, sendSuccessCount, sendFailList.size(), sendFailList, System.currentTimeMillis() - begin);
            return Result.success();
        } finally {
            RedisUtils.delete(repeatKey);
        }
    }


    @Override
    public void updateMedicationRequireApplyStatus(Long requireId, Integer applyStatus) {
        log.info("修改求药状态 requireId:{} applyStatus:{}",requireId,applyStatus);
        Ensure.that(requireId).isNotNull().orThrowParameterException("id不得为空");
        Ensure.that(applyStatus).isNotNull().orThrowParameterException("操作类型不得为空");
        Integer applySubStatus = ApplyStatusSwapUtil.convertToSubStatus(applyStatus);
        medicationRequireDao.updateMedicationRequireApplyStatus(requireId, applyStatus, applySubStatus);

        if (MedicationRequireStatusEnum.EXPIRE.getValue().equals(applyStatus) ||
                MedicationRequireStatusEnum.BD_OTHER_CANCEL.getValue().equals(applyStatus) ||
                MedicationRequireStatusEnum.BD_UN_NEED_CANCEL.getValue().equals(applyStatus)){
            // 待办自动失效
            backlogHandler.expirePatientApplyXuFangBacklog(requireId);
        }

    }


    @Override
    public List<MedicationRequireDTO> selectMedicationRequireDTOByWorkOrderPerformanceRequest(WorkOrderPerformanceRequest request) {
        if (Objects.isNull(request)){
            return Collections.emptyList();
        }
        return medicationRequireMapper.selectMedicationRequireDTOByWorkOrderPerformanceRequest(request);
    }


    @Override
    public Pair<Integer, List<MedicationRequire>> pageMedicationRequireByParentInstanceSnList(String parentInstanceSn, int start, int num) {

        if (StringUtils.isBlank(parentInstanceSn)) {
            return Pair.of(0, Collections.emptyList());
        }


        // 查询总数
        int count = medicationRequireMapper.countMedicationRequireByParentInstanceSn(parentInstanceSn);

        if (count == DEFAULT_COUNT) {
            return Pair.of(0, Collections.emptyList());
        }

        // 查询分页数据，只查 parentInstanceSn、applyStatus、createdAt
        List<MedicationRequire> medicationRequires = medicationRequireMapper.pageMedicationRequireByParentInstanceSnList(parentInstanceSn, start, num);

        return Pair.of(count, medicationRequires);
    }

    @Override
    public List<MedicationRequireBO> getYesterdayMedicationRequires(Set<Long> patientIds) {
        List<MedicationRequireBO> resultList = Lists.newArrayList();
        if(CollectionUtils.isEmpty(patientIds)){
            return resultList;
        }
        List<MedicationRequire> MedicationRequireList = medicationRequireDao.getYesterdayMedicationRequires(patientIds);
        MedicationRequireList.forEach(mr->{
            MedicationRequireBO medicationRequireBO = BeanUtil.toBean(mr, MedicationRequireBO.class);
            resultList.add(medicationRequireBO);
        });
        return resultList;
    }

    @Override
    public List<InMedicationRequireVO> getMedicationRequireListByIdList(List<Long> idList) {
        List<MedicationRequire> requireList = medicationRequireDao.getMedicationRequireListByIdList(idList);
        List<InMedicationRequireVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(requireList)) {
            list = requireList.stream().map(entity -> {
                InMedicationRequireVO vo = new InMedicationRequireVO();
                vo.setRecomId(entity.getId());
                vo.setFormerRecommendId(entity.getFormerRecommendId());
                return vo;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public List<MedicationRequireDTO> listRequireByIds(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return Lists.newArrayList();
        }
        List<MedicationRequire> requireList = medicationRequireDao.getMedicationRequireListByIdList(idList);
        return BeanUtil.copyToList(requireList, MedicationRequireDTO.class);
    }

    @Override
    public MedicationRecommendDTO getRecomDTOById(Long recomId) {
        MedicationRecom recom = medicationRecomDao.getMedicationRecomById(recomId);
        MedicationRecommendDTO dto = new MedicationRecommendDTO();
        if (recom != null) {
            BeanUtils.copyProperties(recom, dto);
        }
        return dto;
    }

    @Override
    public void saveApplyRequireRecom(PrescriptionRequireReq requireReq) throws BusinessException {

        //校验
        validateRequireReq(requireReq);

        String parentPreSn = requireReq.getParentPreSn();
        Long ucUserId = UserUtil.getUserId();
        Long patientId = getLatestPatientId(ucUserId);

        //父实例信息
        PrescriptionInstanceRelation parentInstanceRelation = instanceRelationService.queryByInstanceSn(parentPreSn);
        if (ObjectUtil.isNull(parentInstanceRelation)) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }

        //子处方实例
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = new ArrayList<>();
        if ((StrUtil.isEmpty(parentInstanceRelation.getParentSn()) && parentInstanceRelation.getInstanceId() < 1) || parentPreSn.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)) {
/*            List<MedicationRequire> requireList = medicationRequireDao.getNotExpireMedicationRequireByParentInstanceSn(parentPreSn);
            if (!CollectionUtils.isEmpty(requireList)) {
                throw new BusinessException(ExceptionCodes.REQUIRE_NOT_REPEAT);
            }*/
            if (parentPreSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                prescriptionInstanceRelations = instanceRelationService.listByParentSn(parentPreSn);
            } else if (parentPreSn.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)) {
                prescriptionInstanceRelations = Collections.singletonList(parentInstanceRelation);
            }
        } else {
/*            List<MedicationRequire> requireList = medicationRequireDao.getNotExpireMedicationRequireByFormerRecommendId(parentInstanceRelation.getInstanceId());
            if (!CollectionUtils.isEmpty(requireList)) {
                throw new BusinessException(ExceptionCodes.REQUIRE_NOT_REPEAT);
            }*/
            prescriptionInstanceRelations = Collections.singletonList(parentInstanceRelation);
        }
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }

        // 校验医患关系
        Long doctorId = parentInstanceRelation.getDoctorId();
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }

        // 保存新的购药消息
        long extId = System.currentTimeMillis();
        MedicationRequire againRequire = createMedicationRequire(parentInstanceRelation, patientId, extId);
        log.info("保存续方申请记录成功,againRequire:{}", JSONUtil.toJsonStr(againRequire));
        List<Long> recomIds = prescriptionInstanceRelations.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
        List<MedicationRecom> medicationRecomInfos = medicationRecomService.getMedicationRecomInfos(recomIds);
        for (MedicationRecom medicationRecomInfo : medicationRecomInfos) {
            medicationRecomInfo.setLastRequireAt(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        }
        medicationRecomService.updateBatchById(medicationRecomInfos);
        MedicationRecom medicationRecom = medicationRecomInfos.stream().findFirst().get();

        // 3.创建求药单商品详情
        Long requireId = againRequire.getId();
        Map<String, MedicationRecom> mrMap = medicationRecomInfos.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, m -> m, (v1, v2) -> v1));
        for (PrescriptionInstanceRelation ir : prescriptionInstanceRelations) {
            Long instanceId = ir.getInstanceId();
            MedicationRecom mr = mrMap.get(ir.getInstanceSn());
            List<MedicationRecomDetail> recomDetails = medicationRecomDetailDao.findByRecommendId(instanceId);
            if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = getSkuDetailInfoMap(recomDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList()), Long.valueOf(mr.getAgencyId()), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                for (MedicationRecomDetail recomDetail : recomDetails) {
                    saveRequireDetail(requireId, recomDetail.getPid(), recomDetail.getSkuId(), detailInfoMap.getOrDefault(recomDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode(),
                            recomDetail.getName(), recomDetail.getCommonName(), recomDetail.getQuantity(),
                            recomDetail.getQuantityUnit(), ProductTypeEnum.MEDICINE.getCode()
                    );
                }
            } else if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                if (ObjectUtil.equal(ir.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    saveRequireDetail(requireId, 0L, 0L, ir.getPrescriptionSn(),
                            mr.getRecomName(), mr.getRecomName(), mr.getPostsNum(),
                            StrUtil.EMPTY, ProductTypeEnum.AGREEMENT_COMBINATION.getCode()
                    );
                } else {
                    Map<Long, ChineseSkuInfoExtendVO> chineseSkuInfoExtendVOMap = getChineseSkuInfoExtendVOMap(recomDetails, Long.valueOf(mr.getAgencyId()));
                    for (MedicationRecomDetail recomDetail : recomDetails) {
                        ChineseSkuInfoExtendVO chineseSkuInfoExtendVO = chineseSkuInfoExtendVOMap.get(recomDetail.getSkuId());
                        saveRequireDetail(requireId, recomDetail.getPid(), recomDetail.getSkuId(), ObjectUtil.isNotNull(chineseSkuInfoExtendVO) ? chineseSkuInfoExtendVO.getSkuCode() : StrUtil.EMPTY,
                                recomDetail.getName(), recomDetail.getCommonName(), recomDetail.getQuantity(),
                                recomDetail.getQuantityUnit(), ProductTypeEnum.CHINESE.getCode()
                        );
                    }
                }
            } else if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                DrHealthPrescription healthRecom = healthPrescriptionDao.getHealthRecomById(instanceId);
                List<DrHealthPrescriptionDetail> prescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(instanceId);
                Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = getSkuDetailInfoMap(prescriptionDetails.stream().map(DrHealthPrescriptionDetail::getSkuId).collect(Collectors.toList()), Long.valueOf(healthRecom.getAgencyId()), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                for (DrHealthPrescriptionDetail detail : prescriptionDetails) {
                    saveRequireDetail(requireId, detail.getProductId(), detail.getSkuId(), detailInfoMap.getOrDefault(detail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode(),
                            detail.getSkuName(), detail.getSkuName(), detail.getQuantity(), StrUtil.EMPTY, ProductTypeEnum.HEALTH.getCode()
                    );
                }
            }
        }

        //通知医生刷新首页接口
        AppNoticeUtil.NewRequire noticeInfo = new AppNoticeUtil.NewRequire(ConfigUtil.getString("doctor.require.message"));
        // amp服务地址
        String ampHost = ConfigUtil.getString("amp.host.url");
        AppNoticeUtil.sendSingleNotice(ampHost, doctorId, AppNoticeUtil.NoticeType.DR_NEW_REQUIRE, noticeInfo);

        //已申请处方从购物车删除
        medicationRecomInfos.forEach(m -> cleanCart(m.getId()));
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        customMessagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessagePatientDoctorDTO.setFrom(String.valueOf(parentInstanceRelation.getUcPatientId()));
        customMessagePatientDoctorDTO.setFromType(UserTypeEnum.PATIENT);
        customMessagePatientDoctorDTO.setDoctorId(parentInstanceRelation.getUcDoctorId());
        customMessagePatientDoctorDTO.setPatientId(parentInstanceRelation.getUcPatientId());
        customMessagePatientDoctorDTO.setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
        RemainRecommendApplyMessage remainRecommendApplyMessage = RemainRecommendApplyMessage.builder()
                .oldRecommendId(StrUtil.toString(medicationRecom.getId())).parentInstanceSn(parentPreSn).build();
        Map<String, Object> paramData = JSON.parseObject(JSON.toJSONString(remainRecommendApplyMessage), Map.class);
        customMessagePatientDoctorDTO.setData(paramData);

        //将续方记录塞入缓存，当再次发起问诊时会将生成的续方工单完成
        //患者发起续方申请通知
        imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        // 生成医生的续方待办
        sendBackLog(requireId, medicationRecom, Boolean.FALSE);
        // 续方申请待申请工单生成
        sendWorkOrder(doctorId, patientId, againRequire, sunshineSettlementWorkOrderSwitch ? medicationRecom.getSerialNumber() : parentPreSn);
    }


    @Override
    public Long saveApplyRequireRecomV2(PrescriptionRequireReq requireReq) throws Exception {

        //校验
        validateRequireReq(requireReq);

        //校验是否存在未完成续方
        Map<String, Boolean> checked = checkHasInProgressRequire(Lists.newArrayList(requireReq.getParentPreSn()));

        if (checked.get(requireReq.getParentPreSn())) {
            throw new BusinessException(ExceptionCodes.EXIST_NOT_FINAL_REQUIRE, "当前存在未完成续方");
        }

        String parentPreSn = requireReq.getParentPreSn();
        Long ucUserId = UserUtil.getUserId();
        Long patientId = getLatestPatientId(ucUserId);

        //父实例信息
        PrescriptionInstanceRelation parentInstanceRelation = instanceRelationService.queryByInstanceSn(parentPreSn);
        if (ObjectUtil.isNull(parentInstanceRelation)) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }

        //子处方实例
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = new ArrayList<>();
        if ((StrUtil.isEmpty(parentInstanceRelation.getParentSn()) && parentInstanceRelation.getInstanceId() < 1) || parentPreSn.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)) {
            if (parentPreSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                prescriptionInstanceRelations = instanceRelationService.listByParentSn(parentPreSn);
            } else if (parentPreSn.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)) {
                prescriptionInstanceRelations = Collections.singletonList(parentInstanceRelation);
            }
        } else {
            prescriptionInstanceRelations = Collections.singletonList(parentInstanceRelation);
        }
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }

        // 校验医患关系
        Long doctorId = parentInstanceRelation.getDoctorId();
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }

        // 保存新的购药消息
        long extId = System.currentTimeMillis();
        MedicationRequire againRequire = SpringUtil.getBean(IMedicationRequireService.class).createMedicationRequire(parentInstanceRelation, patientId, extId);
        log.info("saveApplyRequireRecomV2 保存续方申请记录成功,againRequire:{}", JSONUtil.toJsonStr(againRequire));

        MedicationRecom medicationRecom = new MedicationRecom();
        //单健康用品逻辑
        if (containsOnlyHealthAid(prescriptionInstanceRelations)) {
            //单健康用品求药药品保存
            saveSingleHealthRecomRequireDetail(prescriptionInstanceRelations, againRequire);
            List<Long> healthRecomIds = prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
            //清除购物车
            cleanHealthCart(healthRecomIds);
        } else {
            List<Long> recomIds = prescriptionInstanceRelations.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
            List<MedicationRecom> medicationRecomInfos = medicationRecomService.getMedicationRecomInfos(recomIds);
            for (MedicationRecom medicationRecomInfo : medicationRecomInfos) {
                medicationRecomInfo.setLastRequireAt(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
            }
            medicationRecomService.updateBatchById(medicationRecomInfos);
            medicationRecom = medicationRecomInfos.stream().findFirst().get();
            //联合处方求药药品保存
            saveUniteRecomRequireDetail(medicationRecomInfos, prescriptionInstanceRelations, againRequire);
            //已申请处方从购物车删除
            medicationRecomInfos.forEach(m -> cleanCart(m.getId()));
        }

        // 处理关闭智能体 复诊跟踪和复诊提醒
        recomUtil.doHandleCloseIntelligentFollowup(parentInstanceRelation.getUcDoctorId(), ucUserId);

        //通知医生刷新首页接口
        AppNoticeUtil.NewRequire noticeInfo = new AppNoticeUtil.NewRequire(ConfigUtil.getString("doctor.require.message"));
        // amp服务地址
        String ampHost = ConfigUtil.getString("amp.host.url");
        AppNoticeUtil.sendSingleNotice(ampHost, doctorId, AppNoticeUtil.NoticeType.DR_NEW_REQUIRE, noticeInfo);

        /*================================自动续方====================================*/

        if (xufangGlobalControlSwitch) {
            Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(againRequire.getDoctorId());
            //获取续方药品详情
            List<MedicationRequireDetail> details = medicationRequireDetailDao.getDetailsByRequireId(againRequire.getId());
            //导入历史处方逻辑
            HistoryPrescriptionInfoRequest request = new HistoryPrescriptionInfoRequest();
            request.setParentInstanceSn(againRequire.getParentInstanceSn());
            request.setUcDoctorId(againRequire.getUcDoctorId());
            ImportHistoryPreInfoVO importHistoryPreInfoVO = importPrescriptionManage.importHistoryPreInfoVO(request);


            //是否只包含健康辅助方
            if (containsOnlyHealthAid(prescriptionInstanceRelations)) {
                // 生成医生的续方待办
                sendHealthBackLog(againRequire, Boolean.TRUE);
                // 这一步比较耗时,直接走异步实现
                ServletRequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
                List<PrescriptionInstanceRelation> finalPrescriptionInstanceRelations = prescriptionInstanceRelations;
                ThreadPoolUtil.execute(() -> {
                    try {
                        RequestContextHolder.setRequestAttributes(RequestAttributesCopyUtils.copyHeaders(attributes));
                        //健康用品走联合处方流程
                        SpringUtil.getBean(IMedicationRequireService.class).xfStartCreateUniteRecom(againRequire, importHistoryPreInfoVO, finalPrescriptionInstanceRelations, details, doctorVO, doctorAgencyId, Boolean.TRUE);
                    } catch (Exception e) {
                        log.error("[自动续方]-单健康用品续方异常:", e);
                        // 续方失败，关闭已开启医生的续方待办
                        backlogHandler.closePatientApplyXuFangBacklog(againRequire.getId());
                        //更新续方错误状态
                        SpringUtil.getBean(IMedicationRequireService.class).updateFailRequire(againRequire.getId(), e.getMessage());
                        throw new BusinessException(ExceptionCodes.XF_FAILED, e.getMessage());
                    } finally {
                        RequestContextHolder.resetRequestAttributes();
                    }
                });
                // 完成患者的续方提醒待办
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(), PatientBacklogOperationEnum.COMPLETE_XUFANG_REMIND.getValue(), parentPreSn);
                return againRequire.getId();
            }
            //医生是否开启自动续方
            if (doctorFacadePlus.isAutoXufang(againRequire.getUcDoctorId())) {
                // 生成医生的续方待办
                sendBackLog(againRequire.getId(), medicationRecom, Boolean.TRUE);
                // 这一步比较耗时,直接走异步实现
                ServletRequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
                List<PrescriptionInstanceRelation> finalPrescriptionInstanceRelations = prescriptionInstanceRelations;
                ThreadPoolUtil.execute(() -> {
                    try {
                        RequestContextHolder.setRequestAttributes(RequestAttributesCopyUtils.copyHeaders(attributes));
                        if (isSingleChineseMedication(finalPrescriptionInstanceRelations)) {
                            //单中药逻辑
                            SpringUtil.getBean(IMedicationRequireService.class).xfStartCreateChineseRecom(againRequire, importHistoryPreInfoVO, finalPrescriptionInstanceRelations, doctorAgencyId);
                        } else {
                            //联合处方逻辑
                            SpringUtil.getBean(IMedicationRequireService.class).xfStartCreateUniteRecom(againRequire, importHistoryPreInfoVO, finalPrescriptionInstanceRelations, details, doctorVO, doctorAgencyId, Boolean.FALSE);
                        }
                    } catch (Exception e) {
                        log.error("[自动续方]-中药/联合处方开方异常:", e);
                        // 续方失败，关闭已开启医生的续方待办
                        backlogHandler.closePatientApplyXuFangBacklog(againRequire.getId());
                        //更新续方错误状态
                        SpringUtil.getBean(IMedicationRequireService.class).updateFailRequire(againRequire.getId(), e.getMessage());
                        throw new BusinessException(ExceptionCodes.FAILED, e.getMessage());
                    } finally {
                        RequestContextHolder.resetRequestAttributes();
                    }
                });
                // 完成患者的续方提醒待办
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(), PatientBacklogOperationEnum.COMPLETE_XUFANG_REMIND.getValue(), parentPreSn);
                return againRequire.getId();
            }

        }

        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        customMessagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessagePatientDoctorDTO.setFrom(String.valueOf(parentInstanceRelation.getUcPatientId()));
        customMessagePatientDoctorDTO.setFromType(UserTypeEnum.PATIENT);
        customMessagePatientDoctorDTO.setDoctorId(parentInstanceRelation.getUcDoctorId());
        customMessagePatientDoctorDTO.setPatientId(parentInstanceRelation.getUcPatientId());
        customMessagePatientDoctorDTO.setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
        RemainRecommendApplyMessage remainRecommendApplyMessage = RemainRecommendApplyMessage.builder()
                .oldRecommendId(StrUtil.toString(medicationRecom.getId())).parentInstanceSn(parentPreSn).build();
        Map<String, Object> paramData = JSON.parseObject(JSON.toJSONString(remainRecommendApplyMessage), Map.class);
        customMessagePatientDoctorDTO.setData(paramData);
        //将续方记录塞入缓存，当再次发起问诊时会将生成的续方工单完成
        //患者发起续方申请通知
        imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        // 生成医生的续方待办
        sendBackLog(againRequire.getId(), medicationRecom, Boolean.FALSE);
        // 续方申请待申请工单生成
        sendWorkOrder(doctorId, patientId, againRequire, sunshineSettlementWorkOrderSwitch ? medicationRecom.getSerialNumber() : parentPreSn);
        // 完成患者的续方提醒待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(), PatientBacklogOperationEnum.COMPLETE_XUFANG_REMIND.getValue(), parentPreSn);
        return againRequire.getId();
    }

    private void saveSingleHealthRecomRequireDetail(List<PrescriptionInstanceRelation> prescriptionInstanceRelations, MedicationRequire againRequire) {
        for (PrescriptionInstanceRelation ir : prescriptionInstanceRelations) {
            Long instanceId = ir.getInstanceId();
            DrHealthPrescription healthRecom = healthPrescriptionDao.getHealthRecomById(instanceId);
            List<DrHealthPrescriptionDetail> prescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(instanceId);
            Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = getSkuDetailInfoMap(prescriptionDetails.stream().map(DrHealthPrescriptionDetail::getSkuId).collect(Collectors.toList()), Long.valueOf(healthRecom.getAgencyId()), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            for (DrHealthPrescriptionDetail detail : prescriptionDetails) {
                saveRequireDetail(againRequire.getId(), detail.getProductId(), detail.getSkuId(), detailInfoMap.getOrDefault(detail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode(),
                        detail.getSkuName(), detail.getSkuName(), detail.getQuantity(), StrUtil.EMPTY, ProductTypeEnum.HEALTH.getCode()
                );
            }
        }
    }

    private void saveUniteRecomRequireDetail(List<MedicationRecom> medicationRecomInfos, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, MedicationRequire againRequire) {
        Long requireId = againRequire.getId();
        Map<String, MedicationRecom> mrMap = medicationRecomInfos.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, m -> m, (v1, v2) -> v1));
        for (PrescriptionInstanceRelation ir : prescriptionInstanceRelations) {
            Long instanceId = ir.getInstanceId();
            MedicationRecom mr = mrMap.get(ir.getInstanceSn());
            List<MedicationRecomDetail> recomDetails = medicationRecomDetailDao.findByRecommendId(instanceId);
            if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = getSkuDetailInfoMap(recomDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList()), Long.valueOf(mr.getAgencyId()), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                for (MedicationRecomDetail recomDetail : recomDetails) {
                    saveRequireDetail(requireId, recomDetail.getPid(), recomDetail.getSkuId(), detailInfoMap.getOrDefault(recomDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode(),
                            recomDetail.getName(), recomDetail.getCommonName(), recomDetail.getQuantity(),
                            recomDetail.getQuantityUnit(), ProductTypeEnum.MEDICINE.getCode()
                    );
                }
            } else if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                if (ObjectUtil.equal(ir.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    saveRequireDetail(requireId, 0L, 0L, ir.getPrescriptionSn(),
                            mr.getRecomName(), mr.getRecomName(), mr.getPostsNum(),
                            StrUtil.EMPTY, ProductTypeEnum.AGREEMENT_COMBINATION.getCode()
                    );
                } else {
                    Map<Long, ChineseSkuInfoExtendVO> chineseSkuInfoExtendVOMap = getChineseSkuInfoExtendVOMap(recomDetails, Long.valueOf(mr.getAgencyId()));
                    for (MedicationRecomDetail recomDetail : recomDetails) {
                        ChineseSkuInfoExtendVO chineseSkuInfoExtendVO = chineseSkuInfoExtendVOMap.get(recomDetail.getSkuId());
                        saveRequireDetail(requireId, recomDetail.getPid(), recomDetail.getSkuId(), ObjectUtil.isNotNull(chineseSkuInfoExtendVO) ? chineseSkuInfoExtendVO.getSkuCode() : StrUtil.EMPTY,
                                recomDetail.getName(), recomDetail.getCommonName(), recomDetail.getQuantity(),
                                recomDetail.getQuantityUnit(), ProductTypeEnum.CHINESE.getCode()
                        );
                    }
                }
            } else if (ObjectUtil.equal(ir.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                DrHealthPrescription healthRecom = healthPrescriptionDao.getHealthRecomById(instanceId);
                List<DrHealthPrescriptionDetail> prescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(instanceId);
                Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = getSkuDetailInfoMap(prescriptionDetails.stream().map(DrHealthPrescriptionDetail::getSkuId).collect(Collectors.toList()), Long.valueOf(healthRecom.getAgencyId()), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                for (DrHealthPrescriptionDetail detail : prescriptionDetails) {
                    saveRequireDetail(requireId, detail.getProductId(), detail.getSkuId(), detailInfoMap.getOrDefault(detail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode(),
                            detail.getSkuName(), detail.getSkuName(), detail.getQuantity(), StrUtil.EMPTY, ProductTypeEnum.HEALTH.getCode()
                    );
                }
            }
        }
    }

    private void sendBackLog(Long requireId, MedicationRecom medicationRecom, Boolean isAutoRequire) {
        // 生成医生的续方待办
        backlogHandler.generatePatientApplyXuFangBacklog(requireId, medicationRecom, isAutoRequire);
        // 发送延时消息，处理续方自动失效功能
        MedicationRequireMqMsg medicationRequireMqMsg = new MedicationRequireMqMsg(requireId);
        mqMessageHandler.sendSelfDefineDelayMsg(medicationRequireMqTopic, null, medicationRequireDelaySeconds, medicationRequireMqMsg);
    }

    /**
     * 单健康用品医生待办生成
     *
     * @param againRequire
     * @param isAutoRequire
     */
    private void sendHealthBackLog(MedicationRequire againRequire, Boolean isAutoRequire) {
        // 生成医生的续方待办
        backlogHandler.generateHealthPatientApplyXuFangBacklog(againRequire, isAutoRequire);
        // 发送延时消息，处理续方自动失效功能
        MedicationRequireMqMsg medicationRequireMqMsg = new MedicationRequireMqMsg(againRequire.getId());
        mqMessageHandler.sendSelfDefineDelayMsg(medicationRequireMqTopic, null, medicationRequireDelaySeconds, medicationRequireMqMsg);
    }


    /**
     * 联合处方审核以及发送im消息
     *
     * @param recomEsignDTO
     */
    public void sendWesternImMessage(RecomEsignDTO recomEsignDTO) {
        MedicationRecom recom = recomEsignDTO.getRecom();
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        ThreadPoolUtil.execute(() -> {
            try {
                RequestContextHolder.setRequestAttributes(attributes);
                String consultKey = RedisKeyGenerator.genConsultKey(recom.getUcDoctorId(), recom.getUcPatientId());
                String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
                Long consultId = null;
                if (StringUtils.isNotEmpty(sessionId)) {
                    consultId = Long.valueOf(sessionId);
                }
                PrescriptionInstancePushReq pushReq = PrescriptionInstancePushReq.builder()
                        .consultId(consultId)
                        .recomId(recom.getId())
                        .force(Boolean.FALSE)
                        .ucDoctorId(recom.getUcDoctorId())
                        .doctorId(recom.getDoctorId())
                        .autoRequire(Boolean.TRUE)
                        .build();
                recomCreaterService.saveWesternMedicineConfirmPush(pushReq);
            } catch (Exception e) {
                LOGGER.warn("[自动续方]-免签开方异常 recomId:{}, msg:{}", recom.getId(), e);
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
    }
    /**
     * 中药处方审核以及发送im消息
     *
     * @param recomEsignDTO
     */
    public void sendChineseImMessage(RecomEsignDTO recomEsignDTO) {
        MedicationRecom recom = recomEsignDTO.getRecom();
        Boolean combinationSend = recomEsignDTO.getCombinationSend();
        Boolean externalCombinationSend = recomEsignDTO.getAddVO().getExternalCombinationSend();

        Boolean noNeedAudit = Optional.ofNullable(recomEsignDTO.getAddVO()).map(ChineseMedicinePrescriptionAddVO::getNoNeedAudit).orElse(null);
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        ThreadPoolUtil.execute(() -> {
            try {
                RequestContextHolder.setRequestAttributes(attributes);
                String consultKey = RedisKeyGenerator.genConsultKey(recom.getUcDoctorId(), recom.getUcPatientId());
                String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
                Long consultId = null;
                if (StringUtils.isNotEmpty(sessionId)) {
                    consultId = Long.valueOf(sessionId);
                }
                ChineseMedicinePrescriptionVO vo = new ChineseMedicinePrescriptionVO();
                vo.setConsultId(consultId);
                vo.setRecomId(recom.getId());
                vo.setDoctorId(recom.getDoctorId());
                vo.setForce(false);
                vo.setMedicationRecom(recom);
                vo.setAuthorizeSign(PropertyValueConstants.YES_AUTHORIZATION_SIGN);
                vo.setCombinationSend(combinationSend);
                vo.setExternalCombinationSend(externalCombinationSend);
                vo.setNoNeedAudit(noNeedAudit);
                vo.setAutoRequire(Boolean.TRUE);
                chineseMedicinePrescriptionService.saveRecomConfirmIm(vo);
            } catch (Exception e) {
                log.warn("[自动续方]-免签开方异常 recomId:{}", recom.getId(), e);
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void xfStartCreateChineseRecom(MedicationRequire againRequire,
                                         ImportHistoryPreInfoVO importHistoryPreInfoVO,
                                         List<PrescriptionInstanceRelation> prescriptionInstanceRelations,
                                         Integer agencyId) {
        ChineseMedicinePrescriptionAddVO chineseVO = new ChineseMedicinePrescriptionAddVO();

        //1、中药处方参数
        chineseRecomParam(againRequire, chineseVO, importHistoryPreInfoVO, prescriptionInstanceRelations);

        log.info("中药处方开方参数:{}", JSONObject.toJSONString(chineseVO));

        //2、库存校验逻辑
        List<RequireMedicineStockDTO> stockDTOList = getChineseStockNotEnoughList(chineseVO, agencyId);
        if (CollUtil.isNotEmpty(stockDTOList)) {
            //2.1、库存不足 redis记录药品不足信息
            stockNotEnoughCommonDeal(againRequire, prescriptionInstanceRelations, stockDTOList, 1);
            return;
        }

        //3、开方
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        chineseVO.setAutoRequire(Boolean.TRUE);
        // 新药费价格校验
        verifyMedicineFee(ProductTypeEnum.CHINESE.getCode(), chineseVO);
        ResponseVO<RecomVO> responseVO = chineseMedicinePrescriptionService.add(chineseVO, recomEsignDTO);

        //4、审核处方
        //患者端调用，写死医生端版本>5.0.2版本
        log.info("[自动续方]-中药开方返回参数:{},签名参数:{}", JSONObject.toJSONString(responseVO), JSONObject.toJSONString(recomEsignDTO));
        recomEsignDTO.setAuthorizeSign(PropertyValueConstants.YES_AUTHORIZATION_SIGN);

        //5、更改续方子状态
        RecomVO recomVO = Optional.ofNullable(responseVO).map(ResponseVO::getData).map(rs -> rs.get(0)).orElse(null);
        if (Objects.nonNull(recomVO)) {
            againRequire.setNewParentInstanceSn(recomVO.getParentInstanceSn());
            againRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue());
            againRequire.setApplyStatus(MedicationRequireApplyStatusEnum.ALREADY_RENEWED.getValue());
            medicationRequireMapper.updateById(againRequire);
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                chineseMedicinePrescriptionService.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getAddVO());
                sendChineseImMessage(recomEsignDTO);
            }
        });


    }

    private void verifyMedicineFee(Integer productType, ChineseMedicinePrescriptionAddVO addVO) {
        BigDecimal drugFee = addVO.getDrugFee();
        String parentInstanceSn = addVO.getParentInstanceSn();
        if (ObjectUtil.isNull(drugFee) || StrUtil.isNotEmpty(parentInstanceSn)) {
            return;
        }
        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = new ArrayList<>();
        if (ObjectUtil.equals(productType, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
            TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = TreatmentPlanPriceRequest.RpMedicationInfo
                    .builder().rpCode(addVO.getPrescriptionSn()).rpType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode())
                    .rpNum(NumberUtil.toBigDecimal(addVO.getPrescriptionNum())).build();
            medicationInfos.add(rpMedicationInfo);
        } else if (ObjectUtil.equals(productType, ProductTypeEnum.CHINESE.getCode())) {
            List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
            Integer postsNum = addVO.getUsage().getPostsNum();
            for (MedicineDetail medicineDetail : medicineDetails) {
                TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = TreatmentPlanPriceRequest.RpMedicationInfo
                        .builder().rpSkuId(medicineDetail.getId()).rpType(ProductTypeEnum.CHINESE.getCode())
                        .rpNum(NumberUtil.mul(medicineDetail.getDecoctionMilliGram(), postsNum)).build();
                medicationInfos.add(rpMedicationInfo);
            }
        }
        request.setMedicationInfos(medicationInfos);
        request.setUcDoctorId(addVO.getUcDoctorId());
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        BigDecimal actualDrugFee = response.getDrugFee();
        BigDecimal policyFee = response.getPolicyFee();
        if (!NumberUtil.equals(actualDrugFee, drugFee)) {
            log.error("开中药处方价格校验异常,入参药费:{},计算药费:{}", drugFee, actualDrugFee);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(), BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        //政策匹配服务包
        ServicePackageDetailVO matchServicePackageDetail = mallServicePlus.matchServicePackage(mallServicePlus.getDoctorAgencyId(addVO.getUcDoctorId()), policyFee);
        String matchServicePackageCode = Optional.ofNullable(matchServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
        if (ObjectUtil.isNull(matchServicePackageDetail) || ObjectUtil.equals(matchServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
            log.warn("开方匹配服务包不存在,matchServicePackageCode:{}", matchServicePackageCode);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                    BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        addVO.setServicePackageFee(matchServicePackageDetail.getPrice());
        if (ObjectUtil.equals(productType, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
            addVO.setFinalServicePackageFee(matchServicePackageDetail.getPrice());
            addVO.setServicePackageCode(matchServicePackageDetail.getServicePackageCode());
        } else if (ObjectUtil.equals(productType, ProductTypeEnum.CHINESE.getCode())) {
            //服务包校验
            ServicePackageDetailVO finalServicePackageDetail = productRemotePlus.queryPackageDetail(addVO.getFinalServicePackageCode());
            String finalServicePackageCode = Optional.ofNullable(finalServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
            if (ObjectUtil.isNull(finalServicePackageDetail) || ObjectUtil.equals(finalServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
                log.warn("开方医生自设服务包不存在,finalServicePackageCode:{}", finalServicePackageCode);
                throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                        BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
            }
            if (NumberUtil.isLess(finalServicePackageDetail.getPrice(), matchServicePackageDetail.getPrice()) && !StrUtil.equals(finalServicePackageCode, matchServicePackageCode)) {
                log.warn("选则服务包code:{}, 匹配服务包code:{}", finalServicePackageCode, matchServicePackageCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "服务包费用错误");
            }
            addVO.setServicePackageCode(matchServicePackageCode);
            addVO.setFinalServicePackageFee(StrUtil.equals(finalServicePackageCode, matchServicePackageCode) ? matchServicePackageDetail.getPrice() : finalServicePackageDetail.getPrice());
            addVO.setPrescriptionFee(NumberUtil.sub(addVO.getFinalServicePackageFee(), addVO.getServicePackageFee()).add(BigDecimalUtil.F2Y(policyFee)).add(actualDrugFee));
        }
    }

    private List<RequireMedicineStockDTO> getChineseStockNotEnoughList(ChineseMedicinePrescriptionAddVO chineseVO, Integer agencyId) {
        List<Long> medicineIds = chineseVO.getMedicineDetails()
                .stream()
                .map(MedicineDetail::getId)
                .collect(toList());

        // 1.获取未下架的药材信息
        List<ChineseSkuInfoExtendVO> chineseSkuInfoList =
                productRemotePlus.queryChineseSku(buildQueryChineseSkuRequest(medicineIds, agencyId));

        // 2.下架药材
        List<ChineseSkuInfoExtendVO> downChineseMedicines = chineseSkuInfoList.stream()
                .filter(c -> c.getSkuState() == 0)
                .collect(toList());

        // 3.库存不足药材
        Set<ChineseSkuInfoExtendVO> stockNotEnoughMedicines = checkStockIsOkV2(chineseVO);

        // 4. 合并（下架 + 库存不足）
        List<ChineseSkuInfoExtendVO> needHandleList = new ArrayList<>();
        needHandleList.addAll(downChineseMedicines);
        needHandleList.addAll(stockNotEnoughMedicines);

        // 5. 转换成 RequireMedicineStockDTO，并去重（按 skuId 保留一个）
        Map<Long, RequireMedicineStockDTO> dtoMap = needHandleList.stream()
                .map(c -> buildRequireMedicineStockDTO(chineseVO, c))
                .collect(Collectors.toMap(
                        RequireMedicineStockDTO::getSkuId,
                        dto -> dto,
                        (dto1, dto2) -> dto1
                ));

        return new ArrayList<>(dtoMap.values());
    }

    @Override
    public List<RequireMedicineStockDTO> getChineseStockNotEnoughListV2(List<RequireMedicineStockDTO> result, Integer agencyId) {
        List<Long> medicineIds = result
                .stream()
                .map(RequireMedicineStockDTO::getSkuId)
                .collect(toList());

        // 1.获取未下架的药材信息
        List<ChineseSkuInfoExtendVO> chineseSkuInfoList =
                productRemotePlus.queryChineseSku(buildQueryChineseSkuRequest(medicineIds, agencyId));

        // 2.下架药材
        List<ChineseSkuInfoExtendVO> downChineseMedicines = chineseSkuInfoList.stream()
                .filter(c -> c.getSkuState() == 0)
                .collect(toList());

        // 3.库存不足药材
        Set<ChineseSkuInfoExtendVO> stockNotEnoughMedicines = checkStockIsOkV3(result);

        // 4. 合并（下架 + 库存不足）
        List<ChineseSkuInfoExtendVO> needHandleList = new ArrayList<>();
        needHandleList.addAll(downChineseMedicines);
        needHandleList.addAll(stockNotEnoughMedicines);

        // 5. 转换成 RequireMedicineStockDTO，并去重（按 skuId 保留一个）
        Map<Long, RequireMedicineStockDTO> dtoMap = needHandleList.stream()
                .map(c -> buildRequireMedicineStockDTO(result, c))
                .collect(Collectors.toMap(
                        RequireMedicineStockDTO::getSkuId,
                        dto -> dto,
                        (dto1, dto2) -> dto1
                ));

        return new ArrayList<>(dtoMap.values());
    }

    /**
     * 构建 RequireMedicineStockDTO
     */
    private RequireMedicineStockDTO buildRequireMedicineStockDTO(List<RequireMedicineStockDTO> requireMedicineStockDTOs,
                                                                 ChineseSkuInfoExtendVO skuInfo) {
        RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
        dto.setSkuCode(skuInfo.getSkuCode());
        dto.setMedicineName(skuInfo.getMedicineName());
        dto.setSkuId(skuInfo.getMedicineId());
        dto.setMedicineType(2);
        requireMedicineStockDTOs.stream()
                .filter(m -> m.getSkuId().equals(skuInfo.getMedicineId()))
                .findFirst()
                .ifPresent(m -> {
                    dto.setQuantity(m.getQuantity());
                });
        return dto;
    }

    private RequireMedicineStockDTO buildRequireMedicineStockDTO(ChineseMedicinePrescriptionAddVO chineseVO,
                                                                 ChineseSkuInfoExtendVO skuInfo) {
        RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
        dto.setSkuCode(skuInfo.getSkuCode());
        dto.setMedicineName(skuInfo.getMedicineName());
        dto.setSkuId(skuInfo.getMedicineId());
        dto.setMedicineType(2);

        chineseVO.getMedicineDetails()
                .stream()
                .filter(m -> m.getId().equals(skuInfo.getMedicineId()))
                .findFirst()
                .ifPresent(m -> {
                    BigDecimal mgValue = BigDecimalUtil.g2mgAsBigDecimal(m.getDecoctionGram());
                    BigDecimal sumValue = mgValue.multiply(BigDecimal.valueOf(chineseVO.getUsage().getPostsNum()));
                    dto.setQuantity(sumValue);
                });

        return dto;
    }

    private QueryChineseSkuRequest buildQueryChineseSkuRequest(List<Long> ids, Integer agencyId) {
        Set medicineIdList = new HashSet<>(ids);
        QueryChineseSkuRequest request = new QueryChineseSkuRequest();
        request.setAgencyId(agencyId.longValue());
        request.setMedicineIdList(medicineIdList);
        return request;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void xfStartCreateUniteRecom(MedicationRequire againRequire,
                                        ImportHistoryPreInfoVO importHistoryPreInfoVO,
                                        List<PrescriptionInstanceRelation> prescriptionInstanceRelations,
                                        List<MedicationRequireDetail> details,
                                        DoctorVO doctorVO,
                                        Integer agencyId,
                                        Boolean isSingleHealth) {
        RecomParamVO vo = new RecomParamVO();

        //1、联合处方参数
        recomParam(againRequire, vo, importHistoryPreInfoVO, prescriptionInstanceRelations, isSingleHealth);

        //2、库存校验逻辑
        List<RequireMedicineStockDTO> stockDTOList = checkProductStatus(details, doctorVO, agencyId, prescriptionInstanceRelations);
        if (CollUtil.isNotEmpty(stockDTOList)) {
            //2.1联合处方药品库存不足
            stockNotEnoughCommonDeal(againRequire, prescriptionInstanceRelations, stockDTOList, 0);
            return;
        }

        //3、开方
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        vo.setAutoRequire(Boolean.TRUE);
        log.info("[自动续方]-联合开方参数:{}", JSONObject.toJSONString(vo));
        RecomVO recomVO = recomCreaterService.saveRecom(againRequire.getDoctorId(), vo, recomEsignDTO, againRequire.getUcDoctorId());

        //4、审核处方
        //患者端调用，写死医生端版本>5.0.2版本
        log.info("[自动续方]-联合开方返回参数:{},签名参数:{}", JSONObject.toJSONString(recomVO), JSONObject.toJSONString(recomEsignDTO));
        recomEsignDTO.setAuthorizeSign(PropertyValueConstants.YES_AUTHORIZATION_SIGN);

        //5、更改续方子状态
        againRequire.setNewParentInstanceSn(recomVO.getParentInstanceSn());
        againRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue());
        againRequire.setApplyStatus(MedicationRequireApplyStatusEnum.ALREADY_RENEWED.getValue());
        medicationRequireMapper.updateById(againRequire);

        //健康用品不走审核逻辑
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (ObjectUtil.isNull(recomVO.getCombinationPrescription()) || (ObjectUtil.isNotNull(recomVO.getCombinationPrescription()) && StrUtil.isEmpty(recomVO.getESignLink()) && ObjectUtil.equals(recomVO.getCombinationPrescription().getPrescriptionFlowType(), 1))) {
                    recomCreaterService.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getItemParamVO());
                    sendWesternImMessage(recomEsignDTO);
                } else {
                    // 健康辅助方
                    // 生成患者待支付待办 + 3天失效MQ
                    patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(againRequire.getUcPatientId(), againRequire.getUcDoctorId(), recomVO.getParentInstanceSn());
                }
            }
        });

    }

    /**
     * 自动续方不足公共处理逻辑
     *
     * @param againRequire
     * @param prescriptionInstanceRelations
     * @param stockDTOList
     */
    private void stockNotEnoughCommonDeal(MedicationRequire againRequire, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, List<RequireMedicineStockDTO> stockDTOList, Integer medicineType) {
        //库存不足 redis记录药品不足信息
        cacheStockNotEnough(againRequire, stockDTOList);

        //推送im消息 仅健管可见
        pushOnlyDAViewMessage(againRequire, prescriptionInstanceRelations, stockDTOList, medicineType);

        //更改续方子状态
        againRequire.setApplySubStatus(MedicationRequireApplySubStatusEnum.AUTO_FAIL_STOCK_NOT_ENOUGH.getValue());
        medicationRequireDao.update(againRequire);

        //推送BD和健管续方库存不足工单
        sendBDAndDAWork(againRequire, prescriptionInstanceRelations, stockDTOList);
    }

    private void sendBDAndDAWork(MedicationRequire againRequire, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, List<RequireMedicineStockDTO> stockDTOList) {
        //推送BD和健管工单
        RequireMedicationWorkOrderMsg msg = new RequireMedicationWorkOrderMsg();
        msg.setDoctorId(againRequire.getDoctorId());
        msg.setPatientId(againRequire.getPatientId());
        msg.setMedicationRequireId(againRequire.getId());
        msg.setSerialNumber(prescriptionInstanceRelations.stream().findFirst().orElse(new PrescriptionInstanceRelation()).getInstanceSn());
        msg.setParentInstanceSn(againRequire.getParentInstanceSn());
        msg.setBacklogType(1);
        msg.setSkuNames(stockDTOList.stream().map(RequireMedicineStockDTO::getMedicineName).collect(Collectors.toList()));
        // 发送MQ
        mqMessageHandler.sendMsg(workOrderEventTopic, requireMedicationCreatTag, msg);
    }

    private void cacheStockNotEnough(MedicationRequire againRequire, List<RequireMedicineStockDTO> stockDTOList) {
        ListOperations<String, Object> opsForList = redisTemplate.opsForList();
        stockDTOList.forEach(s -> {
            s.setRequireId(againRequire.getId());
            s.setApplyTime(againRequire.getCreatedAt());
            s.setPatientId(againRequire.getPatientId());
            s.setDoctorId(againRequire.getDoctorId());
        });
        String dateKey = LocalDate.now().toString();
        opsForList.rightPush(RedisKeyGenerator.XUFANG_INVENTORY_NOT_ENOUGH + ":" + dateKey, stockDTOList);
    }

    private void pushOnlyDAViewMessage(MedicationRequire againRequire, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, List<RequireMedicineStockDTO> stockDTOList, Integer medicineType) {
//        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(againRequire.getUcDoctorId(), StrUtil.toString(againRequire.getUcPatientId()), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
//        Optional.ofNullable(groupBaseInfoVO)
//                .map(GroupBaseInfoVO::getGroupId)
//                .ifPresent(groupId -> {
//                    log.info("[自动续方]-库存不足推送健管消息：messagePatientDoctorDTO:{}", JSONUtil.toJsonStr(groupBaseInfoVO));
//                    GroupMemberVO groupMembersVO = imMessageHandler.getGroupMembers(groupId);
//                    Optional.ofNullable(groupMembersVO)
//                            .map(GroupMemberVO::getDoctorAssistantInfos)
//                            .map(d -> d.stream()
//                                    .filter(i -> UserTypeEnum.DOCTOR_ASSISTANT.getValue().equals(i.getIdentityType()))
//                                    .map(GroupMemberInfoVO::getUserId)
//                                    .collect(Collectors.toList()))
//                            .filter(ids -> !ids.isEmpty())
//                            .ifPresent(groupMembers -> {
//                                List<String> errorSkuNameList = stockDTOList.stream().map(RequireMedicineStockDTO::getMedicineName).collect(Collectors.toList());
//                                List<String> errorSkuCodeList = stockDTOList.stream().map(RequireMedicineStockDTO::getSkuCode).collect(Collectors.toList());
//                                DirectedMessageDTO directedMessageDTO = buildOnlyDAViewImMessage(againRequire, errorSkuNameList, errorSkuCodeList, groupId, groupMembers, prescriptionInstanceRelations, medicineType);
//                                MsgVO msgVO = imMessageHandler.sendDirectedMessage(directedMessageDTO);
//                                log.info("[自动续方]-库存不足推送健管消息：msgVO:{}", JSONUtil.toJsonStr(msgVO));
//                            });
//                });
        log.info("[自动续方]-库存不足推送健管消息：stockDTOList:{}", JSONUtil.toJsonStr(stockDTOList));
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        customMessagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessagePatientDoctorDTO.setFrom(String.valueOf(againRequire.getUcPatientId()));
        customMessagePatientDoctorDTO.setFromType(UserTypeEnum.PATIENT);
        customMessagePatientDoctorDTO.setDoctorId(againRequire.getUcDoctorId());
        customMessagePatientDoctorDTO.setPatientId(againRequire.getUcPatientId());
        customMessagePatientDoctorDTO.setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
        List<String> errorSkuNameList = stockDTOList.stream().map(RequireMedicineStockDTO::getMedicineName).collect(Collectors.toList());
        List<String> errorSkuCodeList = stockDTOList.stream().map(RequireMedicineStockDTO::getSkuCode).collect(Collectors.toList());
        RemainRecommendApplyMessage applyMessage = RemainRecommendApplyMessage.builder()
                .isInventoryMessageFlag(Boolean.TRUE)
                .oldRecommendId(String.valueOf(prescriptionInstanceRelations.stream().findFirst().orElse(new PrescriptionInstanceRelation()).getInstanceId()))
                .parentInstanceSn(againRequire.getParentInstanceSn())
                .skuCodes(errorSkuCodeList)
                .skuNames(errorSkuNameList)
                .inventoryMessage(buildStockNotEnoughMessage(errorSkuNameList, medicineType))
                .build();
        Map<String, Object> paramData = JSON.parseObject(JSON.toJSONString(applyMessage), Map.class);
        customMessagePatientDoctorDTO.setData(paramData);
        //患者发起续方库存不足提醒
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        log.info("[自动续方]-库存不足推送健管消息：msgVO:{}", JSONUtil.toJsonStr(msgVOCommonResponse));
    }

    private DirectedMessageDTO buildOnlyDAViewImMessage(MedicationRequire againRequire, List<String> errorSkuNameList, List<String> errorSkuCodeList, String groupId, List<String> groupMember, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, Integer medicineType) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setFrom(StrUtil.toString(againRequire.getUcDoctorId()));
        RemainRecommendApplyMessage applyMessage = RemainRecommendApplyMessage.builder()
                .isInventoryMessageFlag(Boolean.TRUE)
                .oldRecommendId(String.valueOf(prescriptionInstanceRelations.stream().findFirst().orElse(new PrescriptionInstanceRelation()).getInstanceId()))
                .parentInstanceSn(againRequire.getParentInstanceSn())
                .skuCodes(errorSkuCodeList)
                .skuNames(errorSkuNameList)
                .inventoryMessage(buildStockNotEnoughMessage(errorSkuNameList, medicineType))
                .build();
        Map<String, Object> dataMap = BeanUtil.beanToMap(applyMessage, false, false);
        directedMessageDTO.setData(dataMap);
        directedMessageDTO.setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setUsers(groupMember);
        directedMessageDTO.setImVisibleSetting(recommendCommonConfig.getGeneratePrescriptionVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(recommendCommonConfig.getGeneratePrescriptionRedDotReminderSetting());
        return directedMessageDTO;
    }

    private String buildStockNotEnoughMessage(List<String> errorSkuNameList, Integer medicineType) {
        String skuNames = String.join(", ", errorSkuNameList);
        return medicineType == 1 ? StrUtil.format(CHINESE_STOCK_NOT_ENOUGH, skuNames) : StrUtil.format(WESTERN_STOCK_NOT_ENOUGH, skuNames);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMedicationRequireApplySubStatus(Long requireId, Integer applySubStatus, String parentInstanceSn) {
        Ensure.that(requireId).isNotNull().orThrowParameterException("id不得为空");
        Ensure.that(applySubStatus).isNotNull().orThrowParameterException("操作类型不得为空");
        MedicationRequire medicationRequire = medicationRequireDao.get(requireId);
        if (medicationRequire == null) {
            medicationRequire = new MedicationRequire();
            medicationRequire.setId(requireId);
        }
        medicationRequire.setApplySubStatus(applySubStatus);
        medicationRequire.setChangedAt(new Date());
        if (StringUtils.isNotBlank(parentInstanceSn)) {
            medicationRequire.setNewParentInstanceSn(parentInstanceSn);
        }
        medicationRequireDao.update(medicationRequire);
    }

    private void chineseRecomParam(MedicationRequire againRequire, ChineseMedicinePrescriptionAddVO chineseVO, ImportHistoryPreInfoVO importHistoryPreInfoVO, List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {
        /*========患者信息========*/
        chineseVO.setPatientId(againRequire.getPatientId());
        chineseVO.setPatientName(importHistoryPreInfoVO.getPatientName());
        chineseVO.setPatientGender(importHistoryPreInfoVO.getPatientGender());
        chineseVO.setPatientAge(importHistoryPreInfoVO.getPatientAge());
        chineseVO.setPatientAgeUnit(importHistoryPreInfoVO.getPatientAgeUnit());
        /*========其他参数========*/
        chineseVO.setMainComplaint(importHistoryPreInfoVO.getMainComplaint());
        chineseVO.setAdvice(importHistoryPreInfoVO.getAdvice());
        chineseVO.setTaboo(importHistoryPreInfoVO.getTaboo().stream().findFirst().orElse(""));
        chineseVO.setPharmacyRemark(importHistoryPreInfoVO.getRemark());
        chineseVO.setRemark(importHistoryPreInfoVO.getRemark());
        chineseVO.setDoctorId(againRequire.getDoctorId());
        chineseVO.setRecomSource(7);
        chineseVO.setIsRegister(0);
        chineseVO.setTimestamp(System.currentTimeMillis());
        chineseVO.setUseMedicineStatement("");
        chineseVO.setRequireId(againRequire.getId());
        chineseVO.setRequireParentSn(againRequire.getParentInstanceSn());
        chineseVO.setUcDoctorId(againRequire.getUcDoctorId());
        /*========诊断========*/
        List<DiagnosisVO> chineseDiagnoses = importHistoryPreInfoVO.getChineseDiagnoses();
        List<Diagnosis> chineseDiagnosis = chineseDiagnoses.stream().map(c -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(c.getId());
            diagnosis.setName(c.getName());
            diagnosis.setRemark(c.getRemark());
            return diagnosis;
        }).collect(Collectors.toList());
        chineseVO.setDiagnoses(chineseDiagnosis);
        /*=======药材==========*/
        ImportHistoryPreInfoVO.PrescriptionInfoVO prescriptionInfoVO = importHistoryPreInfoVO.getChineseMedicines().stream().findFirst().orElse(new ImportHistoryPreInfoVO.PrescriptionInfoVO());
        chineseVO.setSummation(BeanUtil.copyProperties(prescriptionInfoVO.getSummation(), Summation.class));
        chineseVO.setUsage(BeanUtil.copyProperties(prescriptionInfoVO.getChineseUsage(), Usage.class));
        List<MedicineDetail> medicineDetailList = prescriptionInfoVO.getMedicineDetails().stream().map(m -> {
            MedicineDetail medicineDetail = new MedicineDetail();
            medicineDetail.setId(m.getId());
            medicineDetail.setGramPrice(m.getGramPrice());
            medicineDetail.setName(m.getName());
            medicineDetail.setPrice(m.getPrice());
            medicineDetail.setDecoctionGram(m.getDecoctionGram());
            return medicineDetail;
        }).collect(Collectors.toList());
        chineseVO.setMedicineDetails(medicineDetailList);
        /*=========药费=========*/
        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        request.setLastParentSn(againRequire.getParentInstanceSn());
        request.setPatientId(againRequire.getPatientId());
        request.setUcDoctorId(againRequire.getUcDoctorId());
        List<TreatmentPlanPriceRequest.RpMedicationInfo> rpMedicationInfos = medicineDetailList.stream().map(m -> {
            TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = new TreatmentPlanPriceRequest.RpMedicationInfo();
            rpMedicationInfo.setRpSkuId(m.getId());
            rpMedicationInfo.setRpType(ProductTypeEnum.CHINESE.getCode());
            rpMedicationInfo.setRpNum(NumberUtil.mul(m.getDecoctionMilliGram(), chineseVO.getUsage().getPostsNum()));
            return rpMedicationInfo;
        }).collect(Collectors.toList());
        request.setMedicationInfos(rpMedicationInfos);
        TreatmentPlanPriceResponse treatmentPlanPriceResponse = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        chineseVO.setDrugFee(treatmentPlanPriceResponse.getDrugFee());
        chineseVO.setFinalServicePackageCode(treatmentPlanPriceResponse.getServicePackageCode());
        chineseVO.setFinalServicePackageFee(treatmentPlanPriceResponse.getCourseDiseaseServiceFee());
        /*============复诊预约参数============*/
        setChineseRevisitInfo(chineseVO, prescriptionInstanceRelations);
        /*=========设置诊疗费逻辑=========*/
        RecommendCureParamVO treatmentFeeInfo = new RecommendCureParamVO();
        TreatmentServiceFeeSettingLogResponse treatmentServiceFeeSettingLogResponse = getTreatmentFeeInfo(againRequire.getUcDoctorId(), againRequire.getUcPatientId(), prescriptionInstanceRelations, 2);
        if (treatmentServiceFeeSettingLogResponse != null) {
            treatmentFeeInfo.setPayAmountYuan(treatmentServiceFeeSettingLogResponse.getPayAmountYuan());
        }
        chineseVO.setRecommendCureParamVO(treatmentFeeInfo);
    }

    private void setChineseRevisitInfo(ChineseMedicinePrescriptionAddVO chineseVO, List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {
        prescriptionInstanceRelations.stream().findFirst().ifPresent(p -> {
            MedicationRecom medicationRecom = medicationRecomService.getBySerialNumber(p.getInstanceSn());
            if (Objects.nonNull(medicationRecom) && medicationRecom.getNotNeedReserve() == 0) {
                //获取最大用药周期天数
                int maxDrugCycle = getChineseMaxDrugCycle(chineseVO);
                if (maxDrugCycle <= 0) {
                    return;
                }
                RevisitRemindInfoBO revisitRemindInfoBO = new RevisitRemindInfoBO();
                revisitRemindInfoBO.setRevisitType(1);
                revisitRemindInfoBO.setReserveDateDetail(1);
                revisitRemindInfoBO.setReserveDate(DateUtils.addDays(new Date(), maxDrugCycle));
                revisitRemindInfoBO.setNotNeedReserve(false);
                revisitRemindInfoBO.setModifyReserveDateFlag(0);
                chineseVO.setRevisitRemindInfo(revisitRemindInfoBO);
            }
        });
    }

    private int getChineseMaxDrugCycle(ChineseMedicinePrescriptionAddVO chineseVO) {
        int maxDrugCycle = 0;
        if (Objects.nonNull(chineseVO) && Objects.nonNull(chineseVO.getUsage()) && Objects.nonNull(chineseVO.getUsage().getPostsNum())) {
            Integer postsNum = chineseVO.getUsage().getPostsNum();
            //物流时间
            maxDrugCycle = postsNum + 2;
        }
        return maxDrugCycle;
    }

    private Set<String> checkStockIsOk(ChineseMedicinePrescriptionAddVO addVO) {
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = Lists.newArrayListWithCapacity(addVO.getMedicineDetails().size());
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            BigDecimal mgGram = BigDecimalUtil.g2mgAsBigDecimal(medicineDetail.getDecoctionGram());
            // 转换为毫克后，乘以贴数，得到最终需要的克数值
            BigDecimal sumGram = mgGram.multiply(new BigDecimal(addVO.getUsage().getPostsNum()));
            chineseMedicineSaveVOList.add(new ChineseMedicineSaveVO(medicineDetail.getId(), sumGram));
        });
        Set<Long> noStockMedicineIdList = chineseMedicinePrescriptionService.checkStockIsOk(chineseMedicineSaveVOList, addVO.getUcDoctorId());
        // 循环判断并获取药材名称
        Set<String> noStockMedicineNameList = Sets.newHashSetWithExpectedSize(noStockMedicineIdList.size());
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            if (!noStockMedicineIdList.contains(medicineDetail.getId())) {
                return;
            }
            noStockMedicineNameList.add(medicineDetail.getName());
        });
        return noStockMedicineNameList;
    }


    private Set<ChineseSkuInfoExtendVO> checkStockIsOkV2(ChineseMedicinePrescriptionAddVO addVO) {
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = Lists.newArrayListWithCapacity(addVO.getMedicineDetails().size());
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            BigDecimal mgGram = BigDecimalUtil.g2mgAsBigDecimal(medicineDetail.getDecoctionGram());
            // 转换为毫克后，乘以贴数，得到最终需要的克数值
            BigDecimal sumGram = mgGram.multiply(new BigDecimal(addVO.getUsage().getPostsNum()));
            chineseMedicineSaveVOList.add(new ChineseMedicineSaveVO(medicineDetail.getId(), sumGram));
        });
        return chineseMedicinePrescriptionService.checkStockIsOkV2(chineseMedicineSaveVOList, addVO.getUcDoctorId());
    }

    private Set<ChineseSkuInfoExtendVO> checkStockIsOkV3(List<RequireMedicineStockDTO> result) {
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = Lists.newArrayListWithCapacity(result.size());
        result.forEach(m -> {
            ChineseMedicineSaveVO chineseMedicineSaveVO = new ChineseMedicineSaveVO(m.getSkuId(), m.getQuantity());
            chineseMedicineSaveVOList.add(chineseMedicineSaveVO);
        });
        Long doctorId = result.stream().findFirst().orElse(new RequireMedicineStockDTO()).getDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        Long ucDoctorId = doctorVO.getUcUserId();
        return chineseMedicinePrescriptionService.checkStockIsOkV2(chineseMedicineSaveVOList, ucDoctorId);
    }

    private boolean isSingleChineseMedication(List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {
        return prescriptionInstanceRelations.stream().anyMatch(prescriptionInstanceRelation ->
                PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType() ) &&
                        prescriptionInstanceRelation.getInstanceBusinessType() == 0);
    }

    private void recomParam(MedicationRequire againRequire,
                            RecomParamVO vo,
                            ImportHistoryPreInfoVO importHistoryPreInfoVO,
                            List<PrescriptionInstanceRelation> prescriptionInstanceRelations,
                            Boolean isSingleHealth) {
        /*=========患者信息=========*/
        setPatientInfo(againRequire, vo, importHistoryPreInfoVO);
        /*=========其他参数=========*/
        vo.setParentInstanceSn(againRequire.getParentInstanceSn());
        vo.setRecomSource(7);
        vo.setIsRegister(0);
        vo.setTimestamp(System.currentTimeMillis());
        vo.setRequireId(againRequire.getId());
        vo.setType(2);
        vo.setCollectStatus(1);
        vo.setDoctorId(againRequire.getDoctorId());
        vo.setUcDoctorId(againRequire.getUcDoctorId());
        vo.setRemark(importHistoryPreInfoVO.getRemark());
        vo.setAdvice(importHistoryPreInfoVO.getAdvice());
        vo.setTaboo(importHistoryPreInfoVO.getTaboo().stream().findFirst().orElse(""));
        /*==========诊断参数=========*/
        setDiagnosisInfo(prescriptionInstanceRelations, vo, importHistoryPreInfoVO);
        /*==========药品和费用参数=========*/
        setMedicineInfoAndFeeInfo(vo, importHistoryPreInfoVO);
        /*==========设置推荐方参数=========*/
        setRecommendInfo(againRequire, vo);
        /*=========设置复诊预约参数=========*/
        setRevisitInfo(vo, isSingleHealth, prescriptionInstanceRelations);
        /*=========设置诊疗费逻辑=========*/
        RecommendCureParamVO treatmentFeeInfo = new RecommendCureParamVO();
        TreatmentServiceFeeSettingLogResponse treatmentServiceFeeSettingLogResponse = getTreatmentFeeInfo(againRequire.getUcDoctorId(), againRequire.getUcPatientId(), prescriptionInstanceRelations, 2);
        treatmentFeeInfo.setPayAmountYuan(treatmentServiceFeeSettingLogResponse.getPayAmountYuan());
        vo.setRecommendCureParamVO(treatmentFeeInfo);
        /*=========设置问诊id=========*/
        // 处理就诊人
        if (againRequire.getPatientProfileId() == null || againRequire.getPatientProfileId() <= 0) {
            Long patientProfileId = recomUtil.getPatientProfileId(againRequire.getUcDoctorId(), againRequire.getPatientId(), againRequire.getUcPatientId());
            againRequire.setPatientProfileId(patientProfileId);
        }
        Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(againRequire.getUcDoctorId(), againRequire.getUcPatientId(), ConsultSourceEnum.PATIENT_APPLY_PRESCRIPTION.getValue(), againRequire.getPatientProfileId());
        vo.setConsultId(consultIdForXuFang);
    }

    private TreatmentServiceFeeSettingLogResponse getTreatmentFeeInfo(Long ucDoctorId, Long ucPatientId, List<PrescriptionInstanceRelation> prescriptionInstanceRelations, Integer scene) {
        //优先顺序：当前是存在进行中的付费问诊（诊疗费为0） -> 上次治疗方案诊疗费 -> 医生指定患者诊疗费 -> 默认诊疗费
        log.info("getTreatmentFeeInfo ucDoctorId:{},ucPatientId:{},scene:{},prescriptionInstanceRelations:{}", ucDoctorId, ucPatientId, scene, prescriptionInstanceRelations);
        Set<Long> useRequireFeeConfigDoctorIds = emrFeignPlus.getUseRequireFeeConfigDoctorIds();
        if (!useRequireFeeConfigDoctorIds.contains(ucDoctorId)) {
            // 不在配置中的医生：处理scene=0（新问诊）或scene=1（续方） 或scene=2（自动续方）
            if (scene == 0) {
                return handleSceneZero(ucPatientId, ucDoctorId);
            } else {
                return handleSceneOne(ucPatientId, ucDoctorId, prescriptionInstanceRelations, scene);
            }
        } else {
            // 在配置中的医生：统一处理优先级
            return handleConfiguredDoctor(ucPatientId, ucDoctorId, prescriptionInstanceRelations, scene);
        }
    }

    // 处理scene=0（新问诊）逻辑
    private TreatmentServiceFeeSettingLogResponse handleSceneZero(Long ucPatientId, Long ucDoctorId) {
        TreatmentServiceFeeSettingLogResponse currentFee = getCurrentConsultationFee(ucPatientId, ucDoctorId);
        if (currentFee != null) {
            return currentFee;
        }
        TreatmentServiceFeeSettingLogResponse response = new TreatmentServiceFeeSettingLogResponse();
        response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
        return response;
    }

    // 处理scene=1and2（续方）逻辑
    private TreatmentServiceFeeSettingLogResponse handleSceneOne(Long ucPatientId, Long ucDoctorId, List<PrescriptionInstanceRelation> relations, Integer scene) {
        TreatmentServiceFeeSettingLogResponse feeResponse = new TreatmentServiceFeeSettingLogResponse();
        if (handlePaidConsultation(ucPatientId, ucDoctorId, feeResponse, scene)) {
            // 存在付费问诊，费用设为0
            return feeResponse;
        }
        if (getLastTreatmentFee(relations, feeResponse)) {
            // 使用上次治疗方案费用
            return feeResponse;
        }
        // 未找到则设置费用为0
        feeResponse.setPayAmount(0L);
        feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET);
        feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(0L));
        return feeResponse;
    }

    // 处理在配置中的医生逻辑
    private TreatmentServiceFeeSettingLogResponse handleConfiguredDoctor(Long ucPatientId, Long ucDoctorId, List<PrescriptionInstanceRelation> relations, Integer scene) {
        TreatmentServiceFeeSettingLogResponse feeResponse = new TreatmentServiceFeeSettingLogResponse();
        if (handlePaidConsultation(ucPatientId, ucDoctorId, feeResponse, scene)) {
            // 存在付费问诊，费用设为0
            return feeResponse;
        }
        if ((scene == 1 || scene == 2) && getLastTreatmentFee(relations, feeResponse)) {
            // 续方时使用上次治疗方案费用
            return feeResponse;
        }
//        if (getDoctorFeeSetting(ucDoctorId, ucPatientId, feeResponse)) {
//            // 使用医生设置问诊费
//            return feeResponse;
//        }
        if (getPatientOrDefaultFee(ucDoctorId, ucPatientId, feeResponse)) {
            // 使用指定患者或默认诊疗费
            return feeResponse;
        }
        // 都未找到，设置未设置
        feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
        feeResponse.setPayAmount(0L);
        feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(0L));
        return feeResponse;
    }

    // 检查并处理付费问诊：如果存在已付费问诊，设置费用为0
    private boolean handlePaidConsultation(Long ucPatientId, Long ucDoctorId, TreatmentServiceFeeSettingLogResponse feeResponse, Integer scene) {
        CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorIdV2(ucPatientId, ucDoctorId, 1);
        if (cureConsultVO != null && cureConsultVO.getConsultId() != null) {
            if (Objects.nonNull(cureConsultVO.getPriceV2()) && cureConsultVO.getPriceV2() > 0) {
                if (scene == 0) {
                    //普通场景存在付费问诊就设置问诊费
                    feeResponse.setPayAmount(Long.valueOf(cureConsultVO.getPriceV2()));
                    feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(Long.valueOf(cureConsultVO.getPriceV2())));
                } else if (scene == 1){
                    //续方场景存在付费问诊就设置问诊费
                    feeResponse.setPayAmount(Long.valueOf(cureConsultVO.getPriceV2()));
                    feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(Long.valueOf(cureConsultVO.getPriceV2())));
                } else if (scene == 2){
                    //自动续方场景存在付费问诊就把诊疗费设置为0
                    feeResponse.setPayAmount(0L);
                    feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(0L));
                }
                feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_PAY);
                return true;
            }
        }
        return false;
    }

    // 查询上次治疗方案费用：如果找到费用>0，设置并返回true
    private boolean getLastTreatmentFee(List<PrescriptionInstanceRelation> relations, TreatmentServiceFeeSettingLogResponse feeResponse) {
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setRecommendSnList(relations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
        List<TreatmentServiceFeeSettingLogResponse> feeList = cureFeignPlus.queryTreatmentServiceFeeSettingLogs(request);
        if (CollUtil.isNotEmpty(feeList) && feeList.get(0).getPayAmount() > 0L) {
            feeResponse.setPayAmount(feeList.get(0).getPayAmount());
            feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET);
            feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(feeList.get(0).getPayAmount()));
            return true;
        }
        return false;
    }

    // 查询当前问诊费用：返回费用响应或null（不存在）
    private TreatmentServiceFeeSettingLogResponse getCurrentConsultationFee(Long ucPatientId, Long ucDoctorId) {
        TreatmentServiceFeeSettingLogResponse response = new TreatmentServiceFeeSettingLogResponse();
        CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorIdV2(ucPatientId, ucDoctorId, 1);
        if (cureConsultVO != null && cureConsultVO.getConsultId() != null && Objects.nonNull(cureConsultVO.getPriceV2())) {
            if (cureConsultVO.getPriceV2() > 0) {
                response.setPayAmount(Long.valueOf(cureConsultVO.getPriceV2()));
                response.setPayAmountYuan(BigDecimalUtil.F2Y(Long.valueOf(cureConsultVO.getPriceV2())));
                response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_PAY);
            } else {
                response.setPayAmount(0L);
                response.setPayAmountYuan(BigDecimalUtil.F2Y(0L));
                response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
            }
            return response;
        }
        response.setPayAmount(0L);
        response.setPayAmountYuan(BigDecimalUtil.F2Y(0L));
        response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
        return response;
    }

    // 查询医生设置问诊费：如果找到费用>0，设置并返回true
    private boolean getDoctorFeeSetting(Long ucDoctorId, Long ucPatientId, TreatmentServiceFeeSettingLogResponse feeResponse) {
        CureChargeFeeRequest request = new CureChargeFeeRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientIds(Sets.newHashSet(ucPatientId));
        Map<Long, Integer> feeMap = cureFeignPlus.getDoctorFeeOrDefaultListByUcId(request);
        Integer fee = feeMap.get(ucPatientId);
        if (fee != null && fee > 0) {
            feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET);
            feeResponse.setPayAmount(Long.valueOf(fee));
            feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(Long.valueOf(fee)));
            return true;
        }
        return false;
    }

    // 查询指定患者或默认诊疗费：如果找到费用>0，设置并返回true
    private boolean getPatientOrDefaultFee(Long ucDoctorId, Long ucPatientId, TreatmentServiceFeeSettingLogResponse feeResponse) {
        DoctorConsultationFeeConfigVo feeConfig = cureFeignPlus.getFeeConfig(ucDoctorId, ucPatientId);
        if (feeConfig != null) {
            if (feeConfig.getPatientConsultationFee() != null && feeConfig.getPatientConsultationFee() > 0) {
                feeResponse.setPayAmount(feeConfig.getPatientConsultationFee());
                feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET);
                feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(feeConfig.getPatientConsultationFee()));
                return true;
            } else if (feeConfig.getDefaultConsultationFee() != null && feeConfig.getDefaultConsultationFee() > 0) {
                feeResponse.setPayAmount(feeConfig.getDefaultConsultationFee());
                feeResponse.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET);
                feeResponse.setPayAmountYuan(BigDecimalUtil.F2Y(feeConfig.getDefaultConsultationFee()));
                return true;
            }
        }
        return false;
    }

    private Long getSessionId(List<PrescriptionInstanceRelation> prescriptionInstanceRelations, String serialNumber) {
        if (containsOnlyHealthAid(prescriptionInstanceRelations)) {
            DrHealthPrescription healthRecom = healthPrescriptionDao.getHealthRecomBySerialNumber(serialNumber);
            if (healthRecom != null) {
                return healthRecom.getSessionId();
            }
        } else {
            MedicationRecom medicationRecom = medicationRecomService.getBySerialNumber(serialNumber);
            if (medicationRecom != null) {
                return medicationRecom.getSessionId();
            }
        }
        return null;
    }

    private void setRevisitInfo(RecomParamVO vo, Boolean isSingleHealth, List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {
        if (isSingleHealth) {
            //健康用品不设置复诊预约信息
            return;
        }
        prescriptionInstanceRelations.stream().findFirst().ifPresent(prescriptionInstanceRelation -> {
            MedicationRecom medicationRecom = medicationRecomService.getBySerialNumber(prescriptionInstanceRelation.getInstanceSn());
            //上一次处方是否需要复诊
            if (Objects.nonNull(medicationRecom) && Objects.nonNull(medicationRecom.getNotNeedReserve()) && medicationRecom.getNotNeedReserve() == 0) {
                //获取最大用药周期天数
                int maxDrugCycle = getMaxDrugCycle(vo);
                if (maxDrugCycle <= 0) {
                    return;
                }
                //物流时间
                maxDrugCycle = maxDrugCycle + 2;
                RevisitRemindInfoBO revisitRemindInfoBO = new RevisitRemindInfoBO();
                revisitRemindInfoBO.setRevisitType(1);
                revisitRemindInfoBO.setReserveDateDetail(1);
                revisitRemindInfoBO.setReserveDate(DateUtils.addDays(new Date(), maxDrugCycle));
                revisitRemindInfoBO.setNotNeedReserve(false);
                revisitRemindInfoBO.setModifyReserveDateFlag(0);
                vo.setRevisitRemindInfo(revisitRemindInfoBO);
            }
        });
    }

    private Integer getMaxDrugCycle(RecomParamVO vo) {
        //用药周期单位转时间 小时需要除24转天  周需要*7  月需要*30
        BigDecimal maxDays = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(vo.getWesternMedicines())){
            for (RecomItemParamVO westernMedicine : vo.getWesternMedicines()) {
                if (westernMedicine.getDrugCycle() != null && westernMedicine.getDrugCycleUnit() != null){
                    BigDecimal itemDays = convertDrugCycleToDays(BigDecimal.valueOf(westernMedicine.getDrugCycle()), westernMedicine.getDrugCycleUnit());
                    if (itemDays.compareTo(maxDays) > 0) {
                        maxDays = itemDays;
                    }
                }
            }
        }
        if (CollUtil.isNotEmpty(vo.getAgreementPres())){
            for (UnionPrescriptionInfoDTO agreementPrescription : vo.getAgreementPres()) {
                if (Objects.nonNull(agreementPrescription.getUsage()) && agreementPrescription.getUsage().getCycle() != null && agreementPrescription.getUsage().getCycleUnit() != null) {
                    BigDecimal itemDays = convertDrugCycleToDays(BigDecimal.valueOf(agreementPrescription.getUsage().getCycle()), agreementPrescription.getUsage().getCycleUnit());
                    if (itemDays.compareTo(maxDays) > 0) {
                        maxDays = itemDays;
                    }
                }
            }
        }
        return maxDays.intValue();
    }
    private BigDecimal convertDrugCycleToDays(BigDecimal drugCycle, String unit) {
        if (drugCycle == null || unit == null) {
            return BigDecimal.ZERO;
        }

        switch (unit) {
            case "小时":
                if (drugCycle.compareTo(BigDecimal.ONE) < 0) {
                    return BigDecimal.ONE;
                }
                BigDecimal fractionalDays = drugCycle.divide(BigDecimal.valueOf(24), 10, RoundingMode.HALF_UP);
                // 向上取整
                return fractionalDays.setScale(0, RoundingMode.UP);
            case "天":
                // 天不变
                return drugCycle;
            case "周":
                // 周转天：乘以7
                return drugCycle.multiply(BigDecimal.valueOf(7));
            case "月":
                // 月转天：乘以30
                return drugCycle.multiply(BigDecimal.valueOf(30));
            default:
                // 未知单位，返回0
                log.warn("未知的用药周期单位: {}", unit);
                return BigDecimal.ZERO;
        }
    }


    private void setRecommendInfo(MedicationRequire againRequire, RecomParamVO vo) {
        if (StrUtil.isNotBlank(againRequire.getParentInstanceSn())){
            LambdaQueryWrapper<PrescriptionRecommendationRelation> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PrescriptionRecommendationRelation::getParentSn, againRequire.getParentInstanceSn())
                    .eq(PrescriptionRecommendationRelation::getDelFlag, DelFlagEnum.NO.getValue());
            List<PrescriptionRecommendationRelation> prescriptionRecommendationRelations = prescriptionRecommendationRelationMapper.selectList(queryWrapper);
            List<String> recommendationSns = prescriptionRecommendationRelations.stream().map(PrescriptionRecommendationRelation::getRecommendationSn).collect(Collectors.toList());
            vo.setRecomTemplateSnList(recommendationSns);
        }
    }

    private void setMedicineInfoAndFeeInfo(RecomParamVO vo, ImportHistoryPreInfoVO importHistoryPreInfoVO) {
        //sku来源
        List<ImportHistoryPreInfoVO.SkuSource> skuSourceList = importHistoryPreInfoVO.getSkuSourceList();
        Map<String, List<ImportHistoryPreInfoVO.SkuSource>> skuSourceMap = skuSourceList.stream().collect(Collectors.groupingBy(ImportHistoryPreInfoVO.SkuSource::getSkuCode));
        //中西药
        List<ImportHistoryPreInfoVO.SkuInfoVO> westernMedicines = importHistoryPreInfoVO.getWesternMedicines();
        //协定方
        List<ImportHistoryPreInfoVO.PrescriptionInfoVO> agreementPres = importHistoryPreInfoVO.getAgreementPres();
        //健康用品
        List<ImportHistoryPreInfoVO.SkuInfoVO> healthProducts = importHistoryPreInfoVO.getHealthProducts();
        //推荐处方
        List<ImportHistoryPreInfoVO.PrescriptionInfoVO> recommendPres = importHistoryPreInfoVO.getRecommendPres();

        //获取价格参数
        RpMatchRecommendRequest rpMatchRecommendRequest = new RpMatchRecommendRequest();
        rpMatchRecommendRequest.setPatientId(vo.getPatientId());
        rpMatchRecommendRequest.setUcDoctorId(vo.getUcDoctorId());
        rpMatchRecommendRequest.setNewIncomeMode(Boolean.TRUE);
        List<RpMedicationInfoReq> rpMedicationInfos = new ArrayList<>();
        //西药
        List<RpMedicationInfoReq> westernRps = westernMedicines.stream().map(w -> {
            //区分套餐和单药品
            RpMedicationInfoReq req = new RpMedicationInfoReq();
            req.setRpType(StrUtil.isBlank(w.getPackageCode()) ? RpMatchTypeEnum.SINGLE_DRUG.getType() : RpMatchTypeEnum.PACKAGE.getType());
            req.setRpNum(StrUtil.isBlank(w.getPackageCode()) ? w.getQuantity().intValue() : 1);
            req.setRpCode(StrUtil.isBlank(w.getPackageCode()) ? w.getSkuCode() : w.getPackageCode());
            req.setRpState(StrUtil.isBlank(w.getPackageCode()) ? null : 1);
            List<ImportHistoryPreInfoVO.SkuSource> skuSources = skuSourceMap.get(w.getSkuCode());
            req.setSkuSourceList(BeanUtil.copyToList(skuSources, RpMedicationInfoReq.SkuSource.class));
            if (RpMatchTypeEnum.PACKAGE.getType().equals(req.getRpType())) {
                List<RpMedicationInfoReq.IncludingSku> includingSkus = new ArrayList<>();
                RpMedicationInfoReq.IncludingSku includingSku = new RpMedicationInfoReq.IncludingSku();
                includingSku.setSkuId(w.getSkuId());
                includingSku.setSkuCode(w.getSkuCode());
                includingSku.setSkuName(w.getSkuName());
                includingSku.setSkuNum(w.getQuantity().intValue());
                includingSkus.add(includingSku);
                req.setIncludingSkuList(includingSkus);
            }
            return req;
        }).collect(Collectors.toList());
        //协定方
        List<RpMedicationInfoReq> agreementRps = agreementPres.stream().map(a -> {
            RpMedicationInfoReq req = new RpMedicationInfoReq();
            req.setRpType(RpMatchTypeEnum.XD_PRESCRIPTION.getType());
            req.setRpNum(a.getNum());
            req.setRpCode(a.getPrescriptionSn());
            return req;
        }).collect(Collectors.toList());
        //健康用品
        List<RpMedicationInfoReq> healthProductRps = healthProducts.stream().map(h -> {
            RpMedicationInfoReq req = new RpMedicationInfoReq();
            req.setRpType(StrUtil.isEmpty(h.getPackageCode()) ? RpMatchTypeEnum.HEALTH_PRODUCTS.getType() : RpMatchTypeEnum.PACKAGE.getType());
            req.setRpNum(StrUtil.isEmpty(h.getPackageCode()) ? h.getQuantity().intValue() : 1);
            req.setRpSkuId(h.getSkuId());
            req.setRpCode(StrUtil.isEmpty(h.getPackageCode()) ? h.getSkuCode() : h.getPackageCode());
            List<ImportHistoryPreInfoVO.SkuSource> skuSources = skuSourceMap.get(h.getSkuCode());
            req.setSkuSourceList(BeanUtil.copyToList(skuSources, RpMedicationInfoReq.SkuSource.class));
            if (RpMatchTypeEnum.PACKAGE.getType().equals(req.getRpType())) {
                List<RpMedicationInfoReq.IncludingSku> includingSkus = new ArrayList<>();
                RpMedicationInfoReq.IncludingSku includingSku = new RpMedicationInfoReq.IncludingSku();
                includingSku.setSkuId(h.getSkuId());
                includingSku.setSkuCode(h.getSkuCode());
                includingSku.setSkuName(h.getSkuName());
                includingSku.setSkuNum(h.getQuantity().intValue());
                includingSkus.add(includingSku);
                req.setIncludingSkuList(includingSkus);
            }
            return req;
        }).collect(Collectors.toList());
        //推荐处方
        List<RpMedicationInfoReq> recommendRps = recommendPres.stream().map(r -> {
            RpMedicationInfoReq req = new RpMedicationInfoReq();
            req.setRpType(RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType());
            req.setRpNum(r.getNum());
            req.setRpCode(r.getPrescriptionSn());
            return req;
        }).collect(Collectors.toList());
        rpMedicationInfos.addAll(westernRps);
        rpMedicationInfos.addAll(agreementRps);
        rpMedicationInfos.addAll(healthProductRps);
        rpMedicationInfos.addAll(recommendRps);
        rpMatchRecommendRequest.setRpMedicationInfos(rpMedicationInfos);
        RpMatchResultResponse rpMatchResultResponse = prescriptionService.drugMatchRecommend(rpMatchRecommendRequest);
        List<RpMatchResultResponse.RpMedicationInfo> medicationInfos = rpMatchResultResponse.getRpMedicationInfos();
        Map<String, RpMatchResultResponse.RpMedicationInfo> rpMedicationInfoMap = medicationInfos.stream().collect(toMap(RpMatchResultResponse.RpMedicationInfo::getRpCode, e -> e, (k1, k2) -> k1));

        //组装开方参数
        //中西药
        List<RecomItemParamVO> westernMedicinesDTO = westernMedicines.stream().map(s -> {
            RecomItemParamVO recomItemParamVO = new RecomItemParamVO();
            recomItemParamVO.setProductId(s.getSkuId());
            recomItemParamVO.setProductName(s.getSkuName());
            recomItemParamVO.setQuantity(Objects.nonNull(s.getQuantity()) ? s.getQuantity().intValue() : 0);
            recomItemParamVO.setSkuId(s.getSkuId());
            recomItemParamVO.setPackageCode(s.getPackageCode());
            //需要获取最新药品价格
            RpMatchResultResponse.RpMedicationInfo rpMedicationInfo = rpMedicationInfoMap.get(StrUtil.isBlank(s.getPackageCode()) ? s.getSkuCode() : s.getPackageCode());
            if (Objects.nonNull(rpMedicationInfo) && CollUtil.isNotEmpty(rpMedicationInfo.getIncludingSkuList())) {
                BigDecimal skuPrice = rpMedicationInfo.getIncludingSkuList().get(0).getSkuPrice();
                recomItemParamVO.setSalePrice(Objects.nonNull(skuPrice) ? skuPrice.toString() : "0");
            }
            recomItemParamVO.setUsage(Objects.nonNull(s.getUsage()) ? s.getUsage().getUsages() : "");
            recomItemParamVO.setBackup(Objects.nonNull(s.getUsage()) ? s.getUsage().getBackup() : "");
            recomItemParamVO.setDosageCount(Objects.nonNull(s.getUsage()) ? s.getUsage().getDosageCount() : "");
            recomItemParamVO.setDosageCycle(Objects.nonNull(s.getUsage()) ? s.getUsage().getDosageCycle() : 0d);
            recomItemParamVO.setDosageCycleUnit(Objects.nonNull(s.getUsage()) ? s.getUsage().getDosageCycleUnit() : "");
            recomItemParamVO.setUsageFullName(Objects.nonNull(s.getUsage()) ? s.getUsage().getUsageFullName() : "");
            recomItemParamVO.setDrugCycle(Objects.nonNull(s.getUsage()) ? s.getUsage().getDrugCycle() : 0d);
            recomItemParamVO.setDrugCycleUnit(Objects.nonNull(s.getUsage()) ? s.getUsage().getDrugCycleUnit() : "");
            recomItemParamVO.setEachDosageCount(Objects.nonNull(s.getUsage()) ? s.getUsage().getEachDosageCount() : "");
            recomItemParamVO.setEachDoseUnit(Objects.nonNull(s.getUsage()) ? s.getUsage().getEachDoseUnit() : "");
            recomItemParamVO.setUsageMethod(Objects.nonNull(s.getUsage()) ? s.getUsage().getUsageMethod() : "");
            recomItemParamVO.setUsageTime(Objects.nonNull(s.getUsage()) ? s.getUsage().getUsageTime() : "");
            recomItemParamVO.setContainUsageDetail(Boolean.TRUE);

            return recomItemParamVO;
        }).collect(Collectors.toList());
        //协定方
        List<UnionPrescriptionInfoDTO> agreementPresDTO = agreementPres.stream().map(a->{
            UnionPrescriptionInfoDTO unionPrescriptionInfoDTO = new UnionPrescriptionInfoDTO();
            unionPrescriptionInfoDTO.setPrescriptionSn(a.getPrescriptionSn());
            unionPrescriptionInfoDTO.setNum(a.getNum());
            Usage usage = BeanUtil.copyProperties(a.getChineseUsage(), Usage.class);
            unionPrescriptionInfoDTO.setUsage(usage);
            unionPrescriptionInfoDTO.setTaboo(a.getTaboo().stream().findFirst().orElse(""));
            unionPrescriptionInfoDTO.setAdvice(a.getAdvice());
            return unionPrescriptionInfoDTO;
        }).collect(Collectors.toList());
        //健康用品
        List<SkuInfo> healthMedicinesDTO = healthProducts.stream().map(h -> {
            SkuInfo skuInfo = new SkuInfo();
            skuInfo.setSkuId(h.getSkuId());
            skuInfo.setProductId(h.getSkuId());
            skuInfo.setSkuName(h.getSkuName());
            //需要获取最新药品价格
            RpMatchResultResponse.RpMedicationInfo rpMedicationInfo = rpMedicationInfoMap.get(StrUtil.isBlank(h.getPackageCode()) ? h.getSkuCode() : h.getPackageCode());
            if (Objects.nonNull(rpMedicationInfo) && CollUtil.isNotEmpty(rpMedicationInfo.getIncludingSkuList())) {
                BigDecimal skuPrice = rpMedicationInfo.getIncludingSkuList().get(0).getSkuPrice();
                skuInfo.setSalePrice(Objects.nonNull(skuPrice) ? skuPrice.intValue() : 0);
            }
            skuInfo.setQuantity(h.getQuantity().intValue());
            skuInfo.setSkuName(h.getSkuName());
            skuInfo.setStoreId(h.getStoreId());
            skuInfo.setPackageCode(h.getPackageCode());
            return skuInfo;
        }).collect(Collectors.toList());
        //推荐处方
        List<UnionPrescriptionInfoDTO> recommendPresDTO = recommendPres.stream().map(r -> {
            UnionPrescriptionInfoDTO unionPrescriptionInfoDTO = new UnionPrescriptionInfoDTO();
            unionPrescriptionInfoDTO.setPrescriptionSn(r.getPrescriptionSn());
            unionPrescriptionInfoDTO.setNum(r.getNum());
            List<ImportHistoryPreInfoVO.SkuInfoVO> skuInfos = r.getSkuInfos();
            List<RecomItemParamVO> item = skuInfos.stream().map(s -> {
                RecomItemParamVO ripv = new RecomItemParamVO();
                ripv.setBackup("");
                ripv.setCommonName("");
                ripv.setProductId(s.getSkuId());
                ripv.setProductName(s.getSkuName());
                ripv.setQuantity(s.getQuantity().intValue());
                ripv.setSkuId(s.getSkuId());
                ripv.setSalePrice("0");
                ImportHistoryPreInfoVO.UsageVO usage = s.getUsage();
                ripv.setUsage(usage.getUsages());
                ripv.setDosageCount(usage.getDosageCount());
                ripv.setDosageCycle(usage.getDosageCycle());
                ripv.setDosageCycleUnit(usage.getDosageCycleUnit());
                ripv.setUsageFullName(usage.getUsageFullName());
                ripv.setDrugCycle(usage.getDrugCycle());
                ripv.setDrugCycleUnit(usage.getDrugCycleUnit());
                ripv.setEachDosageCount(usage.getEachDosageCount());
                ripv.setEachDoseUnit(usage.getEachDoseUnit());
                ripv.setQuantityUnit(usage.getQuantityUnit());
                ripv.setUsageMethod(usage.getUsageMethod());
                ripv.setUsageTime(usage.getUsageTime());
                ripv.setContainUsageDetail(false);
                return ripv;
            }).collect(toList());
            unionPrescriptionInfoDTO.setItems(item);
            return unionPrescriptionInfoDTO;
        }).collect(toList());
        vo.setWesternMedicines(westernMedicinesDTO);
        vo.setAgreementPres(agreementPresDTO);
        vo.setHealthProducts(healthMedicinesDTO);
        vo.setRecommendPres(recommendPresDTO);
        //todo liuyi item参数拼接 和westernMedicines的逻辑还有疑问需要处理
        List<RecomItemParamVO> itemDTO = voItemDeal(westernMedicinesDTO, recommendPresDTO);
        vo.setItems(itemDTO);
        /*===========药费拼接===========*/
        TreatmentPlanPriceRequest request = TreatmentPlanPriceRequest.builder()
                .ucPatientId(vo.getUcPatientId())
                .ucDoctorId(vo.getUcDoctorId())
                .medicationInfos(PrescriptionCalUtil.constructMedicationInfos(vo))
                .build();
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        vo.setDrugFee(response.getDrugFee());
        vo.setServicePackageCode(response.getServicePackageCode());
        vo.setFinalServicePackageFee(response.getCourseDiseaseServiceFee());
        vo.setPolicyPreferentialFee(response.getPolicyPreferentialFee());

    }

    private List<RecomItemParamVO> voItemDeal(List<RecomItemParamVO> westernMedicinesDTO, List<UnionPrescriptionInfoDTO> recommendPresDTO) {
        List<RecomItemParamVO> items = new ArrayList<>();
        if (CollectionUtil.isEmpty(recommendPresDTO)){
            items.addAll(westernMedicinesDTO);
        }
        List<RecomItemParamVO> recommendItems= new ArrayList<>();
        recommendPresDTO.forEach(r -> {
            List<RecomItemParamVO> recommendItemVO = r.getItems().stream().map(i -> {
                RecomItemParamVO vo = new RecomItemParamVO();
                vo.setBackup(i.getBackup());
                vo.setCommonName(i.getCommonName());
                vo.setProductId(i.getProductId());
                vo.setProductName(i.getProductName());
                vo.setQuantity(i.getQuantity());
                vo.setSkuId(i.getSkuId());
                vo.setSalePrice(i.getSalePrice());
                //合并
                vo.setUsage(i.getUsage());
                vo.setDosageCount(i.getDosageCount());
                vo.setDosageCycle(i.getDosageCycle());
                vo.setUsageFullName(i.getUsageFullName());
                //合并
                vo.setDrugCycle(i.getDrugCycle());
                vo.setDrugCycleUnit(i.getDrugCycleUnit());
                vo.setEachDosageCount(i.getEachDosageCount());
                vo.setEachDoseUnit(i.getEachDoseUnit());
                vo.setQuantityUnit(i.getQuantityUnit());
                vo.setUsageMethod(i.getUsageMethod());
                vo.setUsageTime(i.getUsageTime());
                vo.setContainUsageDetail(i.isContainUsageDetail());
                return vo;
            }).collect(toList());
            recommendItemVO.forEach(recommend -> {
                recommend.setQuantity(recommend.getQuantity() * r.getNum());
                recommend.setDrugCycle(recommend.getDrugCycle() * r.getNum());
            });
            recommendItems.addAll(recommendItemVO);
        });
        Map<Long, RecomItemParamVO> westernItemParamVOMap = westernMedicinesDTO.stream().collect(toMap(RecomItemParamVO::getProductId, e -> e, (v1, v2) -> v1));
        recommendItems.forEach(recommend -> {
            RecomItemParamVO westernItem = westernItemParamVOMap.get(recommend.getProductId());
            if (westernItem != null) {
                westernItem.setQuantity(westernItem.getQuantity() + recommend.getQuantity());
                westernItem.setDrugCycle(westernItem.getDrugCycle() + recommend.getDrugCycle());
                String usage = westernItem.getUsage();
                //查找usage中周期x天，替换x为i.getDrugCycle()
                if (StrUtil.isNotEmpty(usage) && westernItem.getDrugCycle() != null) {
                    String updatedUsage = usage.replaceAll("(?<=周期)\\d+", String.valueOf(westernItem.getDrugCycle().intValue()));
                    westernItem.setUsage(updatedUsage);
                }
                items.add(westernItem);
            } else {
                items.add(recommend);
            }
        });
        //将其他添加到items中
        westernItemParamVOMap.forEach((k, v) -> {
            if (!items.contains(v)) {
                items.add(v);
            }
        });
        return items;
    }

    private void setPatientInfo(MedicationRequire againRequire, RecomParamVO vo, ImportHistoryPreInfoVO importHistoryPreInfoVO) {
        //3.1 获取患者信息
        vo.setPatientAge(importHistoryPreInfoVO.getPatientAge());
        vo.setPatientAgeUnit(importHistoryPreInfoVO.getPatientAgeUnit());
        vo.setPatientName(importHistoryPreInfoVO.getPatientName());
        vo.setPatientGender(importHistoryPreInfoVO.getPatientGender());
        vo.setPatientId(againRequire.getPatientId());
    }

    private void setDiagnosisInfo(List<PrescriptionInstanceRelation> prescriptionInstanceRelations, RecomParamVO vo, ImportHistoryPreInfoVO importHistoryPreInfoVO) {
        //获取诊断信息
        List<DiagnosisVO> westernDiagnoses = importHistoryPreInfoVO.getWesternDiagnoses();
        List<DiagnosisVO> chineseDiagnoses = importHistoryPreInfoVO.getChineseDiagnoses();
        vo.setDiagnosis(westernDiagnoses.stream().map(DiagnosisVO::getName).collect(Collectors.toList()));
        List<DiagnosisRecomVO> diagnosisRecomInfoList = westernDiagnoses.stream().map(d -> {
            DiagnosisRecomVO diagnosisRecomVO = new DiagnosisRecomVO();
            diagnosisRecomVO.setDiagnosisId(d.getId());
            diagnosisRecomVO.setDiagnosisType(d.getDiagnosisType());
            diagnosisRecomVO.setDiagnosisName(d.getName());
            diagnosisRecomVO.setRemark(d.getRemark());
            return diagnosisRecomVO;
        }).collect(Collectors.toList());
        vo.setDiagnosisInfoList(diagnosisRecomInfoList);
        List<Diagnosis> w = westernDiagnoses.stream().map(d -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getId());
            diagnosis.setDiagnosisType(d.getDiagnosisType());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            return diagnosis;
        }).collect(Collectors.toList());
        List<Diagnosis> c = chineseDiagnoses.stream().map(d -> {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getId());
            diagnosis.setDiagnosisType(d.getDiagnosisType());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            return diagnosis;
        }).collect(Collectors.toList());
        vo.setWesternDiagnosis(w);
        vo.setChineseDiagnosis(c);
    }

    /**
     * 校验健康用品库存 返回值为true 标识库存充足且未下架和禁售 否则返回值为false
     *
     * @param details
     * @throws BusinessException
     */
    @Override
    public List<RequireMedicineStockDTO> checkProductStatus(List<MedicationRequireDetail> details, DoctorVO doctorVO, Integer agencyId, List<PrescriptionInstanceRelation> prescriptionInstanceRelations) throws BusinessException {
        if (CollUtil.isEmpty(details)) {
            return Lists.newArrayList();
        }
        List<RequireMedicineStockDTO> requireMedicineStockDTOS = new ArrayList<>();
        //协定方
        List<RequireMedicineStockDTO> agreementStock = dealQueryAgreementStock(details, doctorVO, agencyId, prescriptionInstanceRelations);
        requireMedicineStockDTOS.addAll(agreementStock);


        //西药
        List<SkuInfo> westernSkuInfos = details.stream()
                .filter(detail -> !ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(detail.getProductType()))
                .map(detail -> {
                    SkuInfo skuInfo = new SkuInfo();
                    skuInfo.setSkuId(detail.getSkuId());
                    skuInfo.setQuantity(detail.getQuantity());
                    skuInfo.setSkuCode(detail.getSkuCode());
                    return skuInfo;
                }).collect(Collectors.toList());

        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (SkuInfo skuInfo : westernSkuInfos) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(skuInfo.getSkuId())
                    .quantity(skuInfo.getQuantity())
                    .build());
        }
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(agencyId)
                .hospitalId(doctorVO.getHospitalId())
                .cityId(doctorVO.getCityId())
                .doctorId(doctorVO.getId())
                .recommendSkuInfoList(recommendSkuInfoList)
                .enableCompatibleOld(Boolean.TRUE)
                .build();
        //缺货禁售skuCodes
        List<RecommendSkuInfoVO> skuCodes = new ArrayList<>();
        List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
        for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
            if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                skuCodes.add(recommendSkuInfoVO);
            }
        }

        /**
         * sku处于下架/禁售/屏蔽状态
         */
        List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(errorSkuList) || westernSkuInfos.size() != recommendSkuInfoVOList.size()) {
            log.error("存在已下架或失效药品:{}", errorSkuList);
            skuCodes.addAll(errorSkuList);
        }

        List<RequireMedicineStockDTO> healthAndWesternMedicineStockList = skuCodes.stream()
                .map(r -> {
                    RequireMedicineStockDTO requireMedicineStockDTO = new RequireMedicineStockDTO();
                    requireMedicineStockDTO.setSkuId(r.getId());
                    requireMedicineStockDTO.setSkuCode(r.getSkuCode());
                    requireMedicineStockDTO.setMedicineName(r.getSkuName());
                    requireMedicineStockDTO.setMedicineType(1);
                    requireMedicineStockDTO.setQuantity(new BigDecimal(0));
                    westernSkuInfos.stream().filter(i -> i.getSkuId().equals(r.getId())).findFirst().ifPresent(i -> {
                        requireMedicineStockDTO.setQuantity(new BigDecimal(i.getQuantity()));
                    });
                    return requireMedicineStockDTO;
                }).collect(toList());

        requireMedicineStockDTOS.addAll(healthAndWesternMedicineStockList);
        return requireMedicineStockDTOS;
    }

    @Override
    public List<RequireMedicineStockDTO> dealQueryAgreementStockV2(List<RequireMedicineStockDTO> result, Integer agencyId) {
        if (CollUtil.isEmpty(result)){
            return Lists.newArrayList();
        }
        List<RequireMedicineStockDTO> agreementStock = new ArrayList<>();
        List<String> prescriptionSns = result.stream().map(RequireMedicineStockDTO::getSkuCode).collect(toList());
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
        List<RequireMedicineStockDTO> upAgreementMedicineStockDTOS = prescriptionEntities.stream()
                //无效或者已下架
                .filter(p -> Objects.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), p.getEfficientStatus()) || Objects.equals(p.getUseState(), PrescriptionUseStateEnum.NOT_USED.getCode()))
                .map(p -> {
                    RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
                    dto.setMedicineType(3);
                    dto.setQuantity(new BigDecimal("1"));
                    dto.setSkuCode(p.getPrescriptionSn());
                    dto.setMedicineName(p.getPrescriptionName());
                    return dto;
                }).collect(toList());
        agreementStock.addAll(upAgreementMedicineStockDTOS);

        //prescriptionEntities要过滤掉已停用或者已下架的协定方
        List<RequireMedicineStockDTO> hasUserAgreementMedicines = prescriptionEntities.stream()
                .filter(p -> Objects.equals(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue(), p.getEfficientStatus()) && Objects.equals(p.getUseState(), PrescriptionUseStateEnum.USED.getCode()))
                .map(a->{
                    RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
                    result.forEach(r->{
                        if (r.getSkuCode().equals(a.getPrescriptionSn())){
                            BeanUtil.copyProperties(r,dto);
                        }
                    });
                    return dto;
                })
                .filter(dto -> Objects.nonNull(dto.getSkuCode()))
                .collect(toList());
        if (CollUtil.isNotEmpty(hasUserAgreementMedicines)) {

            List<RequireMedicineStockDTO> inventoryAgreementMedicineStockDTOS = hasUserAgreementMedicines.stream()
                    .map(p -> {
                        ChineseMedicinePrescriptionAddVO addVO = handleChineseMedicationRecom(p.getSkuCode(), p.getAgreementPostsNum());
                        addVO.setDoctorId(p.getDoctorId());
                        addVO.setUcDoctorId(p.getUcDoctorId());
                        List<RequireMedicineStockDTO> chineseStockNotEnoughList = getChineseStockNotEnoughList(addVO, agencyId);
                        RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
                        //协定方下多药材库存不足或下架都只返回一个协定方信息
                        if (CollUtil.isNotEmpty(chineseStockNotEnoughList)) {
                            dto.setMedicineType(3);
                            dto.setQuantity(new BigDecimal("1"));
                            dto.setSkuCode(p.getSkuCode());
                            dto.setMedicineName(p.getMedicineName());
                            return dto;
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(toList());
            //协定方内药品库存不足
            agreementStock.addAll(inventoryAgreementMedicineStockDTOS);
        }
        return agreementStock;
    }

    @Override
    public List<RequireMedicineStockDTO> dealQueryAgreementStock(List<MedicationRequireDetail> details, DoctorVO doctorVO, Integer agencyId, List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {
        List<RequireMedicineStockDTO> requireMedicineStockDTOS = new ArrayList<>();
        List<SkuInfo> agreementSkuInfos = details.stream()
                .filter(detail -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(detail.getProductType()))
                .map(detail -> {
                    SkuInfo skuInfo = new SkuInfo();
                    skuInfo.setSkuId(detail.getSkuId());
                    skuInfo.setQuantity(detail.getQuantity());
                    skuInfo.setSkuCode(detail.getSkuCode());
                    return skuInfo;
                }).collect(Collectors.toList());
        List<String> prescriptionSns = agreementSkuInfos.stream().map(SkuInfo::getSkuCode).collect(toList());
        if (CollUtil.isNotEmpty(prescriptionSns)) {
            prescriptionInstanceRelations.stream()
                    .filter(pr -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(pr.getInstanceType()) && pr.getInstanceBusinessType() == 1)
                    .findFirst()
                    .ifPresent(pr -> {
                        MedicationRecom agreementMedication = medicationRecomService.getById(pr.getInstanceId());
                        //查询协定方
                        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSns);
                        List<RequireMedicineStockDTO> upAgreementMedicineStockDTOS = prescriptionEntities.stream()
                                //无效或者已下架
                                .filter(p -> Objects.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), p.getEfficientStatus()) || Objects.equals(p.getUseState(), PrescriptionUseStateEnum.NOT_USED.getCode()))
                                .map(p -> {
                                    RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
                                    dto.setDoctorId(doctorVO.getId());
                                    dto.setUcDoctorId(doctorVO.getUcUserId());
                                    dto.setMedicineType(3);
                                    dto.setQuantity(new BigDecimal("1"));
                                    dto.setSkuCode(p.getPrescriptionSn());
                                    dto.setMedicineName(p.getPrescriptionName());
                                    dto.setAgreementPostsNum(agreementMedication.getPostsNum());
                                    return dto;
                                }).collect(toList());
                        //协定方下架
                        requireMedicineStockDTOS.addAll(upAgreementMedicineStockDTOS);
                        //prescriptionEntities要过滤掉已停用或者已下架的协定方
                        List<PrescriptionEntity> hasUserAgreementMedicines = prescriptionEntities.stream()
                                .filter(p -> Objects.equals(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue(), p.getEfficientStatus()) && Objects.equals(p.getUseState(), PrescriptionUseStateEnum.USED.getCode()))
                                .collect(toList());
                        if (CollUtil.isNotEmpty(hasUserAgreementMedicines)) {
                            List<RequireMedicineStockDTO> inventoryAgreementMedicineStockDTOS = hasUserAgreementMedicines.stream()
                                    .map(p -> {
                                        ChineseMedicinePrescriptionAddVO addVO = handleChineseMedicationRecom(p.getPrescriptionSn(), agreementMedication.getPostsNum());
                                        addVO.setDoctorId(doctorVO.getId());
                                        addVO.setUcDoctorId(doctorVO.getUcUserId());
                                        List<RequireMedicineStockDTO> chineseStockNotEnoughList = getChineseStockNotEnoughList(addVO, agencyId);
                                        RequireMedicineStockDTO dto = new RequireMedicineStockDTO();
                                        //协定方下多药材库存不足或下架都只返回一个协定方信息
                                        if (CollUtil.isNotEmpty(chineseStockNotEnoughList)) {
                                            dto.setDoctorId(doctorVO.getId());
                                            dto.setUcDoctorId(doctorVO.getUcUserId());
                                            dto.setMedicineType(3);
                                            dto.setQuantity(new BigDecimal("1"));
                                            dto.setSkuCode(p.getPrescriptionSn());
                                            dto.setMedicineName(p.getPrescriptionName());
                                            dto.setAgreementPostsNum(agreementMedication.getPostsNum());
                                            return dto;
                                        }
                                        return null;
                                    })
                                    .filter(Objects::nonNull)
                                    .collect(toList());
                            //协定方内药品库存不足
                            requireMedicineStockDTOS.addAll(inventoryAgreementMedicineStockDTOS);
                        }
                    });
        }
        return requireMedicineStockDTOS;
    }

    private ChineseMedicinePrescriptionAddVO handleChineseMedicationRecom(String prescriptionSn, Integer postsNum) {
        ChineseMedicinePrescriptionAddVO addVO = new ChineseMedicinePrescriptionAddVO();
        //协定方药品内部处理
        if (StrUtil.isEmpty(prescriptionSn)) {
            return addVO;
        }
        if (PrescriptionUtil.checkPrescriptionSn(prescriptionSn, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            List<MedicineDetail> medicineDetails = new ArrayList<>();
            PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
            List<PrescriptionSkuVO> prescriptionSkuList = prescriptionVO.getPrescriptionSkuList();
            if (CollUtil.isEmpty(prescriptionSkuList)) {
                log.error("处方开具协定方药品为空!!!");
                throw new BusinessException(ExceptionCodes.FAILED, "协定方药品不能为空");
            }
            Set<String> skuCodeSet = prescriptionSkuList.stream().map(PrescriptionSkuVO::getSkuCode).collect(Collectors.toSet());
            List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeSet);
            Map<String, ChineseSkuInfoVO> skuDetailEntityMap = chineseSkuInfoVOS.stream().collect(Collectors.toMap(ChineseSkuInfoVO::getSkuCode, s -> s));
            if (CollUtil.isEmpty(chineseSkuInfoVOS)) {
                log.error("开具协定方药品为空!!!");
                throw new BusinessException(ExceptionCodes.FAILED, "协定方药品不能为空");
            }
            prescriptionSkuList.forEach(s -> {
                MedicineDetail medicineDetail = new MedicineDetail();
                ChineseSkuInfoVO chineseSkuInfoVO = skuDetailEntityMap.get(s.getSkuCode());
                medicineDetail.setId(chineseSkuInfoVO.getMedicineId());
                medicineDetail.setName(chineseSkuInfoVO.getSkuName());
                medicineDetail.setDecoctionGram(s.getSkuNum());
                medicineDetail.setDecoctionMilliGram(NumberUtil.mul(s.getSkuNum(), 1000));
                medicineDetail.setGramPrice(BigDecimalUtil.F2Y(chineseSkuInfoVO.getPrice()));
                medicineDetail.setPrice(NumberUtil.mul(medicineDetail.getGramPrice(), medicineDetail.getDecoctionGram()));
                medicineDetails.add(medicineDetail);
            });
            addVO.setMedicineDetails(medicineDetails);
            Usage usage = new Usage();
            usage.setPostsNum(postsNum);
            addVO.setUsage(usage);
        }
        return addVO;
    }

    @Override
    public List<RequireMedicineStockDTO> checkProductStatusV2(List<RequireMedicineStockDTO> result, Integer agencyId) {
        List<Long> doctorIds = result.stream().map(RequireMedicineStockDTO::getDoctorId).collect(toList());
        List<DoctorVO> doctorVOs = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        Map<Long, DoctorVO> doctorVOMap = doctorVOs.stream().collect(toMap(DoctorVO::getId, e -> e, (old, newValue) -> newValue));
        List<RequireMedicineStockDTO> errorList = new ArrayList<>();
        Map<Long, List<RequireMedicineStockDTO>> map = result.stream().collect(Collectors.groupingBy(RequireMedicineStockDTO::getDoctorId));
        map.forEach((doctorId, list) -> {
            List<SkuInfo> items = list.stream().map(d -> {
                SkuInfo skuInfo = new SkuInfo();
                skuInfo.setSkuId(d.getSkuId());
                skuInfo.setQuantity(d.getQuantity().intValue());
                return skuInfo;
            }).collect(toList());
            if (CollUtil.isEmpty(items)) {
                throw new BusinessException(ExceptionCodes.FAILED, "请选择商品");
            }
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (SkuInfo skuInfo : items) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(skuInfo.getSkuId())
                        .quantity(skuInfo.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agencyId)
                    .hospitalId(doctorVOMap.get(doctorId).getHospitalId())
                    .cityId(doctorVOMap.get(doctorId).getCityId())
                    .doctorId(doctorId)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .enableCompatibleOld(Boolean.TRUE)
                    .build();
            //缺货禁售skuCodes
            List<RecommendSkuInfoVO> skuCodes = new ArrayList<>();
            List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
            for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
                if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                    skuCodes.add(recommendSkuInfoVO);
                }
            }

            if (CollUtil.isNotEmpty(skuCodes)) {
                List<RequireMedicineStockDTO> stockDTOList = skuCodes.stream()
                        .map(r -> {
                            RequireMedicineStockDTO requireMedicineStockDTO = new RequireMedicineStockDTO();
                            requireMedicineStockDTO.setSkuId(r.getId());
                            requireMedicineStockDTO.setSkuCode(r.getSkuCode());
                            requireMedicineStockDTO.setMedicineName(r.getSkuName());
                            requireMedicineStockDTO.setMedicineType(1);
                            requireMedicineStockDTO.setQuantity(new BigDecimal(r.getQuantity()));
                            return requireMedicineStockDTO;
                        }).collect(toList());
                errorList.addAll(stockDTOList);
            }

            /**
             * sku处于下架/禁售/屏蔽状态
             */
            List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                    || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(errorSkuList) || items.size() != recommendSkuInfoVOList.size()) {
                log.error("存在已下架或失效药品:{}", errorSkuList);
                skuCodes.addAll(errorSkuList);
            }

            List<RequireMedicineStockDTO> stockDTOList = skuCodes.stream()
                    .map(r -> {
                        RequireMedicineStockDTO requireMedicineStockDTO = new RequireMedicineStockDTO();
                        requireMedicineStockDTO.setSkuId(r.getId());
                        requireMedicineStockDTO.setSkuCode(r.getSkuCode());
                        requireMedicineStockDTO.setMedicineName(r.getSkuName());
                        requireMedicineStockDTO.setMedicineType(1);
                        requireMedicineStockDTO.setQuantity(new BigDecimal(r.getQuantity()));
                        return requireMedicineStockDTO;
                    }).collect(toList());
            errorList.addAll(stockDTOList);
        });
        return errorList;
    }

    /**
     * 检查处方关系列表是否只包含健康辅助方（中药处方类型）
     *
     * @param prescriptionInstanceRelations 处方关系列表
     * @return true: 只包含健康辅助方; false: null列表或包含其他类型
     */
    public Boolean containsOnlyHealthAid(List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {

        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return false;
        }

        return prescriptionInstanceRelations.isEmpty() ||
                prescriptionInstanceRelations.stream()
                        .filter(Objects::nonNull)
                        .allMatch(relation ->
                                PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())
                        );
    }


    private void validateRequireReq(PrescriptionRequireReq requireReq) throws BusinessException {
        if (ObjectUtil.isNull(requireReq) || StrUtil.isEmpty(requireReq.getParentPreSn())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
    }

    private Long getLatestPatientId(Long ucPatientId) throws BusinessException {
        List<SimplePatientVO> listResult = ucUserFacade.ucId2Patient(ucPatientId).getData();
        if (CollUtil.isEmpty(listResult)) {
            throw new BusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        return PatientUtil.getLatestPatient(listResult).getPatientId();
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public MedicationRequire createMedicationRequire(PrescriptionInstanceRelation parentInstanceRelation, Long patientId, Long extId) throws BusinessException {
        long count = medicationRequireDao.countByDoctorIdAndPatientIdAndExtId(parentInstanceRelation.getDoctorId(), patientId, String.valueOf(extId));
        if (count > 0) {
            LOGGER.warn("[require] Duplicate external medication request ID, extId:{}, doctorId:{}, patientId:{}", extId, parentInstanceRelation.getDoctorId(), patientId);
            throw new BusinessException(ExceptionCodes.DOCTOR_REQUIRE_CREATE_FAIL);
        }
        long expiration = ConfigUtil.getInt("medication_require_expiration_min") * 60 * 1000;
        long spaceTime = ConfigUtil.getInt("medication_submit_require_space_min") * 60 * 1000;
        MedicationRequire againRequire = new MedicationRequire(parentInstanceRelation.getDoctorId(), patientId, String.valueOf(extId), expiration, spaceTime);
        againRequire.setFormerRecommendId(parentInstanceRelation.getInstanceId());
        againRequire.setParentInstanceSn(parentInstanceRelation.getInstanceSn());
        againRequire.setApplyStatus(MedicationRequire.APPLY_STATUS_DEFAULT);
        againRequire.setApplySubStatus(ApplyStatusSwapUtil.convertToSubStatus(MedicationRequire.APPLY_STATUS_DEFAULT));
        againRequire.setUcDoctorId(parentInstanceRelation.getUcDoctorId());
        againRequire.setUcPatientId(parentInstanceRelation.getUcPatientId());
        againRequire.setPatientProfileId(parentInstanceRelation.getPatientProfileId());
        // 处理就诊人 取本人
        if (againRequire.getPatientProfileId() == null || againRequire.getPatientProfileId() <= 0) {
            PatientProfileCommonVO vo = recomUtil.selectAndGetPatientProfileCommonVO(againRequire.getUcPatientId(), null, null);
            if (vo != null) {
                againRequire.setPatientProfileId(vo.getPatientProfileId());
            }
        }
        this.saveAndSendWorkOrder(againRequire);
        // 保存 instanceSn 进 Redis
        saveInstanceSnToRedis(parentInstanceRelation.getInstanceSn());
        return againRequire;
    }

    /**
     * 保存 instanceSn 到 Redis
     */
    private void saveInstanceSnToRedis(String instanceSn) {
        // 计算距离今天结束剩余的秒数
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = LocalDate.now().plusDays(1).atStartOfDay(); // 明天0点
        long secondsUntilEndOfDay = java.time.Duration.between(now, endOfDay).getSeconds();

        // 保存到 Redis，设置过期时间
        RedisUtils.set(instanceSn, "1", (int) secondsUntilEndOfDay);
    }

    private void saveRequireDetail(Long requireId, Long pid, Long skuId, String skuCode, String name, String commonName, Integer quantity, String quantityUnit, Integer productType) {
        MedicationRequireDetail detail = new MedicationRequireDetail(requireId, pid, skuId, name, commonName, quantity);
        detail.setQuantityUnit(quantityUnit);
        detail.setSkuCode(skuCode);
        detail.setProductType(productType);
        medicationRequireDetailDao.save(detail);
    }

    private Map<Long, SkuBaseDetailInfoResponse> getSkuDetailInfoMap(List<Long> skuIds, Long agencyId, Integer recomType) {
        if (CollUtil.isEmpty(skuIds)) {
            return MapUtil.empty();
        }
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>(skuIds.size());
        for (Long skuId : skuIds) {
            QueryAgencySkuRequest skuRequest = QueryAgencySkuRequest.builder().recommendType(recomType)
                    .agencyId(agencyId).skuId(skuId).quantity(1).build();
            queryAgencySkuRequestList.add(skuRequest);
        }
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        if (CollUtil.isEmpty(skuBaseDetailInfoResponses)) {
            return MapUtil.empty();
        }
        Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = Stream.of(
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, detail -> detail, (v1, v2) -> v1)),
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getOldSkuId, detail -> detail, (v1, v2) -> v1))
        ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
        return detailInfoMap;
    }

    @Override
    public UnitePrescriptionDetailVO getPreRecomInfo(Long requireId) {
        log.info("续方时获取处方详情，请求入参为：{}", requireId);
        MedicationRequire medicationRequire = medicationRequireDao.getMedicationRequireById(requireId);
        Assert.notNull(medicationRequire, () -> new BusinessException(ExceptionCodes.PARAM_ERROR));
        // 判断是否为联合处方
        Integer recommendType = null;
        Long instanceId = null;
        if (StrUtil.isBlank(medicationRequire.getParentInstanceSn())) {
            MedicationRecom medicationRecom = medicationRecomService.getMedicationRecomInfo(medicationRequire.getFormerRecommendId());
            recommendType = medicationRecom.getRecomType();
            instanceId = medicationRecom.getId();
        }
        return prescriptionService.unitePrescriptionDetail(medicationRequire.getParentInstanceSn(), recommendType, instanceId);
    }
    @Override
    public Boolean hasInstanceSnToday(String instanceSn) {
        return RedisUtils.existsKey(instanceSn);
    }

    private Map<Long, ChineseSkuInfoExtendVO> getChineseSkuInfoExtendVOMap(List<MedicationRecomDetail> recomDetails, Long agencyId) {
        QueryChineseSkuRequest queryChineseSkuRequest = new QueryChineseSkuRequest();
        queryChineseSkuRequest.setMedicineIdList(recomDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet()));
        queryChineseSkuRequest.setAgencyId(agencyId);
        List<ChineseSkuInfoExtendVO> chineseSkuInfoExtendVOS = productRemotePlus.queryChineseSku(queryChineseSkuRequest);
        if (CollUtil.isEmpty(chineseSkuInfoExtendVOS)) {
            return MapUtil.empty();
        }
        return chineseSkuInfoExtendVOS.stream().collect(toMap(ChineseSkuInfoVO::getMedicineId, Function.identity()));
    }

    @Override
    public Map<Long, Boolean> requireFailCheck(List<MedicationRequire> requireList) {
        if (CollUtil.isEmpty(requireList)) {
            return Maps.newHashMap();
        }
        List<MedicationRequire> maybeFailRequires = requireList.stream().filter(require -> cn.hutool.core.date.DateUtil.between(require.getCreatedAt(), new Date(), DateUnit.SECOND) >= 60
                        && (MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue().equals(require.getApplySubStatus()) || (MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue().equals(require.getApplySubStatus()) && MedicationRequireApplyStatusEnum.DEFAULT.getValue().equals(require.getApplyStatus()))))
                .collect(toList());
        if (CollUtil.isEmpty(maybeFailRequires)) {
            return Maps.newHashMap();
        }
        Long ucDoctorId = maybeFailRequires.stream().findFirst().map(MedicationRequire::getUcDoctorId).orElse(0L);
        //查询待办是否生成
        QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                .backlogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .doctorUcId(ucDoctorId)
                .backlogBusinessTypeList(Lists.newArrayList(1))
                .sortType(0)
                .build();
        List<BacklogVO> backlogVOList = doctorAssistantRemotePlus.doctorBacklogList(queryDoctorBacklogReq);
        Map<Long, BacklogVO> requireToBacklogMap = backlogVOList.stream().collect(toMap(BacklogVO::getBusinessId, e -> e, (v1, v2) -> v1));
        Set<String> newParentInstanceSns = maybeFailRequires.stream().map(MedicationRequire::getNewParentInstanceSn).filter(StrUtil::isNotEmpty).collect(Collectors.toSet());
        List<PrescriptionInstanceRelation> listParentByParentSnList = prescriptionInstanceRelationService.listParentByParentSn(newParentInstanceSns);
        Map<String, PrescriptionInstanceRelation> instanceRelationMap = listParentByParentSnList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, e -> e, (v1, v2) -> v1));

        HashMap<Long, Boolean> requireExceptionMap = new HashMap<>();
        maybeFailRequires.forEach(require -> {
            requireExceptionMap.put(require.getId(), Boolean.FALSE);
            if (Objects.isNull(requireToBacklogMap.get(require.getId()))) {
                if (StrUtil.isBlank(require.getNewParentInstanceSn())) {
                    requireExceptionMap.put(require.getId(), Boolean.TRUE);
                }
            }
            if (StrUtil.isNotEmpty(require.getNewParentInstanceSn())) {
                PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationMap.get(require.getNewParentInstanceSn());
                if (Objects.isNull(prescriptionInstanceRelation) || prescriptionInstanceRelation.getSendState() == 0) {
                    requireExceptionMap.put(require.getId(), Boolean.TRUE);
                }
            }
        });

        return requireExceptionMap;
    }

    /**
     * 检查续方是否在医生待办列表中
     */
    private boolean isInDoctorBacklogList(MedicationRequire require) {
        QueryDoctorBacklogReq queryReq = QueryDoctorBacklogReq.builder()
                .backlogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .doctorUcId(require.getUcDoctorId())
                .backlogBusinessTypeList(Lists.newArrayList(1))
                .sortType(0)
                .build();

        List<BacklogVO> backlogList = doctorAssistantRemotePlus.doctorBacklogList(queryReq);
        if (CollUtil.isEmpty(backlogList)) {
            return false;
        }

        Map<Long, BacklogVO> requireToBacklogMap = backlogList.stream()
                .collect(toMap(BacklogVO::getBusinessId, e -> e, (v1, v2) -> v1));

        return requireToBacklogMap.containsKey(require.getId());
    }

    /**
     * 设置基础续方信息
     */
    private void setBasicRequireInfo(UnitePrescriptionDetailVO detailVO, MedicationRequire require) {
        detailVO.setRequireApplyTime(require.getCreatedAt());
        detailVO.setApplyStatus(require.getApplyStatus());
        detailVO.setApplySubStatus(require.getApplySubStatus());
    }

    /**
     * 构建处方详情VO
     */
    private UnitePrescriptionDetailVO buildPrescriptionDetail(MedicationRequire require,
                                                              RequireApplyProcessEnum processStatus,
                                                              boolean hasException,
                                                              int loading) {
        String parentInstanceSn = require.getParentInstanceSn();
        UnitePrescriptionDetailVO detailVO = prescriptionService.unitePrescriptionDetail(parentInstanceSn, null, null);

        setBasicRequireInfo(detailVO, require);
        setExpireTime(detailVO);

        detailVO.setRequireExceptionFlag(hasException);
        detailVO.setRequireApplyProcessStatus(processStatus.getCode());
        detailVO.setRequireLoading(loading);
        detailVO.setOriginInstanceSn(require.getParentInstanceSn());

        if (hasException) {
            detailVO.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
        }

        return detailVO;
    }

    /**
     * 检查续方是否有异常
     */
    private boolean hasRequireException(MedicationRequire require) {
        Map<Long, Boolean> requireFailCheck = requireFailCheck(Lists.newArrayList(require));
        Boolean hasException = requireFailCheck.get(require.getId());
        return Objects.nonNull(hasException) && hasException;
    }


    @Override
    public UnitePrescriptionDetailVO getMedicationRequireDetail(MedicationRequireDetailReq req) {
        Ensure.that(req.getRequireId()).isNotNull().orThrowBusinessException("续方id不能为空");
        MedicationRequire require = medicationRequireDao.get(req.getRequireId());
        Ensure.that(require).isNotNull().orThrowBusinessException("续方不存在");
        log.info("当前续方申请ID为:{},续方详细信息:{}", JSONUtil.toJsonStr(req), JSONUtil.toJsonStr(require));

        // 检查是否在待办列表中
        if (isInDoctorBacklogList(require) && cn.hutool.core.date.DateUtil.between(require.getCreatedAt(), new Date(), DateUnit.SECOND) > 5) {
            log.info("当前续方申请已经生成医生手动续方待办,续方申请ID为:{}", req.getRequireId());
            return buildPrescriptionDetail(require, RequireApplyProcessEnum.MANUAL_RENEWAL, false, 0);
        }

        // 续方异常校验
        if (hasRequireException(require)) {
            log.info("当前续方存在异常,续方申请ID为:{}", req.getRequireId());
            return buildPrescriptionDetail(require, RequireApplyProcessEnum.EXCEPTION, true, 1);
        }

        if (MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue().equals(require.getApplySubStatus())) {
            log.info("当前续方为自动续方,续方申请ID为:{}", req.getRequireId());
            return buildRequireDeal(req, require, RequireApplyProcessEnum.SUBMIT, 1);
        }

        if (MedicationRequireApplySubStatusEnum.MANUAL_SUCCESS.getValue().equals(require.getApplySubStatus())) {
            log.info("当前续方为医生手动续方,续方申请ID为:{}", req.getRequireId());
            return buildRequireDeal(req, require, RequireApplyProcessEnum.MANUAL_RENEWAL, 0);
        }

        String parentInstanceSn = require.getParentInstanceSn();
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = prescriptionService.unitePrescriptionDetail(parentInstanceSn, null, null);
        unitePrescriptionDetailVO.setRequireApplyTime(require.getCreatedAt());
        unitePrescriptionDetailVO.setApplyStatus(require.getApplyStatus());
        unitePrescriptionDetailVO.setApplySubStatus(require.getApplySubStatus());
        unitePrescriptionDetailVO.setOriginInstanceSn(require.getParentInstanceSn());
        setExpireTime(unitePrescriptionDetailVO);
        //待处理,并且申请时间在一分钟内 患者提交申请完成
        if (MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue().equals(require.getApplySubStatus()) && cn.hutool.core.date.DateUtil.between(require.getCreatedAt(), new Date(), DateUnit.SECOND) < 60){
            log.info("当前续方待处理,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(RequireApplyProcessEnum.DEFAULT.getCode());
            unitePrescriptionDetailVO.setRequireLoading(1);
            return unitePrescriptionDetailVO;
        }

        // 待处理,并且申请时间大于了一分钟,检查是否在待办列表中
        if (MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue().equals(require.getApplySubStatus()) && isInDoctorBacklogList(require)) {
            log.info("当前续方申请已经生成医生手动续方待办,续方申请ID为:{}", req.getRequireId());
            return buildPrescriptionDetail(require, RequireApplyProcessEnum.MANUAL_RENEWAL, false, 0);
        }

        //库存不足 医生沟通患者 展示耐心等待 根据apply_sub_status展示不同文案
        if (MedicationRequireApplySubStatusEnum.AUTO_FAIL_STOCK_NOT_ENOUGH.getValue().equals(require.getApplySubStatus())
                || MedicationRequireApplySubStatusEnum.COMMUNICATING.getValue().equals(require.getApplySubStatus())) {
            log.info("当前续方申请库存不足,转为手动续方,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(RequireApplyProcessEnum.MANUAL_RENEWAL.getCode());
            unitePrescriptionDetailVO.setRequireLoading(0);
            return unitePrescriptionDetailVO;
        }

        //医生手动完成待办 暂停用药
        if (MedicationRequireApplySubStatusEnum.COMMUNICATING_FINISH.getValue().equals(require.getApplySubStatus())
                || MedicationRequireApplySubStatusEnum.PAUSE.getValue().equals(require.getApplySubStatus())
                || MedicationRequireApplySubStatusEnum.BD_OTHER_PRESCRIBE.getValue().equals(require.getApplySubStatus())
                || MedicationRequireApplySubStatusEnum.BD_CANCEL_PRESCRIBE.getValue().equals(require.getApplySubStatus())) {
            log.info("当前续方医生已处理待办,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(RequireApplyProcessEnum.EXCEPTION.getCode());
            unitePrescriptionDetailVO.setRequireLoading(0);
            return unitePrescriptionDetailVO;
        }

        //续方失败场景
        if ((MedicationRequireApplySubStatusEnum.EXPIRED.getValue().equals(require.getApplySubStatus())
                && MedicationRequireApplyStatusEnum.LOSE_EFFICACY.getValue().equals(require.getApplyStatus()))
                && StrUtil.isNotBlank(require.getRemark())) {
            log.info("当前续方已失败,需要重新申请,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyTime(require.getCreatedAt());
            unitePrescriptionDetailVO.setApplyStatus(require.getApplyStatus());
            unitePrescriptionDetailVO.setApplySubStatus(require.getApplySubStatus());
            unitePrescriptionDetailVO.setRequireExceptionFlag(Boolean.TRUE);
            unitePrescriptionDetailVO.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(RequireApplyProcessEnum.EXCEPTION.getCode());
            unitePrescriptionDetailVO.setRequireLoading(1);
            return unitePrescriptionDetailVO;
        }
        //其他场景未覆盖，直接返回原治疗方案
        return prescriptionService.unitePrescriptionDetail(require.getParentInstanceSn(), null, null);
    }

    private UnitePrescriptionDetailVO buildRequireDeal(MedicationRequireDetailReq req,
                                                       MedicationRequire require,
                                                       RequireApplyProcessEnum processStatus,
                                                       int loading) {
        String newParentInstanceSn = require.getNewParentInstanceSn();
        String oldParentInstanceSn = require.getParentInstanceSn();
        List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.listByParentSn(newParentInstanceSn);
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelations.stream().findFirst().orElse(null);
        Ensure.that(prescriptionInstanceRelation).isNotNull().orThrowBusinessException("处方实例不存在");
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = prescriptionService.unitePrescriptionDetail(newParentInstanceSn, null, null);
        unitePrescriptionDetailVO.setRequireApplyTime(require.getCreatedAt());
        unitePrescriptionDetailVO.setApplyStatus(require.getApplyStatus());
        unitePrescriptionDetailVO.setApplySubStatus(require.getApplySubStatus());
        setExpireTime(unitePrescriptionDetailVO);
        if (Objects.nonNull(prescriptionInstanceRelation) && prescriptionInstanceRelation.getSendState() == 1) {
            //（已自动续方 医生手动续方  已发送） 医生开方完成
            log.info("当前续方申请医生已经开方,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(RequireApplyProcessEnum.DOCTOR_PRESCRIPTION.getCode());
            //设置支付过期时间
            List<OrderPrescriptionInstanceVO> instanceVOS = orderRemotePlus.listOrderPrescriptionByInstanceSns(Lists.newArrayList(newParentInstanceSn));
            Map<String, OrderPrescriptionInstanceVO> instanceMap = instanceVOS.stream().collect(Collectors.toMap(OrderPrescriptionInstanceVO::getInstanceSn, v -> v,(k1, k2) -> k1));
            OrderPrescriptionInstanceVO orderPrescriptionInstanceVO = instanceMap.get(newParentInstanceSn);
            if (Objects.nonNull(orderPrescriptionInstanceVO)) {
                LocalDateTime createdAt = orderPrescriptionInstanceVO.getCreatedAt();
                //创建时间加一个小时为过期时间并转成Date
                Date expireDate = Date.from(createdAt.plusHours(1).atZone(ZoneId.systemDefault()).toInstant());
                unitePrescriptionDetailVO.setPayExpireTime(expireDate);
                unitePrescriptionDetailVO.setCombineOrderSn(orderPrescriptionInstanceVO.getCombineOrderSn());
            }
        } else {
            //新处方未完全开出，暂时展示旧处方
            UnitePrescriptionDetailVO oldUnitePrescriptionDetailVO = prescriptionService.unitePrescriptionDetail(oldParentInstanceSn, null, null);
            if (Objects.nonNull(oldUnitePrescriptionDetailVO)) {
                if (CollUtil.isNotEmpty(oldUnitePrescriptionDetailVO.getPrescriptionDetailVOList())) {
                    unitePrescriptionDetailVO.setPrescriptionDetailVOList(oldUnitePrescriptionDetailVO.getPrescriptionDetailVOList());
                }
                if (Objects.nonNull(oldUnitePrescriptionDetailVO.getHealthPrescriptionDetailVO())) {
                    unitePrescriptionDetailVO.setHealthPrescriptionDetailVO(oldUnitePrescriptionDetailVO.getHealthPrescriptionDetailVO());
                }
            }
            //（已自动续方 医生手动续方 未发送） 患者提交申请完成
            log.info("当前续方申请属于自动续方,续方申请ID为:{}", req.getRequireId());
            unitePrescriptionDetailVO.setRequireApplyProcessStatus(processStatus.getCode());
        }
        unitePrescriptionDetailVO.setRequireLoading(loading);
        unitePrescriptionDetailVO.setOriginInstanceSn(oldParentInstanceSn);
        return unitePrescriptionDetailVO;
    }

    private void setExpireTime(UnitePrescriptionDetailVO unitePrescriptionDetailVO) {
        if (Objects.isNull(unitePrescriptionDetailVO)) {
            return;
        }

        Optional.ofNullable(unitePrescriptionDetailVO.getPrescriptionDetailVOList())
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0))
                .map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getExpireAt)
                .ifPresent(unitePrescriptionDetailVO::setExpireAt);

        if (unitePrescriptionDetailVO.getExpireAt() == null) {
            Optional.ofNullable(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO())
                    .map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getExpireAt)
                    .ifPresent(unitePrescriptionDetailVO::setExpireAt);
        }
    }

    /**
     * 校验联合处方是否存在未到终态的续方
     *
     * @param parentSn
     * @return
     */
    @Override
    public Map<String, Boolean> checkHasInProgressRequire(List<String> parentSn) {
        log.info("开始检查联合处方是否存在未到终态的续方, parentSn:{}",parentSn);
        //同一对医患下 是否存在未到终态的续方
        //非终态状态集合
        if (CollUtil.isEmpty(parentSn)){
            return Maps.newHashMap();
        }
        Set<Integer> notFinalStatusSet = Sets.newHashSet(
                MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue(),
                MedicationRequireApplySubStatusEnum.AUTO_FAIL_STOCK_NOT_ENOUGH.getValue(),
                MedicationRequireApplySubStatusEnum.COMMUNICATING.getValue()
        );

        Set<Integer> notFinalNoPayStatusSet = Sets.newHashSet(
                //自动续方完成并且未支付
                MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue(),
                //医生手动续方完成并且未支付
                MedicationRequireApplySubStatusEnum.MANUAL_SUCCESS.getValue(),
                //医生点击已续方并且未支付
                MedicationRequireApplySubStatusEnum.COMMUNICATING_FINISH.getValue()
        );

        Set<Integer> notFinalOldStatusSet = Sets.newHashSet(
                //需要考虑历史数据，老状态也为0才是非终态
                MedicationRequireApplyStatusEnum.DEFAULT.getValue()
        );

        Set<Integer> notFinalOldNoPayStatusSet = Sets.newHashSet(
                //已开方且未支付
                MedicationRequireApplyStatusEnum.ALREADY_RENEWED.getValue()
        );

        List<MedicationRequire> medicationRequires = medicationRequireMapper.listMedicationRequireByParentInstanceSnList(Sets.newHashSet(parentSn));
        Map<String, List<MedicationRequire>> map = medicationRequires.stream().collect(Collectors.groupingBy(MedicationRequire::getParentInstanceSn));
        HashMap<String, Boolean> checkMap = new HashMap<>();
        //初始化
        parentSn.forEach(p -> checkMap.put(p, false));
        //非终态
        map.forEach((p, medicationRequireList) -> {
            medicationRequireList = medicationRequireList.stream()
                    .filter(m -> (notFinalStatusSet.contains(m.getApplySubStatus()) && notFinalOldStatusSet.contains(m.getApplyStatus())))
                    .collect(toList());
            checkMap.put(p, CollUtil.isNotEmpty(medicationRequireList));
        });
        //已续方但未支付也是非终态
        //已续方列表
        List<MedicationRequire> hasDoneRequireList = new ArrayList<>();
        map.forEach((p, medicationRequireList) -> {
            medicationRequireList = medicationRequireList.stream()
                    .filter(m -> (notFinalNoPayStatusSet.contains(m.getApplySubStatus()) && notFinalOldNoPayStatusSet.contains(m.getApplyStatus())))
                    .collect(toList());
            hasDoneRequireList.addAll(medicationRequireList);
        });
        //查询已续方处方是否支付
        List<String> newParentSns = hasDoneRequireList.stream()
                .map(MedicationRequire::getNewParentInstanceSn)
                .filter(Objects::nonNull)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
        //获取未过期和未失效的处方实例
        List<PrescriptionInstanceRelation> filterInstanceRelations = getUnInvalidAndUnExpire(newParentSns);
        //获取未发送且创建时间早于当前时间一个小时的处方实例
        List<String> sendFailParentSns = filterInstanceRelations.stream().filter(i -> i.getSendState() == 0 && i.getCreatedAt().isBefore(LocalDateTime.now().plusHours(-1))).map(PrescriptionInstanceRelation::getParentSn).collect(toList());
        //未购买
        Set<String> noBuyParentSn = filterInstanceRelations.stream()
                .filter(i -> InstanceBuyStateEnum.UN_PURCHASED.getValue().equals(i.getBuyState()) || InstanceBuyStateEnum.HAS_ORDER_NO_PAY.getValue().equals(i.getBuyState()))
                .map(PrescriptionInstanceRelation::getParentSn)
                .collect(Collectors.toSet());
        //已续方单未购买
        Map<String, List<MedicationRequire>> hasDoneMap = hasDoneRequireList.stream().collect(Collectors.groupingBy(MedicationRequire::getParentInstanceSn));
        hasDoneMap.forEach((p, medicationRequireList) -> {
            medicationRequireList.forEach(m -> {
                if (noBuyParentSn.contains(m.getNewParentInstanceSn())){
                    checkMap.put(p, true);
                }
            });
        });
        //发送失败一个小时后可再次续方
        checkMap.forEach((p, b) -> {
            if (sendFailParentSns.contains(p)) {
                checkMap.put(p, false);
            }
        });
        return checkMap;
    }

    private List<PrescriptionInstanceRelation> getUnInvalidAndUnExpire(List<String> newParentSns) {
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByInstanceSnsAndSend(newParentSns);
        //需要过滤掉子处方失效和过期的父处方
        Map<String, List<PrescriptionInstanceRelation>> parentToInstanceRelationMap = instanceRelations.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
        Set<Long> healthSerialNumbers = instanceRelations.stream().filter(i -> PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(i.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        List<Long> recomIds = instanceRelations.stream().filter(i -> !PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(i.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
        List<MedicationRecom> medicationRecoms = medicationRecomService.getMedicationRecomInfos(recomIds);
        Set<String> outSerialNumbers = medicationRecoms.stream()
                .filter(m -> Objects.equals(m.getInvalid(), 1) || cn.hutool.core.date.DateUtil.date().after(m.getExpireAt()))
                .map(MedicationRecom::getSerialNumber)
                .collect(Collectors.toSet());
        List<DrHealthPrescription> healthPrescriptions = healthPrescriptionService.listByIds(healthSerialNumbers);
        Set<String> outHealthSerialNumbers = healthPrescriptions.stream()
                .filter(m -> Objects.equals(m.getInvalid(), 1) || cn.hutool.core.date.DateUtil.date().after(m.getExpireAt()))
                .map(DrHealthPrescription::getSerialNumber)
                .collect(Collectors.toSet());
        List<PrescriptionInstanceRelation> filterInstanceRelations = new ArrayList<>();
        parentToInstanceRelationMap.forEach((p, list) -> {
            list.forEach(i -> {
                if (!outSerialNumbers.contains(i.getInstanceSn()) && !outHealthSerialNumbers.contains(i.getInstanceSn())) {
                    filterInstanceRelations.add(i);
                }
            });
        });
        return filterInstanceRelations;
    }

    @Override
    public void exportStockNotEnough(String date, HttpServletRequest request, HttpServletResponse response) {
        log.info("开始导出库存不足续方药品");
        List<RequireMedicineStockDTO> filteredResult = getRedisStockNotEnoughList(date);

        List<RequireMedicineStockDTO> notEnoughMedicines = getRequireMedicineStockDTOS(filteredResult);
        //按照requireId和skucode去重
        notEnoughMedicines = notEnoughMedicines.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() ->
                                new TreeSet<>(Comparator
                                        .comparing(RequireMedicineStockDTO::getRequireId)
                                        .thenComparing(RequireMedicineStockDTO::getSkuCode)
                                )
                        ),
                        ArrayList::new
                ));

        notEnoughMedicines.sort(Comparator.comparing(RequireMedicineStockDTO::getApplyTime));

        //将result中的id赋值从1开始
        AtomicReference<Long> index = new AtomicReference<>(1L);
        notEnoughMedicines.forEach(r -> r.setId(index.getAndSet(index.get() + 1)));

        try {
            String agent = request.getHeader("User-Agent");
            log.info("浏览器->{}", agent);
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("续方库存不足导出明细-" + cn.hutool.core.date.DateUtil.date(), "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream())
                    .head(getHeaderRow())
                    .sheet("续方库存不足导出明细")
                    .doWrite(notEnoughMedicines);
        } catch (Exception e) {
            log.error("导出库存不足药品失败", e);
        }
    }

    @Override
    public List<RequireMedicineStockDTO> getRedisStockNotEnoughList(String date) {
        DateTime todayDate = cn.hutool.core.date.DateUtil.parse(date, "yyyy-MM-dd");
        DateTime yesterdayDate = cn.hutool.core.date.DateUtil.beginOfDay(todayDate.offsetNew(DateField.DAY_OF_YEAR, -1));
        String yesterdayDateStr = cn.hutool.core.date.DateUtil.format(yesterdayDate, "yyyy-MM-dd");
        ListOperations<String, Object> opsForList = redisTemplate.opsForList();
        List<Object> toDayRange = opsForList.range(RedisKeyGenerator.XUFANG_INVENTORY_NOT_ENOUGH + ":" + date, 0, -1);
        List<Object> yesterdayRange = opsForList.range(RedisKeyGenerator.XUFANG_INVENTORY_NOT_ENOUGH + ":" + yesterdayDateStr, 0, -1);
        List<Object> mergeRange = new ArrayList<>(Objects.requireNonNull(CollUtil.addAll(toDayRange, yesterdayRange)));
        if (CollUtil.isEmpty(mergeRange)) {
            log.info("dealStockNotEnoughWarning 暂无库存不足药品");
            return Lists.newArrayList();
        }

        LocalDate baseDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalTime currentTime = LocalTime.now();
        LocalDateTime endTime = LocalDateTime.of(baseDate, currentTime);
        LocalDateTime startTime = endTime.minusHours(24);
        List<RequireMedicineStockDTO> result = convertListToStockDTOList(mergeRange);

        // 过滤出applyTime在指定时间范围内的数据
        List<RequireMedicineStockDTO> filteredResult = result.stream()
                .filter(dto -> {
                    if (dto.getApplyTime() == null) {
                        return false;
                    }
                    LocalDateTime applyDateTime = dto.getApplyTime().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    return !applyDateTime.isBefore(startTime) && !applyDateTime.isAfter(endTime);
                }).sorted(Comparator.comparing(RequireMedicineStockDTO::getApplyTime))
                .collect(Collectors.toList());
        //中药需要转化克数 1000毫克转换1g 保留两位小数
        filteredResult.forEach(dto -> {
            if (dto.getMedicineType() == 2) {
                dto.setQuantity(dto.getQuantity().divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP));
            }
        });
        return filteredResult;
    }

    public List<RequireMedicineStockDTO> getRequireMedicineStockDTOS(List<RequireMedicineStockDTO> result) {
        List<RequireMedicineStockDTO> medicines = result.stream().filter(dto -> dto.getMedicineType() == 1).collect(Collectors.toList());
        List<RequireMedicineStockDTO> chineseMedicines = result.stream().filter(dto -> dto.getMedicineType() == 2).collect(Collectors.toList());
        List<RequireMedicineStockDTO> agreementMedicines = result.stream().filter(dto -> dto.getMedicineType() == 3).collect(Collectors.toList());
        List<RequireMedicineStockDTO> notEnoughMedicines = new ArrayList<>();

        if (CollUtil.isNotEmpty(agreementMedicines)){
            List<RequireMedicineStockDTO> list = dealQueryAgreementStockV2(agreementMedicines, AgencyIdEnum.TONG_LU.getCode());
            agreementMedicines.forEach(medicine -> {
                list.forEach(l -> {
                    if (l.getSkuCode().equals(medicine.getSkuCode())) {
                        notEnoughMedicines.add(medicine);
                    }
                });
            });
        }

        if (CollUtil.isNotEmpty(medicines)) {
            List<RequireMedicineStockDTO> list = checkProductStatusV2(medicines, AgencyIdEnum.TONG_LU.getCode());
            medicines.forEach(medicine -> {
                list.forEach(l -> {
                    if (l.getSkuId().equals(medicine.getSkuId())) {
                        notEnoughMedicines.add(medicine);
                    }
                });
            });
        }

        if (CollUtil.isNotEmpty(chineseMedicines)) {
            List<RequireMedicineStockDTO> list = getChineseStockNotEnoughListV2(chineseMedicines, AgencyIdEnum.TONG_LU.getCode());
            chineseMedicines.forEach(medicine -> {
                list.forEach(l -> {
                    if (l.getSkuId().equals(medicine.getSkuId())) {
                        notEnoughMedicines.add(medicine);
                    }
                });
            });
        }
        return notEnoughMedicines;
    }

    private List<List<String>> getHeaderRow() {
        List<List<String>> headerRow = new ArrayList<>();
        headerRow.add(Collections.singletonList("ID"));
        headerRow.add(Collections.singletonList("患者ID"));
        headerRow.add(Collections.singletonList("医生ID"));
        headerRow.add(Collections.singletonList("续方库存不足药品"));
        headerRow.add(Collections.singletonList("sku"));
        headerRow.add(Collections.singletonList("申请数量"));
        headerRow.add(Collections.singletonList("续方编号"));
        headerRow.add(Collections.singletonList("申请时间"));
        return headerRow;
    }

    private List<RequireMedicineStockDTO> convertListToStockDTOList(List<Object> data) {
        List<RequireMedicineStockDTO> allStocks = new ArrayList<>();
        if (data != null) {
            for (Object record : data) {
                if (record instanceof List) {
                    List<?> rawList = (List<?>) record;
                    for (Object item : rawList) {
                        if (item instanceof RequireMedicineStockDTO) {
                            allStocks.add((RequireMedicineStockDTO) item);
                        }
                    }
                }
            }
        }
        return allStocks;
    }

    @Override
    public TreatmentServiceFeeSettingLogResponse getFee(RequireFeeRequest request) {
        log.info("续方场景获取诊疗费用 request:{}", request);
        if (request.getScene() == 1 && StrUtil.isBlank(request.getOriginInstanceSn())) {
            log.warn("续方场景获取诊疗费用 originInstanceSn为空");
            return null;
        }
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(request.getOriginInstanceSn());
        TreatmentServiceFeeSettingLogResponse treatmentFeeInfo = getTreatmentFeeInfo(request.getUcDoctorId(), request.getUcPatientId(), instanceRelations, request.getScene());
        // 如果是已支付问诊费的情况下,需要给客户端一个文案提示
        if (ObjectUtil.equals(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_PAY, treatmentFeeInfo.getFeeStatus()) && NumberUtil.isGreater(treatmentFeeInfo.getPayAmountYuan(), BigDecimal.ZERO)) {
            treatmentFeeInfo.setPatientPayText(String.format(patientPayText, treatmentFeeInfo.getPayAmountYuan().longValue()));
        }
        return treatmentFeeInfo;
    }

    @Override
    public boolean hasUnPayRequire(String parentSn) {
        log.info("检查是否有未支付续方 parentSn:{}", parentSn);
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(parentSn);
        Map<Long, Boolean> checked = prescriptionServiceV2.checkHasNoPayRecom(prescriptionInstanceRelation.getUcPatientId(), Lists.newArrayList(prescriptionInstanceRelation.getUcDoctorId()));
        return checked.get(prescriptionInstanceRelation.getUcDoctorId());
    }

    @Override
    public void updateAutoRequireStatus(Long requireId, Integer applyStatus, Integer applySubStatus, String newParentInstanceSn) {
        log.info("更新续方状态 requireId:{},applyStatus:{},applySubStatus:{}", requireId, applyStatus, applySubStatus);
        if (requireId != null){
            medicationRequireMapper.updateAutoRequireStatus(requireId, applyStatus, applySubStatus, newParentInstanceSn);
        }

    }

    @Override
    public void updateFailRequire(Long requireId, String failReason) {
        log.info("更新续方失败 requireId:{}", requireId);
        if (requireId != null) {
            failReason = StrUtil.isBlank(failReason) ? "" : failReason.length() > 500 ? failReason.substring(0, 500) : failReason;
            medicationRequireMapper.updateFailRequire(requireId, StrUtil.isBlank(failReason) ? "自动续方失败" : failReason);
        }
    }



    @Override
    public List<String> getNoRequireMedication(List<String> parentInstanceSnList) {
        if (CollectionUtil.isEmpty(parentInstanceSnList)) {
            return Lists.newArrayList();
        }
        List<MedicationRequire> medicationRequireList = medicationRequireDao.listMedicationRequireByParentInstanceSnList(new HashSet<>(parentInstanceSnList));
        List<String> requireInstanceSnList = medicationRequireList.stream().map(MedicationRequire::getParentInstanceSn).collect(Collectors.toList());
        // 未在续方列表中，说明就是患者未主动续方的治疗方案SN
        return parentInstanceSnList.stream().filter(p -> !requireInstanceSnList.contains(p)).collect(Collectors.toList());
    }

    @Override
    public MedicationRequire getOriginRequire(String parentInstanceSn) {
        if (StrUtil.isBlank(parentInstanceSn)){
            return null;
        }
        List<MedicationRequire> medicationRequires = medicationRequireDao.listMedicationRequireByNewParentInstanceSnList(new HashSet<>(Lists.newArrayList(parentInstanceSn)));
        if (CollUtil.isNotEmpty(medicationRequires)){
            return medicationRequires.get(0);
        }
        return null;
    }


}
