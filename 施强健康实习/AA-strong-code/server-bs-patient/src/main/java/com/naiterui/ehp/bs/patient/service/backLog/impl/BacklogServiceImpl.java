package com.naiterui.ehp.bs.patient.service.backLog.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.request.PatientOtherBacklogReq;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.response.doctorassistant.PatientOtherBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.PatientWorkbenchBacklogInfoVO;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.*;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.followup.enums.FlowCardTypeEnum;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.domain.BackLogEntity;
import com.naiterui.ehp.bs.patient.feign.IFollowFeignClient;
import com.naiterui.ehp.bs.patient.feign.ImMsgFeginClient;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.patient.mapper.BackLogEntityMapper;
import com.naiterui.ehp.bs.patient.mapper.PatientMapper;
import com.naiterui.ehp.bs.patient.mapper.PatientProfileMapper;
import com.naiterui.ehp.bs.patient.plus.*;
import com.naiterui.ehp.bs.patient.service.BacklogService;
import com.naiterui.ehp.bs.patient.service.IPatientProfileService;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author huangpeng
 * @description BacklogServiceImpl
 * @since 2025/8/1
 */
@Slf4j
@Service
public class BacklogServiceImpl extends ServiceImpl<BackLogEntityMapper, BackLogEntity> implements BacklogService {

    @Resource
    private RecomFeginClient recomFeginClient;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private ImMsgFeginClient imMsgFeginClient;

    @Resource
    private PatientFacade patientFacade;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    private CureFeignClientPlus cureFeignClientPlus;

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Resource
    private IFollowFeignClient followFeignClient;

    @Resource
    private DoctorFeignClientPlus doctorFeignClientPlus;

    @Resource
    private RedissonClient redissonClient;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private PatientProfileMapper patientProfileMapper;

    @Autowired
    private IPatientProfileService patientProfileService;


    @Resource
    private FollowFeignClientPlus followFeignClientPlus;

    /**
     * 其他待办类型集合
     */
    private static final List<Integer> OTHER_BACKLOG_BUSSINESS_TYPE = Lists.newArrayList(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(),
            PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getValue());

