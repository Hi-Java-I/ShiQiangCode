package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuLabelVO;
import com.drstrong.health.common.vo.prescription.UnifiedSkuVO;

import java.util.Date;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.followup.remote.domain.dto.FuFollowupPlanListDTO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.vo.OrderItemDetailVO;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.patient.RevisitDoctorBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.beans.JsonException;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistDrugRemind;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistDrugRemindItem;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistRevisit;
import com.naiterui.ehp.bs.recommend.bean.mongo.DrugRemindTrigger;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.PatientBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.controller.request.SimpleIdRequest;
import com.naiterui.ehp.bs.recommend.controller.response.SimpleDrugRemindResponse;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.ActivityRecordMapper;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.IPatientFeignClientPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.OrderRemoteService;
import com.naiterui.ehp.bs.recommend.repository.mongo.IAssistDrugRemindRepository;
import com.naiterui.ehp.bs.recommend.repository.mongo.IAssistRevisitRepository;
import com.naiterui.ehp.bs.recommend.repository.mongo.IDrugRemindTriggerRepository;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.util.Constants;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.OrderItem;
import com.naiterui.ehp.bs.recommend.vo.activity.ClinicalObservationInfoVO;
import com.naiterui.ehp.bs.recommend.vo.assist.*;
import com.naiterui.ehp.bs.recommend.vo.health.OfflineRecomMaxEndTimeVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionItemVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @author gaoliangliang
 * @date 2019-06-20 14:28
 * @since 1.0.0
 */
