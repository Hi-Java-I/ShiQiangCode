package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.RecommendInvalidMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ConsultMqMsg;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.PreOrSupMedicalRecordsRequest;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.cure.CureReserveInfoRequest;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.response.PreOrSupMedicalRecordsResponse;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.RecommendInvalidDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.postsale.model.dto.PrescriptionPostsaleStatusDTO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.cms.DrRecordAuthorityBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.bo.doctor.DoctorWorkDetailBO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.recommend.*;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.bo.recommend.param.RecomBuyNotifyParamBO;
import com.naiterui.ehp.bp.bo.recommend.param.RecomInfoParamBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.DoctorPatientRelation;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.emoji.EmojiUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.constant.AiSceneConstant;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.controller.request.HealthRecommendInvalidRequest;
import com.naiterui.ehp.bs.recommend.controller.request.RecommendRepealVerifyRequest;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.HealthMallConstant;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.recommend.dto.diagnosis.MedicationRecomWithDiagnosisDTO;
import com.naiterui.ehp.bs.recommend.dto.im.SendPrescriptionInvalidMsgDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecomDetailDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecommendRepealVerifyDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.MallPrescriptionHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.recom.SimpleRecomDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecomDiagnosisVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;
@Slf4j
@Service
public class RecomServiceImpl implements IRecomService {

    private static Logger LOGGER = LoggerFactory.getLogger(RecomServiceImpl.class);

    @Autowired
    private IRemoter remoter;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IRecomDetailService recomDetailService;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private IRecomCreaterService recomCreaterService;
    @Autowired
    private IDrStandardDiagnosisDao standardDiagnosisDao;
    @Autowired
    private IBuyNoticeService buyNoticeService;
    @Autowired
    private IMedicationRequireDao medicationRequireDao;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private ImFeignClient imFeignClient;
    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;
    @Autowired
    private IPatientFeignClient patientFeignClient;
    @Autowired
    private HealthPrescriptionMapper healthPrescriptionMapper;
    @Autowired
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Value(value = "${bs.recommend.rocketmq.topic.prescription-23h-no-buy-delay-msg}")
    private String recom23hNoBuyTopic;
    @Value(value = "${recommend.front.end.cache.control.switch}")
    private Integer frontEndCacheControlSwitch;
    @Autowired
    private RecomUtil recomUtil;
    @Autowired
    private IActivityRecordService activityRecordService;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private MallPrescriptionHandler mallPrescriptionHandler;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private OrderRemoteApi orderRemoteApi;

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private DoctorFacade doctorFacade;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private HealthMallConfig healthMallConfig;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    IPrescriptionService prescriptionService;

    @Resource
    IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    @Resource
    IHealthPrescriptionService healthPrescriptionService;

    @Resource
    IActivityTemplateService activityTemplateService;

    @Resource
    private EmrFeignPlus emrFeignPlus;
    @Resource
    private IRecomService recomService;
    @Resource
    private DoctorFacadePlus doctorFacadePlus;
    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    DrMedicationRecomDiagnosisMapper drMedicationRecomDiagnosisMapper;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    private String[] weekDays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    private static String RECOM_DELETE_DIAGNOSE_TIP = ConfigUtil.getString("recom.delete.diagnose.tip");
    /**
     * 推药有效期配置
     */
    public static final long MEDICATION_RECOM_EXPIRATION = ConfigUtil.getInt("prescription.expire.max") * 60 * 1000L;
    //处方未购提醒
    private static final Integer recom1hNoBuy = ConfigUtil.getInt("mq.delay-level.recom1hNoBuy");
    private static final Integer recom23hNoBuy = ConfigUtil.getInt("mq.delay-level.recom23hNoBuy");

    @Value(value = "${bs.recommend.rocketmq.topic.workOrder-invalidV2-topic:topId_invalidV2_work_order}")
    private String invalidV2WorkOrderTopic;

    private List<MedicationBoxWithUsageVO> getRepeatDetail(Long doctorId, Long recommendId) throws BusinessException {
        List<MedicationBoxWithUsageVO> resultVO = new ArrayList<>();

        List<MedicationBoxVO> medicationBoxVOList = null;

        List<MedicationRecomDetailVO> recomDetailList = this.recomDetailService.getDetailsByRecomId(recommendId);
        // 构建 购药咨询数量 map<pid-quantity>
        List<Long> skuIds = new ArrayList<>();
        Map<Long, MedicationRecomDetailVO> usageMap = new HashMap<>();
        if (null != recomDetailList && !recomDetailList.isEmpty()) {
            for (MedicationRecomDetailVO tempDetail : recomDetailList) {
                //pidList.add(tempDetail.getPid());
                skuIds.add(tempDetail.getSkuId());
                usageMap.put(tempDetail.getSkuId(), tempDetail);
            }
        }
         Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
        if (!CollectionUtils.isEmpty(skuIds)) {
            // 医生信息
            RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null);
            RecomDoctorBO doctorInfo = userInfo.getDoctor();
            if (doctorInfo == null) {
                throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
            }

            // 指数显示方式 :0不显示 、1小七指数、2市场积分
            Integer showCommission = doctorInfo.getShowCommission();
            if (healthMallConfig.getRecommendAddToMallCart()) {
                Map<Long, Integer> skuInfoMap = recomDetailList.stream().collect(toMap(MedicationRecomDetailVO::getSkuId, MedicationRecomDetailVO::getQuantity));
                medicationBoxVOList = recomCreaterService.getProductList(skuInfoMap, doctorAgencyId);
            } else {
                medicationBoxVOList = recomCreaterService.getMedicationList(skuIds);
            }
            for (MedicationBoxVO medicationBox : medicationBoxVOList) {
                medicationBox.setShowCommission(showCommission);
            }
        }

        // b2c服务异常、网络异常等处理(用原推荐购药时信息)
        if (null == medicationBoxVOList || medicationBoxVOList.isEmpty()) {
            throw new BusinessException(ExceptionCodes.MEDICATION_PRODUCT_EXITS);
        }