    /**
     * 患者工作台首页待办信息
     *
     * @param ucUserId 患者ucid
     * @return
     */
    @Override
    public PatientWorkbenchBacklogInfoVO workbenchHomepage(Long ucUserId) {
        log.info("start invoke workbenchHomepage ucUserId:{}", ucUserId);
        //待办总数量
        Integer backlogTotalQuantity = this.baseMapper.selectCount(getDefaultQueryWrapper(ucUserId).notIn(BackLogEntity::getBusinessType, Lists.newArrayList(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(),
                PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue())));
        //重要待办信息
        List<BackLogEntity> importantBackLogEntityList = this.baseMapper.selectList(getDefaultQueryWrapper(ucUserId).notIn(BackLogEntity::getBusinessType, OTHER_BACKLOG_BUSSINESS_TYPE));
        //其他待办信息
        List<BackLogEntity> otherBackLogEntityList = this.baseMapper.selectList(getDefaultQueryWrapper(ucUserId).in(BackLogEntity::getBusinessType, OTHER_BACKLOG_BUSSINESS_TYPE).orderByDesc(BackLogEntity::getId));
        List<PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO> importantBcaklogInfoVOList = Lists.newArrayList();
        AtomicReference<Integer> cureReserveBackLogQuantity = new AtomicReference<>(0);
        AtomicReference<Integer> cureRemindBackLogQuantity = new AtomicReference<>(0);
        //AtomicReference<Integer> cureBackLogQuantity = new AtomicReference<>(0);
        List<Integer> cureBusinessTypeList = Lists.newArrayList();
        AtomicReference<Integer> efficacyBackLogQuantity = new AtomicReference<>(0);
        List<Integer> efficacyBusinessTypeList = Lists.newArrayList();
        //获取最近一次的复诊预约时间
        List<BackLogEntity> cureReserveBackLogEntities = importantBackLogEntityList.stream().sorted(Comparator.comparing(BackLogEntity::getId).reversed())
                .filter(s -> s.getBusinessType() == PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue()).collect(Collectors.toList());
        cureReserveBackLogEntities.addAll(importantBackLogEntityList.stream().sorted(Comparator.comparing(BackLogEntity::getId).reversed())
                .filter(s -> s.getBusinessType() == PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue()).collect(Collectors.toList()));
        String extraInfo = null;
        String businessId = null;
        if (CollectionUtil.isNotEmpty(cureReserveBackLogEntities)) {
            Long cureReserveId = Long.valueOf(cureReserveBackLogEntities.iterator().next().getBusinessId());
            businessId = cureReserveId.toString();
            LocalDateTime ldt = LocalDateTime.parse(cureReserveBackLogEntities.iterator().next().getRemark(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            extraInfo = ldt.format(DateTimeFormatter.ofPattern("MM/dd"));
        }
        importantBackLogEntityList.stream().collect(Collectors.groupingBy(BackLogEntity::getBusinessType)).forEach((k, v) -> {
            if (ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue()) || ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue())) {
                if (ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue())) {
                    cureReserveBackLogQuantity.set(cureReserveBackLogQuantity.get() + v.size());
                } else if (ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue())) {
                    cureRemindBackLogQuantity.set(cureRemindBackLogQuantity.get() + v.size());
                }
                cureBusinessTypeList.add(k);
            } else if (ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue()) || ObjectUtil.equals(k, PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue())) {
                efficacyBackLogQuantity.set(efficacyBackLogQuantity.get() + v.size());
                efficacyBusinessTypeList.add(k);
            } else {
                PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO importantBcaklogInfoVO = PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO.builder()
                        .businessTypeList(Lists.newArrayList(k))
                        .quantity(v.size())
                        .build();
                importantBcaklogInfoVOList.add(importantBcaklogInfoVO);
            }
        });
        if (CollectionUtil.isNotEmpty(cureBusinessTypeList)) {
            PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO importantBcaklogInfoVO = PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO.builder()
                    .businessTypeList(cureBusinessTypeList)
                    .quantity(cureReserveBackLogQuantity.get() == 0 || cureRemindBackLogQuantity.get() == 0 ? cureReserveBackLogQuantity.get() + cureRemindBackLogQuantity.get() : cureReserveBackLogQuantity.get())
                    .extraInfo(extraInfo)
                    .businessId(businessId)
                    .build();
            importantBcaklogInfoVOList.add(importantBcaklogInfoVO);
        }
        if (CollectionUtil.isNotEmpty(efficacyBusinessTypeList)) {
            PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO importantBcaklogInfoVO = PatientWorkbenchBacklogInfoVO.ImportantBcaklogInfoVO.builder()
                    .businessTypeList(efficacyBusinessTypeList)
                    .quantity(efficacyBackLogQuantity.get())
                    .build();
            importantBcaklogInfoVOList.add(importantBcaklogInfoVO);
        }
        List<PatientWorkbenchBacklogInfoVO.OtherBcaklogInfoVO> otherBcaklogInfoVOList = Optional.ofNullable(otherBackLogEntityList).orElse(Lists.newArrayList()).stream().limit(2).map(s -> {
            return PatientWorkbenchBacklogInfoVO.OtherBcaklogInfoVO.builder()
                    .backlogId(s.getId())
                    .businessId(s.getBusinessId())
                    .businessType(s.getBusinessType())
                    .backlogTitle(s.getBacklogTitle())
                    .backlogContent(s.getBacklogContent())
                    .build();
        }).collect(Collectors.toList());
        return PatientWorkbenchBacklogInfoVO.builder()
                .backlogTotalQuantity(backlogTotalQuantity)
                .otherBacklogQuantity(otherBackLogEntityList.size())
                .importantBcaklogInfoVOList(importantBcaklogInfoVOList)
                .otherBcaklogInfoVOList(otherBcaklogInfoVOList)
                .build();
    }

    private LambdaQueryWrapper<BackLogEntity> getDefaultQueryWrapper(Long ucUserId) {
        return new LambdaQueryWrapper<BackLogEntity>()
                .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                .eq(BackLogEntity::getUcOwnerId, ucUserId)
                .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue());
    }

    /**
     * 患者处方待购列表
     *
     * @return
     */
    @Override
    public PrescriptionUnpaidBacklogVO getPrescriptionUnpaidBacklogVO() {
        Long userId = UserUtil.getUserId();
        //1.获取处方待购待办列表
        List<BackLogEntity> backLogEntityList = getBackLogList(Lists.newArrayList(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue()), userId, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue());
        if (CollectionUtil.isEmpty(backLogEntityList)) {
            log.info("getPrescriptionUnpaidBacklogVO backLogEntityList isEmpty,userId:{}", userId);
            return null;
        }
        Map<String, BackLogEntity> backLogEntityMap = backLogEntityList.stream().collect(Collectors.toMap(BackLogEntity::getBusinessId, Function.identity()));
        //2.获取处方信息
        List<String> prescriptionSnList = backLogEntityList.stream().map(BackLogEntity::getBusinessId).collect(Collectors.toList());
        List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> unpaidPrescriptionDetails = recomFeignPlus.getUnitePrescriptionDetail(prescriptionSnList);
        //3.结果组装
        List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> waitPayPrescriptionBacklogList = Lists.newArrayList();
        List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> waitPerfectPrescriptionBacklogList = Lists.newArrayList();
        List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> waitOrderPrescriptionBacklogList = Lists.newArrayList();
        for (PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail unpaidPrescriptionDetail : unpaidPrescriptionDetails) {
            BackLogEntity backLogEntity = backLogEntityMap.get(unpaidPrescriptionDetail.getSerialNumber());
            if (Objects.isNull(backLogEntity)) {
                continue;
            }
            //unpaidPrescriptionDetail.setCreateTime(backLogEntity.getCreatedAt());
            unpaidPrescriptionDetail.setExpiredRemainSeconds(LocalDateTimeUtil.between(LocalDateTime.now(), backLogEntity.getCreatedAt().plusDays(3), ChronoUnit.SECONDS));
            if (unpaidPrescriptionDetail.getWaitPay()) {
                waitPayPrescriptionBacklogList.add(unpaidPrescriptionDetail);
            } else if (unpaidPrescriptionDetail.getWaitPerfectFlag()) {
                waitPerfectPrescriptionBacklogList.add(unpaidPrescriptionDetail);
            } else {
                waitOrderPrescriptionBacklogList.add(unpaidPrescriptionDetail);
            }
        }

        waitPerfectPrescriptionBacklogList.forEach(unpaidPrescriptionDetail -> {
            if (unpaidPrescriptionDetail.getPatientName() == null) {
                PatientProfileCommonVO patientProfileCommonVO = unpaidPrescriptionDetail.getPatientProfileCommonVO();
                if (patientProfileCommonVO != null) {
                    patientProfileCommonVO.setPatientProfileName(null).setAge(null).setGender(null);
                }
            }
        });
        return PrescriptionUnpaidBacklogVO.builder()
                .waitOrderPrescriptionBacklogList(waitOrderPrescriptionBacklogList.stream().sorted(Comparator.comparing(PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail::getCreateTime).reversed()).collect(Collectors.toList()))
                .waitPayPrescriptionBacklogList(waitPayPrescriptionBacklogList.stream().sorted(Comparator.comparing(PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail::getCreateTime).reversed()).collect(Collectors.toList()))
                .waitPerfectPrescriptionBacklogList(waitPerfectPrescriptionBacklogList.stream().sorted(Comparator.comparing(PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail::getCreateTime).reversed()).collect(Collectors.toList()))
                .build();
    }

    /**
     * 患者处方续方提醒列表
     *
     * @return
     */
    @Override
    public List<XufangRemindBacklogVO> getXufangRemindBacklogVOList() {
        Long userId = UserUtil.getUserId();
        //1.获取续方提醒待办列表
        List<BackLogEntity> backLogEntityList = getBackLogList(Lists.newArrayList(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue()), userId, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue());
        if (CollectionUtil.isEmpty(backLogEntityList)) {
            log.info("getXufangRemindBacklogVOList backLogEntityList isEmpty,userId:{}", userId);
            return Lists.newArrayList();
        }
        Map<String, BackLogEntity> backLogEntityMap = backLogEntityList.stream().collect(Collectors.toMap(BackLogEntity::getBusinessId, Function.identity()));
        //2.获取处方信息
        List<String> prescriptionSnList = backLogEntityList.stream().map(BackLogEntity::getBusinessId).collect(Collectors.toList());
        List<XufangRemindBacklogVO> xufangRemindBacklogVOList = recomFeginClient.getXufangRemindPrescriptionInfo(prescriptionSnList);
        PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();


        // 处理就诊人  列表
        List<Long> ucPatientIds = backLogEntityList.stream().map(BackLogEntity::getUcOwnerId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);

        //3.组装结果集
        for (XufangRemindBacklogVO xufangRemindBacklogVO : xufangRemindBacklogVOList) {
            BackLogEntity backLogEntity = backLogEntityMap.get(xufangRemindBacklogVO.getSerialNumber());
            if (Objects.isNull(backLogEntity)) {
                continue;
            }
            xufangRemindBacklogVO.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(backLogEntity.getUcOwnerId(), backLogEntity.getPatientProfileId(), profileCommonVOS));
            xufangRemindBacklogVO.setCreateTime(backLogEntity.getCreatedAt());
            xufangRemindBacklogVO.setReminderMsg("药品即将服完，请及时续方");
            xufangRemindBacklogVO.setPatientAge(patientVO.getAge());
            xufangRemindBacklogVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            xufangRemindBacklogVO.setPatientGender(Objects.isNull(patientVO.getGender()) || patientVO.getGender() == 0 ? null : patientVO.getGender());
            xufangRemindBacklogVO.setPatientHeadUrl(patientVO.getHeadUrl());
        }
        return xufangRemindBacklogVOList;
    }

    /**
     * 患者复诊提醒列表
     *
     * @return
     */
    @Override
    public List<CureReserveBacklogVO> getCureReserveBacklogVOList() {
        Long userId = UserUtil.getUserId();
        //1.获取复诊提醒待办列表
        List<BackLogEntity> backLogEntityList = getBackLogList(Lists.newArrayList(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue()), userId, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue());
        if (CollectionUtil.isEmpty(backLogEntityList)) {
            log.info("getCureReserveBacklogVOList backLogEntityList isEmpty,userId:{}", userId);
            return Lists.newArrayList();
        }

        List<PatientProfileCommonVO> commonVOS = patientProfileService.listPatientProfileCommonBatch(new PatientProfileListCommonDTO().setUcPatientIds(Collections.singletonList(userId)));

        //2.查询复诊提醒信息
        Map<Long, CureReserveInfoResponse> cureReserveInfoResponseMap = cureFeignClientPlus.baseDetailToMap(backLogEntityList.stream().map(s -> Long.valueOf(s.getBusinessId())).collect(Collectors.toList()));
        PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        return backLogEntityList.stream().map(s -> {
            CureReserveInfoResponse cureReserveInfoResponse = cureReserveInfoResponseMap.get(Long.valueOf(s.getBusinessId()));
            return CureReserveBacklogVO.builder()
                    .businessType(s.getBusinessType())
                    .doctorName(cureReserveInfoResponse.getDoctorName())
                    .patientAge(cureReserveInfoResponse.getAge())
                    .patientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(userId, s.getPatientProfileId(), commonVOS))
                    .patientGender(cureReserveInfoResponse.getGender())
                    .patientName(cureReserveInfoResponse.getPatientName())
                    .patientHeadUrl(patientVO.getHeadUrl())
                    .revisitId(Long.valueOf(s.getBusinessId()))
                    .revisitType(cureReserveInfoResponse.getRevisitType())
                    .reserveState(cureReserveInfoResponse.getReserveState())
                    .reserveDateStr(cureReserveInfoResponse.getReserveDateStr())
                    .reserveDate(cureReserveInfoResponse.getReserveDate())
                    .createTime(s.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }


    /**
     * 患者量表测评列表
     *
     * @return
     */
    @Override
    public List<ScaleEvaluationBacklogVO> getScaleEvaluationBacklogVOList() {
        Long userId = UserUtil.getUserId();
        //1.获取量表测评待办列表
        List<BackLogEntity> backLogEntityList = getBackLogList(Lists.newArrayList(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue()), userId, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue());
        if (CollectionUtil.isEmpty(backLogEntityList)) {
            log.info("getCureReserveBacklogVOList getScaleEvaluationBacklogVOList isEmpty,userId:{}", userId);
            return Lists.newArrayList();
        }
        return activityProjectManageFacade.getPatientScaleEvaluationInfo(backLogEntityList.stream().map(s -> Long.valueOf(s.getBusinessId())).collect(Collectors.toList())).getData();
    }

    /**
     * 患者疗效跟踪列表
     *
     * @return
     */
    @Override
    public List<EfficacyFollowupBacklogVO> getEfficacyFollowupBacklogVOList() {
        Long userId = UserUtil.getUserId();
        //1.获取疗效跟踪待办列表
        List<BackLogEntity> backLogEntityList = getBackLogList(Lists.newArrayList(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(), PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue()), userId, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue());
        if (CollectionUtil.isEmpty(backLogEntityList)) {
            log.info("getEfficacyFollowupBacklogVOList backLogEntityList isEmpty,userId:{}", userId);
            return Lists.newArrayList();
        }
        List<FollowUpPlanCardDetailVO> followUpPlanCardDetailVOS = followFeignClient.getFollowupPlanCardByIdList(backLogEntityList.stream().map(s -> Long.valueOf(s.getBusinessId())).collect(Collectors.toList())).getData();
        Map<Long, FollowUpPlanCardDetailVO> followUpPlanCardDetailVOMap = followUpPlanCardDetailVOS.stream().collect(Collectors.toMap(FollowUpPlanCardDetailVO::getId, Function.identity()));
        PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        Map<Long, DoctorVO> doctorVOMap = doctorFeignClientPlus.selectByUcUserIdsPost(followUpPlanCardDetailVOS.stream().map(FollowUpPlanCardDetailVO::getUcDoctorId).distinct().collect(Collectors.toList())).stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity()));
        List<String> serialNumberList = followUpPlanCardDetailVOS.stream().map(FollowUpPlanCardDetailVO::getSerialNumber).distinct().collect(Collectors.toList());
        List<EfficacyFollowupBacklogVO> efficacyFollowupBacklogVOList = recomFeginClient.getEfficacyFollowupPrescriptionInfo(serialNumberList);
        if (CollectionUtil.isEmpty(efficacyFollowupBacklogVOList)) {
            log.info("getEfficacyFollowupBacklogVOList efficacyFollowupBacklogVOList isEmpty,userId:{}", userId);
            return Lists.newArrayList();
        }


        // 处理就诊人  列表
        List<Long> ucPatientIds = backLogEntityList.stream().map(BackLogEntity::getUcOwnerId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);

        Map<String, EfficacyFollowupBacklogVO> followupBacklogVOMap = efficacyFollowupBacklogVOList.stream().collect(Collectors.toMap(EfficacyFollowupBacklogVO::getSerialNumbers, Function.identity()));
        Map<Long, ImMsgRecordVO> msgRecordVOMap = imMsgFeginClient.getChatRecordByMsgIds(followUpPlanCardDetailVOS.stream().map(s -> Long.valueOf(s.getCardMsgId())).collect(Collectors.toList())).getData()
                .stream().collect(Collectors.toMap(ImMsgRecordVO::getMsgId, Function.identity()));
        return backLogEntityList.stream().map(s -> {
            FollowUpPlanCardDetailVO followUpPlanCardDetailVO = followUpPlanCardDetailVOMap.get(Long.valueOf(s.getBusinessId()));
            ImMsgRecordVO imMsgRecordVO = msgRecordVOMap.get(Long.valueOf(followUpPlanCardDetailVO.getCardMsgId()));
            Map<String, Object> bodyMap = imMsgRecordVO.getBodies();
            EfficacyFollowupBacklogVO efficacyFollowupBacklogVO = followupBacklogVOMap.get(followUpPlanCardDetailVO.getSerialNumber());

            return EfficacyFollowupBacklogVO.builder()
                    .businessType(s.getBusinessType())
                    .serialNumbers(followUpPlanCardDetailVO.getSerialNumber())
                    .followUpPlanCardId(followUpPlanCardDetailVO.getId())
                    .medicationScheduleId(followUpPlanCardDetailVO.getMedicationScheduleId())
                    .flowResultStatus(followUpPlanCardDetailVO.getFlowFeedbackResultStatus())
                    .patientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(followUpPlanCardDetailVO.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS))
                    .ucDoctorId(followUpPlanCardDetailVO.getUcDoctorId())
                    .doctorName(doctorVOMap.getOrDefault(followUpPlanCardDetailVO.getUcDoctorId(), new DoctorVO()).getName())
                    .ucPatientId(followUpPlanCardDetailVO.getUcPatientId())
                    .patientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName())
                    .medicineDetailVOList(efficacyFollowupBacklogVO.getMedicineDetailVOList())
                    .groupId(bodyMap.get("groupId").toString())
                    .privateGroupId(bodyMap.get("privateGroupId").toString())
                    .msgId(followUpPlanCardDetailVO.getCardMsgId())
                    .endTime(Instant.ofEpochMilli(Long.parseLong(bodyMap.get("endTime").toString())).atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .createTime(efficacyFollowupBacklogVO.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }

    private List<BackLogEntity> getBackLogList(List<Integer> businessTypeList, Long ucUserId, Integer backlogStatus) {
        return this.baseMapper.selectList(new LambdaQueryWrapper<BackLogEntity>()
                .eq(BackLogEntity::getUcOwnerId, ucUserId)
                .eq(BackLogEntity::getBacklogStatus, backlogStatus)
                .in(BackLogEntity::getBusinessType, businessTypeList)
                .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(BackLogEntity::getId));
    }

    /**
     * 根据日期获取待办日期列表
     *
     * @param businessType  为空表示查询所有其他待办类型
     * @param backlogStatus 为空表示查询所有待办状态
     * @param startDateStr  开始日期
     * @param endDateStr    结束日期
     * @return
     * @throws ParseException
     */
    @Override
    public List<String> getBackLogDateInfo(Integer businessType, Integer backlogStatus, String startDateStr, String endDateStr) throws ParseException {
        if (StrUtil.isEmpty(startDateStr) || StrUtil.isEmpty(endDateStr)) {
            return Lists.newArrayList();
        }
        LocalDateTime searchStartTime = cn.hutool.core.date.DateUtil.beginOfMonth(new SimpleDateFormat(DateUtils.YYYY_MM).parse(startDateStr)).toLocalDateTime();
        LocalDateTime searchEndTime = cn.hutool.core.date.DateUtil.endOfMonth(new SimpleDateFormat(DateUtils.YYYY_MM).parse(endDateStr)).toLocalDateTime();
        QueryPatientBacklogReq queryPatientBacklogReq = QueryPatientBacklogReq.builder()
                .patientUcId(UserUtil.getUserId())
                .backlogStatus(Objects.isNull(backlogStatus) ? PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue() : backlogStatus)
                .searchStartTime(LocalDateTimeUtil.beginOfDay(searchStartTime))
                .searchEndTime(LocalDateTimeUtil.beginOfDay(searchEndTime))
                .backlogBusinessTypeList(Objects.isNull(businessType) ? Lists.newArrayList(OTHER_BACKLOG_BUSSINESS_TYPE) : Lists.newArrayList(businessType))
                .build();
        List<PatientBacklogVO> backlogList = this.baseMapper.queryBacklogList(queryPatientBacklogReq);
        if (CollectionUtil.isEmpty(backlogList)) {
            return Lists.newArrayList();
        }
        if (ObjectUtil.equals(PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue(), queryPatientBacklogReq.getBacklogStatus())) {
            Map<String, List<PatientBacklogVO>> groupedMap = backlogList.stream()
                    .filter(s -> s.getCreatedAt().isAfter(searchStartTime))
                    .collect(Collectors.groupingBy(entity -> LocalDateTimeUtil.format(entity.getCreatedAt(), DateUtils.YYYY_MM_DD)));
            Set<String> dates = Sets.newHashSet(groupedMap.keySet());
            if (LocalDateTime.now().isBefore(searchEndTime) && CollectionUtil.isNotEmpty(backlogList)) {
                dates.add(LocalDate.now().toString());
            }
            return Lists.newArrayList(dates);
        } else if (ObjectUtil.equals(PatientBackLogStatusEnum.BACKLOG_STATUS_DONE.getValue(), queryPatientBacklogReq.getBacklogStatus())) {
            Map<String, List<PatientBacklogVO>> groupedMap = backlogList.stream().collect(Collectors.groupingBy(entity -> LocalDateTimeUtil.format(entity.getCompleteTime(), DateUtils.YYYY_MM_DD)));
            return Lists.newArrayList(groupedMap.keySet());
        } else if (ObjectUtil.equals(PatientBackLogStatusEnum.BACKLOG_STATUS_EXPIRE.getValue(), queryPatientBacklogReq.getBacklogStatus())) {
            Map<String, List<PatientBacklogVO>> groupedMap = backlogList.stream().collect(Collectors.groupingBy(entity -> LocalDateTimeUtil.format(entity.getExpiredTime(), DateUtils.YYYY_MM_DD)));
            return Lists.newArrayList(groupedMap.keySet());
        }
        return Lists.newArrayList();
    }

    /**
     * 其他待办列表
     *
     * @param patientOtherBacklogReq
     * @return
     */
    @Override
    public PageResult<PatientOtherBacklogInfoVO> workbenchOther(PatientOtherBacklogReq patientOtherBacklogReq) {
        log.info("start invoke workbenchOtherBacklogInfo,patientOtherBacklogReq:{}", JSONObject.toJSON(patientOtherBacklogReq));
        QueryPatientBacklogReq queryPatientBacklogReq = QueryPatientBacklogReq.builder()
                .patientUcId(patientOtherBacklogReq.getPatientUcId())
                .backlogStatus(Objects.isNull(patientOtherBacklogReq.getBacklogStatus()) ? PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue() : patientOtherBacklogReq.getBacklogStatus())
                .searchStartTime(Objects.nonNull(patientOtherBacklogReq.getSearchStartTime()) ? LocalDateTimeUtil.beginOfDay(patientOtherBacklogReq.getSearchStartTime().toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime().plusDays(1)) : null)
                .searchEndTime(Objects.nonNull(patientOtherBacklogReq.getSearchEndTime()) ? LocalDateTimeUtil.endOfDay(patientOtherBacklogReq.getSearchEndTime().toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime().plusDays(1)) : null)
                .backlogBusinessTypeList(Objects.isNull(patientOtherBacklogReq.getBusinessType()) ? Lists.newArrayList(OTHER_BACKLOG_BUSSINESS_TYPE) : Lists.newArrayList(patientOtherBacklogReq.getBusinessType()))
                .build();
        Page<PatientBacklogVO> page = new Page<>(patientOtherBacklogReq.getPageNo(), patientOtherBacklogReq.getPageSize());
        IPage<PatientBacklogVO> backlogPage = this.baseMapper.pageQueryBacklog(page, queryPatientBacklogReq);
        List<PatientBacklogVO> records = backlogPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return new PageResult<>(Lists.newArrayList(), 0, patientOtherBacklogReq.getPageSize(), patientOtherBacklogReq.getPageNo());
        }
        List<Long> doctorUcIds = records.stream().filter(s -> s.getBusinessType().equals(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue())).map(s -> Long.parseLong(s.getBusinessId())).distinct().collect(Collectors.toList());
        Map<Long, DoctorVO> doctorVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(doctorUcIds)) {
            doctorVOMap.putAll(doctorFeignClientPlus.selectByUcUserIdsPost(doctorUcIds).stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity())));
        }

        List<Long> ucPatients = records.stream().map(PatientBacklogVO::getUcOwnerId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> commons = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatients);

        //患者信息
        List<PatientOtherBacklogInfoVO> otherBacklogInfoVOS = records.stream().map(s -> {
            PatientOtherBacklogInfoVO backlogInfoVO = PatientOtherBacklogInfoVO.builder()
                    .backlogId(s.getId())
                    .businessType(s.getBusinessType())
                    .patientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getUcOwnerId(), s.getPatientProfileId(), commons))
                    .businessId(s.getBusinessId())
                    .backlogTitle(s.getBacklogTitle())
                    .backlogContent(s.getBacklogContent())
                    .backlogStatus(s.getBacklogStatus())
                    .createTime(s.getCreatedAt())
                    .remark(s.getRemark())
                    .completeTime(PatientBackLogStatusEnum.BACKLOG_STATUS_DONE.getValue().equals(s.getBacklogStatus()) ? s.getCompleteTime() : null)
                    .expiredTime(PatientBackLogStatusEnum.BACKLOG_STATUS_EXPIRE.getValue().equals(s.getBacklogStatus()) ? s.getExpiredTime() : null)
                    .build();
            if (s.getBusinessType().equals(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue())) {
                DoctorVO doctorVO = doctorVOMap.get(Long.parseLong(s.getBusinessId()));
                backlogInfoVO.setUcDoctorId(doctorVO.getUcUserId());
                backlogInfoVO.setDoctorName(doctorVO.getName());
                backlogInfoVO.setDoctorHeadUrl(ImgUtil.getDoctorPhoto(doctorVO.getHeadUrl()));
            }
            return backlogInfoVO;
        }).collect(Collectors.toList());
        return new PageResult<>(otherBacklogInfoVOS, (int) backlogPage.getTotal(), (int) backlogPage.getSize(), (int) backlogPage.getCurrent());
    }

    @Value(value = "${repair.realName.authentication.backlog.switch:true}")
    private Boolean repairRealNameAuthenticationBacklogSwitch;

    @Override
    public void repairRealNameAuthenticationBacklog(Long ucUserId, Long cursorId) {
        log.info("start invoke repairRealNameAuthenticationBacklog,ucUserId:{},cursorId:{}", ucUserId, cursorId);
        //Long cursorId = null;
        List<Patient> patientList = Lists.newArrayList();
        PatientBacklogMqMsg patientBacklogMqMsg = null;
        Long count = 0L;
        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            if (!repairRealNameAuthenticationBacklogSwitch) {
                log.warn("repairRealNameAuthenticationBacklog repairRealNameAuthenticationBacklogSwitch:{},cursorId:{}", repairRealNameAuthenticationBacklogSwitch, cursorId);
                break;
            }
            patientList.clear();
            patientList.addAll(patientMapper.selectList(new LambdaQueryWrapper<Patient>()
                    .eq(Objects.nonNull(ucUserId), Patient::getUcUserId, ucUserId)
                    .eq(Patient::getStatus, 0)
                    .gt(Objects.nonNull(cursorId), Patient::getId, cursorId)
                    .orderByAsc(Patient::getId)
                    .last("limit 3000")));
            if (CollectionUtil.isEmpty(patientList)) {
                break;
            }
            count += patientList.size();
            cursorId = patientList.get(patientList.size() - 1).getId();
            for (Patient patient : patientList) {
                patientBacklogMqMsg = PatientBacklogMqMsg.builder()
                        .ucOwnerId(patient.getUcUserId())
                        .businessId(patient.getUcUserId().toString())
                        .backlogOperation(PatientBacklogOperationEnum.CREATE_REAL_NAME_AUTHENTICATION.getValue())
                        .backlogType(PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getValue())
                        .backlogContent("根据互联网诊疗实名制要求，请您提供真实身份证明及基本信息。")
                        .build();
                this.saveBacklog(patientBacklogMqMsg);
            }
            log.info("invoke repairRealNameAuthenticationBacklog,cursorId:{},已处理{}条", cursorId, count);
        }
        log.info("end invoke repairRealNameAuthenticationBacklog");
    }



    /**
     * 保存待办
     *
     * @param patientBacklogMqMsg
     */
    @Override
    public Boolean saveBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("保存患者待办，patientBacklogMqMsg:{}", JSONObject.toJSONString(patientBacklogMqMsg));
        Integer backlogType = patientBacklogMqMsg.getBacklogType();
        String businessId = patientBacklogMqMsg.getBusinessId();
        Long ucOwnerId = patientBacklogMqMsg.getUcOwnerId();
        if (ObjectUtil.isNull(backlogType) || StrUtil.isEmpty(businessId) || ObjectUtil.isNull(ucOwnerId) || ObjectUtil.equals(0L, ucOwnerId)) {
            log.error("保存患者待办入参必填项为空，保存失败，patientBacklogMqMsg:{}", JSONObject.toJSONString(patientBacklogMqMsg));
            return Boolean.FALSE;
        }
        String handlePatientBacklogRedisKey = RedisKeyGenerator.getHandlePatientBacklog(backlogType, businessId);
        RLock lock = redissonClient.getLock(handlePatientBacklogRedisKey);
        // 标记锁是否获取成功
        boolean locked = false;
        try {
            // 尝试获取锁：等待10秒，锁持有60秒后自动失效
            locked = lock.tryLock(10, 60, TimeUnit.SECONDS);
            if (!locked) {
                // 没有获取锁
                log.warn("正在保存患者待办中，不处理重复请求，handlePatientBacklogRedisKey:{}", handlePatientBacklogRedisKey);
                return Boolean.FALSE;
            }
            log.info("获取锁成功，处理患者待办, key:{}", handlePatientBacklogRedisKey);
            // 拿到锁，保存待办
            // 前置校验（患者待办是否存在 or 特殊逻辑）
            Boolean validation = preValidationPatientBacklog(backlogType, businessId, ucOwnerId);
            if (!validation) {
                // 未通过校验
                return Boolean.FALSE;
            }

            // 得到就诊人ID
            log.info("根据业务ID获取就诊人ID, backlogType:{}, businessId:{}, ucOwnerId:{}", backlogType, businessId, ucOwnerId);
            Long patientProfileId = getPatientProfileIdByBusinessId(backlogType, businessId, ucOwnerId);
            log.info("得到就诊人ID, patientProfileId:{}", patientProfileId);
            if (ObjectUtil.equals(patientProfileId, 0L)) {
                // 获取就诊人信息
                List<PatientProfileCommonVO> commons = patientProfileHandler.listPatientProfileCommonBatch(ucOwnerId, null);
                PatientProfileCommonVO commonVO = patientProfileHandler.getPatientProfileCommonVO(ucOwnerId, patientProfileId, commons);
                patientProfileId = ObjectUtil.isNotNull(commonVO) ? commonVO.getPatientProfileId() : 0L;
            }
            BackLogEntity backLogEntity = BackLogEntity.builder()
                    .ucOwnerId(ucOwnerId)
                    .businessType(backlogType)
                    .businessId(businessId)
                    .patientProfileId(patientProfileId)
                    .backlogStatus(Optional.ofNullable(patientBacklogMqMsg.getBacklogStatus()).orElse(PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue()))
                    .backlogTitle(StrUtil.isNotBlank(patientBacklogMqMsg.getBacklogTitle()) ? patientBacklogMqMsg.getBacklogTitle() : PatientBacklogBusinessTypeEnum.getBacklogBusinessTypeByValue(backlogType).getDesc())
                    .backlogContent(patientBacklogMqMsg.getBacklogContent())
                    .remark(patientBacklogMqMsg.getRemark())
                    .createdBy(patientBacklogMqMsg.getOperateUcId())
                    .changedBy(patientBacklogMqMsg.getOperateUcId())
                    .build();
            return this.save(backLogEntity);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 正确重置中断状态
            log.warn("保存待办被中断, key:{}", handlePatientBacklogRedisKey, e);
            return Boolean.FALSE;
        } catch (Exception e) {
            log.error("保存患者待办异常, key:{}", handlePatientBacklogRedisKey, e);
            throw new BusinessException("系统繁忙，请稍后重试");
        } finally {
            // 仅释放当前线程成功获取的锁
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放锁, key:{}", handlePatientBacklogRedisKey);
            }
        }
    }

    private Long getPatientProfileIdByBusinessId(Integer backlogType, String businessId, Long ucPatientId) {
        // 1、2
        if (backlogType.equals(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue()) || backlogType.equals(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue())) {
            return patientProfileMapper.getPatientProfileIdByParentSn(businessId);
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue()) || backlogType.equals(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue())) {
            return patientProfileMapper.getPatientProfileIdByInformationId(businessId);
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue())) {
            return patientProfileService
                    .getBusinessPatientProfileInfo(new PatientProfileBusinessDTO().setUcPatientId(ucPatientId).setUcDoctorId(Long.valueOf(businessId))).getPatientProfileId();
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue()) || backlogType.equals(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue())) {
            return patientProfileMapper.getPatientProfileIdByFollowUpPlanCardId(businessId);
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue())) {
            return patientProfileMapper.getPatientProfileIdByRecordId(businessId);
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getValue())) {
            return 0L;
        } else if (backlogType.equals(PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getValue())) {
            return patientProfileMapper.getPatientProfileIdByConsultId(businessId);
        }
        return 0L;
    }




    /**
     * 生成待办的特殊校验
     */
    private Boolean preValidationPatientBacklog(Integer backlogType, String businessId, Long ucOwnerId) {
        // 特殊校验逻辑
        if (ObjectUtil.equals(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(), backlogType)) {
            // 【疗效跟踪】待办生成新的之后，旧的需要进行失效
            // 唯一的待处理【疗效跟踪】待办
            BackLogEntity existOldBackLog = this.baseMapper.selectOne(new LambdaQueryWrapper<BackLogEntity>()
                    .eq(BackLogEntity::getBusinessType, backlogType)
                    .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                    .eq(BackLogEntity::getUcOwnerId, ucOwnerId)
                    .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .last("limit 1"));
            if (ObjectUtil.isNotNull(existOldBackLog)) {
                // 进行失效
                Boolean expireBacklog = expireBacklog(PatientBacklogMqMsg.builder()
                        .backlogType(backlogType)
                        .businessId(existOldBackLog.getBusinessId())
                        .build());
                if (!expireBacklog) {
                    log.warn("上一次的【疗效跟踪】待办未失效成功，existOldBackLog:{}", existOldBackLog);
                    return Boolean.FALSE;
                }
            }
        } else if (ObjectUtil.equals(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue(), backlogType)) {
            // 【疗效反馈】，如果同一个用药计划下，还有待处理的【疗效跟踪】待办，需要进行失效
            // 基本校验本身是否已经插入
            BackLogEntity existOldBackLog = this.baseMapper.selectOne(new LambdaQueryWrapper<BackLogEntity>()
                    .eq(BackLogEntity::getBusinessType, backlogType)
                    .eq(BackLogEntity::getBusinessId, businessId)
                    .eq(BackLogEntity::getUcOwnerId, ucOwnerId)
                    .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .last("limit 1"));
            if (ObjectUtil.isNotNull(existOldBackLog)) {
                // 说明已经存在
                log.warn("该【疗效反馈】待办已存在，无需处理，existOldBackLog:{}", existOldBackLog);
                return Boolean.FALSE;
            }
            // 查询疗效卡片记录
            List<FollowUpPlanCardDetailVO> followupPlanCardByIdList = followFeignClientPlus.getFollowupPlanCardByIdList(Collections.singletonList(Long.valueOf(businessId)));
            if (CollectionUtil.isEmpty(followupPlanCardByIdList)) {
                // 无记录，不失效
                return Boolean.TRUE;
            }
            // 筛选疗效跟踪
            FollowUpPlanCardDetailVO followUpPlanCardDetailVO = followupPlanCardByIdList.get(0);
            List<FollowUpPlanCardDetailVO> followUpPlanCardDetailVOList = followFeignClientPlus.getFollowupPlanCardListByMedicationScheduleId(followUpPlanCardDetailVO.getMedicationScheduleId());
            if (CollectionUtil.isEmpty(followUpPlanCardDetailVOList)) {
                // 无疗效跟踪，不失效
                return Boolean.TRUE;
            }
            // 查询出最后一次疗效跟踪，判断有没有待办，有的话，需要话，需要进行失效
            Long cardId = followUpPlanCardDetailVOList.stream()
                    .filter(f -> ObjectUtil.equals(FlowCardTypeEnum.EFFICACY_TRACKING.getValue(), f.getCardType()))
                    .sorted(Comparator.comparing(FollowUpPlanCardDetailVO::getId).reversed())
                    .map(FollowUpPlanCardDetailVO::getId)
                    .findFirst()
                    .orElse(null);
            if (ObjectUtil.isNotNull(cardId)) {
                BackLogEntity existBackLog = this.baseMapper.selectOne(new LambdaQueryWrapper<BackLogEntity>()
                        .eq(BackLogEntity::getBusinessType, PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue())
                        .eq(BackLogEntity::getBusinessId, cardId)
                        .eq(BackLogEntity::getUcOwnerId, ucOwnerId)
                        .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                        .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue()));
                // 最后一次【疗效跟踪】记录还存在，进行失效对应的待办记录
                if (ObjectUtil.isNotNull(existBackLog)) {
                    Boolean expireBacklog = expireBacklog(PatientBacklogMqMsg.builder()
                            .backlogType(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue())
                            .businessId(String.valueOf(cardId))
                            .build());
                    if (!expireBacklog) {
                        log.warn("最后一次的【疗效跟踪】待办未失效成功，cardId:{}", cardId);
                        return Boolean.FALSE;
                    }
                }
            }
        } else if (ObjectUtil.equals(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(), backlogType)) {
            // 【补充诊疗记录】待处理的待办只会有一条
            BackLogEntity existBackLog = this.baseMapper.selectOne(new LambdaQueryWrapper<BackLogEntity>()
                    .eq(BackLogEntity::getBusinessType, backlogType)
                    .eq(BackLogEntity::getBusinessId, businessId)
                    .eq(BackLogEntity::getUcOwnerId, ucOwnerId)
                    .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                    .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue()));
            if (ObjectUtil.isNotNull(existBackLog)) {
                log.warn("该患者仍有待处理的【补充诊疗记录】待办，existBackLog:{}", JSON.toJSONString(existBackLog));
                return Boolean.FALSE;
            }
        } else {
            // 通用校验逻辑
            // 校验待办是否已经生成存在（不管状态是啥，只要businessId匹配上，说明就已经生成过了）
            BackLogEntity existBackLog = this.baseMapper.selectOne(new LambdaQueryWrapper<BackLogEntity>()
                    .eq(BackLogEntity::getBusinessType, backlogType)
                    .eq(BackLogEntity::getBusinessId, businessId)
                    .eq(BackLogEntity::getUcOwnerId, ucOwnerId)
                    .eq(BackLogEntity::getDelFlag, DelFlagEnum.NO.getValue()));
            if (ObjectUtil.isNotNull(existBackLog)) {
                log.warn("患者待办已存在,无需重复创建,backLog:{}", JSON.toJSONString(existBackLog));
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 完成待办
     *
     * @param patientBacklogMqMsg
     */
    @Override
    public Boolean completeBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        LambdaUpdateWrapper<BackLogEntity> updateWrapper = new LambdaUpdateWrapper<BackLogEntity>()
                .eq(BackLogEntity::getBusinessType, patientBacklogMqMsg.getBacklogType())
                .eq(Objects.nonNull(patientBacklogMqMsg.getBacklogId()), BackLogEntity::getId, patientBacklogMqMsg.getBacklogId())
                .eq(StrUtil.isNotBlank(patientBacklogMqMsg.getBusinessId()), BackLogEntity::getBusinessId, patientBacklogMqMsg.getBusinessId())
                .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                .set(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_DONE.getValue())
                .set(BackLogEntity::getCompleteTime, LocalDateTime.now())
                .set(BackLogEntity::getChangedAt, LocalDateTime.now())
                .set(Objects.nonNull(patientBacklogMqMsg.getOperateUcId()), BackLogEntity::getChangedBy, patientBacklogMqMsg.getOperateUcId())
                .set(StrUtil.isNotEmpty(patientBacklogMqMsg.getRemark()), BackLogEntity::getRemark, patientBacklogMqMsg.getRemark());
        return this.update(updateWrapper);
    }

    /**
     * 失效待办
     *
     * @param patientBacklogMqMsg
     */
    @Override
    public Boolean expireBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        LambdaUpdateWrapper<BackLogEntity> updateWrapper = new LambdaUpdateWrapper<BackLogEntity>()
                .eq(BackLogEntity::getBusinessType, patientBacklogMqMsg.getBacklogType())
                .eq(Objects.nonNull(patientBacklogMqMsg.getBacklogId()), BackLogEntity::getId, patientBacklogMqMsg.getBacklogId())
                .eq(StrUtil.isNotBlank(patientBacklogMqMsg.getBusinessId()), BackLogEntity::getBusinessId, patientBacklogMqMsg.getBusinessId())
                .eq(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                .set(BackLogEntity::getBacklogStatus, PatientBackLogStatusEnum.BACKLOG_STATUS_EXPIRE.getValue())
                .set(BackLogEntity::getExpiredTime, LocalDateTime.now())
                .set(BackLogEntity::getChangedAt, LocalDateTime.now())
                .set(Objects.nonNull(patientBacklogMqMsg.getOperateUcId()), BackLogEntity::getChangedBy, patientBacklogMqMsg.getOperateUcId());
        return this.update(updateWrapper);
    }

    @Override
    public List<PatientBacklogVO> queryPatientBacklogList(QueryPatientBacklogReq queryPatientBacklogReq) {
        if (ObjectUtil.isNull(queryPatientBacklogReq)) {
            return Lists.newArrayList();
        }
        return this.baseMapper.queryBacklogList(queryPatientBacklogReq);
    }
}