@Service
@Slf4j
public class AssistServiceImpl implements IAssistService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AssistServiceImpl.class);

    private final IMedicationRecomDetailDao medicationRecomDetailDao;
    private final IMedicationRecomDao medicationRecomDao;
    private final IMedicationRecomInfoDao medicationRecomInfoDao;
    private final IAssistRevisitRepository assistRevisitRepository;
    private final IAssistDrugRemindRepository assistDrugRemindRepository;
    private final IDrugRemindTriggerRepository drugRemindTriggerRepository;
    private final IPatientFeignClient patientFeignClient;
    private final DrMedicationRecomMapper medicationRecomMapper;

    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    MongoTemplate ehpMongoTemplate;
    @Autowired
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;


    @Autowired
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Autowired
    private RecomUtil recomUtil;

    @Resource
    IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Autowired
    public AssistServiceImpl(IMedicationRecomDetailDao medicationRecomDetailDao, IMedicationRecomDao medicationRecomDao,
                             IMedicationRecomInfoDao medicationRecomInfoDao, IAssistRevisitRepository assistRevisitRepository,
                             IAssistDrugRemindRepository assistDrugRemindRepository,
                             IDrugRemindTriggerRepository drugRemindTriggerRepository, IPatientFeignClient patientFeignClient,
                             DrMedicationRecomMapper medicationRecomMapper) {
        this.medicationRecomDetailDao = medicationRecomDetailDao;
        this.medicationRecomDao = medicationRecomDao;
        this.medicationRecomInfoDao = medicationRecomInfoDao;
        this.assistRevisitRepository = assistRevisitRepository;
        this.assistDrugRemindRepository = assistDrugRemindRepository;
        this.drugRemindTriggerRepository = drugRemindTriggerRepository;
        this.patientFeignClient = patientFeignClient;
        this.medicationRecomMapper = medicationRecomMapper;
    }

    @Autowired
    private IB2cFeignClient ib2cFeignClient;
    @Autowired
    private MedicationRecomDetailMapper medicationRecomDetailMapper;
    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private OrderRemoteApi orderRemoteApi;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private IRecomService recomService;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private ImportPrescriptionManage importPrescriptionManage;

    @Resource
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Autowired
    private ActivityRecordMapper activityRecordMapper;

    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private MallServicePlus mallServicePlus;


    @Override
    public void orderComplete(OrderParamVO orderParamVO) {
        Set<Long> recomIdSet = StringUtil.convertLongStr2Set(orderParamVO.getRecomIds(), ",");
        LOGGER.info("order callback ； recomId={}", recomIdSet);

        int result = assistRevisitRepository.countByRecomIdIn(recomIdSet);

        List<MedicationRecom> recomList = medicationRecomDao.getMedicationRecomByIds(recomIdSet);
        Map<Long, List<MedicationRecomDetail>> recomDetailMap = medicationRecomDetailDao.getRecomDetails(recomIdSet);
        Map<Long, DrMedicationRecomInfo> recomInfoMap = medicationRecomInfoDao.getRecomInfoMap(recomIdSet);

        List<AssistRevisit> revisits = new ArrayList<>();
        List<AssistDrugRemind> drugReminds = new ArrayList<>();
        recomList.forEach(recom -> {
            List<MedicationRecomDetail> details = recomDetailMap.getOrDefault(recom.getId(), Collections.emptyList());
            Optional<MedicationRecomDetail> maxRecomDetail = details.stream().max((r1, r2) -> RecomBizUtil.compareDrugCycle(r1.getDrugCycle(), r1.getDrugCycleUnit(), r2.getDrugCycle(), r2.getDrugCycleUnit()));
            LOGGER.info("用药周期 ；maxRecomDetail={}", JSONUtil.toJsonStr(maxRecomDetail));
            maxRecomDetail.ifPresent(detail -> {

                Double maxCycleDay = RecomBizUtil.getDrugCycle(detail.getDrugCycle(), detail.getDrugCycleUnit());
                DrMedicationRecomInfo medicationRecomInfo = recomInfoMap.get(detail.getRecommendId());

                //处理随访提醒
                if (Constants.VALID_MIN_DRUG_CYCLE.compareTo(maxCycleDay) <= 0) {
                    LOGGER.info("添加随访提醒 ；recomId={}", recom.getId());
                    if (result == 0) { //随访按处方生成
                        revisits.add(AssistRevisit
                                .builder()
                                .recomId(recom.getId())
                                .createdAt(new Date())
                                .drugCycle(detail.getDrugCycle())
                                .drugCycleUnit(detail.getDrugCycleUnit())
                                .dueAt(DateUtils.addHours(new Date(), (int) (maxCycleDay * 24)))
                                .startAt(new Date())
                                .doctorId(recom.getDoctorId())
                                .patientId(recom.getPatientId())
                                .ucDoctorId(recom.getUcDoctorId())
                                .ucPatientId(recom.getUcPatientId())
                                .build());
                    }

                }
            });
        });


        //仅西药推送提醒
        //OrderRemindVO remindOrder = ib2cFeignClient.getRemindOrder(orderParamVO.getOrderId());
        OrderRemindVO remindOrder;
        if (healthMallConfig.getRecommendAddToMallCart()) {
            Integer type = orderRemoteService.getOrderTypeByOrderId(orderParamVO.getOrderId());
            remindOrder = new OrderRemindVO();
            remindOrder.setId(orderParamVO.getOrderId());
            remindOrder.setRecomType(type);
        } else {
            remindOrder = ib2cFeignClient.getRemindOrder(orderParamVO.getOrderId());
        }
        if (remindOrder.getRecomType() == 1) {
            //根据订单id 获取orderItem ids,获取recomDetails 用法用量
            //List<OrderItem> orderItems = ib2cFeignClient.getOrderItemProductIds(orderParamVO.getOrderId());
            List<OrderItem> orderItems;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderItemDetailVO> orderItemDetailVOS = orderRemoteService.getOrderItemListByOrderId(orderParamVO.getOrderId());
                orderItems = BeanUtil.copyToList(orderItemDetailVOS, OrderItem.class);
            } else {
                orderItems = ib2cFeignClient.getOrderItemProductIds(orderParamVO.getOrderId());
            }

            if (CollectionUtils.isEmpty(orderItems)) {
                log.error("未获取到订单详情，订单id为：{}", orderParamVO.getOrderId());
                return;
            }

            Map<Long, OrderItem> orderItemMap;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                orderItemMap = orderItems.stream().collect(Collectors.toMap(OrderItem::getSkuId, orderItem -> orderItem, (k1, k2) -> k1));
            } else {
                orderItemMap = orderItems.stream().collect(Collectors.toMap(OrderItem::getProductId, orderItem -> orderItem, (k1, k2) -> k1));
            }


            //获取 订单项药品的处方详情
            List<MedicationRecomDetailVO> recomDetailVOS = medicationRecomDetailMapper.geRecomDetailByOrderItems(orderItems);


            //是否推送模板消息
            Boolean flag = false;

            Long patientId = null;
            Long recomId = null;
            String doctorName = null;


            //为订单中所有药品添加用药提醒
            for (MedicationRecomDetailVO medicationRecomDetailVO : recomDetailVOS) {
                DrMedicationRecomInfo medicationRecomInfo = recomInfoMap.get(medicationRecomDetailVO.getRecommendId());

                OrderItem orderItem = orderItemMap.get(medicationRecomDetailVO.getPid());
                if (Objects.isNull(orderItem)) {
                    log.warn("未获取到订单item信息，skuId为：{}", medicationRecomDetailVO.getPid());
                    continue;
                }

                LOGGER.info("添加用药提醒 ；RecomDetailVO={}", medicationRecomDetailVO);
                Double maxCycleDay = RecomBizUtil.getDrugCycle(medicationRecomDetailVO.getDrugCycle(), medicationRecomDetailVO.getDrugCycleUnit());
                String image = orderItem.getIcon();
                LOGGER.info("药品图片： image：{}", image);
                AssistDrugRemind build = AssistDrugRemind
                        .builder()
                        .patientId(medicationRecomInfo.getPatientId())
                        .doctorId(medicationRecomInfo.getDoctorId())
                        .recomId(medicationRecomDetailVO.getRecommendId())
                        .orderId(orderParamVO.getOrderId())
                        .orderItemId(orderItem.getId())
                        .productId(orderItem.getSkuId())
                        // 就诊人ID
                        .patientProfileId(recomUtil.getBusinessPatientProfileInfoSortDefault(medicationRecomInfo.getUcPatientId(), medicationRecomInfo.getUcDoctorId()).getPatientProfileId())
                        //签收时间
                        .signAt(new Date())
                        .dueAt(null)
                        .startAt(null)
                        .duration(maxCycleDay)
                        .createdAt(new Date())
                        .imageUrl(image)
                        .showFlag(true)
                        .ucDoctorId(medicationRecomInfo.getUcDoctorId())
                        .ucPatientId(medicationRecomInfo.getUcPatientId())
                        .build();


                patientId = medicationRecomInfo.getPatientId();
                doctorName = medicationRecomInfo.getDoctorName();
//            recomId = medicationRecomDetailVO.getRecommendId();
                //用法用量 非自定义推送模板消息
                //处理用药提醒(用量周期，符合单：每【日】、每【小时】，才计算)
                String cycleUsage = medicationRecomDetailVO.getUsages().substring(0, medicationRecomDetailVO.getUsages().indexOf(","));
                List<Integer> remindList = RecomBizUtil.getDrugRemind(cycleUsage);

                if (RecomBizUtil.canDrugRemind(cycleUsage) && CollectionUtils.isNotEmpty(remindList)) {
                    //推送日
                    Integer remindDay = RecomBizUtil.getRemindDay(cycleUsage);
                    flag = true;
                    if (RecomBizUtil.canDrugRemindOne(cycleUsage)) { //按小时的用量每天仅推送一次
                        Integer integer = remindList.get(0);
                        AssistDrugRemindItem remindItem = AssistDrugRemindItem
                                .builder()
                                .valid(true)
                                .hour(integer)
                                .minute(0)
                                .build();
                        build.setRemindItems(Arrays.asList(remindItem));
                    } else {
                        build.setRemindItems(remindList.stream().map(o -> AssistDrugRemindItem
                                .builder()
                                .valid(true)
                                .hour(o)
                                .minute(0)
                                .build()).collect(Collectors.toList()));
                    }
                    build.setDay(remindDay);
                    build.setLight(true);
                    build.setValid(true);
                    //首次推送
                    build.setFirst(true);
                } else {
                    //自定义用法用量 不推送、推送时间
                    build.setLight(false);
                    build.setValid(false);
                    build.setRemindItems(null);
                }
                drugReminds.add(build);
            }
            if (flag) {
                try {
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("patientId", patientId);
                    paramMap.put("doctorName", doctorName);
//                paramMap.put("recomId", recomId);
                    paramMap.put("orderId", orderParamVO.getOrderId());
                    log.info("推送消息的内容为：{}", JSONUtil.toJsonStr(paramMap));
                    patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.PATIENT_PUSH_TEMPLATED_ALAEMCLOCK, JSON
                            .toJSONString(paramMap));
                } catch (BusinessException e) {
                    LOGGER.error("patient remindconfig push ERROR; ", e);
                }
            }

            assistRevisitRepository.saveAll(revisits);
            assistDrugRemindRepository.saveAll(drugReminds);

            //为提醒不为空的计划创建定时任务
            drugReminds.forEach(assistDrugRemind -> {
                //第二天开始推送
                Date startTime = DateUtils.addDays(DateTimeUtil.getStartTime(), 1);
                assistDrugRemind.setStartAt(startTime);
                assistDrugRemind.setDueAt(DateUtil.addHours(assistDrugRemind.getStartAt(), (int) (assistDrugRemind.getDuration() * 24)));
                if (assistDrugRemind.getRemindItems() != null) {
                    LOGGER.info("药品签收，创建定时任务推送用药提醒orderItem：{}", assistDrugRemind.getOrderItemId());
                    handlerTask(assistDrugRemind);
                }
                //用药周期结束后改为不显示
                addValidTask(assistDrugRemind);
            });
            assistDrugRemindRepository.update(drugReminds);
        }
    }

    @Override
    public PtRevisitVO ptRevisit(Long doctorId, Long patientId, Date nowZero) throws BusinessException {
        Page<AssistRevisit> revisitPage = assistRevisitRepository.findByDoctorIdAndPatientIdAndDueAtBetween(
                doctorId,
                patientId,
                DateUtil.addDays(nowZero, ConfigUtil.getInt(Constants.REVISIT_REMIND_BEGIN_DAY)),
                DateUtil.addDays(nowZero, ConfigUtil.getInt(Constants.REVISIT_REMIND_END_DAY)), Pageable.unpaged());
        List<PtRevisitDetailVO> details = new ArrayList<>();
        Set<Long> recomIds = revisitPage.getContent().stream().map(AssistRevisit::getRecomId).collect(Collectors.toSet());
        Map<Long, MedicationRecom> recomMap = medicationRecomDao.getMedicationRecomMap(recomIds, null, null);
        Map<Long, List<MedicationRecomDetail>> recomDetailMap = medicationRecomDetailDao.getRecomDetails(recomIds);
        RevisitDoctorBO revisitDoctorBO = patientFeignClient.revisitDoctorBO(patientId, doctorId);
        revisitPage.getContent().forEach(assistRevisit -> {
            MedicationRecom medicationRecom = recomMap.get(assistRevisit.getRecomId());
            MedicationRecomDetail firstRecomDetail = recomDetailMap.get(assistRevisit.getRecomId()).get(0);
            details.add(PtRevisitDetailVO
                    .builder()
                    .diagnosis(medicationRecom.getDiagnosis())
                    .items(Collections.singletonList(new PrescriptionItemVO(firstRecomDetail.getPid(), firstRecomDetail.getSkuId(),
                            firstRecomDetail.getName(), firstRecomDetail
                            .getCommonName(), firstRecomDetail.getUsages(), firstRecomDetail.getBakup(), firstRecomDetail.getQuantity())))
                    .overdueTime(assistRevisit.getDueAt())
                    .recomId(medicationRecom.getId())
                    .build());
        });
        return PtRevisitVO
                .builder()
                .doctorId(doctorId)
                .status(revisitDoctorBO.getStatus())
                .headUrl(revisitDoctorBO.getHeadUrl())
                .doctorName(revisitDoctorBO.getDoctorName())
                .department(revisitDoctorBO.getDepartment())
                .hospital(revisitDoctorBO.getHospital())
                .title(revisitDoctorBO.getTitle())
                .consultPrice(revisitDoctorBO.getConsultPrice())
                .details(details)
                .build();
    }

    @Override
    public PageVO<DrRevisitVO> drRevisit(Long doctorId, Pageable pageable) {
        Date nowZero = DateUtil.convertDate(new Date());
        Page<AssistRevisit> revisitPage = assistRevisitRepository.findByDoctorIdAndDueAtBetween(
                doctorId,
                nowZero,
                DateUtil.addDays(nowZero, ConfigUtil.getInt(Constants.REVISIT_REMIND_LIST_DAY)),
                pageable);
        List<DrRevisitVO> result = new ArrayList<>();
        Set<Long> recomIds = revisitPage.getContent().stream().map(AssistRevisit::getRecomId).collect(Collectors.toSet());
        Map<Long, MedicationRecom> recomMap = medicationRecomDao.getMedicationRecomMap(recomIds, null, null);
        Map<Long, DrMedicationRecomInfo> recomInfoMap = medicationRecomInfoDao.getRecomInfoMap(recomIds);
        Map<Long, List<MedicationRecomDetail>> recomDetailMap = medicationRecomDetailDao.getRecomDetails(recomIds);
        revisitPage.getContent().forEach(assistRevisit -> {
            MedicationRecom medicationRecom = recomMap.get(assistRevisit.getRecomId());
            DrMedicationRecomInfo medicationRecomInfo = recomInfoMap.get(assistRevisit.getRecomId());
            MedicationRecomDetail firstRecomDetail = recomDetailMap.get(assistRevisit.getRecomId()).get(0);
            result.add(DrRevisitVO
                    .builder()
                    .beginDate(DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT))
                    .endDate(DateUtil.formatDate(assistRevisit.getDueAt(), DateUtil.DATE_FORMAT))
                    .flag(RecomBizUtil.dueToday(assistRevisit.getDueAt()))
                    .diagnosis(medicationRecom.getDiagnosis())
                    .drugCycle(new DecimalFormat("##.#").format(assistRevisit.getDrugCycle()))
                    .drugCycleUnit(assistRevisit.getDrugCycleUnit())
                    .patientId(medicationRecom.getPatientId())
                    .patientAge(medicationRecomInfo.getPatientAge())
                    .patientAgeUnit(medicationRecomInfo.getPatientAgeUnit())
                    .patientGender(medicationRecomInfo.getPatientGender())
                    .patientName(medicationRecomInfo.getPatientName())
                    .recomId(assistRevisit.getRecomId())
                    .items(Collections.singletonList(new PrescriptionItemVO(firstRecomDetail.getPid(), firstRecomDetail.getSkuId(),
                            firstRecomDetail.getName(), firstRecomDetail
                            .getCommonName(), firstRecomDetail.getUsages(), firstRecomDetail.getBakup(), firstRecomDetail.getQuantity())))
                    .build());
        });
        return PageVO
                .newBuilder()
                .totalCount((int) revisitPage.getTotalElements())
                .pageSize(revisitPage.getPageable().getPageSize())
                .pageNo(revisitPage.getPageable().getPageNumber())
                .result(result)
                .build();
    }

    @Override
    public DrugRemindVO drugRemind(Long recomId) {
        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findByRecomId(recomId);
        List<AssistDrugRemindItem> reminds = assistDrugRemind.getRemindItems();
        List<MedicationRecomDetail> recomDetails = medicationRecomDetailDao.getDetailsByRecomId(recomId);
        return DrugRemindVO
                .builder()
                .recomdId(assistDrugRemind.getRecomId())
                .valid(assistDrugRemind.getValid())
                .outDate(Optional.ofNullable(assistDrugRemind.getDueAt())
                        .map(o -> DateUtil.compareDate(assistDrugRemind.getDueAt(), new Date()) <= 0)
                        .orElse(false))
                .reminds(reminds.stream().map(remind -> DrugRemindItemVO
                        .builder()
                        .minite(remind.getMinute())
                        .hour(remind.getHour())
                        .valid(remind.getValid())
                        .build()).collect(Collectors.toList()))
                .items(recomDetails.stream().map(recomDetail -> new PrescriptionItemVO(
                        recomDetail.getPid(),
                        recomDetail.getSkuId(),
                        recomDetail.getName(),
                        recomDetail.getCommonName(),
                        recomDetail.getUsages(),
                        recomDetail.getBakup(),
                        recomDetail.getQuantity())).collect(Collectors.toList()))
                .build();
    }


    @Override
    public List<DrugRemindVO> drugRemindList(Long patientId) {
        List list = new ArrayList();
        Sort sort = Sort.by(Sort.Direction.DESC, "signAt");
        List<AssistDrugRemind> remindList = assistDrugRemindRepository.findByPatientIdAndShowFlag(patientId, true, sort);
        List<PatientProfileCommonVO> commonVOList = recomUtil.listPatientProfileCommonBatch(null, remindList.stream().map(AssistDrugRemind::getUcPatientId).distinct().collect(Collectors.toList()));
        remindList.stream().forEach(assistDrugRemind -> {
            list.add(assignmentDrugRemindVO(assistDrugRemind, commonVOList));
        });
        return list;
    }


    @Override
    public void saveDrugRemind(DrugRemindParamVO drugRemindParamVO) throws BusinessException {
//        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findByRecomId(drugRemindParamVO.getRecomId());
        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findById(drugRemindParamVO.getId()).get();
        if (assistDrugRemind == null) {
            LOGGER.error(" drugRemind operate ERROR ; drugRemindNotExist : {}", drugRemindParamVO);
            return;
        }
        LOGGER.debug(" drugRemind operate INFO : {}", drugRemindParamVO);
        switch (drugRemindParamVO.getOperate()) {
            case DrugRemindParamVO.DRUG_REMING_OPERATE_SAVE:
                String reminds = drugRemindParamVO.getReminds();
                List<DrugRemindItemVO> remindsList = null;
                try {
                    remindsList = JacksonMapper.toObject(reminds, new ParameterizedTypeReference<List<DrugRemindItemVO>>() {
                    });
                } catch (JsonException e) {
                    LOGGER.error("用药提醒闹钟参数");
                    throw new BusinessException(ExceptionCodes.PARAM_ERROR);
                }
                remindsList.sort((o1, o2) -> {
                    int hourCompare = Integer.compare(o1.getHour(), o2.getHour());
                    int miniteCompare = Integer.compare(o1.getMinite(), o2.getMinite());
                    return hourCompare == 0 ? miniteCompare : hourCompare;
                });
                assistDrugRemind.setRemindItems(remindsList.stream().map(o -> AssistDrugRemindItem
                        .builder()
                        .minute(o.getMinite())
                        .hour(o.getHour())
                        .valid(o.getValid())
                        .build()).collect(Collectors.toList()));
                assistDrugRemind.setValid(true);
                if (assistDrugRemind.getStartAt() == null) {
                    assistDrugRemind.setStartAt(new Date());
                    assistDrugRemind.setDueAt(DateUtil.addHours(assistDrugRemind.getStartAt(), (int) (assistDrugRemind.getDuration() * 24)));
                    assistDrugRemind.setValid(true);
                    assistDrugRemind.setRemindItems(remindsList.stream().map(remindItem -> AssistDrugRemindItem
                            .builder()
                            .hour(remindItem.getHour())
                            .minute(remindItem.getMinite())
                            .valid(remindItem.getValid())
                            .build()).collect(Collectors.toList()));
                }

                //修改设置暂不推送消息
                   /* try {
                        Map<String, Object> paramMap = new HashMap<>();
                        paramMap.put("message", "用药提醒已开启，系统会按时给您推送用药提醒，不再担心错过服药时间");
                        paramMap.put("patientId", assistDrugRemind.getPatientId());
                        patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID,
                                IPatientFeignClient.PATIENT_PUSH_TEMPLATED_ALAEMCLOCK_CONFIG, JSON
                                        .toJSONString(paramMap));
                    } catch (BusinessException e) {
                        LOGGER.error("patient revisit push ERROR; ", e);
                    }*/
                break;
            case DrugRemindParamVO.DRUG_REMING_OPERATE_CANCEL:
                assistDrugRemind.setValid(false);
                assistDrugRemind.setShowFlag(false);
                break;
            default:
                break;
        }
        assistDrugRemindRepository.update(assistDrugRemind);
        this.handlerTask(assistDrugRemind);
    }

    @Async
    @Override
    public void remindCallBack(Long orderItemId) {
        DrugRemindTrigger trigger = drugRemindTriggerRepository.findFirstByOrderItemId(orderItemId);
        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findFirstByOrderItemId(orderItemId);
        if (trigger == null || assistDrugRemind == null || CollectionUtils.isEmpty(assistDrugRemind.getRemindItems())) {
            LOGGER.error("drug remind callback ERROR : remind not exist ; orderItemId={}", orderItemId);
            return;
        }
        //生成下次任务
        Boolean first = assistDrugRemind.getFirst();
        if (first == null || first) {
            //第一次提醒之后 ,set first
            assistDrugRemind.setFirst(false);
            assistDrugRemindRepository.update(assistDrugRemind);
        }

        Integer day = assistDrugRemind.getDay();
        if (day != Constants.RECOM_DRUG_REMIND_DAY) {
            //非每日提醒，根据日计算时间
            Date nextRemindAt = trigger.getNextRemindAt();
            Date date = DateUtils.addDays(nextRemindAt, day);
            //提醒结束（下次时间已超过过期时间）
            if (date.after(assistDrugRemind.getDueAt())) {
                //最后一次推送
                pushRemind(assistDrugRemind);
                ScheduleUtils.removeCustomerTask(
                        ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                        ScheduleUtils.TASK_TYPE_DRUG_REMIND,
                        assistDrugRemind.getOrderItemId().toString());
                assistDrugRemind.setShowFlag(false);
                assistDrugRemind.setValid(false);
                assistDrugRemind.setLight(false);
                assistDrugRemindRepository.update(assistDrugRemind);
                return;
            }
            trigger.setNextRemindAt(date);
        } else {
            Date fireTime = Optional.of(assistDrugRemind)
                    .map(AssistDrugRemind::getRemindItems)
                    .map(o -> {
                        o.sort(AssistDrugRemindItem::compareTo);
                        return o.stream().filter(AssistDrugRemindItem::getValid).findFirst().orElse(null);
                    })
                    .map(AssistDrugRemindItem::getDate)
                    .filter(result -> result.compareTo(assistDrugRemind.getDueAt()) <= 0)
                    .orElse(null);
            trigger.setNextRemindAt(fireTime);
        }
        drugRemindTriggerRepository.update(trigger);
        this.remindTask(trigger, assistDrugRemind);

        //微信推送
        pushRemind(assistDrugRemind);
    }


    private void pushRemind(AssistDrugRemind assistDrugRemind) {
        try {
            //OrderItem orderItem = ib2cFeignClient.getOrderItem(assistDrugRemind.getOrderItemId());
            OrderItem orderItem;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                OrderItemDetailVO orderItemByOrderItemId = orderRemoteService.getOrderItemByOrderItemId(assistDrugRemind.getOrderItemId());
                orderItem = BeanUtil.copyProperties(orderItemByOrderItemId, OrderItem.class);
            } else {
                orderItem = ib2cFeignClient.getOrderItem(assistDrugRemind.getOrderItemId());
            }
            if (ObjectUtil.notEqual(OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode(), orderItem.getOrderType())) {
                log.warn("当前订单不是西药订单,不推送用药提醒,当期参数为:{},订单编号为:{}", assistDrugRemind.getOrderItemId(), orderItem.getOrderSn());
                return;
            }
            LOGGER.info("定时为患者 patientId:{}发送用药提醒, orderItemId:{}", assistDrugRemind.getPatientId(), orderItem.getId());
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("patientId", assistDrugRemind.getPatientId());
//            paramMap.put("drugName", recomDetails.stream().map(MedicationRecomDetail::getCommonName).collect(Collectors.joining(",")));
            paramMap.put("drugName", orderItem.getProductName());
//            paramMap.put("recomId", assistDrugRemind.getRecomId());
            log.info("推送消息的内容为：{}", JSONUtil.toJsonStr(paramMap));
            patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.PATIENT_PUSH_TEMPLATED_DRUGREMIND,
                    JSON.toJSONString(paramMap));
        } catch (BusinessException e) {
            LOGGER.error("patient drug remind push ERROR; ", e);
        }
    }

    @Async
    @Override
    public void revisitCallBack() {
        Date nowZero = DateUtil.convertDate(new Date());
        /*
        //医生当日
        List<AssistRevisit> drRevisits = assistRevisitRepository.findByDueAtBetween(nowZero, DateUtil.addDays(nowZero,
                ConfigUtil.getInt(Constants.REVISIT_REMIND_DAY)));
        Map<Long, Set<Long>> doctorCountMap = new HashMap<>();
        drRevisits.forEach(drRevisit -> {
            Set<Long> tempDoctorCount = doctorCountMap.computeIfAbsent(drRevisit.getDoctorId(), v -> new HashSet<>());
            tempDoctorCount.add(drRevisit.getPatientId());
        });
        doctorCountMap.forEach((doctorId, count) -> {
            AppNoticeUtil.sendSingleNotice(ConfigUtil.getString("ehp.domain.amp"), doctorId, AppNoticeUtil.NoticeType.DR_REVISIT,
                    new AppNoticeUtil.Revisit(count
                            .size()));
            try {
                AppPushUtil.sendDrPush(ConfigUtil.getString("push.message.server"), doctorId, "您有" + count.size() + "位患者用药周期即将结束，点击查看详情",
                        AppJumpProtocol.DR_RETURN_VISIT, count
                                .toString());
                LOGGER.debug("doctor revisit push INFO; doctorId={}", doctorId.toString());
            } catch (Exception e) {
                LOGGER.error("doctor revisit push ERROR; doctorId={}", doctorId);
            }
        });
        */

        //患者明日结束用药提醒
        List<AssistRevisit> ptRevisits = assistRevisitRepository.findByDueAtBetween(
                DateUtil.addDays(nowZero, ConfigUtil.getInt(Constants.REVISIT_REMIND_BEGIN_DAY)),
                DateUtil.addDays(nowZero, ConfigUtil.getInt(Constants.REVISIT_REMIND_END_DAY)));
        Set<String> singSet = new HashSet<>();
        Set<Long> ptRecomIds = ptRevisits.stream().map(AssistRevisit::getRecomId).collect(Collectors.toSet());
        List<DrMedicationRecomInfo> recomInfoList = medicationRecomInfoDao.getRecomInfoByRecomIds(ptRecomIds);
        recomInfoList.forEach(recomInfo -> {
            try {
                if (singSet.contains(recomInfo.getDoctorId() + "-" + recomInfo.getPatientId())) {
                    return;
                }
                singSet.add(recomInfo.getDoctorId() + "-" + recomInfo.getPatientId());
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("patientId", recomInfo.getPatientId());
                paramMap.put("doctorId", recomInfo.getDoctorId());
                paramMap.put("doctorName", recomInfo.getDoctorName());
                log.info("推送消息的内容为：{}", JSONUtil.toJsonStr(paramMap));
                patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.PATIENT_PUSH_TEMPLATED_REVISIT,
                        JSON.toJSONString(paramMap));
            } catch (BusinessException e) {
                LOGGER.error("patient revisit push ERROR; ", e);
            }
            LOGGER.debug("patient revisit push INFO; {}", singSet.toString());
        });
    }

    private void handlerTask(AssistDrugRemind assistDrugRemind) {
        DrugRemindTrigger trigger = drugRemindTriggerRepository.findFirstByOrderItemId(assistDrugRemind.getOrderItemId());

        if (trigger == null) {
            trigger = DrugRemindTrigger
                    .builder()
                    .recomId(assistDrugRemind.getRecomId())
                    .doctorId(assistDrugRemind.getDoctorId())
                    .patientId(assistDrugRemind.getPatientId())
                    .orderId(assistDrugRemind.getOrderId())
                    .orderItemId(assistDrugRemind.getOrderItemId())
                    .build();
            drugRemindTriggerRepository.save(trigger);
            if (CollectionUtils.isEmpty(assistDrugRemind.getRemindItems())) {
                return;
            }

            //第二天开始推送：首次推送时间设置
            AssistDrugRemindItem drugRemindItem = assistDrugRemind.getRemindItems().get(0);
            Date startAt = assistDrugRemind.getStartAt();
            Date date = DateTimeUtil.setTime(startAt, drugRemindItem.getHour(), drugRemindItem.getMinute());
            startAt.setTime(date.getTime());
            trigger.setNextRemindAt(startAt);

        } else {
            Boolean first = assistDrugRemind.getFirst();
            Integer day = assistDrugRemind.getDay();
            //首次推送时间设置(每日)
            if ((null != first && first) && day == Constants.RECOM_DRUG_REMIND_DAY) {
                AssistDrugRemindItem drugRemindItem = assistDrugRemind.getRemindItems().get(0);
                Date startAt = assistDrugRemind.getStartAt();
                Date date = DateTimeUtil.setTime(startAt, drugRemindItem.getHour(), drugRemindItem.getMinute());
                startAt.setTime(date.getTime());
                trigger.setNextRemindAt(startAt);
                this.remindTask(trigger, assistDrugRemind);
                drugRemindTriggerRepository.update(trigger);
                return;
            }


            if (null != day && day != Constants.RECOM_DRUG_REMIND_DAY) {
                AssistDrugRemindItem drugRemindItem = assistDrugRemind.getRemindItems().get(0);
                //非每日提醒
                Date nextRemindAt = trigger.getNextRemindAt();
                Date date = DateTimeUtil.setTime(nextRemindAt, drugRemindItem.getHour(), drugRemindItem.getMinute());

                //提醒结束
                if (date.after(assistDrugRemind.getDueAt())) {
                    ScheduleUtils.removeCustomerTask(
                            ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                            ScheduleUtils.TASK_TYPE_DRUG_REMIND,
                            assistDrugRemind.getOrderItemId().toString());
                    assistDrugRemind.setShowFlag(false);
                    assistDrugRemind.setValid(false);
                    assistDrugRemind.setLight(false);
                    assistDrugRemindRepository.update(assistDrugRemind);
                    return;
                }
                nextRemindAt.setTime(date.getTime());
                trigger.setNextRemindAt(nextRemindAt);
            } else {
                if (CollectionUtils.isEmpty(assistDrugRemind.getRemindItems())) {
                    return;
                }
                assistDrugRemind.getRemindItems().sort(AssistDrugRemindItem::compareTo);
                Optional<AssistDrugRemindItem> drugRemindItem = assistDrugRemind.getRemindItems().stream().filter(AssistDrugRemindItem::getValid).findFirst();
                trigger.setNextRemindAt(drugRemindItem
                        .map(AssistDrugRemindItem::getDate)
                        .filter(result -> result.compareTo(assistDrugRemind.getDueAt()) <= 0)
                        .orElse(null));
            }
        }
        this.remindTask(trigger, assistDrugRemind);
        drugRemindTriggerRepository.update(trigger);
    }

    private void remindTask(DrugRemindTrigger trigger, AssistDrugRemind assistDrugRemind) {
        ScheduleUtils.removeCustomerTask(
                ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                ScheduleUtils.TASK_TYPE_DRUG_REMIND,
                assistDrugRemind.getOrderItemId().toString());
        if (assistDrugRemind.getValid() && trigger.getNextRemindAt() != null) {
            try {
                Map<String, String> param = new HashMap<>();
//                param.put("recomId", trigger.getRecomId().toString());
                param.put("orderItemId", trigger.getOrderItemId().toString());
                ScheduleUtils.addCustomerTask(
                        ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                        DateUtil.formatDate(trigger.getNextRemindAt(), DateUtil.CRON_TIME_FORMAT),
                        ScheduleUtils.TASK_TYPE_DRUG_REMIND,
//                        assistDrugRemind.getRecomId().toString(),
                        assistDrugRemind.getOrderItemId().toString(),
                        ConfigUtil.getString(Constants.RECOM_DRUG_REMIND_CALLBACK), param);
            } catch (JsonProcessingException e) {
                LOGGER.info("用药提醒任务添加失败，{}", trigger);
            }
        } else {
            assistDrugRemind.setValid(false);
            assistDrugRemind.setShowFlag(false);
            assistDrugRemind.setLight(false);
            assistDrugRemindRepository.update(assistDrugRemind);
        }
    }


    private void addValidTask(AssistDrugRemind assistDrugRemind) {
        LOGGER.info("药品签收，创建定时任务用药提醒结束自动作废orderItem：{}， 结束时间：{}", assistDrugRemind.getOrderItemId(), assistDrugRemind.getDueAt());
        try {
            Map<String, String> param = new HashMap<>();
            param.put("orderItemId", assistDrugRemind.getOrderItemId().toString());
            ScheduleUtils.addCustomerTask(
                    ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                    DateUtil.formatDate(assistDrugRemind.getDueAt(), DateUtil.CRON_TIME_FORMAT),
                    ScheduleUtils.TASK_TYPE_DRUG_REMIND_VALID,
                    assistDrugRemind.getOrderItemId().toString(),
                    ConfigUtil.getString(Constants.RECOM_DRUG_REMINDVALID_CALLBACK), param);
        } catch (JsonProcessingException e) {
            LOGGER.info("用药提醒结束自动作废 orderItemId，{}", assistDrugRemind.getOrderItemId());
        }
    }


    @Override
    public PageVO<List<DrugRemindVO>> drugRemindHistoryList(Long patientId, PageParamVO pageParamVO) {
        int pageSize = pageParamVO.getNum();
        int page = pageParamVO.getPage();

        Sort sort = Sort.by(Sort.Direction.DESC, "signAt");
        PageRequest pageRequest = new PageRequest(page - 1, pageSize, sort);

        // 获取患者UCID
        // 组装查询条件

        BusinessUserIdDTO dto = new BusinessUserIdDTO(patientId, null);
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(dto);
        Long ucPationId = ucUserIdVOResult.getData().getUcPatientId();

        List<Long> patientProfileIds = null;
        if (pageParamVO.getPatientProfileSearchKey() != null) {
            patientProfileIds = patientFeignClientPlus.listPatientProfileIds(ucPationId, null, pageParamVO.getPatientProfileSearchKey());
            if (CollectionUtils.isEmpty(patientProfileIds)) {
                return PageVO.newBuilder().pageNo(page).pageSize(pageSize).totalCount(0).result(new ArrayList<>()).build();
            }
        }
        Page<AssistDrugRemind> all = null;

        if (patientProfileIds == null) {
            all = assistDrugRemindRepository.findByPatientIdAndShowFlag(patientId, false, pageRequest);
        } else {
            all = assistDrugRemindRepository.findByPatientProfileIdInAndPatientIdAndShowFlag(patientProfileIds, patientId, false, pageRequest);
        }

        List<AssistDrugRemind> remindList = all.getContent();
        List list = new ArrayList();
        Integer totalConut = (int) all.getTotalElements();
        List<PatientProfileCommonVO> commonVOList = recomUtil.listPatientProfileCommonBatch(null, remindList.stream().map(AssistDrugRemind::getUcPatientId).distinct().collect(Collectors.toList()));
        remindList.stream().forEach(assistDrugRemind -> {
            list.add(assignmentDrugRemindVO(assistDrugRemind, commonVOList));
        });
        return PageVO.newBuilder().pageNo(page).pageSize(pageSize).totalCount(totalConut).result(list).build();
    }

    @Override
    public PageVO<List<DrugRemindVO>> drugRemindHistoryListByUcPatientId(Long ucPatientId, PageParamVO pageParamVO) {
        int pageSize = pageParamVO.getNum();
        int page = pageParamVO.getPage();

        String patientProfileSearchKey = pageParamVO.getPatientProfileSearchKey();
        List<Long> patientProfileId = null;
        if (!StringUtils.isEmpty(patientProfileSearchKey)) {
            patientProfileId = patientFeignClientPlus.listPatientProfileIds(ucPatientId, null, patientProfileSearchKey);
            if (CollectionUtils.isEmpty(patientProfileId)) {
                return PageVO.newBuilder().pageNo(page).pageSize(pageSize).totalCount(0).result(new ArrayList<>()).build();
            }
        }



        Sort sort = Sort.by(Sort.Direction.DESC, "signAt");
        PageRequest pageRequest = new PageRequest(page - 1, pageSize, sort);
        Page<AssistDrugRemind> all = null;
        if(patientProfileId != null) {
            all = assistDrugRemindRepository.findByPatientProfileIdInAndUcPatientIdAndShowFlag(patientProfileId , ucPatientId, false, pageRequest);
        }else {
            all = assistDrugRemindRepository.findByUcPatientIdAndShowFlag(ucPatientId, false, pageRequest);
        }
        List<AssistDrugRemind> remindList = all.getContent();
        List list = new ArrayList();
        Integer totalCount = (int) all.getTotalElements();
        List<PatientProfileCommonVO> commonVOList = recomUtil.listPatientProfileCommonBatch(null, remindList.stream().map(AssistDrugRemind::getUcPatientId).distinct().collect(Collectors.toList()));
        remindList.stream().forEach(assistDrugRemind -> {
            list.add(assignmentDrugRemindVO(assistDrugRemind, commonVOList));
        });
        return PageVO.newBuilder().pageNo(page).pageSize(pageSize).totalCount(totalCount).result(list).build();
    }

    @Override
    public void del(String id) {
        AssistDrugRemind drugRemind = assistDrugRemindRepository.findById(id).get();
        drugRemind.setShowFlag(false);
        drugRemind.setValid(false);
        ScheduleUtils.removeCustomerTask(
                ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                ScheduleUtils.TASK_TYPE_DRUG_REMIND,
                drugRemind.getOrderItemId().toString());
        assistDrugRemindRepository.update(drugRemind);
    }

    @Override
    public DrugRemindVO detail(String id) {
        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findById(id).get();
        List<PatientProfileCommonVO> commonVOList = recomUtil.listPatientProfileCommonBatch(assistDrugRemind.getUcPatientId(), null);
        return assignmentDrugRemindVO(assistDrugRemind, commonVOList);
    }

    @Override
    public void remindValidCallback(Long orderItemId) {
        AssistDrugRemind assistDrugRemind = assistDrugRemindRepository.findFirstByOrderItemId(orderItemId);
        assistDrugRemind.setLight(false);
        assistDrugRemind.setShowFlag(false);
        assistDrugRemind.setValid(false);
        assistDrugRemindRepository.update(assistDrugRemind);

        //用药周期结束，移除此药品所有任务
        ScheduleUtils.removeCustomerTask(
                ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                ScheduleUtils.TASK_TYPE_DRUG_REMIND,
                orderItemId.toString());

        ScheduleUtils.removeCustomerTask(
                ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                ScheduleUtils.TASK_TYPE_DRUG_REMIND_VALID,
                orderItemId.toString());

    }

    @Override
    public List<SimpleDrugRemindResponse> selectLongestDrugDueByDoctorPatientId(List<SimpleIdRequest> idRequestList) {
        if (CollUtil.isEmpty(idRequestList)) {
            return new LinkedList<>();
        }

        List<Long> patientIdList = idRequestList.stream().map(SimpleIdRequest::getUcPatientId).collect(Collectors.toList());
        // 根据医患ID查最长用药到期时间 key:ucDoctorId-ucPatientId Value:AssistDrugRemind
        Map<String, AssistDrugRemind> longestAssistDrugDueTimeMap = getLongestAssistDrugDueTimeMap(assistDrugRemindRepository.find(Query.query(Criteria.where("ucPatientId").in(patientIdList))));

        List<SimpleDrugRemindResponse> result = new ArrayList<>();
        if (MapUtil.isNotEmpty(longestAssistDrugDueTimeMap)) {
            // 过滤需要的医患用药到期时间
            idRequestList.forEach(x -> {
                AssistDrugRemind assistDrugRemind = longestAssistDrugDueTimeMap.get(generateDoctorPatientKey(x.getUcDoctorId(), x.getUcPatientId()));
                if (null != assistDrugRemind) {
                    SimpleDrugRemindResponse simpleDrugRemindResponse = new SimpleDrugRemindResponse();
                    simpleDrugRemindResponse.setUcDoctorId(assistDrugRemind.getUcDoctorId());
                    simpleDrugRemindResponse.setUcPatientId(assistDrugRemind.getUcPatientId());
                    simpleDrugRemindResponse.setDueAt(assistDrugRemind.getDueAt());
                    simpleDrugRemindResponse.setId(assistDrugRemind.getId());
                    simpleDrugRemindResponse.setRecomId(assistDrugRemind.getRecomId());
                    result.add(simpleDrugRemindResponse);
                }
            });
        }
        return result;
    }

    @Override
    public List<RecomMaxEndTimeVO> getDrugByDoctorIdAndDate(Long doctorId) {
        List<AssistDrugRemind> assistDrugRemindList = new ArrayList<>();
        if (Objects.nonNull(doctorId)) {
            Aggregation aggregation = Aggregation.newAggregation(Aggregation.match(Criteria.where("doctorId").is(doctorId)),
                    Aggregation.group("patientId")
                            .max(AssistDrugRemind.DUE_AT_NAME).as(AssistDrugRemind.DUE_AT_NAME)
                            .last(AssistDrugRemind.UC_PATIENT_ID_NAME).as(AssistDrugRemind.UC_PATIENT_ID_NAME)
            );
            AggregationResults<AssistDrugRemind> aggregationResults = ehpMongoTemplate.aggregate(aggregation, AssistDrugRemind.class, AssistDrugRemind.class);
            assistDrugRemindList = aggregationResults.getMappedResults();
            log.info("mongDb查询患者用药到期时间:{}", assistDrugRemindList);
        }
        return assistDrugRemindList.stream().map(x -> RecomMaxEndTimeVO.builder()
                .patientId(Long.parseLong(x.getId()))
                .maxEndTime(x.getDueAt())
                .ucPatientId(x.getUcPatientId()).build()
        ).collect(Collectors.toList());
    }

    @Override
    public List<OfflineRecomMaxEndTimeVO> batchGetOnlineAndOfflineMaxUseDrugTime(List<SimpleIdRequest> idRequestList) {
        if (CollectionUtils.isEmpty(idRequestList)) {
            return Lists.newArrayList();
        }
        // 线上处方【西药】的用药到期时间
        List<SimpleDrugRemindResponse> onlineResultList = selectLongestDrugDueByDoctorPatientId(idRequestList);
        List<OfflineRecomMaxEndTimeVO> onlineList = onlineResultList.stream().map(this::buildOfflineRecomMaxEndTimeVO).collect(Collectors.toList());

        // 线下处方的用药到期时间
        List<OfflineRecomMaxEndTimeVO> offlineList = emrFeignClient.batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(idRequestList);

        // 获取中药处方的用药到期时间
        List<OfflineRecomMaxEndTimeVO> chineseRecomMaxEndTimeList = getChineseRecomMaxEndTime(idRequestList);

        if (CollectionUtils.isEmpty(onlineList) && CollectionUtils.isEmpty(offlineList) && CollectionUtils.isEmpty(chineseRecomMaxEndTimeList)) {
            return Lists.newArrayList();
        }
        List<OfflineRecomMaxEndTimeVO> mergeList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(onlineList)) {
            mergeList.addAll(onlineList);
        }
        if (CollectionUtils.isNotEmpty(offlineList)) {
            mergeList.addAll(offlineList);
        }
        if (CollectionUtils.isNotEmpty(chineseRecomMaxEndTimeList)) {
            mergeList.addAll(chineseRecomMaxEndTimeList);
        }

        Map<String, OfflineRecomMaxEndTimeVO> resultMap = mergeList.stream().collect(Collectors.toMap(
                vo -> generateDoctorPatientKey(vo.getUcDoctorId(), vo.getUcPatientId()),
                Function.identity(),
                (v1, v2) -> cn.hutool.core.date.DateUtil.compare(v1.getMaxEndTime(), v2.getMaxEndTime()) <= 0 ? v2 : v1
        ));
        List<OfflineRecomMaxEndTimeVO> resultList = new ArrayList<>();
        for (SimpleIdRequest simpleIdRequest : idRequestList) {
            Long ucDoctorId = simpleIdRequest.getUcDoctorId();
            Long ucPatientId = simpleIdRequest.getUcPatientId();
            OfflineRecomMaxEndTimeVO vo = resultMap.get(generateDoctorPatientKey(ucDoctorId, ucPatientId));
            if (vo != null) {
                resultList.add(vo);
            }
        }
        return resultList;
    }

    @Override
    public List<UnifiedPrescriptionInstanceInfoVO> patientLastPrescription(QueryPrescriptionRequest request) {
        log.info("查询患者最近处方param:{}", JSONUtil.toJsonStr(request));
        //查询最近两个线上处方，包含健康辅助方
        List<UnifiedPrescriptionInstanceInfoVO> instanceInfoVOS = medicationRecomMapper.getPatientRecentlyPrescriptionInstanceAndPatientProfileId(request.getUcDoctorId(), request.getUcPatientId(), 2, request.getPatientProfileId());
        if (CollUtil.isEmpty(instanceInfoVOS)) {
            instanceInfoVOS = Lists.newArrayListWithCapacity(2);
        }
        List<DrHealthPrescription> healthPrescriptionList = healthPrescriptionService.getLastHealthPrescriptionByDoctorPatientIdAndPatientProfileId(request.getDoctorId(), request.getPatientId(), 2, request.getPatientProfileId());

        Map<Long, DrHealthPrescription> healthMap = MapUtil.newHashMap(2);

        if (CollUtil.isNotEmpty(healthPrescriptionList)) {
            // 获取父处方编号
            List<String> healthSerialNumberList = healthPrescriptionList.stream().map(DrHealthPrescription::getSerialNumber).collect(Collectors.toList());
            Map<String, String> instanceSnParentSnMap = prescriptionInstanceRelationService.queryByInstanceSns(healthSerialNumberList)
                    .stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, PrescriptionInstanceRelation::getParentSn, (v1, v2) -> v1));

            healthMap = healthPrescriptionList.stream().collect(toMap(DrHealthPrescription::getId, r -> r));
            for (DrHealthPrescription healthPrescription : healthPrescriptionList) {
                UnifiedPrescriptionInstanceInfoVO infoVO = new UnifiedPrescriptionInstanceInfoVO();
                infoVO.setCreatedAt(healthPrescription.getCreatedAt());
                infoVO.setPrescriptionInstanceId(healthPrescription.getId());
                infoVO.setPrescriptionInstanceType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                infoVO.setParentInstanceSn(instanceSnParentSnMap.get(healthPrescription.getSerialNumber()));
                infoVO.setSerialNumber(healthPrescription.getSerialNumber());
                instanceInfoVOS.add(infoVO);
            }
        }
        if (CollUtil.isEmpty(instanceInfoVOS)) {
            return instanceInfoVOS;
        }

        // 按照时间戳排序
        Collections.sort(instanceInfoVOS, new Comparator<UnifiedPrescriptionInstanceInfoVO>() {
            @Override
            public int compare(UnifiedPrescriptionInstanceInfoVO item1, UnifiedPrescriptionInstanceInfoVO item2) {
                // 这里假设时间戳是字符串类型，你需要根据实际情况修改比较逻辑
                return item2.getCreatedAt().compareTo(item1.getCreatedAt());
            }
        });
        // 保留最新的两个对象
        instanceInfoVOS = instanceInfoVOS.subList(0, Math.min(2, instanceInfoVOS.size()));
        for (UnifiedPrescriptionInstanceInfoVO vo : instanceInfoVOS) {
            List<UnifiedSkuVO> medicineDetailVOList = new ArrayList<>();
            if (Objects.equals(vo.getPrescriptionInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                DrHealthPrescription pre = healthMap.get(vo.getPrescriptionInstanceId());
                vo.setBuyStatus(pre.getStatus());
                List<DrHealthPrescriptionDetail> detail = healthPrescriptionDetailDao.findByPrescriptionId(vo.getPrescriptionInstanceId());
                if (CollUtil.isNotEmpty(detail)) {
                    for (DrHealthPrescriptionDetail drHealthPrescriptionDetail : detail) {
                        UnifiedSkuVO unifiedSkuVO = new UnifiedSkuVO();
                        unifiedSkuVO.setSkuName(drHealthPrescriptionDetail.getSkuName());
                        unifiedSkuVO.setNum(NumberUtil.toBigDecimal(drHealthPrescriptionDetail.getQuantity()));
                        medicineDetailVOList.add(unifiedSkuVO);
                    }
                    vo.setMedicineDetailList(medicineDetailVOList);
                }
            } else {
                MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(vo.getPrescriptionInstanceId());
                //非协定方时查询药品
                if (ObjectUtil.notEqual(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), vo.getPrescriptionBusinessType())) {
                    List<MedicationRecomDetail> recomDetails = medicationRecomDetailDao.getDetailsByRecomId(vo.getPrescriptionInstanceId());

                    Map<String, SkuBaseDetailInfoResponse> skuLabel = getSkuLabel(vo, recomDetails);

                    for (MedicationRecomDetail recomDetail : recomDetails) {
                        UnifiedSkuVO unifiedSkuVO = new UnifiedSkuVO();
                        unifiedSkuVO.setSkuName(recomDetail.getName());
                        unifiedSkuVO.setNum(NumberUtil.toBigDecimal(recomDetail.getQuantity()));
                        unifiedSkuVO.setUsages(recomDetail.getUsages());
                        Optional.ofNullable(skuLabel.get(recomDetail.getSkuId() + "_" + medicationRecom.getAgencyId()))
                                .map(SkuBaseDetailInfoResponse::getLabelDTOList)
                                .filter(CollUtil::isNotEmpty)
                                .ifPresent(labelDTOList -> {
                                    List<PrescriptionSkuLabelVO> filteredLabels = labelDTOList.stream()
                                            .filter(label -> ObjectUtil.equals(1, label.getSystemFlag()))
                                            .map(label -> BeanUtil.copyProperties(label, PrescriptionSkuLabelVO.class))
                                            .collect(Collectors.toList());
                                    unifiedSkuVO.setLabels(filteredLabels);
                                });
                        medicineDetailVOList.add(unifiedSkuVO);
                    }
                    vo.setMedicineDetailList(medicineDetailVOList);
                }

                ClinicalObservationInfoVO clinicalObservationInfoVO = Optional.ofNullable(activityRecordMapper.getClinicalObservationInfoVOByRecommendId(medicationRecom.getId()))
                        .orElse(new ClinicalObservationInfoVO());
                vo.setClinicalPrescriptionFlag(clinicalObservationInfoVO.getActivityFlag());
                vo.setTreatmentResult(clinicalObservationInfoVO.getCureStatus());
                vo.setPrescriptionName(medicationRecom.getRecomName());
                vo.setSerialNumber(medicationRecom.getSerialNumber());
                vo.setAgencyId(medicationRecom.getAgencyId());
                vo.setInvalidStatus(medicationRecom.getInvalid());
                vo.setRefundStatus((int) medicationRecom.getRefundStatus());
                vo.setInvalidStatus(medicationRecom.getInvalid());
                Integer status = medicationRecom.getStatus();
                if (Arrays.asList(MedicationRecom.STATUS_ALL_BUY, MedicationRecom.STATUS_APART_BUY).contains(status)) {
                    vo.setBuyStatus(MedicationRecom.STATUS_ALL_BUY);
                } else {
                    long l = DateUtil.compareDate(DateUtil.getCurrentDate(), medicationRecom.getExpireAt());
                    //1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消, 5:已删除,6:过期
                    vo.setBuyStatus(l > 0 ? 6 : 0);
                }
            }
        }
        return instanceInfoVOS;
    }

    private List<OfflineRecomMaxEndTimeVO> getChineseRecomMaxEndTime(List<SimpleIdRequest> idRequestList) {
        // 1、先去查询医患中药处方订单的最大完成时间
        // 2、再根据中药处方id查询帖数
        // 3、计算用药到期时间：最大完成时间+中药处方帖数对应的天数

        // 转换医生id
        List<Long> ucDoctorIds = idRequestList.stream().map(SimpleIdRequest::getUcDoctorId).distinct().collect(Collectors.toList());
        Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIds(ucDoctorIds);
        if (result == null || !result.isSuccess()) {
            return null;
        }
        List<DoctorVO> doctorVOS = result.getData();
        if (CollectionUtils.isEmpty(doctorVOS)) {
            return null;
        }
        Set<Long> doctorIds = doctorVOS.stream().map(DoctorVO::getId).collect(Collectors.toSet());

        // 查询中药处方的最大订单完成时间
        List<RecomMaxEndTimeVO> chineseList = orderRemoteApi.batchGetDueAtUcPatientIdListByDoctorIds(doctorIds);
        if (CollectionUtils.isEmpty(chineseList)) {
            return null;
        }

        // 获取医患最大用药时间map
        Map<String, Date> maxEndTimeMap = getmaxEndTimeMap(chineseList, doctorVOS);

        // 组装数据
        List<OfflineRecomMaxEndTimeVO> resultList = new ArrayList<>();
        for (SimpleIdRequest simpleIdRequest : idRequestList) {
            Long ucDoctorId = simpleIdRequest.getUcDoctorId();
            Long ucPatientId = simpleIdRequest.getUcPatientId();

            String generateDoctorPatientKey = generateDoctorPatientKey(ucDoctorId, ucPatientId);
            Date maxEndTime = maxEndTimeMap.get(generateDoctorPatientKey);
            if (Objects.isNull(maxEndTime)) {
                continue;
            }
            OfflineRecomMaxEndTimeVO maxEndTimeVO = new OfflineRecomMaxEndTimeVO(ucDoctorId, ucPatientId, maxEndTime);
            resultList.add(maxEndTimeVO);
        }
        return resultList;
    }

    private Map<String, Date> getmaxEndTimeMap(List<RecomMaxEndTimeVO> chineseList, List<DoctorVO> doctorVOS) {
        // 查询中药处方的帖数
        Set<Long> recomIds = chineseList.stream().map(RecomMaxEndTimeVO::getRecomId).collect(Collectors.toSet());
        List<MedicationRecomBO> recomVOList = this.recomService.getMedicationRecomByIds(recomIds);
        Map<Long, Integer> recomIdPostNumMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(recomVOList)) {
            recomIdPostNumMap = recomVOList.stream()
                    .filter(medicationRecomBO -> Objects.nonNull(medicationRecomBO.getPostsNum()))
                    .collect(Collectors.toMap(MedicationRecomBO::getId, MedicationRecomBO::getPostsNum, (v1, v2) -> v1));
        }

        // 转换医生id；计算用药周期
        Map<Long, Long> doctorIdMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getUcUserId, (v1, v2) -> v1));
        for (RecomMaxEndTimeVO vo : chineseList) {
            vo.setUcDoctorId(doctorIdMap.getOrDefault(vo.getDoctorId(), 0L));
            Date maxEndTime = vo.getMaxEndTime();
            if (Objects.nonNull(maxEndTime)) {
                Integer postNum = recomIdPostNumMap.getOrDefault(vo.getRecomId(), 0);
                // 订单完成的第二天开始计算
                vo.setMaxEndTime(org.apache.commons.lang.time.DateUtils.addDays(maxEndTime, postNum + 1));
            }
        }

        return chineseList.stream().collect(Collectors.toMap(
                x -> generateDoctorPatientKey(x.getUcDoctorId(), x.getUcPatientId()),
                RecomMaxEndTimeVO::getMaxEndTime,
                (v1, v2) -> v1
        ));
    }
    private OfflineRecomMaxEndTimeVO buildOfflineRecomMaxEndTimeVO(SimpleDrugRemindResponse vo) {
        return new OfflineRecomMaxEndTimeVO(vo.getUcDoctorId(), vo.getUcPatientId(), vo.getDueAt());
    }

    private Map<String, AssistDrugRemind> getLongestAssistDrugDueTimeMap(List<AssistDrugRemind> assistDrugReminds) {
        return assistDrugReminds.stream().filter(x -> null != x.getDueAt()).collect(Collectors.toMap(x -> generateDoctorPatientKey(x.getUcDoctorId(), x.getUcPatientId())
                , y -> y
                , (v1, v2) -> cn.hutool.core.date.DateUtil.compare(v1.getDueAt(), v2.getDueAt()) <= 0 ? v2 : v1));
    }

    private String generateDoctorPatientKey(Long ucDoctorId, Long ucPatientId) {
        return String.format("d%s-p%s", ucDoctorId, ucPatientId);
    }


    //  封装 VO 赋值方法
    public DrugRemindVO assignmentDrugRemindVO(AssistDrugRemind assistDrugRemind, List<PatientProfileCommonVO> commonVOList) {
        List<MedicationRecomDetailVO> recomDetails = medicationRecomDetailMapper.geRecomDetailByProductIdAndRecomId(assistDrugRemind.getProductId(), assistDrugRemind.getRecomId());

        DrugRemindVO drugRemindVO = DrugRemindVO
                .builder()
                .id(assistDrugRemind.getId())
                .recomdId(assistDrugRemind.getRecomId())
                .patientProfileCommonVO(recomUtil.getPatientProfileCommonVO(assistDrugRemind.getUcPatientId()
                        , assistDrugRemind.getPatientProfileId(), commonVOList))
                .valid(assistDrugRemind.getValid())
                .outDate(Optional.ofNullable(assistDrugRemind.getDueAt())
                        .map(o -> DateUtil.compareDate(assistDrugRemind.getDueAt(), new Date()) <= 0)
                        .orElse(false))
                .items(recomDetails.stream().map(recomDetail -> new PrescriptionItemVO(
                        recomDetail.getPid(),
                        recomDetail.getSkuId(),
                        recomDetail.getName(),
                        recomDetail.getCommonName(),
                        recomDetail.getUsages(),
                        recomDetail.getDrugCycle(),
                        recomDetail.getDrugCycleUnit(),
                        recomDetail.getBakup(),
                        recomDetail.getQuantity())).collect(Collectors.toList()))
                .orderId(assistDrugRemind.getOrderId())
                .orderItemId(assistDrugRemind.getOrderItemId())
                .productId(assistDrugRemind.getProductId())
                .signAt(assistDrugRemind.getSignAt())
                .imageUrl(assistDrugRemind.getImageUrl())
                .showFlag(assistDrugRemind.getShowFlag())
                .light(assistDrugRemind.getLight())
                .build();
        List<AssistDrugRemindItem> reminds = assistDrugRemind.getRemindItems();
        if (CollectionUtils.isNotEmpty(reminds)) {
            drugRemindVO.setReminds(reminds.stream().map(remind -> DrugRemindItemVO
                    .builder()
                    .minite(remind.getMinute())
                    .hour(remind.getHour())
                    .valid(remind.getValid())
                    .build()).collect(Collectors.toList()));
        } else {
            drugRemindVO.setReminds(null);
        }
        return drugRemindVO;
    }

    private Map<String, SkuBaseDetailInfoResponse> getSkuLabel(UnifiedPrescriptionInstanceInfoVO record, List<MedicationRecomDetail> details) {

        Map<String, SkuBaseDetailInfoResponse> detailInfoResponseMap = new HashMap<>();

        if (ObjectUtil.notEqual(record.getPrescriptionInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
            return detailInfoResponseMap;
        }
        if (CollUtil.isEmpty(details)) {
            log.error("西药处方实例药品为空,处方实例ID:{}", record.getPrescriptionInstanceId());
            return detailInfoResponseMap;
        }

        try {
            List<QueryAgencySkuRequest> skuRequests = details.stream().map(detail -> {
                QueryAgencySkuRequest skuRequest = new QueryAgencySkuRequest();
                skuRequest.setSkuId(detail.getSkuId());
                skuRequest.setAgencyId(Long.valueOf(record.getAgencyId()));
                skuRequest.setRecommendType(MedicationRecom.RECOM_TYPE_WESTERN);
                return skuRequest;
            }).collect(Collectors.toList());
            List<SkuBaseDetailInfoResponse> responses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(skuRequests);

            if (CollUtil.isNotEmpty(responses)) {
                Map<String, SkuBaseDetailInfoResponse> oldSkuMap = responses.stream()
                        .collect(toMap(response -> response.getOldSkuId() + "_" + response.getAgencyId(), c -> c, (k1, k2) -> k2));
                Map<String, SkuBaseDetailInfoResponse> skuMap = responses.stream()
                        .collect(toMap(response -> response.getSkuId() + "_" + response.getAgencyId(), c -> c, (k1, k2) -> k2));
                detailInfoResponseMap.putAll(oldSkuMap);
                detailInfoResponseMap.putAll(skuMap);
            }
        } catch (Exception e) {
            log.error("患者详情最近处方药品标签查询异常", e);
        }
        return detailInfoResponseMap;
    }

}