        // 封装用法用量
        this.handleUsage(resultVO, medicationBoxVOList, usageMap);
        LOGGER.info("resultVO记录数， {}", resultVO.size());
        return resultVO;
    }

    /**
     * 处理续方用法用量详情
     * RecomServiceImpl.handleUsage()
     *
     * @param medicationBoxWithUsageVOList
     * @param medicationBoxVOList
     * @param usageMap
     * @Date 2017年12月19日
     * @since 2.14
     */
    private void handleUsage(List<MedicationBoxWithUsageVO> medicationBoxWithUsageVOList,
                             List<MedicationBoxVO> medicationBoxVOList,
                             Map<Long, MedicationRecomDetailVO> usageMap) {
        if (null != medicationBoxVOList && !medicationBoxVOList.isEmpty()) {
            MedicationBoxWithUsageVO medicationBoxWithUsageVO;
            MedicationRecomDetailVO medicationRecomDetailVO;
            for (MedicationBoxVO tempMedication : medicationBoxVOList) {
                medicationBoxWithUsageVO = new MedicationBoxWithUsageVO();
                BeanUtils.copyProperties(tempMedication, medicationBoxWithUsageVO);
                medicationRecomDetailVO = usageMap.get(tempMedication.getSkuId());
                if (medicationRecomDetailVO == null) {
                    medicationBoxWithUsageVO.setQuantity(1);
                    continue;
                }
                Integer quantity = medicationRecomDetailVO.getQuantity();
                medicationBoxWithUsageVO.setQuantity(null == quantity ? 1 : quantity);
                medicationBoxWithUsageVO.setBackup(medicationRecomDetailVO.getBakup());
                // 设置用法用量明细
                Double dosageCycle = medicationRecomDetailVO.getDosageCycle();
                medicationBoxWithUsageVO.setDosageCycle(dosageCycle);
                medicationBoxWithUsageVO.setDosageCycleUnit(medicationRecomDetailVO.getDosageCycleUnit());
                medicationBoxWithUsageVO.setDosageCount(medicationRecomDetailVO.getDosageCount());
                medicationBoxWithUsageVO.setEachDosageCount(medicationRecomDetailVO.getEachDosageCount());
                medicationBoxWithUsageVO.setEachDoseUnit(medicationRecomDetailVO.getEachDoseUnit());
                medicationBoxWithUsageVO.setDrugCycle(medicationRecomDetailVO.getDrugCycle());
                medicationBoxWithUsageVO.setDrugCycleUnit(medicationRecomDetailVO.getDrugCycleUnit());
                //单位以药品列表中的为准
                //medicationBoxWithUsageVO.setQuantityUnit(medicationRecomDetailVO.getQuantityUnit());
                medicationBoxWithUsageVO.setUsageMethod(medicationRecomDetailVO.getUsageMethod());
                medicationBoxWithUsageVO.setUsageTime(medicationRecomDetailVO.getUsageTime());
                medicationBoxWithUsageVO.setUsages(medicationRecomDetailVO.getUsages());
                boolean containUsageDetail = false;
                // 新版 每几日几次必填
                if (medicationRecomDetailVO.getDosageCycle() != null && medicationRecomDetailVO.getDosageCount() != null) {
                    containUsageDetail = true;
                }
                medicationBoxWithUsageVO.setContainUsageDetail(containUsageDetail);
                // 拼接字符串
                if (medicationRecomDetailVO.getDosageCycle() != null && medicationRecomDetailVO.getDosageCycleUnit() != null
                        && medicationRecomDetailVO.getDosageCount() != null) {
                    StringBuilder dStr = new StringBuilder();
                    if (!Constants.CYCLE_UNIT_TWO_DAY.equals(medicationRecomDetailVO.getDosageCycleUnit())) {
                        dStr.append(Constants.CYCLE_PREFIX);
                    }
                    if (!medicationRecomDetailVO.getDosageCycle().equals(1d)) {
                        dStr.append(RecomBizUtil.subZeroAndDot(medicationRecomDetailVO.getDosageCycle().toString()));
                    }
                    dStr.append(medicationRecomDetailVO.getDosageCycleUnit());
                    dStr.append(medicationRecomDetailVO.getDosageCount());
                    dStr.append(Constants.DOSAGE_COUNT_SUFFIX);
                    medicationBoxWithUsageVO.setDosageStr(StringUtils.isNotBlank(medicationRecomDetailVO.getUsageFullName())?medicationRecomDetailVO.getUsageFullName():dStr.toString());
                }
                medicationBoxWithUsageVO.setSkuLabelInfoVOList(tempMedication.getSkuLabelInfoVOList());
                medicationBoxWithUsageVO.setImageUrlList(tempMedication.getImageUrlList());
                medicationBoxWithUsageVOList.add(medicationBoxWithUsageVO);
            }
        }
    }

    @Override
    public Integer getDrNumByDr(Long doctorId, Date start, Date end, Integer status) {
        return this.medicationRecomDao.getDrNumByDr(doctorId, start, end, status);
    }


    @Override
    public MedicationRecomBO getRecomVO(Long recomId) {
        MedicationRecom recom = this.medicationRecomDao.get(recomId);
        MedicationRecomBO recomVO = new MedicationRecomBO();
        if (null != recom) {
            BeanUtils.copyProperties(recom, recomVO);
            DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
            if (recomInfo != null) {
                recomVO.setDoctorName(recomInfo.getDoctorName());
            }
            this.setRewardAndMessageFlag(recom, recomVO);
        }
        return recomVO;
    }

    @Override
    public List<MedicationRecomBO> getRecomVOBySerialNumberList(List<String> recomSerialNumbers) {
        List<MedicationRecom> recomList = this.medicationRecomMapper.selectList(
                new LambdaQueryWrapper<MedicationRecom>().in(MedicationRecom::getSerialNumber,recomSerialNumbers)
        );
        return cn.hutool.core.bean.BeanUtil.copyToList(Optional.ofNullable(recomList).orElse(Collections.emptyList()),MedicationRecomBO.class);
    }

    /**
     * 设置推荐概要
     * MedicationRecomServiceImpl.getRecomDetail()
     *
     * @param recomIds
     * @param liteVO
     * @Author guoyongxiang
     * @Date 2016年2月29日
     * @since 2.2.0
     */
    private void setRecomDetail(Set<Long> recomIds, List<MedicationRecom> recoms, List<RecomLiteVO> liteVO, boolean showPartBuy) {
        if (CollectionUtils.isEmpty(recoms)) {
            return;
        }
        List<Long> ChineseIds = recoms.stream().filter(m -> m.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE).map(MedicationRecom::getId).collect(toList());
        Date now = new Date();
        if (CollectionUtil.isNotEmpty(recomIds)) {
            Map<Long, List<MedicationRecomDetail>> recomMap = this.medicationRecomDetailDao.getRecomDetails(recomIds);
            List<RecomOrderStatusVO> recomOrderStatusVOList;
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(recomIds, com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
            recomOrderStatusVOList = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
            Map<Long, List<RecomOrderStatusVO>> recomOrderMap = recomOrderStatusVOList.stream().collect(Collectors.groupingBy(RecomOrderStatusVO::getRecomId));
            for (MedicationRecom recom : recoms) {
                List<RecomSkuVO> skus = new ArrayList<>();
                if (recom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN)) {
                    List<MedicationRecomDetail> recomDetails = recomMap.get(recom.getId());
                    if (recomDetails != null && recomDetails.size() > 0) {
                        RecomSkuVO sku = new RecomSkuVO();
                        recomDetails.forEach(s -> {
                            BeanUtils.copyProperties(s, sku);
                            if (sku.getBakup() == null) {
                                sku.setBakup("");
                            }
                            skus.add(sku);
                        });
                    }
                } else {
                    RecomSkuVO sku = new RecomSkuVO();
                    sku.setName(StringUtils.isNotBlank(recom.getRecomName()) ? recom.getRecomName() : recom.getDiagnosis());
                    if (StringUtils.isNotBlank(recom.getUsageDosage())) {
                        Usage usage = JSONObject.parseObject(recom.getUsageDosage(), Usage.class);
                        String usages = usage.getTakeMode() + "；" + usage.getTakeTime();
                        sku.setUsages(usages);
                    }
                    if (sku.getBakup() == null) {
                        sku.setBakup("");
                    }
                    sku.setQuantity(recom.getPostsNum());
                    skus.add(sku);
                }
                // 是否已购,新加了状态，需要判断如果为1，则为已购买，其他情况为未购
                Integer buyStatus = null;
                RecomLiteVO recomVO = new RecomLiteVO(recom.getId(), recom.getPatientId(), recom.getCreatedAt(), buyStatus, recom.getInvalid());
                recomVO.setSkus(skus);
                recomVO.setOrderIdList(recomOrderMap.getOrDefault(recom.getId(), Lists.newArrayList()).stream().map(RecomOrderStatusVO::getOrderId).collect(toList()));
                recomVO.setExpireStatus(now.getTime() > recom.getExpireAt().getTime() ? MedicationRecom.INVALID_YES : MedicationRecom.INVALID_DEFAULT);
                recomVO.setStatus(recom.getStatus());
                recomVO.setRecomType(recom.getRecomType());
                liteVO.add(recomVO);
            }
            /**
             * 供应链四期平稳上线后下面代码即可删除,订单信息统一从上面逻辑查询即可
             */
            if (!healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderInfoDTO> orderInfoDTOList = null;
                try {
                    LOGGER.info("调用商城获取中药订单信息 param：{}", ChineseIds);
                    orderInfoDTOList = orderRemoteApi.getOrderByPrescriptionIds(ChineseIds, MedicationRecom.RECOM_TYPE_CHINESE);
                    LOGGER.info("调用商城获取中药订单信息成功 param：{}, result:{}", ChineseIds, orderInfoDTOList);
                } catch (Exception e) {
                    LOGGER.info("调用商城获取中药订单信息异常 param：{}", ChineseIds, e);
                }
                if (CollectionUtils.isEmpty(orderInfoDTOList)) {
                    LOGGER.info("调用商城获取中药订单信息为空！ param：{}", ChineseIds);
                    return;
                }
                Map<Long, List<OrderInfoDTO>> map = orderInfoDTOList.stream().collect(groupingBy(OrderInfoDTO::getPrescriptionId, toList()));
                liteVO.forEach(item -> {
                    if (item.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE && CollectionUtil.isEmpty(item.getOrderIdList())) {
                        if (Objects.isNull(map.get(item.getId()))) {
                            return;
                        }
                        item.setOrderIdList(Objects.isNull(map.get(item.getId())) ? map.get(item.getId()).stream().map(OrderInfoDTO::getOrderId).collect(toList()) : Lists.newArrayList());
                    }
                });
            }
        }
    }

    private void setHealthDetail(Set<Long> healthIds, List<DrHealthPrescription> recoms, List<RecomLiteVO> liteVO) {
        if (healthIds != null && healthIds.size() > 0) {
            Set<Long> selfIds = recoms.stream().filter(drHealthPrescription -> HealthMallConstant.SELF_PRODUCT_TYPE.equals(drHealthPrescription.getProductType())).map(DrHealthPrescription::getId).collect(toSet());
            Set<Long> thirdIds = recoms.stream().filter(drHealthPrescription -> HealthMallConstant.THIRD_PRODUCT_TYPE.equals(drHealthPrescription.getProductType())).map(DrHealthPrescription::getId).collect(toSet());
            Map<Long, List<DrHealthPrescriptionDetail>> recomMap = this.drHealthPrescriptionDetailDao.getHealthDetails(healthIds);
            Map<String, Set<Long>> param = new HashMap();
            param.put("selfIds", selfIds);
            param.put("thirdIds", thirdIds);
            List<RecomOrderStatusVO> recomOrderStatusVOList;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(recoms.stream().map(DrHealthPrescription::getId).collect(Collectors.toSet()), com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.HEALTH_TYPE.getCode());
                recomOrderStatusVOList = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
            } else {
                recomOrderStatusVOList = this.b2cFeignClient.healthOrderStatus(param);
            }
            Map<Long, List<RecomOrderStatusVO>> recomOrderMap =recomOrderStatusVOList.stream().collect(Collectors.groupingBy(RecomOrderStatusVO::getRecomId));
            for (DrHealthPrescription recom : recoms) {
                List<RecomSkuVO> skus = new ArrayList<>();
                List<DrHealthPrescriptionDetail> recomDetails = recomMap.get(recom.getId());
                if (recomDetails != null && recomDetails.size() > 0) {
                    RecomSkuVO sku = new RecomSkuVO();
                    recomDetails.forEach(s -> {
                        BeanUtils.copyProperties(s, sku);
                        sku.setPid(s.getProductId());
                        sku.setSkuId(s.getSkuId());
                        sku.setName(s.getSkuName());
                        sku.setQuantity(s.getQuantity());
                        if (sku.getBakup() == null) {
                            sku.setBakup("");
                        }
                        skus.add(sku);
                    });
                }
                // 是否已购,新加了状态，需要判断如果为1，则为已购买，其他情况为未购
                Integer buyStatus = null;
                RecomLiteVO recomVO = new RecomLiteVO(recom.getId(), recom.getPatientId(), recom.getCreatedAt(), buyStatus, 0);
                recomVO.setSkus(skus);
                recomVO.setOrderIdList(recomOrderMap.getOrDefault(recom.getId(), Lists.newArrayList()).stream().map(RecomOrderStatusVO::getOrderId).collect(toList()));
                recomVO.setStatus(recom.getStatus());
                recomVO.setInvalid(recom.getInvalid());
                recomVO.setInvalidAt(recom.getInvalidAt());
                recomVO.setExpireAt(recom.getExpireAt());
                recomVO.setExpireStatus(Objects.nonNull(recom.getExpireAt()) && recom.getExpireAt().before(new Date()) ? 1 : 0);
                liteVO.add(recomVO);
            }
        }
    }

    /**
     * 处理新版用药记录状态问题
     *
     * @param status
     * @param invalid
     * @return
     */
    private int getNewRecomBuyStatus(Integer status, Integer invalid) {
        //状态为空或者已下单时，按已未购买处理
        if (status == null || status == Constants.RecomStatusEunm.ALREADY_ORDER.getCode()) {
            status = Constants.RecomStatusEunm.NOT_BUY.getCode();
        }
        if (invalid != null && invalid == MedicationRecom.INVALID_YES) {
            status = Constants.RecomStatusEunm.ALREADY_INVALID.getCode();
        }
        return status;
    }

    @Override
    public List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end) {
        List<MedicationRecom> list = this.medicationRecomDao.getTimeLimitRecom(start, end, recomStatus);
        // 如果该时间段内，某患者有多次推荐记录，则只取第一次的推荐记录
        Map<Long, Integer> recomPatientMap = new HashMap<>();
        List<MedicationRecomBO> voList = new ArrayList<>();
        for (MedicationRecom medicationRecom : list) {
            Long patientId = medicationRecom.getPatientId();
            if (recomPatientMap.get(patientId) == null) {
                recomPatientMap.put(patientId, 1);
                MedicationRecomBO medicationRecomVO = new MedicationRecomBO();
                BeanUtil.copyProperties(medicationRecom, medicationRecomVO);
                voList.add(medicationRecomVO);
            }
        }
        return voList;
    }


    @Override
    public Set<Long> getRecomDoctorInviter(Set<Long> recomIds) {
        // 获取推荐单列表对应的医生
        List<MedicationRecom> recomList = this.medicationRecomDao.getMedicationRecomByIds(recomIds);
        Set<Long> doctorIdSet = new HashSet<>();
        if (recomList != null && recomList.size() > 0) {
            for (MedicationRecom recom : recomList) {
                doctorIdSet.add(recom.getDoctorId());
            }
        }
        return doctorIdSet;
    }


    @Override
    public List<MedicationRecomBO> getMedicationRecomByIds(Set<Long> ids) {
        List<MedicationRecomBO> medicationRecomListVO = new ArrayList<>();
        List<MedicationRecom> medicationRecom = this.medicationRecomDao.getMedicationRecomByIds(ids);
        List<DrMedicationRecomInfo> recomInfos = this.medicationRecomInfoDao.getRecomInfoByRecomIds(ids);
        if (CollectionUtils.isNotEmpty(medicationRecom)) {
            Map<Long, DrMedicationRecomInfo> recomInfoMap = recomInfos.stream().collect(toMap(DrMedicationRecomInfo::getRecommendId,
                    i -> i));

            medicationRecom.stream().forEach(s -> {
                MedicationRecomBO bo = new MedicationRecomBO();
                DrMedicationRecomInfo recomInfo = recomInfoMap.get(s.getId());
                BeanUtil.copyProperties(s, bo);
                if (recomInfo != null) {
                    bo.setDoctorName(recomInfo.getDoctorName());
                }
                this.setRewardAndMessageFlag(s, bo);
                medicationRecomListVO.add(bo);
            });
        }
        return medicationRecomListVO;
    }

    /**
     * 批量获取处方信息
     *
     * @param recomIds
     * @author liuqiuyi
     * @date 2023/2/15 15:36
     */
    @Override
    public List<MedicationRecomExtendBO> listRecom(Set<Long> recomIds) {
        LOGGER.info("invoke listRecom() param:{}", JSONUtil.toJsonStr(recomIds));
        if (CollectionUtils.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        // 1.查询基础信息
        List<MedicationRecom> medicationRecoms = this.medicationRecomDao.getMedicationRecomByIds(recomIds);
        if (CollectionUtils.isEmpty(medicationRecoms)) {
            LOGGER.info("未查询到处方信息,参数为:{}", JSONUtil.toJsonStr(recomIds));
            return Lists.newArrayList();
        }
        // 2.创建返回值
        List<MedicationRecomExtendBO> recomExtendBOList = Lists.newArrayListWithCapacity(medicationRecoms.size());
        medicationRecoms.forEach(medicationRecom -> recomExtendBOList.add(cn.hutool.core.bean.BeanUtil.copyProperties(medicationRecom, MedicationRecomExtendBO.class)));
        // 3.按照处方类型分组(中药暂时不考虑,后续会用到)
        Map<Integer, List<Long>> recomTypeRecomIdsMap = recomExtendBOList.stream().collect(groupingBy(MedicationRecomExtendBO::getRecomType, mapping(MedicationRecomExtendBO::getId, toList())));
        // 4.组装西药处方信息
        buildWesternRecommDiagnosis(recomTypeRecomIdsMap, recomExtendBOList);
        // 5.组装处方的sku信息
        buildWesternSkuDetailDTO(recomExtendBOList, recomIds);
        return recomExtendBOList;
    }

    private void buildWesternSkuDetailDTO(List<MedicationRecomExtendBO> recomExtendBOList, Set<Long> recomIds) {
        // 1.查询处方详情并分组
        Map<Long, List<MedicationRecomDetail>> recommIdRecommDetailListMap = medicationRecomDetailDao.getDetailsByRecomIds(recomIds).stream().collect(groupingBy(MedicationRecomDetail::getRecommendId));
        if (CollectionUtil.isEmpty(recommIdRecommDetailListMap)) {
            LOGGER.error("未找到处方详情，请检查数据！，处方id为：{}", JSONUtil.toJsonStr(recomIds));
            return;
        }
        recomExtendBOList.forEach(medicationRecomExtendBO -> {
            Long recommId = medicationRecomExtendBO.getId();
            List<MedicationRecomDetail> medicationRecomDetailList = recommIdRecommDetailListMap.getOrDefault(recommId, Lists.newArrayList());
            List<WesternSkuDetailDTO> westernSkuDetailList = Lists.newArrayListWithCapacity(medicationRecomDetailList.size());
            medicationRecomDetailList.forEach(medicationRecomDetail -> {
                WesternSkuDetailDTO skuDetailDTO = WesternSkuDetailDTO.builder()
                        .skuId(medicationRecomDetail.getSkuId())
                        .skuName(medicationRecomDetail.getName())
                        .quantity(medicationRecomDetail.getQuantity())
                        .dosageCycle(medicationRecomDetail.getDosageCycle())
                        .dosageCycleUnit(medicationRecomDetail.getDosageCycleUnit())
                        .dosageCount(medicationRecomDetail.getDosageCount())
                        .usageMethod(medicationRecomDetail.getUsageMethod())
                        .usageTime(medicationRecomDetail.getUsageTime())
                        .eachDosageCount(medicationRecomDetail.getEachDosageCount())
                        .eachDoseUnit(medicationRecomDetail.getEachDoseUnit())
                        .drugCycle(medicationRecomDetail.getDrugCycle())
                        .drugCycleUnit(medicationRecomDetail.getDrugCycleUnit())
                        .build();
                westernSkuDetailList.add(skuDetailDTO);
            });
            medicationRecomExtendBO.setWesternSkuDetailList(westernSkuDetailList);
        });
    }

    private void buildWesternRecommDiagnosis(Map<Integer, List<Long>> recomTypeRecomIdsMap, List<MedicationRecomExtendBO> recomExtendBOList) {
        if (!recomTypeRecomIdsMap.containsKey(MedicationRecom.RECOM_TYPE_WESTERN)) {
            LOGGER.info("当前不存在西药处方，不设值！处方id为：{}", JSONUtil.toJsonStr(recomTypeRecomIdsMap.values()));
            return;
        }
        List<Long> westernRecommIds = recomTypeRecomIdsMap.get(MedicationRecom.RECOM_TYPE_WESTERN);
        // 1.查询处方关联的诊断
        Map<Long, List<DrMedicationRecomDiagnosis>> recommIdDiagnosisListMap = medicationRecomDiagnosisDao.findByRecommendIdIn(westernRecommIds).stream().collect(groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        Map<Long, DrStandardDiagnosis> idDiagnosisMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(recommIdDiagnosisListMap.values())) {
            Set<Long> idSet = recommIdDiagnosisListMap.values().stream().flatMap(Collection::stream).map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(toSet());
            idDiagnosisMap = standardDiagnosisDao.findByIds(idSet).stream()
                    .collect(toMap(DrStandardDiagnosis::getId, dto -> dto, (v1, v2) -> v1));
        } else {
            LOGGER.info("当前处方没有诊断信息,处方ID为：{}", JSONUtil.toJsonStr(westernRecommIds));
        }
        // 2.查询处方总金额,西药处方需要从 detail 中计算得到
        Map<Long, Integer> recommIdTotalAmountMap = buildWesternRecommTotalAmount(westernRecommIds);
        // 组装诊断等参数
        for (MedicationRecomExtendBO medicationRecomExtendBO : recomExtendBOList) {
            // 组装总金额
            medicationRecomExtendBO.setOrderAmount(recommIdTotalAmountMap.get(medicationRecomExtendBO.getId()));
            // 判断 ucDoctorId 是否为空，如果为空，设置
            if (Objects.isNull(medicationRecomExtendBO.getUcDoctorId())) {
                Result<DoctorVO> doctorVoResult = doctorFacade.selectById(medicationRecomExtendBO.getDoctorId());
                if (Objects.isNull(doctorVoResult) || Objects.isNull(doctorVoResult.getData())) {
                    LOGGER.error("未获取到医生信息，doctorId为：{}", medicationRecomExtendBO.getDoctorId());
                    return;
                }
                medicationRecomExtendBO.setUcDoctorId(doctorVoResult.getData().getUcUserId());
            }
            if (!recommIdDiagnosisListMap.containsKey(medicationRecomExtendBO.getId())) {
                medicationRecomExtendBO.setWesternDiagnosisDetailList(Lists.newArrayList());
                return;
            }
            List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnosesList = recommIdDiagnosisListMap.get(medicationRecomExtendBO.getId());
            List<WesternDiagnosisDetailDTO> westernDiagnosisDetailList = Lists.newArrayListWithCapacity(drMedicationRecomDiagnosesList.size());
            for (DrMedicationRecomDiagnosis drMedicationRecomDiagnosis : drMedicationRecomDiagnosesList) {
                DrStandardDiagnosis standardDiagnosis = idDiagnosisMap.getOrDefault(drMedicationRecomDiagnosis.getDiagnosisId(), new DrStandardDiagnosis());
                WesternDiagnosisDetailDTO westernDiagnosisDetailDTO = cn.hutool.core.bean.BeanUtil.copyProperties(standardDiagnosis, WesternDiagnosisDetailDTO.class);
                westernDiagnosisDetailDTO.setDiagnosisId(standardDiagnosis.getId());
                westernDiagnosisDetailList.add(westernDiagnosisDetailDTO);
            }
            medicationRecomExtendBO.setWesternDiagnosisDetailList(westernDiagnosisDetailList);
        }
    }

    private Map<Long, Integer> buildWesternRecommTotalAmount(List<Long> westernRecommIds) {
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailDaoRecomDetails = medicationRecomDetailDao.getRecomDetails(westernRecommIds);
        if (org.springframework.util.CollectionUtils.isEmpty(medicationRecomDetailDaoRecomDetails)) {
            LOGGER.error("当前处方未找到detail详情信息，处方id为：{}", JSONUtil.toJsonStr(westernRecommIds));
            return Maps.newHashMap();
        }
        Map<Long, Integer> recommIdTotalAmountMap = Maps.newHashMapWithExpectedSize(medicationRecomDetailDaoRecomDetails.size());
        medicationRecomDetailDaoRecomDetails.forEach(((recommId, medicationRecomDetails) -> {
            Integer totalAmount = medicationRecomDetails.stream()
                    .map(medicationRecomDetail -> Objects.isNull(medicationRecomDetail.getQuantity()) ? 0 : medicationRecomDetail.getQuantity() * medicationRecomDetail.getSalePrice())
                    .reduce(0, Integer::sum);
            recommIdTotalAmountMap.put(recommId, totalAmount);
        }));
        return recommIdTotalAmountMap;
    }

    /**
     * 设置推荐病历数据收集是否奖励，是否发送通知
     * RecomServiceImpl.setRewardAndMessageFlag()
     *
     * @param recom
     * @param bo
     * @Author gongbaoqiang
     * @Date 2018年8月9日
     * @since 3.1.0
     */
    private void setRewardAndMessageFlag(MedicationRecom recom, MedicationRecomBO bo) {
        //病历数据收集状态为空时默认按同意收集计算，兼容老数据
        if (recom.getCollectStatus() == null || recom.getCollectStatus() == MedicationRecom.COLLECT_STATUS_AGREE) {
            bo.setRewardFlag(true);
            bo.setMessageFlag(true);
        } else if (recom.getCollectStatus() == MedicationRecom.COLLECT_STATUS_AGREE_NOT) {
            bo.setRewardFlag(false);
            bo.setMessageFlag(true);
        } else if (recom.getCollectStatus() == MedicationRecom.COLLECT_STATUS_NOT_TIPS) {
            bo.setRewardFlag(false);
            bo.setMessageFlag(false);
        }
    }


    @Override
    public PageVO<MedicationRecomPaBO> getRecomDrugList(Long patientId, Long doctorId, Long consultId, int page, int num) {
        // 结果集
        List<MedicationRecomPaBO> recomVOs = new ArrayList<>();

        Page<MedicationRecom> recomPage = this.medicationRecomDao.getRecomsByPatient(patientId, doctorId, consultId, page, num);

        // 推荐列表ids
        List<Long> recomIds = new ArrayList<>();
        for (MedicationRecom recom : recomPage.getResult()) {
            // 处理推荐id，统一查推荐明细备用
            recomIds.add(recom.getId());
            // 推荐VO
            MedicationRecomPaBO recomVO = new MedicationRecomPaBO();

            recomVO.setRecomTime(DateUtil.formatDate(recom.getCreatedAt(), DateUtil.DATE_TIME_FORMAT));
            recomVO.setPatientId(recom.getPatientId());
            recomVO.setDoctorId(recom.getDoctorId());
            recomVO.setRecomId(recom.getId());
            recomVO.setDiagnosis(recom.getDiagnosis());// 处方笺临床诊断
            recomVOs.add(recomVO);
        }

        if (recomIds.size() > 0) { // 有结果集，处理明细
            // 根据推荐id获取药品详情，每个推荐id的详情列表不会为null
            Map<Long, List<MedicationRecomDetail>> recomItems = this.medicationRecomDetailDao.getRecomDetails(recomIds);
            for (MedicationRecomPaBO recomVO : recomVOs) { // 处理推荐记录的药品信息
                // 药品列表
                List<MedicationRecomItemPaBO> items = new ArrayList<>();
                for (MedicationRecomDetail item : recomItems.get(recomVO.getRecomId())) {// 每个推荐都有详情list，没有数据为空数组，不会为null
                    MedicationRecomItemPaBO itemVO = new MedicationRecomItemPaBO();
                    BeanUtils.copyProperties(item, itemVO);
                    items.add(itemVO);
                }
                recomVO.setItems(items);
            }
        }
        return CustomizedPageConvertor.pageConvert(recomPage, recomVOs);
    }

    @Override
    public void saveCrmRecomConfirm(Long recomId, String pharmacistName, Long time, Integer status, String desc) throws BusinessException {

        MedicationRecom recom = this.medicationRecomDao.getByLock(recomId);
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomIdWrite(recomId);
        if (null == recom || null == recomInfo) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        if (DrMedicationRecomInfo.CHECKING_STATUS_IN != recomInfo.getCheckingStatus()) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_NOT_NEED_AUDIT);
        }
        if (MedicationRecom.FORCE_RECOM_STATUS_NOT_SEND == recom.getForceRecom()) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_WAIT_SEND);
        }

        String checkingDesc = "";
        switch (status) {
            case DrMedicationRecomInfo.CHECKING_STATUS_NOT_PASS:
                checkingDesc = DrMedicationRecomInfo.CHECKING_NOT_PASS_DESC.concat(StringUtils.isNotEmpty(desc) ? desc : "");
                recomInfo.setCheckingDesc(checkingDesc);
                recomInfo.setPharmacistSignTime(new Date(time));
                recom.setExpireAt(recom.getCreatedAt());
                break;

            case DrMedicationRecomInfo.CHECKING_STATUS_PASS:
                //人工审核通过，设置用药推荐有效期为当前时间 + 推药有效期配置
                recom.setExpireAt(new Date(time + MEDICATION_RECOM_EXPIRATION));
                checkingDesc = DrMedicationRecomInfo.CHECKING_PASS_DESC;
                recomInfo.setCheckingDesc(checkingDesc);
                // 审核通过，医生已签名, 且药师电子签名开启,则更新药师签名状态、签名时间
                if (recomInfo.getDoctorSignStatus() == DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE
                        && recomInfo.getPharmacistSignConfig() == DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_ON) {
                    recomInfo.setPharmacistSignStatus(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_DONE);
                    recomInfo.setPharmacistName(pharmacistName);
                    if (null == recomInfo.getPharmacistSignTime()) {
                        recomInfo.setPharmacistSignTime(new Date(time));
                    }
                }
                break;
            default:
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        recom.setChangedAt(new Date(time));
        medicationRecomDao.update(recom);
        recomInfo.setCheckingStatus(status);
        recomInfo.setChangedAt(new Date(time));

        this.medicationRecomInfoDao.update(recomInfo);

        // 处方审核通过创建未购提醒任务
        if (status == DrMedicationRecomInfo.CHECKING_STATUS_PASS) {
            // 设置未购提醒
            this.buyNoticeService.unbuyNotice(recomId, 1);
            recomNotBuyRemind(recomId);
            recomUtil.addToCart(recom);
            recomUtil.recomUseNumAccumulation(recom);
        }

        //药师审核新的发送逻辑

        // 获取诊断信息  （智能处方优化迭代，增加了诊断备注信息）
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recom.getId());
        List<String> diagnosisNames = Lists.newArrayListWithCapacity(recomDiagnosisList.size());
        List<DiagnosisRecomBO> diagnosisInfoList = Lists.newArrayListWithCapacity(recomDiagnosisList.size());
        recomDiagnosisList.forEach(recomDiagnosis -> {
            diagnosisNames.add(recomDiagnosis.getName());
            DiagnosisRecomBO recomBO = new DiagnosisRecomBO();
            recomBO.setDiagnosisName(recomDiagnosis.getName());
            recomBO.setRemark(recomDiagnosis.getRemark());
            diagnosisInfoList.add(recomBO);
        });

        Integer businessType = 0;

        CustomMessagePatientDoctorDTO messageBody = new CustomMessagePatientDoctorDTO();
        messageBody.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageBody.setFrom(String.valueOf(recom.getUcDoctorId()));
        messageBody.setFromType(UserTypeEnum.DOCTOR);
        messageBody.setPatientId(recom.getUcPatientId());
        messageBody.setDoctorId(recom.getUcDoctorId());
        if (Objects.equals(MedicationRecom.RECOM_TYPE_WESTERN, recom.getRecomType())) {
            //发西药消息
            businessType = DrMedicationRecomInfo.CHECKING_STATUS_PASS == status ? MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType() : MsgTypeEnum.WESTERN_RECOMMEND_NOT_PASS.getBusinessType();
            messageBody.setMsgType(businessType);
            List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);
            List<RecommandDrugItem> items = new ArrayList<>();
            detail.forEach(r -> {
                RecommandDrugItem recommandDrugItem = new RecommandDrugItem();
                recommandDrugItem.setProductId(r.getPid());
                recommandDrugItem.setSkuId(r.getSkuId());
                recommandDrugItem.setProductName(r.getName());
                recommandDrugItem.setQuantity(r.getQuantity());
                recommandDrugItem.setUsage(r.getUsages());
                recommandDrugItem.setBakup(r.getBakup());
                items.add(recommandDrugItem);
            });
            String itemsJson = JSONArray.parseArray(JSON.toJSONString(items)).toString();
            String diagnosisInfoListJson = JSONArray.parseArray(JSON.toJSONString(diagnosisInfoList)).toString();
            RecommandDrug recommandDrug = RecommandDrug.builder()
                    .recommandId(recom.getId())
                    .requireId(recom.getRequireId())
                    .recommandStatus(DrMedicationRecomInfo.CHECKING_STATUS_PASS == status ? DrMedicationRecomInfo.CHECKING_STATUS_PASS : DrMedicationRecomInfo.CHECKING_STATUS_NOT_PASS)
                    .showPublicFee(recomInfo.getShowPublicFee())
                    .items(itemsJson)
                    .invalid(recom.getInvalid())
                    .diagnosis(StringUtils.join(diagnosisNames, ","))
                    .diagnosisInfoList(diagnosisInfoListJson)
                    .auditDesc(checkingDesc)
                    .build();
            String jsonStr = JSONObject.toJSONString(recommandDrug);
            Map paramMap = JSONObject.parseObject(jsonStr);
            messageBody.setData(paramMap);
        } else {
            //发中药消息
            businessType = DrMedicationRecomInfo.CHECKING_STATUS_PASS == status ? MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType() : MsgTypeEnum.CHINESE_RECOMMEND_NOT_PASS.getBusinessType();
            messageBody.setMsgType(businessType);
            String medicineDetail = recom.getMedicineDetail();
            List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicineDetail, MedicineDetail.class);
            List<RecommandDrugChineseItem> chineseItems = new ArrayList<>();
            medicineDetails.forEach(r -> {
                RecommandDrugChineseItem recommandDrugChineseItem = new RecommandDrugChineseItem();
                recommandDrugChineseItem.setId(r.getId());
                recommandDrugChineseItem.setName(r.getName());
                recommandDrugChineseItem.setGram(r.getDecoctionGram());
                recommandDrugChineseItem.setPrice(r.getPrice());
                chineseItems.add(recommandDrugChineseItem);
            });
            String chineseItemsJson = JSONArray.parseArray(JSON.toJSONString(chineseItems)).toString();
            RecommandDrugChinese recommandDrugChinese = RecommandDrugChinese.builder()
                    .recommandId(recom.getId())
                    .requireId(recom.getRequireId())
                    .recommandStatus(DrMedicationRecomInfo.CHECKING_STATUS_PASS == status ? DrMedicationRecomInfo.CHECKING_STATUS_PASS : DrMedicationRecomInfo.CHECKING_STATUS_NOT_PASS)
                    .showPublicFee(recomInfo.getShowPublicFee())
                    .items(chineseItemsJson)
                    .summation(recom.getSummation())
                    .taboo(recom.getTaboo())
                    .usage(recom.getUsageDosage())
                    .advice(recom.getAdvice())
                    .prescriptionAmount(String.valueOf(new BigDecimal(recom.getPrescriptionAmount()).divide(new BigDecimal(100))))
                    .invalid(recom.getInvalid())
                    .auditDesc(checkingDesc)
                    .build();
            String jsonStr = JSONObject.toJSONString(recommandDrugChinese);
            Map paramMap = JSONObject.parseObject(jsonStr);
            messageBody.setData(paramMap);
        }
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(messageBody);
        LOGGER.info("药师审核处方IM消息,code:{},data:{},msg:{}", msgVOCommonResponse.getCode(), msgVOCommonResponse.getData(), msgVOCommonResponse.getMsg());
        MedicalRecordDoctorBO mrdBO = emrFeignClient.getDrCaseByRecomId(recom.getId());
        if (DrMedicationRecomInfo.CHECKING_STATUS_PASS == status) {
            if (mrdBO != null) {
                // 更新病历状态-2.19需求
                try {
                    emrFeignClient.updateDrCase(mrdBO.getRecordId());
                } catch (Exception e) {
                    LOGGER.info("更新病历状态异常,message:{}", e.getMessage());
                    throw new BusinessException(ExceptionCodes.FAILED);
                }
            } else {
                // 异步请求保存诊疗记录 modified by guoping since 2.18 原先同步到搜索服务改为同步到病例服务
                MedicalRecordBO medicalRecordBO = this.recomCreaterService.buildSyncMedicalRecordBO(recomInfo, recom);
                if (Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, recom.getRecomType())) {
                    medicalRecordBO.setChineseMedicine(1);
                }
                LOGGER.info("处方审核同步到病例服务:medicalRecordBO={}", medicalRecordBO.toString());
                emrFeignClient.addMedicalRecord(medicalRecordBO);
            }
        }
    }

    @Override
    public void updateOrderRecom(RecomOrderInfoBO orderInfoBO) throws BusinessException {
        List<RecomInfoParamBO> recomInfoParams = orderInfoBO.getRecomInfo();
        if (CollectionUtils.isEmpty(recomInfoParams)) {
            LOGGER.error("订单回调同步推荐状态失败，推荐信息为空：orderInfoBO=" + orderInfoBO.toString());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Integer buyStatus = orderInfoBO.getBuyStatus();
        if (buyStatus == null) {
            LOGGER.error("订单回调同步推荐状态失败，推荐购买状态为空：orderInfoBO=" + orderInfoBO.toString());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 推荐ID(参数有重复)
        Set<Long> recomIdSet = recomInfoParams.stream().map(RecomInfoParamBO::getRecommendId).collect(toSet());
        Map<Long, Integer> recomIdTypeMap = recomInfoParams.stream().collect(toMap(RecomInfoParamBO::getRecommendId, RecomInfoParamBO::getType, (t1, t2) -> t2));
        for (Long recomId : recomIdSet) {
            Set<Long> recomIds = new HashSet<>();
            recomIds.add(recomId);
            this.medicationRecomDao.updateRecomStatus(recomIds, recomIdTypeMap.get(recomId));
        }

        //已下单未支付调用不发送通知
        if (buyStatus == Constants.RecomStatusEunm.ALREADY_ORDER.getCode()) {
            return;
        }
        List<DrMedicationRecomInfo> recomInfoList = this.medicationRecomInfoDao.getRecomInfoByRecomIds(recomIdSet);
        RecomBuyNotifyParamBO notifyParamBO = new RecomBuyNotifyParamBO();
        List<RecomInfoParamBO> paramList = new ArrayList<>();
        RecomInfoParamBO recomInfoBO;
        for (DrMedicationRecomInfo recomInfo : recomInfoList) {
            recomInfoBO = new RecomInfoParamBO();
            recomInfoBO.setDoctorId(recomInfo.getDoctorId());
            recomInfoBO.setPatientName(recomInfo.getPatientName());
            recomInfoBO.setRecommendId(recomInfo.getRecommendId());
            //每个处方购买状态可能不同
            buyStatus = recomIdTypeMap.get(recomInfo.getRecommendId());
            //判断是那种类型消息：少购买、已购买、已取消
            if (buyStatus == Constants.RecomStatusEunm.ALREADY_BUY.getCode()) {
                recomInfoBO.setType(RecomInfoParamBO.TEMPLATE_TYPE_RECOMMEND_ALLBUY);   //全购买
                // 删除未购提醒
                this.buyNoticeService.removeTask(recomInfo.getRecommendId());

            } else if (buyStatus == Constants.RecomStatusEunm.PART_BUY.getCode()) {
                recomInfoBO.setType(RecomInfoParamBO.TEMPLATE_TYPE_RECOMMEND_PARTBUY);  //少购买
            } else if (buyStatus == Constants.RecomStatusEunm.ALREADY_CANCEL.getCode()) {
                recomInfoBO.setType(RecomInfoParamBO.TEMPLATE_TYPE_RECOMMEND_CANCELBUY);  //已取消
            }
            paramList.add(recomInfoBO);
        }
        if (CollectionUtils.isNotEmpty(paramList)) {
            notifyParamBO.setRecomInfoList(paramList);
            LOGGER.info("发送购买通知：notifyParamBO=" + notifyParamBO.toString());
            doctorFeignClient.sendBuyNotify(notifyParamBO);
        }
    }

    @Override
    public void updateRefundRecom(MedicationRecomBO medicationRecomBO) throws BusinessException {
        medicationRecomDao.updateRefundRecom(medicationRecomBO);
        LOGGER.info("更新售后状态完成：medicationRecomBO=" + medicationRecomBO.toString());
    }

    @Override
    public void updateRefundRecomBySn(Collection<PrescriptionPostsaleStatusDTO> dtoList) {
        for (PrescriptionPostsaleStatusDTO dto : dtoList) {
            medicationRecomDao.updateRefundRecomBySn(dto);
            LOGGER.info("更新售后状态完成：PrescriptionPostsaleStatusDTO:{}", dto);
            try {
                instanceRelationService.updatePostSaleStateByInstanceSn(dto.getPrescriptionSn(), dto.getStatus());
            } catch (Exception e) {
                LOGGER.error("处方实例关联关系售后状态维护异常,dto:{},e:{}", dto, e);
            }
        }
    }

    @Override
    public void updateRefundRecomById(Collection<PrescriptionPostsaleStatusDTO> dtoList) {
        for (PrescriptionPostsaleStatusDTO dto : dtoList) {
            medicationRecomDao.updateRefundRecomById(dto);
            LOGGER.info("更新售后状态完成：PrescriptionPostsaleStatusDTO:{}", dto);
            try {
                instanceRelationService.updatePostSaleStateByInstanceId(dto.getPrescriptionId(), dto.getStatus());
            } catch (Exception e) {
                LOGGER.error("处方实例关联关系售后状态维护异常,dto:{},e:{}", dto, e);
            }
        }
    }

    @Override
    public List<DrPointPrescriptionBO> getPrescriptionList(Long orderId, Long doctorId, String recomIds) {
        List<DrPointPrescriptionBO> list = new ArrayList<>();

        Set<Long> recommendIds = StringUtil.convertLongStr2Set(recomIds, ",");
        // 推荐单信息
        List<MedicationRecom> recomList = this.medicationRecomDao.getMedicationRecomByIds(recommendIds);
        if (recomList == null || recomList.isEmpty()) {
            LOGGER.warn("推荐单信息为空，recommendIds：{}, orderId={}, doctorId={}", recommendIds, orderId, doctorId);
            return list;
        }

        // 推荐单详情
        Map<Long, List<MedicationRecomDetail>> recomDetailsMap = this.medicationRecomDetailDao.getRecomDetails(recommendIds);

        for (MedicationRecom medicationRecom : recomList) {
            DrPointPrescriptionBO prescription = new DrPointPrescriptionBO();
            Long recommendId = medicationRecom.getId();
            prescription.setRecomId(recommendId);
            prescription.setDiagnosis(medicationRecom.getDiagnosis());
            // 处方笺药品列表
            List<MedicationRecomDetail> recomDetailList = recomDetailsMap.get(recommendId);
            List<MedicationRecomItemBO> items = this.handleRecomItems(recomDetailList);
            prescription.setItems(items);
            list.add(prescription);
        }

        return list;
    }

    /**
     * 推荐单详情
     * RecomServiceImpl.handleRecomItems()
     *
     * @param recomDetailList
     * @return
     * @Author wangchuan
     * @Date 2017年12月19日
     * @since 2.14.0
     */

    private List<MedicationRecomItemBO> handleRecomItems(List<MedicationRecomDetail> recomDetailList) {
        List<MedicationRecomItemBO> items = new ArrayList<>();
        if (recomDetailList == null || recomDetailList.isEmpty()) {
            return items;
        }

        for (MedicationRecomDetail recomDetail : recomDetailList) {
            MedicationRecomItemBO item = new MedicationRecomItemBO();
            item.setPid(recomDetail.getPid());
            item.setSkuId(recomDetail.getSkuId());
            item.setName(recomDetail.getName());
            item.setCommonName(recomDetail.getCommonName());
            item.setQuantity(recomDetail.getQuantity());
            item.setUsages(recomDetail.getUsages());
            item.setBackup(recomDetail.getBakup());
            items.add(item);
        }

        return items;
    }

    @Override
    public PageVO<RecomLiteVO> getRecomSearchPage(Long doctorId, String key, PageParamVO pageVO, boolean showPartBuy) throws BusinessException {

        // 1.获取医生患者ID列表，以及名称对应关系
        if (StringUtils.isNotBlank(key)) {
            if (EmojiUtil.containsEmoji(key)) {
                return new PageVO<>();
            }
            key = EmojiUtil.transferredMeaning(key);
        }
        Map<Long, PatientNameVO> patientNames = doctorFeignClient.getPaientNames(doctorId, key);

        if (MapUtils.isEmpty(patientNames)) {
            LOGGER.warn("[查询推荐记录] getRecomSearchPage info ; 医生对应患者信息获取为空 : doctorId={},key={},pageVO={}", doctorId, key, pageVO);
            return new PageVO<>();
        }
        // 2.查询推荐记录
        Set<Long> patientIdSet = patientNames.keySet();
        Page<MedicationRecom> recomPage = this.medicationRecomDao.getRecomsByPage(doctorId, patientIdSet, pageVO);

        // 3.转换推荐记录
        Set<Long> recomIds = new HashSet<>();
        for (MedicationRecom recom : recomPage.getResult()) {
            recomIds.add(recom.getId());
        }

        List<RecomLiteVO> liteVO = new ArrayList<>();

        // 4.转换推荐记录、设置推荐概要
        this.setRecomDetail(recomIds, recomPage.getResult(), liteVO, showPartBuy);

        // 5.处理推荐列表患者昵称
        this.handleRecomLite(liteVO, patientNames);
        return CustomizedPageConvertor.pageConvert(recomPage, liteVO);
    }


    @Override
    public PageVO<RecomLiteVO> getRecomSearchPageByBuyStatus(Long doctorId, String key, PageParamVO pageVO, Integer buyStatus, boolean showPartBuy) throws BusinessException {

        // 1.获取医生患者ID列表，以及名称对应关系
        if (StringUtils.isNotBlank(key)) {
            if (EmojiUtil.containsEmoji(key)) {
                return new PageVO<>();
            }
            key = EmojiUtil.transferredMeaning(key);
        }
        Map<Long, PatientNameVO> patientNames = doctorFeignClient.getPaientNames(doctorId, key);

        if (MapUtils.isEmpty(patientNames)) {
            LOGGER.warn("[查询推荐记录] getRecomSearchPage info ; 医生对应患者信息获取为空 : doctorId={},key={},pageVO={}", doctorId, key, pageVO);
            return new PageVO<>();
        }
        // 2.查询推荐记录
        Set<Long> patientIdSet = patientNames.keySet();
        Page<MedicationRecom> recomPage = this.medicationRecomDao.getRecomsByPageByBuyStatus(doctorId, patientIdSet, buyStatus, pageVO);

        // 3.转换推荐记录
        Set<Long> recomIds = new HashSet<>();
        for (MedicationRecom recom : recomPage.getResult()) {
            recomIds.add(recom.getId());
        }

        List<RecomLiteVO> liteVO = new ArrayList<>();

        // 4.转换推荐记录、设置推荐概要
        this.setRecomDetail(recomIds, recomPage.getResult(), liteVO, showPartBuy);

        // 5.处理推荐列表患者昵称
        this.handleRecomLite(liteVO, patientNames);
        this.handleRecomAuditStatus(liteVO, recomIds);
        return CustomizedPageConvertor.pageConvert(recomPage, liteVO);
    }

    /**
     * 处理推荐列表患者昵称
     * MedicationRecomServiceImpl.handleRecomLite()
     *
     * @param recoms
     * @param paNameMap
     * @Author guoyongxiang
     * @Date 2016年3月1日
     * @since 2.2.0
     */
    private void handleRecomLite(List<RecomLiteVO> recoms, Map<Long, PatientNameVO> paNameMap) {
        for (RecomLiteVO recom : recoms) {
            PatientNameVO paNameVO = paNameMap.get(recom.getPatientId());
            // 如果患者姓名为空则取昵称
            String name = "";
            String remarkName = "";
            String headUrl = "";
            if (paNameVO != null) {
                name = "".equals(paNameVO.getName()) ? paNameVO.getNickname() : paNameVO.getName();
                remarkName = paNameVO.getRemarkName();
                headUrl = paNameVO.getHeadUrl();
            }
            recom.setName(name);
            recom.setRemarkName(remarkName);
            recom.setHeadUrl(headUrl);
        }

        List<RecomLiteVO> missingNameList = recoms.stream()
                .filter(r -> StrUtil.isEmpty(r.getName()) && StrUtil.isEmpty(r.getRemarkName()))
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(missingNameList)) {
            Set<Long> recomIds = missingNameList.stream().map(RecomLiteVO::getId).collect(Collectors.toSet());

            List<DrMedicationRecomInfo> recomInfos = medicationRecomInfoDao.getRecomInfoByRecomIds(recomIds);
            Map<Long, DrMedicationRecomInfo> recomInfoMap = recomInfos.stream()
                    .collect(Collectors.toMap(DrMedicationRecomInfo::getRecommendId, Function.identity()));

            missingNameList.forEach(r -> Optional.ofNullable(recomInfoMap.get(r.getId()))
                    .map(DrMedicationRecomInfo::getPatientName).ifPresent(r::setName));
        }

    }

    private void handleRecomAuditStatus(List<RecomLiteVO> recoms, Set<Long> recomIds) {
        List<RecomAuditLog> recomAuditLogList = recomAuditLogDao.findByRecomIds(recomIds);
        Map<Long, Integer> recomAuditStatus = recomAuditLogList.stream().collect(toMap(RecomAuditLog::getRecomId, RecomAuditLog::getStatus));
        recoms.forEach(s -> {
            s.setAuditStatus(recomAuditStatus.get(s.getId()));
        });
    }

    @Override
    public RecomDetailVO getRecomSearchDetail(Long recomId, Long doctorId, boolean showPartBuy) throws BusinessException {

        RecomDetailVO detailVO = new RecomDetailVO();

        MedicationRecom recom = this.medicationRecomDao.get(recomId);
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        if (recom == null) {
            LOGGER.warn("[获取用药记录详情] getRecomSearchDetail error ; 推荐ID不存在ID : recomId={}" + recomId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        RecomUserInfoBO userInfo = this.remoter.getUserInfo(recom.getDoctorId(), recom.getPatientId(), true);
        if (null == userInfo || null == userInfo.getDoctor() || null == userInfo.getPatient()) {
            LOGGER.warn("[获取用药记录详情] getRecomSearchDetail error ; 用户信息异常 : recomId={},doctorId={},patientId={}", recomId, recom.getDoctorId(),
                    recom.getPatientId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomPatientBO patientDTO = userInfo.getPatient();
        // 这里要先校验医患关系
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, recom.getPatientId());
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.PATIENT_RELATION_DELETE);
        }
        // 构建sku信息
        List<RecomSkuVO> skuList = new ArrayList<>();
        int totalSalePrice = this.buildSkuInfo(recomId, recom, skuList, showPartBuy);

        // 推荐用户信息V2.9版本前后用户数据兼容
        Integer patientAge;
        String patientGenderStr;
        String patientName;
        String patientAgeUnit;
        if (null != recomInfo) {
            patientAge = recomInfo.getPatientAge();
            patientGenderStr = patientDTO.getGenderStr(recomInfo.getPatientGender());
            patientName = recomInfo.getPatientName();
            patientAgeUnit = StringUtils.isNotEmpty(recomInfo.getPatientAgeUnit()) ? recomInfo.getPatientAgeUnit() : AgeUnitEunm.YEAR.getUnit();
        } else {
            patientAge = patientDTO.getAge();
            patientGenderStr = patientDTO.getGenderStr();
            patientName = patientDTO.getName();
            patientAgeUnit = patientAge != null ? AgeUnitEunm.YEAR.getUnit() : "";
        }

        String selfAge = patientDTO.getAge() != null ? patientDTO.getAge() + AgeUnitEunm.YEAR.getUnit() : "";
        String selfGenderStr = patientDTO.getGenderStr();
        String selfName = patientDTO.getName();

        detailVO.setSelfName(selfName);
        detailVO.setSelfAge(selfAge);
        detailVO.setSelfGender(selfGenderStr);
        detailVO.setAge(patientAge);
        detailVO.setPatientAgeUnit(patientAgeUnit);
        detailVO.setGender(patientGenderStr);
        detailVO.setPatientName(patientName);
        detailVO.setHeadUrl(patientDTO.getHeadUrl());
        detailVO.setPatientId(recom.getPatientId());
        //todo:当前取时的固化价格，需要调整为按购买区分：已购买取下单价格，未购买取实时价格
        detailVO.setTotalSalePrice(totalSalePrice);
        detailVO.setCreatedAt(recom.getCreatedAt());
        detailVO.setSkus(skuList);
        //新处理逻辑：显示少购买、已取消、已作废处方——【医生端V3.4.0-by gongbaoqiang】
        Integer buyStatus = this.getNewRecomBuyStatus(recom.getStatus(), recom.getInvalid());
        detailVO.setStatus(buyStatus);
        detailVO.setStatusInfo(Constants.RecomStatusEunm.valuesOf(buyStatus).getInfo());
        return detailVO;
    }

    @Override
    public PageVO getHealthSearchPage(Long doctorId, String key, Integer buyStatus, PageParamVO pageVO, String _v) throws BusinessException {
        // 1.获取医生患者ID列表，以及名称对应关系
        if (StringUtils.isNotBlank(key)) {
            if (EmojiUtil.containsEmoji(key)) {
                return new PageVO<>();
            }
            key = EmojiUtil.transferredMeaning(key);
        }
        boolean showNotBuyStatus = false;
        //v2.2.7版本之上才返回，已下单未购
        showNotBuyStatus = Integer.parseInt(_v.replace(".", "")) > 226;
        Map<Long, PatientNameVO> patientNames = doctorFeignClient.getPaientNames(doctorId, key);

        if (MapUtils.isEmpty(patientNames)) {
            LOGGER.warn("[查询推荐记录] getRecomSearchPage info ; 医生对应患者信息获取为空 : doctorId={},key={},pageVO={}", doctorId, key, pageVO);
            return new PageVO<>();
        }

        Set status = new HashSet();
        //未购买
        if (buyStatus == CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY) {
            status.add(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY);
            if (showNotBuyStatus) {
                status.add(CommonConstant.DOCTOR_RECOM_STATUS_FINISH);
            }
        } else {
            status.add(CommonConstant.DOCTOR_RECOM_STATUS_PAID);
            status.add(Constants.RecomStatusEunm.ALREADY_CANCEL.getCode());
        }
        // 2.查询健康辅助方开方记录
        Set<Long> patientIdSet = patientNames.keySet();
        QueryWrapper<DrHealthPrescription> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DrHealthPrescription::getDoctorId, doctorId)
                .in(DrHealthPrescription::getPatientId, patientIdSet)
                .in(DrHealthPrescription::getStatus, status)
                .orderByDesc(DrHealthPrescription::getId);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page(pageVO.getPage(), pageVO.getNum());
        IPage<DrHealthPrescription> iPage = healthPrescriptionMapper.selectPage(page, wrapper);
        List<DrHealthPrescription> records = iPage.getRecords();
        Set<Long> healthIds = records.stream().map(DrHealthPrescription::getId).collect(toSet());
        List<RecomLiteVO> liteVO = new ArrayList<>();
        // 4.转换推荐记录、设置推荐概要
        this.setHealthDetail(healthIds, records, liteVO);
        // 5.处理推荐列表患者昵称
        this.handleRecomLite(liteVO, patientNames);
        // 6.设置联合处方的标识和业务类型标识
        buildParentSnAndAuditStatusAndPolicyBusinessCodeList(liteVO, Lists.newArrayList(healthIds));
        // 7.查询治疗方案or用药建议
        buildUnionPrescriptionInnerType(liteVO);
        return PageVO.newBuilder().pageNo(pageVO.getPage()).pageSize(pageVO.getNum()).totalCount((int) iPage.getTotal()).result(liteVO).offset((int) iPage.offset()).build();
    }

    private void buildUnionPrescriptionInnerType(List<RecomLiteVO> liteVO) {
        Set<String> parentSnList = liteVO.stream().map(RecomLiteVO::getParentSn).filter(ObjectUtil::isNotNull).collect(toSet());
        if (CollectionUtil.isEmpty(parentSnList)) {
            return;
        }
        Map<String, Integer> unionPrescriptionInnerTypeMap = recomUtil.queryUnionPrescriptionInnerType(parentSnList);
        if (ObjectUtil.isNotEmpty(unionPrescriptionInnerTypeMap)) {
            liteVO.forEach(recomVO -> {
                recomVO.setUnionPrescriptionInnerType(unionPrescriptionInnerTypeMap.get(recomVO.getParentSn()));
            });
        }
    }

    private void buildParentSnAndAuditStatusAndPolicyBusinessCodeList(List<RecomLiteVO> liteVO, List<Long> prescriptionIds) {
        // 1.查询联合处方的信息
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().healthInstanceIdList(prescriptionIds).build();
        Map<Long, String> instanceIdParentSnMap = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest).stream()
                .collect(toMap(PrescriptionSimpleInstanceBO::getInstanceId, PrescriptionSimpleInstanceBO::getParentSn, (v1, v2) -> v1));
        // 2.查询业务类型
        Map<Long, List<PrescriptionInstanceMedicationPolicy>> instanceIdPolicyListMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceIdList(prescriptionIds, MedicationRecom.RECOM_TYPE_HEALTH)
                .stream().collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceId));
        // 3.组装数据
        liteVO.forEach(healthPrescriptionProductVO -> {
            healthPrescriptionProductVO.setRecomType(MedicationRecom.RECOM_TYPE_HEALTH);
            healthPrescriptionProductVO.setParentSn(instanceIdParentSnMap.get(healthPrescriptionProductVO.getId()));
            // ios端会取这个字段，健康辅助方不需要审核，所以这里直接设值为1
            healthPrescriptionProductVO.setAuditStatus(1);
            // 业务类型
            Set<Integer> policyBusinessCodeList = instanceIdPolicyListMap.getOrDefault(healthPrescriptionProductVO.getId(), Lists.newArrayList())
                    .stream().map(PrescriptionInstanceMedicationPolicy::getBusinessType).collect(toSet());
            healthPrescriptionProductVO.setPolicyBusinessCodeList(policyBusinessCodeList);
        });
    }

    @Override
    public RecomDetailVO getHealthSearchDetail(Long healthId, Long doctorId) throws BusinessException {
        RecomDetailVO detailVO = new RecomDetailVO();
        DrHealthPrescription prescription = this.healthPrescriptionMapper.selectById(healthId);
        if (prescription == null) {
            LOGGER.warn("[获取健康辅助方详情] getHealthSearchDetail error ; 辅助方ID : healthId={}" + healthId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(prescription.getDoctorId(), prescription.getPatientId(), true);
        if (null == userInfo || null == userInfo.getDoctor() || null == userInfo.getPatient()) {
            LOGGER.warn("[获取健康辅助方详情] getHealthSearchDetail error ; 用户信息异常 : recomId={},doctorId={},patientId={}", healthId, prescription.getDoctorId(),
                    prescription.getPatientId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomPatientBO patientDTO = userInfo.getPatient();
        // 这里要先校验医患关系
        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, prescription.getPatientId());
        Object doctorPatientRelation = RedisUtil.valueOps().getObject(doctorPatientRelationRedisKey);
        if (doctorPatientRelation != null && doctorPatientRelation.equals(DoctorPatientRelation.RELATION_FLAG_DELETE)) {
            throw new BusinessException(ExceptionCodes.PATIENT_RELATION_DELETE);
        }
        // 构建sku信息
        List<RecomSkuVO> skuList = new ArrayList<>();
        int totalSalePrice = this.buildHealthSkuInfo(healthId, skuList);

        // 推荐用户信息V2.9版本前后用户数据兼容
        Integer patientAge;
        String patientGenderStr;
        String patientName;
        String patientAgeUnit;
        if (null != prescription) {
            patientAge = prescription.getPatientAge();
            patientGenderStr = patientDTO.getGenderStr(prescription.getPatientGender());
            patientName = prescription.getPatientName();
            patientAgeUnit = StringUtils.isNotEmpty(prescription.getPatientAgeUnit()) ? prescription.getPatientAgeUnit() : AgeUnitEunm.YEAR.getUnit();
        } else {
            patientAge = patientDTO.getAge();
            patientGenderStr = patientDTO.getGenderStr();
            patientName = patientDTO.getName();
            patientAgeUnit = patientAge != null ? AgeUnitEunm.YEAR.getUnit() : "";
        }

        String selfAge = patientDTO.getAge() != null ? patientDTO.getAge() + AgeUnitEunm.YEAR.getUnit() : "";
        String selfGenderStr = patientDTO.getGenderStr();
        String selfName = patientDTO.getName();

        detailVO.setSelfName(selfName);
        detailVO.setSelfAge(selfAge);
        detailVO.setSelfGender(selfGenderStr);
        detailVO.setAge(patientAge);
        detailVO.setPatientAgeUnit(patientAgeUnit);
        detailVO.setGender(patientGenderStr);
        detailVO.setPatientName(patientName);
        detailVO.setHeadUrl(patientDTO.getHeadUrl());
        detailVO.setPatientId(prescription.getPatientId());
        detailVO.setTotalSalePrice(totalSalePrice);
        detailVO.setCreatedAt(prescription.getCreatedAt());
        detailVO.setSkus(skuList);
        //新处理逻辑：显示少购买、已取消、已作废处方——【医生端V3.4.0-by gongbaoqiang】
        Integer buyStatus = this.getNewRecomBuyStatus(prescription.getStatus(), null);
        detailVO.setStatus(buyStatus);
        detailVO.setStatusInfo(Constants.RecomStatusEunm.valuesOf(buyStatus).getInfo());
        return detailVO;
    }

    private int buildSkuInfo(Long recomId, MedicationRecom recom, List<RecomSkuVO> skuList, boolean showPartBuy)
            throws BusinessException {
        int totalSalePrice = 0;
        if (recom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN)) {
            // 查询未购买商品列表
            List<MedicationRecomDetail> detailList = this.medicationRecomDetailDao.getDetailsByRecomId(recomId);
            for (MedicationRecomDetail detail : detailList) {
                RecomSkuVO skuVO = new RecomSkuVO();
                BeanUtils.copyProperties(detail, skuVO);
                if (skuVO.getBakup() == null) {
                    skuVO.setBakup("");
                }
                String commissionStr = "";
                String marketPoint = "";
                int salePrice = detail.getSalePrice() == null ? 0 : detail.getSalePrice();
                totalSalePrice += salePrice * detail.getQuantity();
                skuVO.setSalePrice(salePrice);
                skuVO.setDrCommission(commissionStr);
                skuVO.setMarketPoint(marketPoint);
                skuList.add(skuVO);
            }
        } else {
            RecomSkuVO sku = new RecomSkuVO();
            sku.setName(StringUtils.isNotBlank(recom.getRecomName()) ? recom.getRecomName() : recom.getDiagnosis());
            Usage usage = JSONObject.parseObject(recom.getUsageDosage(), Usage.class);
            String usages = usage.getTakeMode() + "；" + usage.getTakeTime();
            sku.setUsages(usages);
            if (sku.getBakup() == null) {
                sku.setBakup("");
            }
            sku.setQuantity(recom.getPostsNum());
            Summation summation = JSONObject.parseObject(recom.getSummation(), Summation.class);
            sku.setSalePrice(BigDecimalUtil.Y2F(summation.getPrices()).intValue());
            skuList.add(sku);
            totalSalePrice = recom.getPrescriptionAmount().intValue();
        }
        return totalSalePrice;
    }

    private int buildHealthSkuInfo(Long healthId, List<RecomSkuVO> skuList) {
        int totalSalePrice = 0;
        List<DrHealthPrescriptionDetail> prescriptionDetailList = this.drHealthPrescriptionDetailDao.findByPrescriptionId(healthId);

        for (DrHealthPrescriptionDetail detail : prescriptionDetailList) {
            RecomSkuVO skuVO = new RecomSkuVO();
            BeanUtils.copyProperties(detail, skuVO);
            if (skuVO.getBakup() == null) {
                skuVO.setBakup("");
            }
            String commissionStr = "";
            String marketPoint = "";
            int salePrice = detail.getSalePrice() == null ? 0 : detail.getSalePrice();
            totalSalePrice += salePrice * detail.getQuantity();
            skuVO.setSalePrice(salePrice);
            skuVO.setDrCommission(commissionStr);
            skuVO.setMarketPoint(marketPoint);
            skuList.add(skuVO);
        }
        return totalSalePrice;
    }

    @Override
    @Transactional
    public MedicationPrescriptionVO getRepeatPrescription(Long doctorId, Long recommendId) throws BusinessException {
        //v2.18医生是否停用新增校验
        try {
            RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ENABLE);
        }
        // 获取推荐药品信息
        List<MedicationBoxWithUsageVO> repeatDetails = this.getRepeatDetail(doctorId, recommendId);
        MedicationPrescriptionVO medicationPrescription = new MedicationPrescriptionVO();
        medicationPrescription.setMedicationList(repeatDetails);
        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = this.medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recommendId);
        List<RecomDiagnosisVO> diagnosisList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(recomDiagnosisList)) {
            for (DrMedicationRecomDiagnosis tempDiagnosis : recomDiagnosisList) {
                RecomDiagnosisVO recomDiagnosisVO = RecomDiagnosisVO.builder()
                        .id(tempDiagnosis.getDiagnosisId())
                        .name(tempDiagnosis.getName()).build();
                diagnosisList.add(recomDiagnosisVO);
            }
        }

        //处理续方中非标准诊断问题
        this.handleDiagnosis(doctorId, recommendId, diagnosisList, medicationPrescription);

        medicationPrescription.setDiagnoseShow(StringUtils.join(diagnosisList.stream().map(RecomDiagnosisVO::getName).collect(toList()), ","));
        medicationPrescription.setDiagnosisList(diagnosisList);
        // 智能处方优化，设置诊断信息，里面包含了备注
        medicationPrescription.setDiagnosisInfoList(buildDiagnosisInfoList(recomDiagnosisList, recommendId));
        medicationPrescription.setDiagnosis(diagnosisList.stream().map(RecomDiagnosisVO::getName).collect(toList()));
        // 处理续方初始价格
        this.handleRepeatPrice(medicationPrescription);
        return medicationPrescription;
    }

    private List<DiagnosisRecomVO> buildDiagnosisInfoList(List<DrMedicationRecomDiagnosis> recomDiagnosisList, Long recommendId) {
        if (CollectionUtils.isEmpty(recomDiagnosisList)) {
            return Lists.newArrayList();
        }
        List<DiagnosisRecomVO> recomVOList = Lists.newArrayListWithCapacity(recomDiagnosisList.size());
        recomDiagnosisList.forEach(recom -> {
            DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
            recomVO.setDiagnosisId(recom.getDiagnosisId());
            recomVO.setDiagnosisName(recom.getName());
            recomVO.setRecommendId(recommendId);
            recomVO.setRemark(recom.getRemark());
            recomVOList.add(recomVO);
        });
        return recomVOList;
    }

    /**
     * 处理续方中非标准诊断问题
     * RecomServiceImpl.handleRepeatPrice()
     *
     * @param medicationPrescription
     * @since 3.5
     */
    private void handleDiagnosis(Long doctorId, Long recommendId, List<RecomDiagnosisVO> diagnosisList,
                                 MedicationPrescriptionVO medicationPrescription) throws BusinessException {
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
        if (null == userInfo || null == userInfo.getDoctor()) {
            LOGGER.warn("[续方详情] repeat error ; 用户信息异常 : recommendId={},doctorId={}", recommendId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomDoctorBO doctorBO = userInfo.getDoctor();
        //表示医生是灰度诊断医生
        if (doctorBO.getLabel() != null && doctorBO.getLabel().getDiagnosis()) {
            if (CollectionUtils.isNotEmpty(diagnosisList)) {
                List<DrStandardDiagnosis> drStandardDiagnoses = this.standardDiagnosisDao.findByNames(diagnosisList.stream().map(RecomDiagnosisVO::getName).collect(toList()));
                if (CollectionUtils.isNotEmpty(drStandardDiagnoses)) {
                    if (drStandardDiagnoses.size() != diagnosisList.size()) {
                        diagnosisList.clear();
                        medicationPrescription.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
                        for (DrStandardDiagnosis tempDiagnosis : drStandardDiagnoses) {
                            RecomDiagnosisVO recomDiagnosisVO = RecomDiagnosisVO.builder()
                                    .id(tempDiagnosis.getId())
                                    .name(tempDiagnosis.getName()).build();
                            diagnosisList.add(recomDiagnosisVO);
                        }
                    }
                } else {
                    diagnosisList.clear();
                    medicationPrescription.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
                }
            }
        }
    }

    /**
     * 处理续方价格信息
     * RecomServiceImpl.handleRepeatPrice()
     *
     * @param medicationPrescription
     * @Date 2017年12月19日
     * @since 2.14
     */
    private void handleRepeatPrice(MedicationPrescriptionVO medicationPrescription) {
        DecimalFormat decimalFormat = new DecimalFormat("##0.00");
        List<MedicationBoxWithUsageVO> medicationVOList = medicationPrescription.getMedicationList();
        BigDecimal totalPriceDecimal = BigDecimal.ZERO;
        BigDecimal priceDecimal;
        BigDecimal countDecimal;
        for (MedicationBoxWithUsageVO medicationBoxWithUsageVO : medicationVOList) {
            String priceStr = medicationBoxWithUsageVO.getSalePrice();
            if (StringUtils.isNotEmpty(priceStr)) {
                priceDecimal = new BigDecimal(priceStr);
                medicationBoxWithUsageVO.setSalePrice(decimalFormat.format(priceDecimal.divide(new BigDecimal(100))));
                countDecimal = new BigDecimal(medicationBoxWithUsageVO.getQuantity());
                priceDecimal = priceDecimal.multiply(countDecimal);
                totalPriceDecimal = totalPriceDecimal.add(priceDecimal);
            }
        }
        medicationPrescription.setTotalPrice(totalPriceDecimal.intValue());
    }

    /**
     * 删除续方
     *
     * @param doctorId
     * @param recommendId
     * @throws BusinessException
     * @Date 2017年12月21日
     * @see IRecomService#deleteRecom(java.lang.Long,
     * java.lang.Long)
     * @since 2.14
     */
    @Override
    public void deleteRecom(Long doctorId, Long recommendId) throws BusinessException {
        MedicationRecom medicationRecom = this.medicationRecomDao.getMedicationRecomById(recommendId);
        if (medicationRecom == null || medicationRecom.getDoctorId().longValue() != doctorId) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        medicationRecom.setVisiable(Constants.STATUS_YES.byteValue());
        medicationRecom.setChangedAt(new Date());
        this.medicationRecomDao.update(medicationRecom);
    }

    @Override
    public RecomRecordVO getDoctorRecord(Long doctorId) throws BusinessException {
        RecomRecordVO recomRecordVO = new RecomRecordVO();
        DrRecordAuthorityBO drRecordBO = this.remoter.getRecordInfoByDoctorId(doctorId);
        if (drRecordBO == null) {
            recomRecordVO.setForbidenRecom(Constants.FORBIDEN_STATUS_NULL);
        } else {
            // 是否可推荐处方:0:历史数据， 1：允许，2：禁止
            recomRecordVO.setForbidenRecom(drRecordBO.getRecommandDrug());
            recomRecordVO.setRemindInfo(drRecordBO.getRemindInfo());
        }
        return recomRecordVO;
    }

    @Override
    public DrBaseBusinessDataBO getDrBaseBusinessData(Long doctorId) {
        String businessData = RedisUtil.valueOps().getString(this.getDrBaseBusinessDataKey(doctorId));
        // 累计处理求药数
        Integer requireRecomNum = medicationRequireDao.countByDoctorIdAndApplyStatusIn(doctorId,
                Arrays.asList(new Integer[]{MedicationRequire.APPLY_STATUS_REPEAT, MedicationRequire.APPLY_STATUS_SUSPEND}));
        // 待处理求药数
        Integer untreatedRequireNum = medicationRequireDao.countByDoctorIdAndApplyStatusIn(doctorId,
                Arrays.asList(new Integer[]{MedicationRequire.APPLY_STATUS_DEFAULT}));

        if (StringUtils.isNotBlank(businessData)) {
            // 直接返回
            return DrBaseBusinessDataBO.builder()
                    .recomAuditRate(businessData)
                    .requireRecomNum(requireRecomNum)
                    .untreatedRequireNum(untreatedRequireNum)
                    .build();
        }
        // 审核通过数量(包含自动审核数量)
        Long auditSuccessNum = medicationRecomInfoDao.countByDoctorIdAndCheckingStatusIn(doctorId,
                Arrays.asList(new Integer[]{DrMedicationRecomInfo.RECOMMAND_CHECKING_STATUS_PASS,
                        DrMedicationRecomInfo.RECOMMAND_CHECKING_STATUS_NO_CHECK}));
        // 审核不通过数量
        Long auditFailNum = medicationRecomInfoDao.countByDoctorIdAndCheckingStatus(doctorId,
                DrMedicationRecomInfo.RECOMMAND_CHECKING_STATUS_NOT_PASS);
        // 处方审核通过率
        businessData = 0 == auditSuccessNum || 0 == (auditFailNum + auditSuccessNum) ? "0.0" : new DecimalFormat(
                "0.0").format(BigDecimal.valueOf(auditSuccessNum)
                .divide(BigDecimal.valueOf((auditSuccessNum + auditFailNum)), 3, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100)));
        businessData += "%";
        // 存放缓存，有效期10分钟
        RedisUtil.valueOps().set(this.getDrBaseBusinessDataKey(doctorId), businessData, 10 * 60);
        return DrBaseBusinessDataBO.builder()
                .recomAuditRate(businessData)
                .requireRecomNum(requireRecomNum)
                .untreatedRequireNum(untreatedRequireNum)
                .build();
    }

    @Override
    public DoctorWorkDetailBO getRecommendData(Long doctorId) {
        //获取当月时间
        String thisYearMonth = DateTimeUtil.getThisYearMonth();
        String startDate = thisYearMonth + "-01 00:00:00";
        String endDate = thisYearMonth + "-31 00:00:00";
        //获取医生当月处方数
        Integer recommendCount = medicationRecomMapper.selectRecommendCountByDoctorId(doctorId, startDate, endDate);
        DoctorWorkDetailBO doctorWorkDetailBO = new DoctorWorkDetailBO();
        doctorWorkDetailBO.setRecommendCount(recommendCount);
        return doctorWorkDetailBO;
    }

    private String getDrBaseBusinessDataKey(Long doctorId) {
        return CommonConstant.REDIS_PRE_DR + "base_business_data_" + doctorId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<RecomInvalidResultBO> cancelRecomById(Long recomId, String messageId) throws BusinessException {

        Date now = Calendar.getInstance().getTime();
        if (StringUtils.isEmpty(recomId.toString()) || StringUtils.isEmpty(messageId)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomId);
        if (null == medicationRecom) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        if (medicationRecom.getInvalid().equals(MedicationRecom.INVALID_YES)) {
            throw new BusinessException(ExceptionCodes.RECOM_INVALID_SUCCESS_NOT_REPEAT);
        }
        //作废处方
        medicationRecom.setInvalid(MedicationRecom.INVALID_YES);
        medicationRecom.setInvalidAt(now);
        medicationRecom.setChangedAt(now);
        medicationRecomDao.update(medicationRecom);
        //处于待审核状态时取消审核
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recomId);
        if (auditLog.getStatus().equals(RecomAuditLog.AUDIT_STATUS_PENDING)) {
            auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_CANCEL);
            auditLog.setChangedAt(now);
            auditLog.setRemark("处方作废");
            auditLog.setAuditType(RecomAuditConfig.AUDIT_TYPE_AUTO);
            recomAuditLogDao.update(auditLog);
        }
        //取消订单
        List<RecomOrderStatusVO> recomOrderVOList;
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(recomId), com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
            List<RecomOrderStatusVO> recomOrderStatusVOS = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
            recomOrderVOList = recomOrderStatusVOS.stream().filter(s -> !s.getStatus().equals(OrderStatusEnum.CANCELED.getCode())).collect(toList());
        } else {
            recomOrderVOList = b2cFeignClient.cancelOrderByRecomIds(recomId, medicationRecom.getDoctorId());
        }
        if (CollectionUtil.isNotEmpty(recomOrderVOList)) {
            //审核已完成订单不予作废
            for (RecomOrderStatusVO recomOrderStatusVO : recomOrderVOList) {
                if (healthMallConfig.getRecommendAddToMallCart() && recomOrderStatusVO.getSubStatus() > OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode()) {
                    throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
                }
                if (!healthMallConfig.getRecommendAddToMallCart() && recomOrderStatusVO.getStatus() > PropertyValueConstants.ORDER_STATUS_WAIT_AUDIT) {
                    throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
                }
            }
        }
        //作废消息
        RecomInvalidResultBO recomInvalidResultBO = null;
        try {
            recomInvalidResultBO = imFeignClient.invalidRecomByMessageId(medicationRecom.getPatientId(), medicationRecom.getDoctorId(), messageId);
        } catch (Exception e) {
            return PublicService.returnResponseVO(ExceptionCodes.FAILED, e.getCause().getMessage(), null);
        }
        recomInvalidResultBO.setRecomId(recomId);
        recomInvalidResultBO.setInvalidTime(now);
        recomInvalidResultBO.setResult(true);
        List<Integer> statusList = Optional.ofNullable(recomOrderVOList).map(s -> recomOrderVOList.stream().map(RecomOrderStatusVO::getStatus).collect(toList())).orElse(Arrays.asList());
        if (healthMallConfig.getRecommendAddToMallCart()) {
            if (statusList.contains(OrderStatusEnum.WAIT_PAYMENT.getCode()) || statusList.size() == 0) {
                recomInvalidResultBO.setDesc("作废成功，请重新开具处方");
            } else {
                recomInvalidResultBO.setDesc("作废成功，患者已结算的订单将被取消，请重新开具处方");
            }
        }
        if (!healthMallConfig.getRecommendAddToMallCart()) {
            if (statusList.contains(PropertyValueConstants.ORDER_STATUS_WAIT_PAYMENT) || statusList.size() == 0) {
                recomInvalidResultBO.setDesc("作废成功，请重新开具处方");
            } else {
                recomInvalidResultBO.setDesc("作废成功，患者已结算的订单将被取消，请重新开具处方");
            }
        }
        if (null == recomOrderVOList || recomOrderVOList.size() == 0) {
            recomInvalidResultBO.setOrderIds(Arrays.asList());
        } else {
            recomInvalidResultBO.setOrderIds(recomOrderVOList.stream().map(RecomOrderStatusVO::getOrderId).collect(toList()));
        }

        String recomTotalPrice = "0";
        if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN)) {
            List<MedicationRecomDetail> medicationRecomDetails = medicationRecomDetailDao.getDetailsByRecomId(recomId);
            Integer totalPrice = medicationRecomDetails.stream().reduce(0, (x, y) -> x + ((y.getQuantity() == null ? 0 : y.getQuantity()) * (y.getSalePrice() == null ? 0 : y.getSalePrice())), Integer::sum);
            recomTotalPrice = BigDecimal.valueOf(Integer.valueOf(totalPrice)).divide(new BigDecimal(100)).toString();
        } else if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_CHINESE)) {
            recomTotalPrice = BigDecimal.valueOf(Long.valueOf(medicationRecom.getPrescriptionAmount() == null ? 0 : medicationRecom.getPrescriptionAmount())).divide(new BigDecimal(100)).toString();
        }
        //微信推送作废通知
        String finalRecomTotalPrice = recomTotalPrice;
        Map<String, Object> paramMap = new HashMap<String, Object>() {
            {
                put("patientId", medicationRecom.getPatientId());
                put("doctorName", auditLog.getDoctorName());
                put("serialNumber", medicationRecom.getSerialNumber());
                put("price", finalRecomTotalPrice);
                put("recomId", recomId);
                if (statusList.size() == 0 || statusList.contains(PropertyValueConstants.ORDER_STATUS_WAIT_PAYMENT)) {
                    put("remark", "由于您未支付订单，系统将自动将订单取消");
                } else {
                    put("remark", "我们将为您办理退款，请您耐心等待");
                }
            }
        };
        log.info("推送消息的内容为：{}", JSONUtil.toJsonStr(paramMap));
        patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.PATIENT_PUSH_TEMPLATED_RECOM_INVALID,
                JSON.toJSONString(paramMap));

        try {
            // 作废处方时失效复诊预约
            CureReserveInfoRequest request = new CureReserveInfoRequest()
                    .setUcDoctorId(medicationRecom.getUcDoctorId()).setUcPatientId(medicationRecom.getUcPatientId())
                    .setBusinessId(medicationRecom.getId()).setBusinessSourceId(medicationRecom.getId().toString())
                    .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES);
            cureFeignPlus.invalidReserve(request);
        } catch (Exception e) {
            LOGGER.error("作废处方时失效复诊预约异常", e);
        }

        try {
            // 作废处方时失效处方待购工单
            BizInvalidCommonMqMsg message = new BizInvalidCommonMqMsg();
            message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.PRESCRIPTION_OVER_TIME);
            message.setUcPatientId(medicationRecom.getUcPatientId());
            message.setUcDoctorId(medicationRecom.getUcDoctorId());
            message.setRecomId(medicationRecom.getId());
            message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode());
            LOGGER.info("作废处方时失效处方待购工单入参：" + JSON.toJSONString(message));
            mqMessageHandler.sendMsg(invalidV2WorkOrderTopic, null, message);
        } catch (Exception e) {
            LOGGER.error("作废处方时失效处方待购工单异常", e);
        }

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
    }

    @Override
    public MedicationRecom verifyRecomByRecomId(Long recomId, Boolean checkOrderStatusAndExpireAt) throws BusinessException {
        LOGGER.info("中西药处方作废校验，recomId：{}", recomId);
        if (StringUtils.isEmpty(recomId.toString())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomId);
        RecomAuditLog recomAuditLog = recomAuditLogDao.findByRecomId(recomId);
        if (null == medicationRecom || null == recomAuditLog) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        if (medicationRecom.getInvalid().equals(MedicationRecom.INVALID_YES)) {
            throw new BusinessException(ExceptionCodes.RECOM_INVALID_SUCCESS_NOT_REPEAT);
        }

        //审核后有效期15分钟内可作废 ————> 改为失效前可作废
        if (checkOrderStatusAndExpireAt && Objects.equals(RecomAuditLog.AUDIT_STATUS_PASS, recomAuditLog.getStatus())) {
            Date now = Calendar.getInstance().getTime();
            if (medicationRecom.getExpireAt().before(now)) {
                throw new BusinessException(ExceptionCodes.RECOM_EXPIRE_NOT_INVALID);
            }
        }

        //订单状态校验，审核已完成订单不予作废
        if (checkOrderStatusAndExpireAt && !this.checkRecomOrderStatus(recomId, medicationRecom.getRecomType())) {
            throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
        }
        return medicationRecom;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<RecomInvalidResultBO> invalidRecomById(Long recomId, Long messageId) throws BusinessException {
        Date now = Calendar.getInstance().getTime();
        if (StringUtils.isEmpty(recomId.toString())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomId);
        if (null == medicationRecom) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        if (medicationRecom.getInvalid().equals(MedicationRecom.INVALID_YES)) {
            throw new BusinessException(ExceptionCodes.RECOM_INVALID_SUCCESS_NOT_REPEAT);
        }
        //订单状态校验，审核已完成订单不予作废
        if (!this.checkRecomOrderStatus(recomId)) {
            throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
        }
        //作废处方
        medicationRecom.setInvalid(MedicationRecom.INVALID_YES);
        medicationRecom.setInvalidAt(now);
        medicationRecom.setChangedAt(now);
        medicationRecomDao.update(medicationRecom);
        boolean invalidMedicalRecord = emrFeignClient.invalidByRecomId(recomId);
        //处于待审核状态时取消审核
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recomId);
        if (null != auditLog && auditLog.getStatus().equals(RecomAuditLog.AUDIT_STATUS_PENDING)) {
            auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_CANCEL);
            auditLog.setChangedAt(now);
            auditLog.setRemark("处方作废");
            auditLog.setAuditType(RecomAuditConfig.AUDIT_TYPE_AUTO);
            recomAuditLogDao.update(auditLog);
        }
        //取消订单
        List<RecomOrderStatusVO> recomOrderVOList = b2cFeignClient.cancelOrderByRecomIds(recomId, medicationRecom.getDoctorId());
        LOGGER.info("处方作废订单状态：recomOrderVOList:{},status:{},recomId:{}", recomOrderVOList, medicationRecom.getStatus(), recomId);
        //更新消息状态
        RecommendInvalidDTO recommendInvalidDTO = new RecommendInvalidDTO();
        recommendInvalidDTO.setMsgId(messageId);
        CommonResponse commonResponse = imServiceApi.recommendInvalid(recommendInvalidDTO);
        LOGGER.info("处方作废消息状态修改：messageId:{},code:{}", messageId, commonResponse.getCode());
        RecomInvalidResultBO recomInvalidResultBO = RecomInvalidResultBO.builder()
                .recomId(recomId)
                .invalidTime(now)
                .result(true)
                .id(String.valueOf(messageId))
                .invalid(MedicationRecom.INVALID_YES)
                .build();
        List<Integer> statusList = Optional.ofNullable(recomOrderVOList).map(s -> recomOrderVOList.stream().map(RecomOrderStatusVO::getStatus).collect(toList())).orElse(Arrays.asList());
        LOGGER.info("处方作废处方购买状态：status:{}", medicationRecom.getStatus());
        //是否已购
        boolean alreadyBought = true;
        if (Objects.equals(medicationRecom.getStatus(), Constants.RecomStatusEunm.NOT_BUY.getCode()) || statusList.contains(PropertyValueConstants.ORDER_STATUS_WAIT_PAYMENT) || statusList.size() == 0) {
            alreadyBought = false;
        }
        if (statusList.size() == 0) {
            recomInvalidResultBO.setOrderIds(Collections.emptyList());
        } else {
            recomInvalidResultBO.setOrderIds(recomOrderVOList.stream().map(RecomOrderStatusVO::getOrderId).collect(toList()));
        }
        String recomTotalPrice = "0";
        if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN)) {
            List<MedicationRecomDetail> medicationRecomDetails = medicationRecomDetailDao.getDetailsByRecomId(recomId);
            Integer totalPrice = medicationRecomDetails.stream().reduce(0, (x, y) -> x + ((y.getQuantity() == null ? 0 : y.getQuantity()) * (y.getSalePrice() == null ? 0 : y.getSalePrice())), Integer::sum);
            recomTotalPrice = BigDecimal.valueOf(Integer.valueOf(totalPrice)).divide(new BigDecimal(100)).toString();
        } else if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_CHINESE)) {
            recomTotalPrice = BigDecimal.valueOf(Long.valueOf(medicationRecom.getPrescriptionAmount() == null ? 0 : medicationRecom.getPrescriptionAmount())).divide(new BigDecimal(100)).toString();
        }
        String finalRecomTotalPrice = recomTotalPrice;
        String remark = "";
        //构建处方作废自定义消息体
        RecommendInvalidMessage recomInvalidMessage = new RecommendInvalidMessage() {
            {
                setPatientId(medicationRecom.getPatientId());
                setDoctorName(auditLog.getDoctorName());
                setSerialNumber(medicationRecom.getSerialNumber());
                setPrice(finalRecomTotalPrice);
                setRecomId(recomId);
            }
        };
        if (alreadyBought) {
            recomInvalidResultBO.setDesc("作废成功，患者已结算的订单将被取消，请重新开具处方");
            remark = ConfigUtil.getString("recommand.invalid.albuy");
        } else {
            remark = ConfigUtil.getString("recommand.invalid.unbuy");
            recomInvalidResultBO.setDesc("作废成功，请重新开具处方");
        }
        recomInvalidMessage.setRemark(remark);
        recomInvalidMessage.setContent(String.format(ConfigUtil.getString("recommand.invalid.miniprogram.content"), auditLog.getDoctorName(), remark));
        //新版im处方作废消息
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO() {
            {
                setPatientId(medicationRecom.getUcPatientId());
                setFrom(String.valueOf(medicationRecom.getUcDoctorId()));
                setFromType(UserTypeEnum.DOCTOR);
                setDoctorId(medicationRecom.getUcDoctorId());
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setMsgType(MsgTypeEnum.RECOMMEND_INVALID.getBusinessType());
                String jsonStr = JSONObject.toJSONString(recomInvalidMessage);
                Map paramMap = JSONObject.parseObject(jsonStr);
                setData(paramMap);
            }
        };
        LOGGER.info("调用im发送处方作废消息：from:{}, ucPatientId:{}", customMessagePatientDoctorDTO.getFrom(), customMessagePatientDoctorDTO.getPatientId());
        imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        //临观活动处方改为失效
        invalidActivityRecord(medicationRecom.getId(), PrescriptionConstant.PRES_ONLINE, medicationRecom.getUcDoctorId());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<RecomInvalidResultBO> invalidRecomHealthMall(Long recomId, Long messageId, Boolean sendImMessage) throws BusinessException {
        LOGGER.info("中西药处方实例作废入参，recomId：{},messageId:{}", recomId, messageId);
        // 组装返回值
        RecomInvalidResultBO recomInvalidResultBO = RecomInvalidResultBO.builder()
                .recomId(recomId)
                .invalidTime(new Date())
                .result(false)
                .id(Objects.nonNull(messageId) ? String.valueOf(messageId) : null)
                .invalid(MedicationRecom.INVALID_DEFAULT)
                .build();
        MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomId);
        if (Objects.equals(MedicationRecom.INVALID_YES, medicationRecom.getInvalid())) {
            LOGGER.info("该处方已经是作废状态，不处理，recommendId：{}", medicationRecom.getId());
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
        }
        if (medicationRecom.getExpireAt().before(new Date())) {
            LOGGER.info("处方作废时，该处方已过期，不处理，recommendId：{}", medicationRecom.getId());
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
        }
        Boolean checkRecomOrderStatus = checkRecomOrderStatus(medicationRecom.getId(), medicationRecom.getRecomType());
        if (ObjectUtil.equals(checkRecomOrderStatus, Boolean.FALSE)) {
            LOGGER.info("处方作废时，已经产生了非取消状态的订单，不处理，recommendId：{}", medicationRecom.getId());
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
        }
        //作废处方
        medicationRecom.setInvalid(MedicationRecom.INVALID_YES);
        Date now = new Date();
        medicationRecom.setInvalidAt(now);
        medicationRecom.setChangedAt(now);
        medicationRecomDao.update(medicationRecom);
        boolean invalidMedicalRecord = emrFeignClient.invalidByRecomId(recomId);
        //处于待审核状态时取消审核
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recomId);
        if (null != auditLog && auditLog.getStatus().equals(RecomAuditLog.AUDIT_STATUS_PENDING)) {
            auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_CANCEL);
            auditLog.setChangedAt(now);
            auditLog.setRemark("处方作废");
            auditLog.setAuditType(RecomAuditConfig.AUDIT_TYPE_AUTO);
            recomAuditLogDao.update(auditLog);
        }
        //取消订单， 【健康商城二期，中药迁移至商城, 处方作废 IM 消息迁至商城处理】
        List<RecomOrderStatusVO> recomOrderVOList = cancelOrder(medicationRecom, auditLog.getDoctorName(), sendImMessage);
        //处方作废失效待购工单发送MQ
        LOGGER.info("处方作废订单状态：recomOrderVOList:{},status:{},recomId:{}", recomOrderVOList, medicationRecom.getStatus(), recomId);
        //更新消息状态
        if (Objects.nonNull(messageId)) {
            RecommendInvalidDTO recommendInvalidDTO = new RecommendInvalidDTO();
            recommendInvalidDTO.setMsgId(messageId);
            CommonResponse commonResponse = imServiceApi.recommendInvalid(recommendInvalidDTO);
            LOGGER.info("处方作废消息状态修改：messageId:{},code:{}", messageId, commonResponse.getCode());
        }
        List<Integer> statusList = Optional.ofNullable(recomOrderVOList).map(s -> recomOrderVOList.stream().map(RecomOrderStatusVO::getStatus).collect(toList())).orElse(Arrays.asList());
        LOGGER.info("处方作废处方购买状态：status:{}", medicationRecom.getStatus());
        recomInvalidResultBO.setInvalid(MedicationRecom.INVALID_YES);
        recomInvalidResultBO.setResult(Boolean.TRUE);
        //是否已购
        boolean alreadyBought = true;
        if (Objects.equals(medicationRecom.getStatus(), Constants.RecomStatusEunm.NOT_BUY.getCode()) || statusList.contains(PropertyValueConstants.ORDER_STATUS_WAIT_PAYMENT) || statusList.size() == 0) {
            alreadyBought = false;
        }
        if (statusList.size() == 0) {
            recomInvalidResultBO.setOrderIds(Collections.emptyList());
        } else {
            recomInvalidResultBO.setOrderIds(recomOrderVOList.stream().map(RecomOrderStatusVO::getOrderId).collect(toList()));
        }
        if (alreadyBought) {
            recomInvalidResultBO.setDesc("作废成功，患者已结算的订单将被取消，请重新开具处方");
        } else {
            recomInvalidResultBO.setDesc("作废成功，请重新开具处方");
        }
        //临观活动处方改为失效
        invalidActivityRecord(medicationRecom.getId(), PrescriptionConstant.PRES_ONLINE, medicationRecom.getUcDoctorId());

        try {
            // 作废处方时失效复诊预约
            CureReserveInfoRequest request = new CureReserveInfoRequest()
                    .setUcDoctorId(medicationRecom.getUcDoctorId()).setUcPatientId(medicationRecom.getUcPatientId())
                    .setBusinessId(medicationRecom.getId()).setBusinessSourceId(medicationRecom.getId().toString())
                    .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES);
            cureFeignPlus.invalidReserve(request);
        } catch (Exception e) {
            LOGGER.error("作废处方时失效复诊预约异常", e);
        }

        try {
            // 作废处方时失效处方待购工单
            BizInvalidCommonMqMsg message = new BizInvalidCommonMqMsg();
            message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.PRESCRIPTION_OVER_TIME);
            message.setUcPatientId(medicationRecom.getUcPatientId());
            message.setUcDoctorId(medicationRecom.getUcDoctorId());
            message.setRecomId(medicationRecom.getId());
            message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode());
            LOGGER.info("作废处方时失效处方待购工单入参：" + JSON.toJSONString(message));
            mqMessageHandler.sendMsg(invalidV2WorkOrderTopic, null, message);
        } catch (Exception e) {
            LOGGER.error("作废处方时失效处方待购工单异常", e);
        }
        //关闭处方待购ai智能体
        closePreWaitBuyAiAgent(medicationRecom.getSerialNumber(), medicationRecom.getUcPatientId(), medicationRecom.getUcDoctorId());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomInvalidResultBO);
    }

    /**
     *
     * 处方作废取消订单
     * <p/>老逻辑：西药走B2C，中药走商城
     * <p/>新逻辑：供应链四期上线后，全部走商城
     *
     * @param medicationRecom
     * @return
     */
    private List<RecomOrderStatusVO> cancelOrder(MedicationRecom medicationRecom, String doctorName,Boolean sendImMessage){
        List<RecomOrderStatusVO> recomOrderVOList = Lists.newArrayList();
        if (ObjectUtil.notEqual(sendImMessage, Boolean.TRUE)) {
            return recomOrderVOList;
        }
        if(medicationRecom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN && !healthMallConfig.getRecommendAddToMallCart()){
            recomOrderVOList = b2cFeignClient.cancelOrderByRecomIds(medicationRecom.getId(), medicationRecom.getDoctorId());
            LOGGER.info("处方作废订单状态：recomOrderVOList:{},status:{},recomId:{}", recomOrderVOList, medicationRecom.getStatus(), medicationRecom.getId());
            String orderSn = CollectionUtils.isNotEmpty(recomOrderVOList) ? recomOrderVOList.get(0).getOrderSn() : org.apache.commons.lang.StringUtils.EMPTY;
            mallPrescriptionHandler.sendWesternInvalidMsg(medicationRecom, doctorName, orderSn);
        }else{
            //通知商城作废
            mallPrescriptionHandler.sendChineseMedicationInvalidMsg(medicationRecom, doctorName);
        }
        return recomOrderVOList;
    }

    /**
     * 校验处方订单状态，审核通过不予作废
     *
     * @param recomId
     * @return
     */
    private Boolean checkRecomOrderStatus(Long recomId) {
        List<RecomOrderStatusVO> recomOrderVOList;
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(recomId), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            recomOrderVOList = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
        } else {
            recomOrderVOList = this.b2cFeignClient.recomOrderStatusAll(Sets.newHashSet(recomId));
        }
        LOGGER.info("处方作废校验订单:recomOrderVOList:{},recomId:{}", recomOrderVOList, recomId);
        if (CollectionUtil.isNotEmpty(recomOrderVOList)) {
            for (RecomOrderStatusVO recomOrderStatusVO : recomOrderVOList) {
                if (healthMallConfig.getRecommendAddToMallCart() && recomOrderStatusVO.getSubStatus() > OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode()) {
                    return Boolean.FALSE;
                }
                if (!healthMallConfig.getRecommendAddToMallCart() && recomOrderStatusVO.getStatus() > PropertyValueConstants.ORDER_STATUS_WAIT_AUDIT) {
                    return Boolean.FALSE;
                }
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 根据处方类型校验订单状态 审核通过不予作废
     * @param recomId
     * @param type
     * @return
     */
    private Boolean checkRecomOrderStatus(Long recomId, Integer type) {
        if (ObjectUtil.notEqual(type, MedicationRecom.RECOM_TYPE_CHINESE)) {
            List<RecomOrderStatusVO> recomOrderVOList;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(recomId), type);
                recomOrderVOList = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
            } else {
                recomOrderVOList = this.b2cFeignClient.recomOrderStatusAll(Sets.newHashSet(recomId));
            }
            LOGGER.info("处方作废校验订单：recomOrderVOList:{}, recomId:{}", recomOrderVOList, recomId);
            if (CollectionUtil.isNotEmpty(recomOrderVOList)) {
                for (RecomOrderStatusVO recomOrderStatusVO : recomOrderVOList) {
                    //非已取消订单不可作废
                    if (healthMallConfig.getRecommendAddToMallCart() && !OrderStatusEnum.CANCELED.getCode().equals(recomOrderStatusVO.getStatus())) {
                        return Boolean.FALSE;
                    }
                    if (!healthMallConfig.getRecommendAddToMallCart() && PropertyValueConstants.ORDER_STATUS_CANCEL != recomOrderStatusVO.getStatus()) {
                        return Boolean.FALSE;
                    }
                }
            }
        } else {
            //调用商城校验中药处方状态
            return mallServicePlus.checkPrecisionOrderStatus(recomId, type);
        }
        return Boolean.TRUE;
    }

    @Override
    public List<SimpleRecomDiagnosisVO> getRecomByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        List<SimpleRecomDiagnosisVO> result = new ArrayList<>();
        List<SimpleRecomDiagnosisVO> vos = medicationRecomMapper.getRecomDiagnosisByDoctorIdAndPatientId(doctorId, patientId);
        if (CollectionUtils.isEmpty(vos)) {
            return result;
        }
        Map<Long, List<SimpleRecomDiagnosisVO>> collect = vos.stream().collect(groupingBy(SimpleRecomDiagnosisVO::getRecomId));
        collect.forEach((recomId, diagnosisVOs) -> {
            SimpleRecomDiagnosisVO vo = new SimpleRecomDiagnosisVO();
            SimpleRecomDiagnosisVO simpleRecomDiagnosisVO = diagnosisVOs.get(0);
            if (simpleRecomDiagnosisVO != null) {
                BeanUtils.copyProperties(simpleRecomDiagnosisVO, vo);
            }
            // 一个处方对应多条诊断
            String names = diagnosisVOs.stream().map(SimpleRecomDiagnosisVO::getDiagnosisName).collect(Collectors.joining(","));
            vo.setDiagnosisName(names);
            result.add(vo);
        });
        return result;
    }


    @Override
    public List<SimpleRecomVO> getRecomByUcDoctorIdAndUcPatientIdAndTime(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        return medicationRecomMapper.getRecomByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId,timeFrom,timeTo);
    }

    @Override
    public List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        return medicationRecomMapper.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId,timeFrom,timeTo);
    }
    @Override
    public PreOrSupMedicalRecordsResponse getPrescriptionsOrMedicalRecords(PreOrSupMedicalRecordsRequest request) {
        PreOrSupMedicalRecordsResponse response=new PreOrSupMedicalRecordsResponse();
        response.setCacheControl(frontEndCacheControlSwitch);
        Long ucPatientId= request.getUcPatientId();
        Long ucDoctorId= request.getUcDoctorId();
        Date timeFrom= request.getStartTime();
        Date timeTo= request.getEndTime();

        List<SimpleRecomVO> recomList =recomService.getRecomByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId,timeFrom.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(), timeTo.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        //查询补充诊疗记录信息
        List<PatientDiseaseDTO> patientDiseaseList = getPatientDiseaseDTOS(ucPatientId, ucDoctorId, timeFrom, timeTo);
        if (CollUtil.isEmpty(recomList) && CollUtil.isEmpty(patientDiseaseList)) {
            log.info("当天还未开方/补充诊疗记录：ucDoctorId{},ucPatientId{}",ucDoctorId, ucPatientId);
            return null;
        }
        List<DiagnosisVO> recentDiagnosisInfoUc = Optional.ofNullable(emrFeignPlus.recentDiagnosisInfoUc(ucDoctorId, ucPatientId)).orElse(Collections.emptyList());

        PatientDiseaseDTO disease = patientDiseaseList.stream().max(Comparator.comparing(PatientDiseaseDTO::getCreateAt)).orElse(null);
        List<String> businessIds = recomList.stream().map(r -> String.valueOf(r.getRecomId())).collect(Collectors.toList());

        CureReserveDTO cureReserveDTO = null;
        if(CollUtil.isNotEmpty(businessIds)){
            Result<List<CureReserveDTO>> result = cureConsultFeignClient.getCureReserveByBusinessTypeAndIds(SourceBusinessTypeEnum.ONLINE_PRESCRIPTION.getCode(), businessIds);
            List<CureReserveDTO> reserveList = result.getData();
            if (CollUtil.isNotEmpty(reserveList)) {
                cureReserveDTO = reserveList.stream().max(Comparator.comparing(CureReserveDTO::getCreatedAt)).orElse(null);
                response.setSourceBusinessType(SourceBusinessTypeEnum.ONLINE_PRESCRIPTION.getCode());
            }
        }
        if (disease != null) {
            LocalDateTime diseaseCreateAt = disease.getCreateAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            if (ObjectUtil.isNull(cureReserveDTO)||diseaseCreateAt.isAfter(cureReserveDTO.getCreatedAt()) ) {
                cureReserveDTO = cureConsultFeignClient.getCureReserveByBusinessTypeAndId(SourceBusinessTypeEnum.NOW_OUTPATIENT.getCode(), disease.getId()).getData();
                response.setSourceBusinessType(SourceBusinessTypeEnum.NOW_OUTPATIENT.getCode());
            }
        }
        //获取复诊时间等信息
        getReserveDateAndType(response, cureReserveDTO);
        DoctorVO doctorVO =doctorFacadePlus.selectByUcDoctorId(request.getUcDoctorId());
        response.setSurName(doctorVO.getName() != null ? doctorVO.getName(): "");

        List<String> diagnosisNames = recentDiagnosisInfoUc.stream().filter(Objects::nonNull).map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.toList());
        response.setDiagnosisName(diagnosisNames);

        return response;
    }

    private void getReserveDateAndType(PreOrSupMedicalRecordsResponse response, CureReserveDTO cureReserveDTO) {
        if (Objects.nonNull(cureReserveDTO) && Objects.nonNull(cureReserveDTO.getCureReserveId())) {
            // 自定义日期格式，包括年、月、日、时、分、秒
            String revisitTime = cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.CHINA));
            response.setReserveDate(revisitTime);
            response.setReserveType(cureReserveDTO.getRevisitType().equals(RevisitTypeEnum.ONLINE.getCode())?RevisitTypeEnum.ONLINE.getCode():RevisitTypeEnum.OFFLINE.getCode());

            // 根据小时判断上午或下午：小时小于12为上午，>=12为下午
            int amOrPm = (cureReserveDTO.getReserveDate().getHour() < 12) ? 1 : 2;
            response.setReserveDetail(amOrPm);
        }
    }

    private List<PatientDiseaseDTO> getPatientDiseaseDTOS(Long ucPatientId, Long ucDoctorId, Date timeFrom, Date timeTo) {
        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(ucDoctorId);
        patientDiseaseRequest.setUcPatientId(ucPatientId);
        patientDiseaseRequest.setCreateAtFrom(timeFrom);
        patientDiseaseRequest.setCreateAtTo(timeTo);
        List<PatientDiseaseDTO> patientDiseaseList = emrFeignPlus.selectByPatientDiseaseRequest(patientDiseaseRequest);
        return patientDiseaseList;
    }

    @Override
    public String serialNumber(Long recomId, Integer recomType) {
        if (MedicationRecom.RECOM_TYPE_HEALTH == recomType) {
            DrHealthPrescription byId = this.healthPrescriptionMapper.findById(recomId);
            if (byId != null) {
                return byId.getSerialNumber();
            }
        } else if (MedicationRecom.RECOM_TYPE_OUTLINE == recomType) {
        } else {
            MedicationRecom recom = this.medicationRecomDao.get(recomId);
            if (recom != null) {
                return recom.getSerialNumber();
            }
        }
        return null;
    }

    /**
     * 处方1h/23h未购提醒
     *
     * @param recomId
     */
    public void recomNotBuyRemind(Long recomId) {
        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder().recomId(recomId).build();
        //处方1h,23h未购提醒消息
        mqMessageHandler.sendDelyMsg(recom23hNoBuyTopic, null, recom1hNoBuy, consultMqMsg);
        mqMessageHandler.sendDelyMsg(recom23hNoBuyTopic, null, recom23hNoBuy, consultMqMsg);
        recomUtil.sendWorkOrderEvent(recomId);
        LOGGER.info("保存西药处方发送mq消息 recomId:{}", recomId);
    }

    public void invalidActivityRecord(Long recommendId, Integer activityType, Long ucDoctorId) {
        ActivityRecord activityRecord = activityRecordService.getOne(
                Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getRecommendId, recommendId).eq(ActivityRecord::getActivityType, activityType)
        );
        if (null != activityRecord) {
            activityRecord.setEffectiveStatus(0);
            activityRecord.setChangedAt(new Date());
            activityRecord.setChangedBy(ucDoctorId);
            activityRecordService.updateById(activityRecord);
        }
    }

    @Override
    public boolean patientIfExistRecom(Long patientId, Long doctorId) {
        Long count = medicationRecomDao.getCountByPatientId(patientId, doctorId);
        if(count > 0){
            return true;
        }
        return false;
    }

    @Override
    public LatestPrescriptionDoctorDTO getLatestPrescriptionDoctor(Long ucPatientId) {
        LambdaQueryWrapper<MedicationRecom> queryWrapper = Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getUcPatientId, ucPatientId)
                .eq(MedicationRecom::getInvalid, 0)
                .in(MedicationRecom::getForceRecom, Arrays.asList(1,2))
                .orderByDesc(MedicationRecom::getId)
                .last("limit 1");
        MedicationRecom medicationRecom = drMedicationRecomService.getOne(queryWrapper);
        if (Objects.nonNull(medicationRecom)){
            return LatestPrescriptionDoctorDTO.builder().id(medicationRecom.getId()).doctorId(medicationRecom.getDoctorId()).ucDoctorId(medicationRecom.getUcDoctorId()).agencyId(medicationRecom.getAgencyId()).build();
        }
        return null;
    }

    @Override
    public PageResult<UnifiedPrescriptionInstanceInfoVO> patientPrescriptionList(QueryPrescriptionRequest request) {
        PageResult<UnifiedPrescriptionInstanceInfoVO> page = new PageResult<>();
        UnifiedPrescriptionInstanceInfoVO vo = new UnifiedPrescriptionInstanceInfoVO();
        vo.setPrescriptionInstanceId(0L);
        vo.setPrescriptionInstanceType(0);
        vo.setSerialNumber("111");
        vo.setPrescriptionSn("222");
        vo.setPrescriptionName("333");
        vo.setAgencyId(1);
        vo.setPrescriptionType(1);
        vo.setPrescriptionBusinessType(0);
        vo.setPrice(new BigDecimal("0"));
        vo.setOrderSn("");
        vo.setBuyStatus(0);
        vo.setInvalidStatus(0);
        vo.setMedicineDetailList(Lists.newArrayList());
        vo.setClinicalPrescriptionFlag(0);
        vo.setTreatmentResult(0);
        page.setTotalCount(1);
        page.setPageSize(1);
        page.setTotalPage(1);
        page.setCurrPage(1);
        page.setHasNext(false);
        page.setList(Arrays.asList(vo));
        return page;
    }

    @Override
    public List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(Long ucDoctorId, Long ucPatientId, String timeFrom, String timeTo) {
        LOGGER.info("getRecomDTOByUcDoctorIdAndUcPatientIdAndTime[]ucDoctorId:{} ucPatientId：{} timeFrom：{} timeTo：{}", ucDoctorId, ucPatientId, timeFrom, timeTo);
        return medicationRecomMapper.getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
    }

    @Override
    public List<MedicationRecommendDTO> getRecomDTOByRequest(RecomQueryRequest request) {
        LOGGER.info("getRecomDTOByRequest request：{}", request);
        return medicationRecomMapper.getRecomDTOByRequest(request.getUcPatientIdList(), request.getTimeFrom(), request.getTimeTo());
    }

    @Override
    public MedicationRecommendDTO getPrescriptionByRequireId(Long requireId) {
        MedicationRecom medicationRecom = drMedicationRecomService.getOne(Wrappers.lambdaQuery(MedicationRecom.class)
                .eq(MedicationRecom::getRequireId, requireId));
        return Optional.ofNullable(medicationRecom)
                .map(item -> cn.hutool.core.bean.BeanUtil.copyProperties(medicationRecom, MedicationRecommendDTO.class))
                .orElse(null);
    }

    private void checkRecommendRepealVerifyRequest(RecommendRepealVerifyRequest recommendRepealVerifyRequest) {
        if (StrUtil.isBlank(recommendRepealVerifyRequest.getParentInstanceSn())) {
            Assert.isTrue(Objects.nonNull(recommendRepealVerifyRequest.getRecommendId()) && Objects.nonNull(recommendRepealVerifyRequest.getRecommendType()),
                    () -> new BusinessException(ExceptionCodes.PARAM_ERROR));
        }
    }

    /**
     * 处方作废的校验,兼容联合处方或中西药处方,健康辅助方
     *
     * @author liuqiuyi
     * @date 2024/8/29 09:19
     */
    @Override
    public RecommendRepealVerifyDTO recommendRepealVerify(RecommendRepealVerifyRequest recommendRepealVerifyRequest) {
        LOGGER.info("处方作废校验的入参为：{}", JSONUtil.toJsonStr(recommendRepealVerifyRequest));
        checkRecommendRepealVerifyRequest(recommendRepealVerifyRequest);
        // 兼容用药建议
        Integer unionPrescriptionInnerType = recomUtil.checkUnionPrescriptionInnerType(recommendRepealVerifyRequest.getParentInstanceSn());
        /*
         * 1.兼容历史版本，阳光化收入结算三期上线后，统一传入parentInstanceSn，只有老数据作废才传recomId
         * 2.健康辅助方单独作废的场景
         */
        if (StrUtil.isBlank(recommendRepealVerifyRequest.getParentInstanceSn())) {
            RecommendRepealVerifyDTO recommendRepealVerifyDTO = new RecommendRepealVerifyDTO();
            String serialNumber;
            if (Objects.equals(MedicationRecom.RECOM_TYPE_HEALTH, recommendRepealVerifyRequest.getRecommendType())) {
                DrHealthPrescription healthPrescription = doHealthRecommendRepealVerify(recommendRepealVerifyRequest.getRecommendId(), Boolean.TRUE);
                serialNumber = healthPrescription.getSerialNumber();
            } else {
                // 调用之前的老方法
                MedicationRecom medicationRecom = verifyRecomByRecomId(recommendRepealVerifyRequest.getRecommendId(), Boolean.TRUE);
                serialNumber = medicationRecom.getSerialNumber();
            }
            if (allHealthPrescription(serialNumber)) {
                //只有健康辅助方
                recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.HEALTH_MESSAGE);
            } else {
                recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.WESTERN_MESSAGE);
            }
            if (ObjectUtil.isNotNull(recommendRepealVerifyDTO.getMessage()) && ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
                // 已经赋值过且是用药建议（改成用药建议的报错）
                recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.MEDICAL_ADVICE_MESSAGE);
            }
            return recommendRepealVerifyDTO;
        }

        // 3.联合处方的作废校验
        RecommendRepealVerifyDTO recommendRepealVerifyDTO = unitedRecommendRepealVerify(recommendRepealVerifyRequest.getParentInstanceSn());
        if (allHealthPrescription(recommendRepealVerifyRequest.getParentInstanceSn())) {
            //只有健康辅助方
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.HEALTH_MESSAGE);
        } else {
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.WESTERN_MESSAGE);
        }
        if (ObjectUtil.isNotNull(recommendRepealVerifyDTO.getMessage()) && ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
            // 已经赋值过且是用药建议（改成用药建议的报错）
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.MEDICAL_ADVICE_MESSAGE);
        }
        return recommendRepealVerifyDTO;
    }

    private RecommendRepealVerifyDTO unitedRecommendRepealVerify(String parentInstanceSn) {
        // 0.父处方审核通过
        PrescriptionInstanceRelation parentInstanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
        if (ObjectUtil.notEqual(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.YES_SEND_STATE, parentInstanceRelation.getSendState())) {
            log.warn("认领治疗方案，该治疗方案未审核完毕，prescriptionSn:{}", parentInstanceSn);
            throw new BusinessException(ExceptionCodes.PRESCRIPTION_HAS_NOT_BEEN_REVIEWED, "处方未审核完毕，无法作废，请稍后再试");
        }
        // 1.查询关联的子处方
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = instanceRelationService.listByParentSn(parentInstanceSn);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            LOGGER.warn("根据父处方实例编号未查询到子处方实例信息，请求参数为：{}", parentInstanceSn);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        RecommendRepealVerifyDTO recommendRepealVerifyDTO = new RecommendRepealVerifyDTO();
        recommendRepealVerifyDTO.setPrescriptionInstanceRelationList(prescriptionInstanceRelationList);
        // 2.分组查询处方对应的订单信息和作废状态
        Map<Integer, List<PrescriptionInstanceRelation>> instanceTypeInstanceRelationListMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getInstanceType));
        Map<String, Set<String>> recomendTypeIdOrderSnListResultMap = Maps.newHashMap();
        Set<Integer> invalidStatusSet = Sets.newHashSet();
        Set<Integer> expireAtStatusSet = Sets.newHashSet();
        if (instanceTypeInstanceRelationListMap.containsKey(MedicationRecom.RECOM_TYPE_HEALTH)) {
            Set<Long> healthRecommendIds = instanceTypeInstanceRelationListMap.get(MedicationRecom.RECOM_TYPE_HEALTH).stream()
                    .map(PrescriptionInstanceRelation::getInstanceId).collect(toSet());
            // 健康用品订单信息
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(healthRecommendIds, MedicationRecom.RECOM_TYPE_HEALTH);
            Map<String, Set<String>> recomendTypeIdOrderSnListMap = orderStatusVOList.stream()
                    .filter(orderStatusVO -> ObjectUtil.notEqual(OrderStatusEnum.CANCELED.getCode(), orderStatusVO.getStatus()))
                    .collect(groupingBy(orderStatusVO -> MedicationRecom.RECOM_TYPE_HEALTH + "_" + orderStatusVO.getRecomId(), mapping(OrderStatusVO::getOrderSn, toSet())));
            recomendTypeIdOrderSnListResultMap.putAll(recomendTypeIdOrderSnListMap);
            // 健康用品作废信息和过期时间
            healthPrescriptionMapper.listByIds(healthRecommendIds).forEach(healthPrescription -> {
                invalidStatusSet.add(healthPrescription.getInvalid());
                expireAtStatusSet.add(healthPrescription.getExpireAt().before(new Date()) ? 1 : 0);
            });
        }
        List<PrescriptionInstanceRelation> westernInstanceList = instanceTypeInstanceRelationListMap.getOrDefault(MedicationRecom.RECOM_TYPE_WESTERN, Lists.newArrayList());
        List<PrescriptionInstanceRelation> chineseInstanceList = instanceTypeInstanceRelationListMap.getOrDefault(MedicationRecom.RECOM_TYPE_CHINESE, Lists.newArrayList());
        westernInstanceList.addAll(chineseInstanceList);
        Set<Long> recommendIds = westernInstanceList.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toSet());
        // 中西药处方作废信息和过期信息
        medicationRecomDao.getMedicationRecomByIds(recommendIds).forEach(medicationRecom -> {
            invalidStatusSet.add(medicationRecom.getInvalid());
            expireAtStatusSet.add(medicationRecom.getExpireAt().before(new Date()) ? 1 : 0);
        });
        // 3.判断联合处方的作废状态
        if (invalidStatusSet.size() == 1 && Objects.equals(invalidStatusSet.iterator().next(), MedicationRecom.INVALID_YES)) {
            throw new BusinessException(ExceptionCodes.RECOM_INVALID_SUCCESS_NOT_REPEAT);
        }
        // 4.判断联合处方的过期状态
        if (expireAtStatusSet.size() == 1 && Objects.equals(expireAtStatusSet.iterator().next(), MedicationRecom.INVALID_YES)) {
            throw new BusinessException(ExceptionCodes.RECOM_EXPIRE_NOT_INVALID);
        } else if (expireAtStatusSet.size() > 1) {
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.PART_INVALID_INVALID_MESSAGE);
            return recommendRepealVerifyDTO;
        }
        // 中西药订单信息
        List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(recommendIds, MedicationRecom.RECOM_TYPE_WESTERN);
        Map<String, Set<String>> recomendTypeIdOrderSnListMap = orderStatusVOList.stream()
                .filter(orderStatusVO -> ObjectUtil.notEqual(OrderStatusEnum.CANCELED.getCode(), orderStatusVO.getStatus()))
                .collect(groupingBy(orderStatusVO -> MedicationRecom.RECOM_TYPE_WESTERN + "_" + orderStatusVO.getRecomId(), mapping(OrderStatusVO::getOrderSn, toSet())));
        recomendTypeIdOrderSnListResultMap.putAll(recomendTypeIdOrderSnListMap);
        // 3.判断是否存在订单，且全部购买
        boolean allMatch = prescriptionInstanceRelationList.stream().allMatch(prescriptionInstanceRelation -> {
            if (Objects.equals(prescriptionInstanceRelation.getInstanceType(), MedicationRecom.RECOM_TYPE_HEALTH)) {
                return recomendTypeIdOrderSnListResultMap.containsKey(MedicationRecom.RECOM_TYPE_HEALTH + "_" + prescriptionInstanceRelation.getInstanceId());
            } else {
                return recomendTypeIdOrderSnListResultMap.containsKey(MedicationRecom.RECOM_TYPE_WESTERN + "_" + prescriptionInstanceRelation.getInstanceId());
            }
        });
        if (allMatch) {
            throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
        }
        // 4.不存在订单，全部未下单
        if (CollectionUtil.isEmpty(recomendTypeIdOrderSnListResultMap)) {
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.WESTERN_MESSAGE);
            return recommendRepealVerifyDTO;
        }
        // 5.其中一类处方未购买
        boolean anyMatch = prescriptionInstanceRelationList.stream().anyMatch(prescriptionInstanceRelation -> {
            if (Objects.equals(prescriptionInstanceRelation.getInstanceType(), MedicationRecom.RECOM_TYPE_HEALTH)) {
                return !recomendTypeIdOrderSnListResultMap.containsKey(MedicationRecom.RECOM_TYPE_HEALTH + "_" + prescriptionInstanceRelation.getInstanceId());
            } else {
                return !recomendTypeIdOrderSnListResultMap.containsKey(MedicationRecom.RECOM_TYPE_WESTERN + "_" + prescriptionInstanceRelation.getInstanceId());
            }
        });
        if (anyMatch) {
            recommendRepealVerifyDTO.setMessage(RecommendRepealVerifyDTO.PART_BUY_INVALID_MESSAGE);
            return recommendRepealVerifyDTO;
        }
        return recommendRepealVerifyDTO;
    }

    /**
     * 执行校验逻辑，目前就算是联合处方，每种类型的处方最多也就2个，展示不用担心性能问题
     */
    private DrHealthPrescription doHealthRecommendRepealVerify(Long healthRecommendId, Boolean checkOrderStatusAndExpireAt) {
        DrHealthPrescription healthPrescription = healthPrescriptionMapper.findById(healthRecommendId);
        if (null == healthPrescription) {
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        if (Objects.equals(MedicationRecom.INVALID_YES, healthPrescription.getInvalid())) {
            throw new BusinessException(ExceptionCodes.RECOM_INVALID_SUCCESS_NOT_REPEAT);
        }
        if (checkOrderStatusAndExpireAt && healthPrescription.getExpireAt().before(Calendar.getInstance().getTime())) {
            throw new BusinessException(ExceptionCodes.RECOM_EXPIRE_NOT_INVALID);
        }
        // 订单状态校验，存在订单且不是已取消状态,不能作废
        if (checkOrderStatusAndExpireAt && Objects.equals(Boolean.FALSE, this.checkRecomOrderStatus(healthRecommendId, MedicationRecom.RECOM_TYPE_HEALTH))) {
            throw new BusinessException(ExceptionCodes.ORDER_SHIPPED_NOT_INVALID);
        }
        return healthPrescription;
    }

    /**
     * 联合处方作废
     *
     * @param recommendInvalidRequest
     * @author liuqiuyi
     * @date 2024/8/29 13:59
     */
    @Override
    public RecomInvalidResultBO recommendInvalid(RecommendRepealVerifyRequest recommendInvalidRequest) {
        LOGGER.info("处方作废的入参为：{}", JSONUtil.toJsonStr(recommendInvalidRequest));
        // 1.调用校验接口
        RecommendRepealVerifyDTO repealVerifyDTO = recommendRepealVerify(recommendInvalidRequest);
        /*
         * a.兼容历史版本，阳光化收入结算三期上线后，统一传入parentInstanceSn，只有老数据作废才传recomId
         * b.健康辅助方单独作废的场景
         */
        if (StrUtil.isBlank(recommendInvalidRequest.getParentInstanceSn())) {
            RecomInvalidResultBO recomInvalidResultBO;
            LOGGER.info("非联合处方作废，处方id：{}，处方类型：{}", recommendInvalidRequest.getRecommendId(), recommendInvalidRequest.getRecommendType());
            Assert.isTrue(ObjectUtil.isNotNull(recommendInvalidRequest.getMessageId()), () -> new com.drstrong.health.common.exception.BusinessException("非联合处方作废，消息ID不能为空"));
            IRecomService recomService = SpringUtil.getBean(IRecomService.class);
            if (Objects.equals(MedicationRecom.RECOM_TYPE_HEALTH, recommendInvalidRequest.getRecommendType())) {
                HealthRecommendInvalidRequest healthRecommendInvalidRequest = HealthRecommendInvalidRequest.builder()
                        .recommendId(recommendInvalidRequest.getRecommendId())
                        .messageId(recommendInvalidRequest.getMessageId())
                        .operatorId(recommendInvalidRequest.getOperationId())
                        .sendImMessage(Boolean.TRUE)
                        .build();
                recomInvalidResultBO = recomService.healthRecommendInvalid(healthRecommendInvalidRequest);
            } else {
                ResponseVO<RecomInvalidResultBO> recomInvalidResultBOResponseVO =
                        recomService.invalidRecomHealthMall(recommendInvalidRequest.getRecommendId(), recommendInvalidRequest.getMessageId(), Boolean.TRUE);
                recomInvalidResultBO = recomInvalidResultBOResponseVO.getData().get(0);
            }
            //埋点相关方法
            List<RecomInvalidResultBO> recomInvalidResultBOList = new ArrayList<>();
            recomInvalidResultBOList.add(recomInvalidResultBO);
            buildEventTraceMsgSend(recomInvalidResultBOList);
            return recomInvalidResultBO;
        }
        // 3.联合处方的场景，分别调用作废
        LOGGER.info("联合处方作废，父处方实例编号为：{}", recommendInvalidRequest.getParentInstanceSn());
        List<RecomInvalidResultBO> recomInvalidResultBOList = Lists.newArrayListWithCapacity(repealVerifyDTO.getPrescriptionInstanceRelationList().size());
        for (PrescriptionInstanceRelation prescriptionInstanceRelation : repealVerifyDTO.getPrescriptionInstanceRelationList()) {
            IRecomService recomService = SpringUtil.getBean(IRecomService.class);
            if (Objects.equals(MedicationRecom.RECOM_TYPE_HEALTH, prescriptionInstanceRelation.getInstanceType())) {
                HealthRecommendInvalidRequest healthRecommendInvalidRequest = HealthRecommendInvalidRequest.builder()
                        .recommendId(prescriptionInstanceRelation.getInstanceId())
                        .messageId(recommendInvalidRequest.getMessageId())
                        .operatorId(recommendInvalidRequest.getOperationId())
                        .sendImMessage(Boolean.FALSE)
                        .build();
                RecomInvalidResultBO recomInvalidResultBO = recomService.healthRecommendInvalid(healthRecommendInvalidRequest);
                recomInvalidResultBOList.add(recomInvalidResultBO);
            } else if (Objects.equals(MedicationRecom.RECOM_TYPE_WESTERN, prescriptionInstanceRelation.getInstanceType()) ||
                    Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, prescriptionInstanceRelation.getInstanceType())) {
                // 调用之前的老方法，但是不推送IM消息
                ResponseVO<RecomInvalidResultBO> recomInvalidResultBOResponseVO = recomService.invalidRecomHealthMall(prescriptionInstanceRelation.getInstanceId(),
                        recommendInvalidRequest.getMessageId(), Boolean.FALSE);
                RecomInvalidResultBO recomInvalidResultBO = recomInvalidResultBOResponseVO.getData().get(0);
                recomInvalidResultBOList.add(recomInvalidResultBO);
            }
        }
        if (CollectionUtil.isEmpty(recomInvalidResultBOList) ||
                recomInvalidResultBOList.stream().allMatch(recomInvalidResultBO -> Objects.equals(recomInvalidResultBO.getInvalid(), MedicationRecom.INVALID_DEFAULT))) {
            throw new BusinessException(ExceptionCodes.RECOM_EXPIRE_NOT_INVALID, "处方作废失败");
        }
        // 4.联合处方作废,只推送一个 IM 消息
        PrescriptionInstanceRelation prescriptionInstanceRelation = repealVerifyDTO.getPrescriptionInstanceRelationList().get(0);
        Map<Long, String> doctorNamesMap = doctorFeignClient.doctorNames(Sets.newHashSet(prescriptionInstanceRelation.getUcDoctorId()));
        SendPrescriptionInvalidMsgDTO sendPrescriptionInvalidMsgDTO = SendPrescriptionInvalidMsgDTO.builder()
                .patientId(prescriptionInstanceRelation.getPatientId())
                .doctorId(prescriptionInstanceRelation.getDoctorId())
                .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                .ucDoctorId(prescriptionInstanceRelation.getUcDoctorId())
                // 这个接口的返回值不是uc_user_id。。。
                .doctorName(doctorNamesMap.get(prescriptionInstanceRelation.getDoctorId()))
                .parentPrescriptionSn(recommendInvalidRequest.getParentInstanceSn())
                .build();
        // 用药建议不进行推送处方作废IM
        Integer unionPrescriptionInnerType = recomUtil.checkUnionPrescriptionInnerType(recommendInvalidRequest.getParentInstanceSn());
        if (ObjectUtil.notEqual(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
            mallPrescriptionHandler.sendPrescriptionInvalidMsg(sendPrescriptionInvalidMsgDTO);
        }
        //埋点相关方法
        buildEventTraceMsgSend(recomInvalidResultBOList);
        //线上病历作废
        emrFeignPlus.invalidByParentInstanceSn(recommendInvalidRequest.getParentInstanceSn());
        // 失效患者待支付待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(), PatientBacklogOperationEnum.EXPIRE_PRESCRIPTION_UNPAID.getValue(), recommendInvalidRequest.getParentInstanceSn());
        //关闭处方代购ai场景
        closePreWaitBuyAiAgent(recommendInvalidRequest.getParentInstanceSn(), prescriptionInstanceRelation.getUcPatientId(), prescriptionInstanceRelation.getUcDoctorId());
        // 随便给一个，前端压根没用这个返回值
        return recomInvalidResultBOList.get(0);
    }

    /**
     * 执行健康辅助方作废
     * <p/> 不要直接执行这个方法,直接调用 RecomServiceImpl#recommendInvalid(.RecommendRepealVerifyRequest) 进行作废,会进行一些前置校验
     *
     * @author liuqiuyi
     * @date 2024/8/30 10:08
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public RecomInvalidResultBO healthRecommendInvalid(HealthRecommendInvalidRequest recommendInvalidRequest) {
        LOGGER.info("健康辅助方实例作废，参数为：{}", JSONUtil.toJsonStr(recommendInvalidRequest));
        DrHealthPrescription healthPrescription = healthPrescriptionMapper.findById(recommendInvalidRequest.getRecommendId());
        Assert.isTrue(Objects.nonNull(healthPrescription), () -> new BusinessException(ExceptionCodes.RECOM_NOT_EXIST));
        // 1.如果健康辅助方产生了订单,或者订单不是已作废，则不处理健康辅助方的作废状态
        RecomInvalidResultBO recomInvalidResultBO = RecomInvalidResultBO.builder()
                .recomId(recommendInvalidRequest.getRecommendId())
                .id(Objects.nonNull(recommendInvalidRequest.getMessageId()) ? String.valueOf(recommendInvalidRequest.getMessageId()) : null)
                .invalid(MedicationRecom.INVALID_DEFAULT)
                .orderIds(Lists.newArrayList())
                .recommendType(MedicationRecom.RECOM_TYPE_HEALTH)
                .build();
        // 已作废的不处理
        if (Objects.equals(MedicationRecom.INVALID_YES, healthPrescription.getInvalid())) {
            LOGGER.info("该健康辅助方已经是作废状态，不处理，recommendId：{}", recommendInvalidRequest.getRecommendId());
            return recomInvalidResultBO;
        }
        // 校验过期状态,已过期的不处理
        if (healthPrescription.getExpireAt().before(new Date())) {
            LOGGER.info("健康辅助方作废时，该健康辅助方已过期，不处理，recommendId：{}", recommendInvalidRequest.getRecommendId());
            return recomInvalidResultBO;
        }
        Boolean checkRecomOrderStatus = checkRecomOrderStatus(recommendInvalidRequest.getRecommendId(), MedicationRecom.RECOM_TYPE_HEALTH);
        if (ObjectUtil.equals(checkRecomOrderStatus, Boolean.FALSE)) {
            LOGGER.info("健康辅助方作废时，已经产生了非取消状态的订单，不处理，recommendId：{}", recommendInvalidRequest.getRecommendId());
            return recomInvalidResultBO;
        }
        // 修改作废状态
        healthPrescription.setInvalid(MedicationRecom.INVALID_YES);
        healthPrescription.setInvalidAt(new Date());
        healthPrescription.setChangedAt(new Date());
        healthPrescription.setChangedBy(recommendInvalidRequest.getOperatorId().toString());
        healthPrescriptionMapper.updateById(healthPrescription);
        // 发送处方作废消息，目前这块的逻辑在商城中
        if (ObjectUtil.equals(recommendInvalidRequest.getSendImMessage(), Boolean.TRUE)) {
            mallPrescriptionHandler.sendHealthInvalidMsg(healthPrescription);
        }
        //更新消息状态
        if (Objects.nonNull(recommendInvalidRequest.getMessageId())) {
            RecommendInvalidDTO recommendInvalidDTO = new RecommendInvalidDTO();
            recommendInvalidDTO.setMsgId(recommendInvalidRequest.getMessageId());
            CommonResponse commonResponse = imServiceApi.recommendInvalid(recommendInvalidDTO);
            LOGGER.info("健康辅助方作废消息状态修改：messageId:{},result:{}", recommendInvalidRequest.getMessageId(), JSONUtil.toJsonStr(commonResponse));
        }
        // 返回数据
        recomInvalidResultBO.setInvalidTime(new Date());
        recomInvalidResultBO.setResult(Boolean.TRUE);
        recomInvalidResultBO.setInvalid(MedicationRecom.INVALID_YES);
        recomInvalidResultBO.setDesc("作废成功，请重新开具处方");
        //关闭处方代购ai场景
        closePreWaitBuyAiAgent(healthPrescription.getSerialNumber(), healthPrescription.getUcPatientId(), healthPrescription.getUcDoctorId());
        return recomInvalidResultBO;
    }

    private Map<Long, PatientNameVO> queryPatientId(String key, Long ucDoctorId) {
        // 处理搜索关键字
        if (StringUtils.isNotBlank(key)) {
            if (EmojiUtil.containsEmoji(key)) {
                return Maps.newHashMap();
            }
            key = EmojiUtil.transferredMeaning(key);
        }
        // 转换医生id
        List<DoctorCityInfo> doctorCityInfoList = doctorFeignClient.queryDoctorCityInfoById(null, ucDoctorId).getData();
        Long doctorId = doctorCityInfoList.get(0).getDoctorId();
        // 查询医生关联的患者， 参照之前的写法
        return doctorFeignClient.getPaientNames(doctorId, key);

    }

    /**
     * 医生端 - 处方记录
     *
     * @param listRecommendByParamDTO
     * @author liuqiuyi
     * @date 2024/9/12 21:36
     */
    @Override
    public PageVO<RecomLiteVO> doctorRecommendList(ListRecommendByParamDTO listRecommendByParamDTO) {
        LOGGER.info("医生端查询处方记录的入参：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        // 1.查询医生绑定的患者id
        Map<Long, PatientNameVO> patientNamesMap = queryPatientId(listRecommendByParamDTO.getSearchName(), listRecommendByParamDTO.getUcDoctorIds().iterator().next());
        if (StrUtil.isNotBlank(listRecommendByParamDTO.getSearchName()) && CollectionUtil.isNotEmpty(patientNamesMap)) {
            listRecommendByParamDTO.setPatientIds(patientNamesMap.keySet());
        }
        // 2.调用患者端的接口，查询联合处方 + 非联合处方的数据
        PageVO<MedicationRecomVO> medicationRecomVOPageVO = prescriptionService.getListByPatientUserCenter(listRecommendByParamDTO);
        if (CollectionUtils.isEmpty(medicationRecomVOPageVO.getResult())) {
            LOGGER.info("未查询到医生的处方信息，请求的参数为：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
            return PageVO.newBuilder().totalCount(0).pageSize(listRecommendByParamDTO.getNum()).pageNo(listRecommendByParamDTO.getPage()).result(Lists.newArrayList()).build();
        }
        // 3.参照之前的方法，设置药品等数据
        List<MedicationRecomVO> medicationRecomVOPageVOResult = medicationRecomVOPageVO.getResult();
        Set<Long> recomIds = medicationRecomVOPageVOResult.stream().map(MedicationRecomVO::getId).collect(toSet());
        List<RecomLiteVO> recomLiteVOS = this.buildRecomDetail(medicationRecomVOPageVOResult, recomIds);
        // 4.处理推荐列表患者昵称
        this.handleRecomLite(recomLiteVOS, patientNamesMap);
        // 5.设置审核状态
        this.handleRecomAuditStatus(recomLiteVOS, recomIds);
        // 6.标记业务类型
        buildPolicyBusinessCodeList(recomLiteVOS);
        return PageVO.newBuilder()
                .pageNo(medicationRecomVOPageVO.getPageNo()).pageSize(medicationRecomVOPageVO.getPageSize()).totalCount(medicationRecomVOPageVO.getTotalCount())
                .result(recomLiteVOS).offset(medicationRecomVOPageVO.getOffset()).build();
    }

    private Map<String, Integer> queryActivityFlag(List<MedicationRecomVO> recoms) {
        Set<String> allInstanceSnList = Sets.newHashSet();
        recoms.forEach(recomLiteVO -> {
            if (recomLiteVO.getHasParentInstanceSn()) {
                allInstanceSnList.addAll(recomLiteVO.getInstanceSnList());
            } else {
                allInstanceSnList.add(recomLiteVO.getSerialNumber());
            }
        });
        return activityTemplateService.listActivityIdBySerialNumber(allInstanceSnList);
    }

    private RecomDetailDTO queryRecomDetail(List<MedicationRecomVO> recoms) {
        Set<String> instanceSnList = Sets.newHashSet();
        recoms.forEach(medicationRecomVO -> {
            if (StrUtil.isNotBlank(medicationRecomVO.getParentSn())) {
                instanceSnList.addAll(medicationRecomVO.getInstanceSnList());
            } else {
                instanceSnList.add(medicationRecomVO.getSerialNumber());
            }
        });
        RecomDetailDTO recomDetailDTO = drMedicationRecomService.getRecomDetailsByInstanceSn(instanceSnList);
        Map<String, List<DrHealthPrescriptionDetail>> healthDetailsByInstanceSnMap = healthPrescriptionService.getRecomDetailsByInstanceSn(instanceSnList);
        recomDetailDTO.setInstanceSnHealthDetailMap(healthDetailsByInstanceSnMap);
        return recomDetailDTO;
    }

    /**
     * 组装药品信息和用法用量等信息，参照之前的方法
     */
    private List<RecomLiteVO> buildRecomDetail(List<MedicationRecomVO> recoms, Set<Long> recomIds) {
        List<RecomLiteVO> liteVO = Lists.newArrayList();
        // 1.查询药品详情
        RecomDetailDTO recomDetailDTO = queryRecomDetail(recoms);
        Map<String, List<MedicationRecomDetail>> recomDetailsByInstanceSnMap = recomDetailDTO.getInstanceSnRecomDetailMap();
        Map<String, List<DrHealthPrescriptionDetail>> healthDetailsByInstanceSnMap = recomDetailDTO.getInstanceSnHealthDetailMap();
        Map<String, MedicationRecom> instanceSnRecomMap = recomDetailDTO.getInstanceSnRecomMap();
        // 2.查询临观标识
        Map<String, Integer> recommendSnActivityFlagMap = queryActivityFlag(recoms);
        // 3.组装药品信息
        for (MedicationRecomVO recom : recoms) {
            Integer activityFlag = null;
            List<RecomSkuVO> skus = new ArrayList<>();
            if (StrUtil.isNotBlank(recom.getParentSn())) {
                // 联合处方,取所有处方的药品信息
                Set<String> instanceSnList = recom.getInstanceSnList();
                instanceSnList.forEach(recommendSn -> {
                    if (recommendSn.startsWith(PropertyValueConstants.MEDICATION_HEALTH_SERIAL_PRE) && healthDetailsByInstanceSnMap.containsKey(recommendSn)) {
                        healthDetailsByInstanceSnMap.get(recommendSn).forEach(drHealthPrescriptionDetail -> {
                            RecomSkuVO sku = new RecomSkuVO();
                            sku.setSkuId(drHealthPrescriptionDetail.getSkuId());
                            sku.setName(drHealthPrescriptionDetail.getSkuName());
                            sku.setQuantity(drHealthPrescriptionDetail.getQuantity());
                            skus.add(sku);
                        });
                    } else if (recomDetailsByInstanceSnMap.containsKey(recommendSn)) {
                        List<MedicationRecomDetail> medicationRecomDetails = recomDetailsByInstanceSnMap.get(recommendSn);
                        for (int i = 0; i < medicationRecomDetails.size(); i++) {
                            MedicationRecomDetail medicationRecomDetail = medicationRecomDetails.get(i);
                            RecomSkuVO sku = new RecomSkuVO();
                            if (StrUtil.isNotBlank(medicationRecomDetail.getUsages())) {
                                // 西药
                                sku.setName(medicationRecomDetail.getRecomName());
                                sku.setQuantity(medicationRecomDetail.getQuantity());
                                sku.setUsages(medicationRecomDetail.getUsages());
                            } else {
                                if (i != medicationRecomDetails.size() - 1) {
                                    // 中药和协定方，取详情中的最后一条数据，避免重复
                                    continue;
                                }
                                MedicationRecom medicationRecom = instanceSnRecomMap.getOrDefault(recommendSn, new MedicationRecom());
                                if (StrUtil.isNotBlank(medicationRecomDetail.getRecomName())) {
                                    sku.setName(medicationRecomDetail.getRecomName());
                                    sku.setQuantity(medicationRecom.getPostsNum());
                                } else {
                                    sku.setName(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getName());
                                    sku.setQuantity(medicationRecom.getPostsNum());
                                    sku.setShowQuantityFlag(0);
                                }
                                Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                                String usageStr = usage.getTakeMode() + "；" + usage.getTakeTime();
                                sku.setUsages(usageStr);
                            }
                            sku.setSkuId(medicationRecomDetail.getSkuId());
                            skus.add(sku);
                        }
                    }
                });
                boolean anyMatch = instanceSnList.stream().anyMatch(instanceSn -> ObjectUtil.equal(recommendSnActivityFlagMap.get(instanceSn), 1));
                activityFlag = anyMatch ? 1 : 0;
            } else if (recom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN) && recomDetailsByInstanceSnMap.containsKey(recom.getSerialNumber())) {
                // 非联合处方,单独的西药
                recomDetailsByInstanceSnMap.get(recom.getSerialNumber()).forEach(medicationRecomDetail -> {
                    RecomSkuVO sku = new RecomSkuVO();
                    sku.setName(medicationRecomDetail.getRecomName());
                    sku.setQuantity(medicationRecomDetail.getQuantity());
                    sku.setUsages(medicationRecomDetail.getUsages());
                    sku.setSkuId(medicationRecomDetail.getSkuId());
                    skus.add(sku);
                });
                activityFlag = recommendSnActivityFlagMap.getOrDefault(recom.getSerialNumber(), 0);
            } else if (recomDetailsByInstanceSnMap.containsKey(recom.getSerialNumber())) {
                // 非联合处方,单独的中药
                List<MedicationRecomDetail> medicationRecomDetailList = recomDetailsByInstanceSnMap.get(recom.getSerialNumber());
                for (int i = 0; i < medicationRecomDetailList.size(); i++) {
                    MedicationRecomDetail medicationRecomDetail = medicationRecomDetailList.get(i);
                    RecomSkuVO sku = new RecomSkuVO();
                    MedicationRecom medicationRecom = instanceSnRecomMap.getOrDefault(recom.getSerialNumber(), new MedicationRecom());
                    if (i != medicationRecomDetailList.size() - 1) {
                        // 中药和协定方，取详情中的最后一条数据，避免重复
                        continue;
                    }
                    if (StrUtil.isNotBlank(medicationRecomDetail.getRecomName())) {
                        sku.setName(medicationRecomDetail.getRecomName());
                        sku.setQuantity(medicationRecom.getPostsNum());
                    } else {
                        sku.setName(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getName());
                        sku.setQuantity(medicationRecom.getPostsNum());
                        sku.setShowQuantityFlag(0);
                    }
                    Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                    String usageStr = usage.getTakeMode() + "；" + usage.getTakeTime();
                    sku.setUsages(usageStr);
                    sku.setSkuId(medicationRecomDetail.getSkuId());
                    skus.add(sku);
                }
                activityFlag = recommendSnActivityFlagMap.getOrDefault(recom.getSerialNumber(), 0);
            }
            // 是否已购,新加了状态，需要判断如果为1，则为已购买，其他情况为未购
            RecomLiteVO recomVO = new RecomLiteVO(recom.getId(), recom.getPatientId(), recom.getCreatedAt(), recom.getStatus(), recom.getInvalid());
            recomVO.setParentSn(recom.getParentSn());
            recomVO.setSerialNumber(recom.getSerialNumber());
            recomVO.setInstanceSnList(recom.getInstanceSnList());
            recomVO.setSkus(skus);
            recomVO.setExpireAt(recom.getExpireAt());
            recomVO.setExpireStatus(recom.getExpire());
            recomVO.setRecomType(recom.getRecomType());
            recomVO.setActivityFlag(activityFlag);
            recomVO.setUnionPrescriptionInnerType(recom.getUnionPrescriptionInnerType());
            recomVO.setUcPatientId(recom.getUcPatientId());
            recomVO.setPatientProfileId(recom.getPatientProfileId());
            recomVO.setPatientProfileCommonVO(recom.getPatientProfileCommonVO());
            liteVO.add(recomVO);
        }

        // 处理就诊人  列表
        List<RecomLiteVO> toFillData = liteVO.stream().filter(i -> i.getPatientProfileCommonVO() == null).collect(toList());
        if (CollectionUtil.isNotEmpty(toFillData)) {
            List<Long> ucPatientIds = toFillData.stream().map(RecomLiteVO::getUcPatientId).distinct().collect(toList());
            List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
            toFillData.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));
        }
        return liteVO;
    }

    private void buildPolicyBusinessCodeList(List<RecomLiteVO> recomLiteVOS) {
        Set<String> hasParentSnInstanceSnList = Sets.newHashSet();
        List<String> instanceSnList = Lists.newArrayList();
        recomLiteVOS.forEach(recomVO -> {
            if (StrUtil.isNotBlank(recomVO.getParentSn())) {
                hasParentSnInstanceSnList.addAll(recomVO.getInstanceSnList());
            } else {
                instanceSnList.add(recomVO.getSerialNumber());
            }
        });
        Map<String, Set<Integer>> instanceSnBusinessTypeListMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(hasParentSnInstanceSnList).stream()
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn, mapping(PrescriptionInstanceMedicationPolicy::getBusinessType, toSet())));
        Set<String> oldInstanceSnBusinessTypeListMap = instanceRelationService.queryByInstanceSns(instanceSnList).stream()
                .filter(prescriptionInstanceRelation -> ObjectUtil.equals(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), prescriptionInstanceRelation.getInstanceBusinessType()))
                .map(PrescriptionInstanceRelation::getInstanceSn)
                .collect(toSet());
        recomLiteVOS.forEach(recomVO -> {
            if (StrUtil.isNotBlank(recomVO.getParentSn())) {
                Set<Integer> policyBusinessCodeList = recomVO.getInstanceSnList().stream()
                        .map(instanceSnBusinessTypeListMap::get).filter(Objects::nonNull).flatMap(Collection::stream).collect(toSet());
                recomVO.setPolicyBusinessCodeList(policyBusinessCodeList);
            } else {
                if (oldInstanceSnBusinessTypeListMap.contains(recomVO.getSerialNumber())) {
                    recomVO.setPolicyBusinessCodeList(Sets.newHashSet(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()));
                }
            }
        });
    }

    /**
     * 查询物流信息
     *
     * @param prescriptionSn
     * @param orderIdList
     * @author liuqiuyi
     * @date 2024/9/13 16:59
     */
    @Override
    public List<OrderLogisticsInfoVO> shippingList(String prescriptionSn, List<Long> orderIdList) {
        LOGGER.info("查询处方对应的物流信息，请求参数为：prescriptionSn：{}，orderIdList：{}", prescriptionSn, JSONUtil.toJsonStr(orderIdList));
        if (StrUtil.isBlank(prescriptionSn) && CollectionUtil.isEmpty(orderIdList)) {
            return Lists.newArrayList();
        }
        // 1.订单id不为空，直接查询返回
        if (CollectionUtil.isNotEmpty(orderIdList)) {
            return orderRemoteService.getOrderlogisticsDetailInfoList(orderIdList);
        }
        // 2.获取处方id
        List<OrderStatusVO> orderStatusVOList = Lists.newArrayList();
        if (prescriptionSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            Map<Integer, Set<Long>> instanceTypeInstanceIdsMap = instanceRelationService.queryByParentInstanceSn(prescriptionSn).stream()
                    .collect(groupingBy(PrescriptionInstanceRelation::getInstanceType, mapping(PrescriptionInstanceRelation::getInstanceId, toSet())));
            instanceTypeInstanceIdsMap.forEach((instanceType, instanceIds) -> {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(instanceIds, instanceType);
                orderStatusVOList.addAll(orderStatusVOS);
            });
        } else if (prescriptionSn.startsWith(PropertyValueConstants.MEDICATION_HEALTH_SERIAL_PRE)) {
            DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(prescriptionSn);
            if (ObjectUtil.isNotNull(healthPrescription)) {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(healthPrescription.getId()), MedicationRecom.RECOM_TYPE_HEALTH);
                orderStatusVOList.addAll(orderStatusVOS);
            }
        } else {
            PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(prescriptionSn);
            if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(prescriptionInstanceRelation.getInstanceId()), prescriptionInstanceRelation.getInstanceType());
                orderStatusVOList.addAll(orderStatusVOS);
            }
        }
        // 3.查询处方订单的物流信息
        List<Long> allOrderIds = orderStatusVOList.stream().map(OrderStatusVO::getOrderId).distinct().collect(toList());
        return orderRemoteService.getOrderlogisticsDetailInfoList(allOrderIds);
    }

    @Override
    public List<MedicationRecommendDTO> getRecommendBySerialNumbers(List<String> serialNumbers) {
        if (CollectionUtil.isEmpty(serialNumbers)) {
            return Lists.newArrayList();
        }
        List<MedicationRecom> onlinePresInfoBySerialNumberList = drMedicationRecomService.getOnlinePresInfoBySerialNumberList(new HashSet<>(serialNumbers));

        return cn.hutool.core.bean.BeanUtil.copyToList(onlinePresInfoBySerialNumberList, MedicationRecommendDTO.class);
    }

    /**
     * @Description 埋点相关方法
     * @Date 2024/12/17
     * @param recomInvalidResultBO
    **/
    private void buildEventTraceMsgSend(List<RecomInvalidResultBO> recomInvalidResultBO) {
        List<Long> healthRecomIds = new ArrayList<>();
        List<Long> recomIds = new ArrayList<>();
        for (RecomInvalidResultBO bo : recomInvalidResultBO) {
            if (Objects.equals(bo.getRecommendType(), MedicationRecom.RECOM_TYPE_HEALTH)) {
                healthRecomIds.add(bo.getRecomId());
            } else {
                recomIds.add(bo.getRecomId());
            }
        }

        if (CollectionUtils.isNotEmpty(healthRecomIds)) {
            //如果处方类型为健康辅助方走健康辅助方的作废
            recomUtil.sendInvalidHealthRecommendEventTrace(healthRecomIds);
        }

        if (CollectionUtils.isNotEmpty(recomIds)) {
            for (Long recomId : recomIds) {
                //正常的走处方作废
                recomUtil.sendInvalidRecommendEventTrace(recomId);
            }
        }
    }

    private Boolean allHealthPrescription(String serialNumber) {
        if (StrUtil.isEmpty(serialNumber)) {
            return Boolean.FALSE;
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations;
        if (serialNumber.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            prescriptionInstanceRelations = instanceRelationService.listByParentSn(serialNumber);
        } else {
            prescriptionInstanceRelations = prescriptionInstanceRelationMapper.queryAllChildInstanceByInstanceSn(serialNumber);
        }
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return Boolean.TRUE;
        }
        return prescriptionInstanceRelations.stream()
                .map(PrescriptionInstanceRelation::getInstanceType) // 获取所有 type 值
                .distinct() // 只保留不同的值
                .count() == 1 && prescriptionInstanceRelations.stream().allMatch(relation -> ObjectUtil.equals(relation.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()));
    }

    /**
     * 患者处方中的诊断统计
     *
     * @param patientDiseaseCountRequest
     * @return
     */
    @Override
    public PatientDiseaseCountInfoVo patientRecommendDiseaseCount(PatientDiseaseCountRequest patientDiseaseCountRequest) {
        log.info("获取患者处方中的诊断次数信息,请求参数为：{}", JSONUtil.toJsonStr(patientDiseaseCountRequest));
        Assert.notNull(patientDiseaseCountRequest, "参数不能为空");
        Assert.notNull(patientDiseaseCountRequest.getUcDoctorId(), "医生id不能为空");
        Assert.notNull(patientDiseaseCountRequest.getUcPatientId(), "患者id不能为空");
        PatientDiseaseCountInfoVo patientDiseaseCountInfoVo = new PatientDiseaseCountInfoVo();
        // 1.获取患者所有处方中的诊断信息
        List<MedicationRecomWithDiagnosisDTO> medicationRecomWithDiagnosisDTOList = drMedicationRecomDiagnosisMapper.selectRecomWithDiagnosis(patientDiseaseCountRequest.getUcDoctorId(), patientDiseaseCountRequest.getUcPatientId());
        if (CollUtil.isEmpty(medicationRecomWithDiagnosisDTOList)) {
            return patientDiseaseCountInfoVo;
        }
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientDiseaseBaseInfoVoList = countDiagnosisOccurrences(medicationRecomWithDiagnosisDTOList);
        if (CollUtil.isNotEmpty(patientDiseaseBaseInfoVoList)) {
            patientDiseaseBaseInfoVoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
            patientDiseaseCountInfoVo.setAllDiagnosisList(patientDiseaseBaseInfoVoList);
        }
        // 2.获取指定时间内的诊断信息
        if (patientDiseaseCountRequest.getCreateTimeStart() != null) {
            List<MedicationRecomWithDiagnosisDTO> recentPatientDiseaseList = medicationRecomWithDiagnosisDTOList.stream()
                    .filter(patientDisease -> patientDisease.getCreatedAt().after(patientDiseaseCountRequest.getCreateTimeStart()))
                    .collect(Collectors.toList());
            List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> recentPatientDiseaseBaseInfoList = countDiagnosisOccurrences(recentPatientDiseaseList);
            if (CollUtil.isNotEmpty(recentPatientDiseaseBaseInfoList)) {
                recentPatientDiseaseBaseInfoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
                patientDiseaseCountInfoVo.setRecentDiagnosisList(recentPatientDiseaseBaseInfoList);
            }
        }
        // 3.获取最后一次处方的所有诊断信息
        Long lastRecommendId = medicationRecomWithDiagnosisDTOList.get(0).getRecommendId();
        List<MedicationRecomWithDiagnosisDTO> lastRecomWithDiagnosisDTOList = drMedicationRecomDiagnosisMapper.selectRecomWithDiagnosisByRecommendId(lastRecommendId);
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> lastPatientDiseaseBaseInfoVoList = countDiagnosisOccurrences(lastRecomWithDiagnosisDTOList);
        lastPatientDiseaseBaseInfoVoList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
        patientDiseaseCountInfoVo.setLastDiagnosisList(lastPatientDiseaseBaseInfoVoList);
        return patientDiseaseCountInfoVo;
    }

    public List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> countDiagnosisOccurrences(List<MedicationRecomWithDiagnosisDTO> medicationRecomWithDiagnosisDTOList) {
        if (CollUtil.isEmpty(medicationRecomWithDiagnosisDTOList)) {
            return Lists.newArrayList();
        }
        Map<String, Long> onlyKeyCountMap = medicationRecomWithDiagnosisDTOList.stream()
                .collect(Collectors.groupingBy(
                        diagnosis -> diagnosis.getDiagnosisId() + StrPool.AT + diagnosis.getDiagnosisName() + StrPool.AT + diagnosis.getDiagnosisType(),
                        Collectors.counting()));
        return onlyKeyCountMap.entrySet().stream()
                .map(entry -> {
                    String[] split = entry.getKey().split(StrPool.AT);
                    return PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo.builder()
                            .diagnosisId(Long.valueOf(split[0]))
                            .diagnosisName(split[1])
                            .diagnosisType(Integer.valueOf(split[2]))
                            .count(entry.getValue().intValue())
                            .build();
                }).collect(Collectors.toList());
    }

    private void closePreWaitBuyAiAgent(String instanceSn, Long ucPatientId, Long ucDoctorId) {
        log.info("处方作废关闭处方待购ai智能体，instanceSn:{}，ucPatientId:{}，ucDoctorId:{}", instanceSn, ucPatientId, ucDoctorId);
        try {
            if (StrUtil.isEmpty(instanceSn)) {
                return;
            }
            if (!instanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(instanceSn);
                if (ObjectUtil.isNull(instanceRelation) || StrUtil.isEmpty(instanceRelation.getParentSn())) {
                    return;
                }
                instanceSn = instanceRelation.getParentSn();
            }
            //如果还存在待购处方，不关闭智能体
            List<String> parentSn = instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(ucPatientId, ucDoctorId);
            if (CollUtil.isNotEmpty(parentSn)) {
                log.info("存在代购处方,处方编号列表:{}", JSONUtil.toJsonStr(parentSn));
                return;
            }
            GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            if (ObjectUtil.isNull(groupBaseInfoVO)) {
                log.error("处方作废医患私聊群查询失败,parentSn:{}", parentSn);
                return;
            }
            redisTemplate.delete(RedisKeyGenerator.genImGroupPreWaitBuyAiAgentSwitchKey(groupBaseInfoVO.getGroupId()));
            AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId).patientUserId(ucPatientId).sceneCode(AiSceneConstant.PRESCRIPTION_ISSUANCE).openState(1).build();
            Boolean sceneClose = aiAssistantFeignPlus.aiSceneClose(aiSceneRequest);
            log.info("处方作废关闭处方待购智能体服务场景,sceneClose:{}", JSONUtil.toJsonStr(sceneClose));
        } catch (Exception e) {
            log.error("处方作废关闭处方待购智能体异常", e);
        }
    }
}
