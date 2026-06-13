package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.model.vo.ExectionLonInfoVO;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.config.CommonValueProperties;
import com.drstrong.health.user.dao.PatientFollowupPhaseMapper;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.PatientFollowConditionRequest;
import com.drstrong.health.user.dto.request.PatientFollowupPhaseRequest;
import com.drstrong.health.user.dto.request.PatientPhaseQueryRequest;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectManageEntity;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.entity.PatientFollowupPhase;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.remote.CustomFormFillRemotePlus;
import com.drstrong.health.user.remote.CustomFormRemoteApiPlus;
import com.drstrong.health.user.remote.EventActionProcessPlus;
import com.drstrong.health.user.remote.RecomFeignPlus;
import com.drstrong.health.user.service.activity.*;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.vo.PatientFollowupPhaseVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgGroupSimpleVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import com.drstrong.health.user.vo.contract.UserItemActionProcessEventContent;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 心身临观-患者随访阶段(PatientFollowupPhase)表服务实现类
 *
 * @author wuheng
 * @since 2025-03-13 15:43:26
 */
@Slf4j
@Service("patientFollowupPhaseService")
public class PatientFollowupPhaseServiceImpl extends ServiceImpl<PatientFollowupPhaseMapper, PatientFollowupPhase> implements IPatientFollowupPhaseService {
    @Resource
    private PatientFollowupPhaseMapper patientFollowupPhaseDao;

    @Resource
    private IActivityProjectOrgGroupService activityProjectOrgGroupService;

    @Resource
    private IPatientService patientService;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private EventActionProcessPlus eventActionProcessPlus;

    @Resource
    private IActivityProjectPatientGroupService activityProjectPatientGroupService;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private CommonValueProperties commonValueProperties;

    @Value("${custom.form.fill.detail.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readPretty&resultId=%s}")
    private String scaleResultUrl;

    @Value("${custom.form.fill.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&resultId=%s}")
    private String scaleWriteUrl;

    @Value("${scale.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s}")
    private String scalUrl;

    @Value(value = "${working.woman.project.default.groupId:10}")
    private Long workingWomanProjectDefaultGroupId;

    @Value(value = "${user.pre.send.follow.up.phase:7}")
    private Long preSendCheckDay;

    @Value(value = "${two.week.cycle.subcriber:e1dc718b-c99a-7452-842a-a82a3d70b5f3}")
    private String twoWeekCycleSubscriber;

    @Value(value = "${four.week.cycle.subcriber:9f8ff070-708d-3dcb-b78c-f99c59fac45c}")
    private String fourWeekCycleSubscriber;

    @Value(value = "${protocol.syndrome.redis.key.time:60}")
    private Integer protocolSyndromeRedisKeyTime;

    @Resource
    private RedissonClient redissonClient;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Value("#{${follow.phase.name.map:{1:\"基线\",3:\"2个月\"}}}")
    private Map<Integer, String> phaseNameMap;
    @Value("#{'${user.personal.information:35}'.split(',')}")
    private List<String> protocolSyndromeSpecialList;

    private Long getUser() {
        Long userId = 0L;
        try {
            userId = UserUtil.getUserId();
        } catch (Exception e) {
        }
        return userId;
    }

    @Override
    public Long savePatientFollowupPhase(PatientFollowupPhaseDTO followupPhaseDTO) {
        PatientFollowupPhase patientFollowupPhase = new PatientFollowupPhase();
        BeanUtils.copyProperties(followupPhaseDTO, patientFollowupPhase);
        patientFollowupPhase.setFollowPhase(followupPhaseDTO.getPhase());
        this.save(patientFollowupPhase);
        return patientFollowupPhase.getId();
    }

    @Override
    public List<PatientFollowupPhaseVO> queryPatientFollowupPhase(PatientFollowupQueryDTO patientFollowupQueryDTO) {
        if (Objects.isNull(patientFollowupQueryDTO.getPatientId())
                || Objects.isNull(patientFollowupQueryDTO.getDoctorId())
                || Objects.isNull(patientFollowupQueryDTO.getPhase())) {
            return Lists.newArrayList();
        }
        Integer fillInType = patientFollowupQueryDTO.getFillInType() != null
                ? patientFollowupQueryDTO.getFillInType()
                : AccountTypeEnum.PATIENT.getValue();

        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getPatientId, patientFollowupQueryDTO.getPatientId())
                .eq(PatientFollowupPhase::getDoctorId, patientFollowupQueryDTO.getDoctorId())
                .eq(PatientFollowupPhase::getFollowPhase, patientFollowupQueryDTO.getPhase())
                .eq(StringUtils.isNotEmpty(patientFollowupQueryDTO.getProjectCode()), PatientFollowupPhase::getProjectCode, patientFollowupQueryDTO.getProjectCode())
                .eq(PatientFollowupPhase::getFillInType, fillInType)
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue());
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        return BeanUtil.copyToList(list, PatientFollowupPhaseVO.class);
    }

    @Override
    public PatientFollowDetailDTO queryPatienPhaseDetail(Long observationGroupId, Long patientId, Long doctorId) {
        if (Objects.isNull(observationGroupId) || Objects.isNull(patientId) || Objects.isNull(doctorId)) {
            return null;
        }
        // 获取临观组信息
        ActivityProjectOrgGroupSimpleVO activityProjectOrgGroupSimpleVO = activityProjectOrgGroupService.getGroupById(observationGroupId);
        AssertUtils.notNull(activityProjectOrgGroupSimpleVO, "临观组不存在");
        // 获取项目信息
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.queryActivityManageInfoByProjectId(activityProjectOrgGroupSimpleVO.getProjectId());
        AssertUtils.notNull(activityManageInfoResponse, "项目信息不存在");
        PatientFollowDetailDTO patientFollowDetailDTO = new PatientFollowDetailDTO();
        patientFollowDetailDTO.setProjectCode(activityManageInfoResponse.getProjectCode());
        patientFollowDetailDTO.setObservationGroupName(activityProjectOrgGroupSimpleVO.getGroupName());
        patientFollowDetailDTO.setShowPhotoButton(Boolean.TRUE);
        patientFollowDetailDTO.setShowDoctorScale(Boolean.FALSE);

        // 获取临观阶段明细
        if (observationGroupId.equals(workingWomanProjectDefaultGroupId)) {
            //职业女性项目随访详情
            return getDefaultPatientFollowDetail(activityProjectOrgGroupSimpleVO, activityProjectOrgGroupSimpleVO.getProjectId(), patientId, doctorId, patientFollowDetailDTO);
        }
        if(activityProjectOrgGroupSimpleVO.getProjectId().equals(ActivityEnum.CLIMACTERIC.getId())) {
            //更年期项目随访详情
            return getPatientClimactericDetail(patientId, doctorId, patientFollowDetailDTO, activityProjectOrgGroupSimpleVO.getProjectId());
        }
        return getPatientFollowDetail(observationGroupId, patientId, doctorId, patientFollowDetailDTO, activityProjectOrgGroupSimpleVO.getProjectId());
    }

    private PatientFollowDetailDTO getDefaultPatientFollowDetail(ActivityProjectOrgGroupSimpleVO activityProjectOrgGroupSimpleVO, Long projectId, Long patientId, Long doctorId, PatientFollowDetailDTO patientFollowDetailDTO) {
        PatientVO patientVO = patientService.selectPatientInfoById(patientId);
        patientFollowDetailDTO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
        patientFollowDetailDTO.setPatientId(patientVO.getId());
        patientFollowDetailDTO.setUcPatientId(patientVO.getUcUserId());
        DoctorVO doctorVO = doctorService.queryDoctorByIdOrUcUserId(doctorId, null);
        patientFollowDetailDTO.setDoctorId(doctorVO.getId());
        patientFollowDetailDTO.setUcDoctorId(doctorVO.getUcUserId());
        List<ActivityProjectPatientEntity> projectPatientEntities = activityProjectPatientService.list(new LambdaQueryWrapper<ActivityProjectPatientEntity>()
                .eq(ActivityProjectPatientEntity::getProjectId, projectId)
                .eq(ActivityProjectPatientEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.PATIENT.getValue())
                .eq(ActivityProjectPatientEntity::getUcUserId, patientVO.getUcUserId()));
        if (CollectionUtil.isEmpty(projectPatientEntities)) {
            return patientFollowDetailDTO;
        }
        ActivityProjectScaleRecordEntity scaleRecordEntity = activityProjectRecordService.getOne(new LambdaQueryWrapper<ActivityProjectScaleRecordEntity>().eq(ActivityProjectScaleRecordEntity::getProjectId, activityProjectOrgGroupSimpleVO.getProjectId())
                .eq(ActivityProjectScaleRecordEntity::getPatientId, patientId)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectScaleRecordEntity::getId)
                .last("limit 1"));
        ActivityProjectPatientEntity activityProjectPatient = projectPatientEntities.iterator().next();
        if (Objects.isNull(scaleRecordEntity)) {
            ActivityProjectManageEntity activityProjectManageEntity = activityProjectManageService.getById(projectId);
            if (Objects.isNull(activityProjectManageEntity) || CollectionUtil.isEmpty(activityProjectManageEntity.getScaleIds())) {
                return patientFollowDetailDTO;
            }
            scaleRecordEntity = new ActivityProjectScaleRecordEntity();
            scaleRecordEntity.setScaleId(activityProjectManageEntity.getScaleIds().get(0));
            scaleRecordEntity.setScaleStatus(0);
        }
        // 批量获取量表信息
        Map<Long, String> formName = getFormName(Lists.newArrayList(scaleRecordEntity.getScaleId()));
        PatientFollowPhaseDetailDTO patientFollowPhaseDetailDTO = new PatientFollowPhaseDetailDTO();
        patientFollowPhaseDetailDTO.setPhaseBeginTime(activityProjectPatient.getCreatedAt());
        patientFollowPhaseDetailDTO.setPhaseCompleteTime(scaleRecordEntity.getScaleStatus() == 1 ? scaleRecordEntity.getWritingAt() : null);
        patientFollowPhaseDetailDTO.setPhaseStatus(scaleRecordEntity.getScaleStatus() + 1);
        patientFollowPhaseDetailDTO.setScaleId(scaleRecordEntity.getScaleId());
        patientFollowPhaseDetailDTO.setScaleRecordId(scaleRecordEntity.getId());
        patientFollowPhaseDetailDTO.setPatientId(patientVO.getId());
        patientFollowPhaseDetailDTO.setUcPatientId(patientVO.getUcUserId());
        patientFollowPhaseDetailDTO.setDoctorId(doctorVO.getId());
        patientFollowPhaseDetailDTO.setUcDoctorId(doctorVO.getUcUserId());
        //组装名称、url
        patientFollowPhaseDetailDTO.setScaleName(formName.get(scaleRecordEntity.getScaleId()));
        if (PhaseStatusEnum.COMPLETED.getValue().equals(patientFollowPhaseDetailDTO.getPhaseStatus())) {
            patientFollowPhaseDetailDTO.setScaleNameUrl(String.format(scalUrl, scaleRecordEntity.getScaleId()) + "&resultId=" + scaleRecordEntity.getScaleResultId() + "&mode=readPretty");
        } else if (PhaseStatusEnum.HAS_SEND.getValue().equals(patientFollowPhaseDetailDTO.getPhaseStatus())) {
            patientFollowPhaseDetailDTO.setScaleNameUrl(String.format(scalUrl, scaleRecordEntity.getScaleId()) + "&mode=readOnly");
        } else {
            patientFollowPhaseDetailDTO.setScaleNameUrl(CharSequenceUtil.EMPTY);
        }
        patientFollowPhaseDetailDTO.setPhase(1);
        patientFollowDetailDTO.setPatientFollowPhaseDetailDTOS(Lists.newArrayList(patientFollowPhaseDetailDTO));
        patientFollowDetailDTO.setShowPhotoButton(Boolean.FALSE);
        patientFollowDetailDTO.setObservationGroupName(CharSequenceUtil.EMPTY);
        return patientFollowDetailDTO;
    }

    private PatientFollowDetailDTO getPatientFollowDetail(Long observationGroupId, Long patientId, Long doctorId, PatientFollowDetailDTO patientFollowDetailDTO, Long projectId) {
        List<PatientFollowupPhase> followupPhaseList = getPatientFollowupPhaseList(null, patientId, doctorId, projectId);
        if (CollUtil.isEmpty(followupPhaseList)) {
            return patientFollowDetailDTO;
        }
        // 根据阶段升序
        followupPhaseList.sort(Comparator.comparing(PatientFollowupPhase::getFollowPhase));
        // 线下补充诊疗取用药开始时间，结束时间，  线上开始时间取入组事件 结束时间取入组事件+用药周期+2
        PatientFollowupPhase patientFollowupPhase = followupPhaseList.get(0);
        Long ucPatientId = patientFollowupPhase.getUcPatientId();
        Long ucDoctorId = patientFollowupPhase.getUcDoctorId();
        // 获取入组时商品
        ActivityProjectPatientGroupDetailVO joinPatientGroupValue = activityProjectPatientGroupService.getJoinPatientGroupValue(patientFollowupPhase.getObservationGroupId(), ucDoctorId, ucPatientId);
        // 设置随访时间
        settingPhaseDate(patientFollowDetailDTO, patientFollowupPhase, ucPatientId, ucDoctorId, joinPatientGroupValue, projectId);
        List<Long> scaleIdList = followupPhaseList.stream().map(PatientFollowupPhase::getScaleId).collect(Collectors.toList());
        // 批量获取量表信息
        Map<Long, String> formName = getFormName(scaleIdList);
        // 批量获取量表记录信息
        List<ActivityProjectScaleRecordEntity> list = getScaleRecorMap(followupPhaseList);
        Map<Long, Long> scaleRecordMap = list.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, ActivityProjectScaleRecordEntity::getScaleResultId, (a,b) -> a));
        Map<Long, ActivityProjectScaleRecordEntity> recordMap = list.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, Function.identity(), (a, b) -> a));
        // 组装量表名称，url
        patientFollowDetailDTO.setPatientFollowPhaseDetailDTOS(buildScaleNameAndUrl(followupPhaseList, formName, scaleRecordMap, recordMap));
        // 设置患者名称
        PatientVO patientVO = patientService.selectPatientInfoById(patientId);
        patientFollowDetailDTO.setPatientName(patientVO.getName());
        patientFollowDetailDTO.setPatientId(patientVO.getId());
        patientFollowDetailDTO.setUcPatientId(patientVO.getUcUserId());
        DoctorVO doctorVO = doctorService.queryDoctorByIdOrUcUserId(doctorId, null);
        patientFollowDetailDTO.setDoctorId(doctorVO.getId());
        patientFollowDetailDTO.setUcDoctorId(doctorVO.getUcUserId());
        return patientFollowDetailDTO;
    }
    private void setPatientAndDoctorInfo(PatientFollowDetailDTO dto, Long patientId, Long doctorId) {
        // 设置患者信息
        PatientVO patientVO = patientService.selectPatientInfoById(patientId);
        dto.setPatientName(patientVO.getName());
        dto.setPatientId(patientVO.getId());
        dto.setUcPatientId(patientVO.getUcUserId());

        // 设置医生信息
        DoctorVO doctorVO = doctorService.queryDoctorByIdOrUcUserId(doctorId, null);
        dto.setDoctorId(doctorVO.getId());
        dto.setUcDoctorId(doctorVO.getUcUserId());
    }

    private PatientFollowDetailDTO getPatientClimactericDetail( Long patientId, Long doctorId, PatientFollowDetailDTO patientFollowDetailDTO, Long projectId) {
        patientFollowDetailDTO.setShowDoctorScale(Boolean.TRUE);
        List<PatientFollowupPhase> patientPhaseList = getPatientClimactericList(null, patientId, doctorId, projectId);
        List<PatientFollowupPhase> doctorPhaseList = getDoctorClimactericList(null, patientId, doctorId, projectId);
        if (CollUtil.isEmpty(patientPhaseList)) {
            return patientFollowDetailDTO;
        }
        // 设置患者名称
        setPatientAndDoctorInfo(patientFollowDetailDTO, patientId, doctorId);
        // 根据阶段升序
        patientPhaseList.sort(Comparator.comparing(PatientFollowupPhase::getFollowPhase));
        doctorPhaseList.sort(Comparator.comparing(PatientFollowupPhase::getFollowPhase));
        // 线下补充诊疗取用药开始时间，结束时间，  线上开始时间取入组事件 结束时间取入组事件+用药周期+2
        PatientFollowupPhase patientFollowupPhase = patientPhaseList.get(0);
        Long ucPatientId = patientFollowupPhase.getUcPatientId();
        Long ucDoctorId = patientFollowupPhase.getUcDoctorId();
        // 获取入组时商品
        ActivityProjectPatientGroupDetailVO joinPatientGroupValue = activityProjectPatientGroupService.getJoinPatientGroupValue(patientFollowupPhase.getObservationGroupId(), ucDoctorId, ucPatientId);
        // 设置随访时间
        settingPhaseDate(patientFollowDetailDTO, patientFollowupPhase, ucPatientId, ucDoctorId, joinPatientGroupValue, projectId);

        List<Long> patientScaleIdList = patientPhaseList.stream().map(PatientFollowupPhase::getScaleId).collect(Collectors.toList());
        List<Long> doctorScaleIdList = doctorPhaseList.stream().map(PatientFollowupPhase::getScaleId).collect(Collectors.toList());
        // 批量获取量表信息
        Map<Long, String> patientFormName = getFormName(patientScaleIdList);
        Map<Long, String> doctorFormName = getFormName(doctorScaleIdList);
        // 批量获取量表记录信息
        List<ActivityProjectScaleRecordEntity> patientList = getScaleRecorMap(patientPhaseList);
        List<ActivityProjectScaleRecordEntity> doctorList = getScaleRecorMap(doctorPhaseList);

        Map<Long, Long> patientScaleRecordMap = patientList.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, ActivityProjectScaleRecordEntity::getScaleResultId, (a,b) -> a));
        Map<Long, Long> doctorScaleRecordMap = doctorList.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, ActivityProjectScaleRecordEntity::getScaleResultId, (a,b) -> a));

        Map<Long, ActivityProjectScaleRecordEntity> patientRecordMap = patientList.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, Function.identity(), (a, b) -> a));
        Map<Long, ActivityProjectScaleRecordEntity> doctorRecordMap = doctorList.stream().collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, Function.identity(), (a, b) -> a));
        // 组装量表名称，url
        patientFollowDetailDTO.setPatientFollowPhaseDetailDTOS(buildScaleNameAndUrl(patientPhaseList, patientFormName, patientScaleRecordMap, patientRecordMap));
        patientFollowDetailDTO.setDoctorFollowPhaseDetailDTOS(doctorBuildScaleNameAndUrl(doctorPhaseList, doctorFormName, doctorScaleRecordMap, doctorRecordMap));
        return patientFollowDetailDTO;
    }

    private void settingPhaseDate(PatientFollowDetailDTO patientFollowDetailDTO, PatientFollowupPhase patientFollowupPhase, Long ucPatientId, Long ucDoctorId, ActivityProjectPatientGroupDetailVO joinPatientGroupValue, Long projectId) {
        if (Objects.nonNull(joinPatientGroupValue) && CollectionUtil.isNotEmpty(joinPatientGroupValue.getMatchedItemList())) {
            List<UserItemActionProcessEventContent> matchedItemList = joinPatientGroupValue.getMatchedItemList();
            List<String> skuCodeList = matchedItemList.stream().map(UserItemActionProcessEventContent::getSkuCode).collect(Collectors.toList());
            List<String> skuNameList = matchedItemList.stream().map(UserItemActionProcessEventContent::getItemName).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuCodeList) || CollectionUtil.isNotEmpty(skuNameList)) {
                Integer prescriptionOnline = null;
                if (CollectionUtil.isNotEmpty(skuCodeList) && Objects.nonNull(skuCodeList.get(0))) {
                    prescriptionOnline = PrecriptionOnlineTypeEnum.ONLINE.getValue();
                } else {
                    prescriptionOnline = PrecriptionOnlineTypeEnum.OFFLINE.getValue();
                }
                // 根据商品+线上线下查类型
                List<String> skuCodeOrNames = getJoinGroupSkuInfo(joinPatientGroupValue, prescriptionOnline);
                if (CollectionUtil.isEmpty(skuCodeOrNames)) {
                    return ;
                }
                // 商品对应类型  key 线上skuCode 线下 skuName value type
                HashMap<String, String> skuTypeMap = getSkuTypeMap(prescriptionOnline);
                if (CollectionUtil.isEmpty(skuTypeMap)) {
                    return ;
                }
                // 类型及sku信息
                HashMap<String, List<String>> typSkuMap = getTypSkuMap(prescriptionOnline);
                // 获取商品对应类型下所有sku
                Set<String> skuCodeNameSet = getAllSkuInfoByType(skuCodeOrNames, skuTypeMap, typSkuMap);
                if (CollectionUtil.isEmpty(skuCodeNameSet)) {
                    return ;
                }
                DoctorJoinProjectInfoDTO doctorJoinProjectInfoDto = getDoctorJoinTime(ucDoctorId, projectId);
                if (Objects.isNull(doctorJoinProjectInfoDto) || Objects.isNull(doctorJoinProjectInfoDto.getJoinTime()) || Objects.isNull(doctorJoinProjectInfoDto.getProjectEndTime())) {
                    return ;
                }
                // 查询用药周期
                List<MedicationCycleInfoDTO> medicationCycleInfoDTOS = getMedicationCycleInfoDTOS(ucDoctorId, ucPatientId, prescriptionOnline, new ArrayList<>(skuCodeNameSet), doctorJoinProjectInfoDto, MedicationCycleStatusEnum.EFFECTIVE.getCode());
                if (CollectionUtil.isEmpty(medicationCycleInfoDTOS)) {
                    // 未签收时按已购买处方的时间处理
                    settingNoSignPhaseTime(patientFollowDetailDTO, patientFollowupPhase, ucPatientId, ucDoctorId, prescriptionOnline, skuCodeNameSet, doctorJoinProjectInfoDto);
                    return ;
                }
                // 用药周期转map  key code或name
                Map<String, List<MedicationCycleInfoDTO>> medicaitonPlanMap = getMedicaitonPlanMap(medicationCycleInfoDTOS, prescriptionOnline);
                // 组装类型和结果值
                Map<String, List<MedicationCycleInfoDTO>> resultMap = getResultMap(skuTypeMap, medicaitonPlanMap);
                // 每个类型最大的用药周期，且间隔小于7
                List<BigDecimal> resultCycleList = getAllCycleDay(resultMap);
                if (resultCycleList == null) {
                    return;
                }
                Optional<BigDecimal> max = resultCycleList.stream()
                        .filter(Objects::nonNull) // 过滤掉null元素（可选）
                        .max(BigDecimal::compareTo);
                BigDecimal cycleDay = BigDecimal.ZERO;
                if (max.isPresent()) {
                    cycleDay = max.get();
                }
                //设置随访时间
                settingFollowPhaseTime(patientFollowDetailDTO, patientFollowupPhase, prescriptionOnline, medicationCycleInfoDTOS, cycleDay);
            }
        }
    }

    private void settingNoSignPhaseTime(PatientFollowDetailDTO patientFollowDetailDTO, PatientFollowupPhase patientFollowupPhase, Long ucPatientId, Long ucDoctorId, Integer prescriptionOnline, Set<String> skuCodeNameSet, DoctorJoinProjectInfoDTO doctorJoinProjectInfoDto) {
        List<MedicationCycleInfoDTO> medicationCycleInfoList = getMedicationCycleNoSignInfoDTOS(ucDoctorId, ucPatientId, prescriptionOnline, new ArrayList<>(skuCodeNameSet), doctorJoinProjectInfoDto, MedicationCycleStatusEnum.NOT_EFFECTIVE.getCode());
        if (CollectionUtil.isEmpty(medicationCycleInfoList)) {
            return;
        }
        // 获取处方
        List<String> serialNumberList = medicationCycleInfoList.stream().map(MedicationCycleInfoDTO::getSerialNumber).collect(Collectors.toList());
        List<MedicationRecommendDTO> recommendBySerialNumbers = recomFeignPlus.getRecommendBySerialNumbers(serialNumberList);
        if (CollectionUtil.isEmpty(recommendBySerialNumbers)) {
            return;
        }
        //过滤已购买的处方
        List<MedicationRecommendDTO> recommendBySerialNumberList = recommendBySerialNumbers.stream().filter(medicationRecommendDTO -> medicationRecommendDTO.getStatus() == 1).collect(Collectors.toList());
        List<String> serialNumbers = recommendBySerialNumberList.stream().map(MedicationRecommendDTO::getSerialNumber).collect(Collectors.toList());
        medicationCycleInfoList.removeIf(medicationCycleInfoDTO -> !serialNumbers.contains(medicationCycleInfoDTO.getSerialNumber()));
        List<BigDecimal> cycleList = medicationCycleInfoList.stream().map(MedicationCycleInfoDTO::getCycleDays).collect(Collectors.toList());
        BigDecimal sum = cycleList.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        patientFollowDetailDTO.setPhaseBeginTime(patientFollowupPhase.getCreatedAt());
        patientFollowDetailDTO.setPhaseCompleteTime(getCalendar(patientFollowupPhase.getCreatedAt(), sum, new BigDecimal(commonValueProperties.getMedicationAddCycleDays())));
    }

    private DoctorJoinProjectInfoDTO getDoctorJoinTime(Long ucDoctorId, Long projectId) {
        DoctorJoinRequest doctorJoinRequest = new DoctorJoinRequest();
        doctorJoinRequest.setProjectId(projectId);
        doctorJoinRequest.setUcUserId(ucDoctorId);
        doctorJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        return activityProjectPatientService.queryDoctorJoinProjectInfo(doctorJoinRequest);
    }

    private List<BigDecimal> getAllCycleDay(Map<String, List<MedicationCycleInfoDTO>> resultMap) {
        List<BigDecimal> resultCycleList = new ArrayList<>();
        for (String key : resultMap.keySet()) {
            List<MedicationCycleInfoDTO> medicationCycleInfoDTOList = resultMap.get(key);
            if (CollectionUtil.isEmpty(medicationCycleInfoDTOList)) {
                continue;
            }
            List<MedicationCycleInfoDTO> sortMedicationList = medicationCycleInfoDTOList.stream().sorted(Comparator.comparing(MedicationCycleInfoDTO::getMedicationStartTime)).collect(Collectors.toList());
            // 用药周期
            List<BigDecimal> cycles = new ArrayList<>();
            for (int i = 0; i < sortMedicationList.size(); i++) {
                //求和大于 cycleDay
                cycles.add(sortMedicationList.get(i).getCycleDays().subtract(sortMedicationList.get(i).getPostsaleCycleDays()));
                if (i > 0) {
                    Date currentStart = sortMedicationList.get(i).getMedicationStartTime();
                    Date previousEnd = sortMedicationList.get(i - 1).getFinalMedicationEndDate();
                    Long intervalDay = getIntervalDay(currentStart, previousEnd);
                    if (intervalDay.compareTo(commonValueProperties.getMedicationIntervalDays()) > 0) {
                        return null;
                    }
                }
            }
            BigDecimal sum = cycles.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            resultCycleList.add(sum);
        }
        return resultCycleList;
    }

    public Long getIntervalDay(Date currentStart, Date previousEnd) {
        if (previousEnd != null && currentStart != null) {
            // 计算时间差（毫秒）并转换为天
            long diffMillis = currentStart.getTime() - previousEnd.getTime();
            long dayBetween = diffMillis / (1000 * 60 * 60 * 24);

            // 处理时间顺序颠倒的情况（例如：currentStart 早于 previousEnd）
            if (dayBetween < 0) {
                return 0L; // 或根据需求调整逻辑（如取绝对值）
            } else {
                return dayBetween;
            }
        }
        return 0L;
    }

    private Map<String, List<MedicationCycleInfoDTO>> getResultMap(HashMap<String, String> skuTypeMap, Map<String, List<MedicationCycleInfoDTO>> medicaitonPlanMap) {
        Map<String, List<MedicationCycleInfoDTO>> resultMap = new HashMap<>();
        for (String key : medicaitonPlanMap.keySet()) {
            String type = skuTypeMap.get(key);
            // 类型不存在
            if (StringUtils.isEmpty(type)) {
                resultMap.put(key, medicaitonPlanMap.get(key));
                continue;
            }
            // 类型存在
            List<MedicationCycleInfoDTO> medicationCycleInfoDTOList = resultMap.get(type);
            if (CollectionUtil.isNotEmpty(medicationCycleInfoDTOList)) {
                medicationCycleInfoDTOList.addAll(medicaitonPlanMap.get(key));
                resultMap.put(type, medicationCycleInfoDTOList);
            } else {
                resultMap.put(type, medicaitonPlanMap.get(key));
            }
        }
        return resultMap;
    }

    private Map<String, List<MedicationCycleInfoDTO>> getMedicaitonPlanMap(List<MedicationCycleInfoDTO> medicationCycleInfoDTOS, Integer prescriptionOnline) {
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            return medicationCycleInfoDTOS.stream().collect(Collectors.groupingBy(MedicationCycleInfoDTO::getSkuCode));
        } else {
            return medicationCycleInfoDTOS.stream().collect(Collectors.groupingBy(MedicationCycleInfoDTO::getSkuName));
        }
    }

    private List<MedicationCycleInfoDTO> getMedicationCycleInfoDTOS(Long ucDoctorId,Long ucPatientId, Integer prescriptionOnline, List<String> skuCodeNames, DoctorJoinProjectInfoDTO doctorJoinProjectInfoDto, Integer status) {
        MedicationCycleQueryDTO medicationCycleQueryDTO = getMedicationCycleQueryDTO(ucDoctorId, ucPatientId, prescriptionOnline, skuCodeNames, doctorJoinProjectInfoDto, status);
        return recomFeignPlus.queryMedicationCycleByConditon(medicationCycleQueryDTO);
    }

    private List<MedicationCycleInfoDTO> getMedicationCycleNoSignInfoDTOS(Long ucDoctorId,Long ucPatientId, Integer prescriptionOnline, List<String> skuCodeNames, DoctorJoinProjectInfoDTO doctorJoinProjectInfoDto, Integer status) {
        MedicationCycleQueryDTO medicationCycleQueryDTO = getMedicationCycleQueryDTO(ucDoctorId, ucPatientId, prescriptionOnline, skuCodeNames, doctorJoinProjectInfoDto, status);
        return recomFeignPlus.queryMedicationCycleByConditonList(medicationCycleQueryDTO);
    }

    private MedicationCycleQueryDTO getMedicationCycleQueryDTO(Long ucDoctorId, Long ucPatientId, Integer prescriptionOnline, List<String> skuCodeNames, DoctorJoinProjectInfoDTO doctorJoinProjectInfoDto, Integer status) {
        MedicationCycleQueryDTO medicationCycleQueryDTO = new MedicationCycleQueryDTO();
        medicationCycleQueryDTO.setUcDoctorId(Collections.singletonList(ucDoctorId));
        medicationCycleQueryDTO.setUcPatientId(Collections.singletonList(ucPatientId));
        medicationCycleQueryDTO.setMedicationCycleStatus(status);
        medicationCycleQueryDTO.setPrescriptionOnline(prescriptionOnline);
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            medicationCycleQueryDTO.setSkuCodes(skuCodeNames);
        } else {
            medicationCycleQueryDTO.setSkuNames(skuCodeNames);
        }
        medicationCycleQueryDTO.setJoinTime(DateUtils.getYearMonthDayDate(doctorJoinProjectInfoDto.getJoinTime()));
        medicationCycleQueryDTO.setProjectEndTime(doctorJoinProjectInfoDto.getProjectEndTime());
        return medicationCycleQueryDTO;
    }

    private Set<String> getAllSkuInfoByType(List<String> skuCodeOrNames, Map<String, String> skuType, Map<String, List<String>> tyepSkuMap) {
        Set<String> skuCodeNameSet = new HashSet<>();
        skuCodeOrNames.forEach(item -> {
            List<String> skuCodeOrNameList = tyepSkuMap.get(skuType.get(item));
            if (CollectionUtil.isNotEmpty(skuCodeOrNameList)) {
                skuCodeNameSet.addAll(skuCodeOrNameList);
            } else {
                skuCodeNameSet.add(item);
            }
        });
        return skuCodeNameSet;
    }

    private HashMap<String, List<String>> getTypSkuMap(Integer prescriptionOnline) {
        HashMap<String, List<String>> listHashMap = new HashMap<>();
        HashMap<String, String> typeSkuCodeMap = null;
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            typeSkuCodeMap = commonValueProperties.getTypeSkuCodeMap();
        } else {
            typeSkuCodeMap =  commonValueProperties.getTypeSkuNameMap();
        }
        if (CollectionUtil.isEmpty(typeSkuCodeMap)) {
            return listHashMap;
        }
        typeSkuCodeMap.forEach((key, value) -> {
            List<String> strings = JSON.parseArray(value, String.class);
            listHashMap.put(key, strings);
        });
        return listHashMap;
    }

    private HashMap<String, String> getSkuTypeMap(Integer prescriptionOnline) {
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            return commonValueProperties.getSkuCodeTypeMap();
        } else {
            return commonValueProperties.getSkuNameTypeMap();
        }
    }

    private List<String> getJoinGroupSkuInfo(ActivityProjectPatientGroupDetailVO joinPatientGroupValue, Integer prescriptionOnline) {
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            return joinPatientGroupValue.getMatchedItemList().stream().map(UserItemActionProcessEventContent::getSkuCode).collect(Collectors.toList());
        } else {
            return joinPatientGroupValue.getMatchedItemList().stream().map(UserItemActionProcessEventContent::getItemName).collect(Collectors.toList());
        }
    }

    private void settingFollowPhaseTime(PatientFollowDetailDTO patientFollowDetailDTO, PatientFollowupPhase patientFollowupPhase, Integer prescriptionOnline, List<MedicationCycleInfoDTO> medicationCycleInfoDTOList, BigDecimal cycleDay) {
        if (CollectionUtil.isNotEmpty(medicationCycleInfoDTOList)) {
            List<MedicationCycleInfoDTO> sortMedicaitionList = medicationCycleInfoDTOList.stream().sorted(Comparator.comparing(MedicationCycleInfoDTO::getMedicationStartTime)).collect(Collectors.toList());
            BigDecimal day = BigDecimal.ZERO;
            if (PrecriptionOnlineTypeEnum.isOffine(prescriptionOnline)) {
                // 线下 取补充诊疗开始时间，  结束时间为周期累加
                patientFollowDetailDTO.setPhaseBeginTime(sortMedicaitionList.get(0).getMedicationStartTime());
            } else {
                // 线上 取入组时间 + 用药天数 + 2
                patientFollowDetailDTO.setPhaseBeginTime(patientFollowupPhase.getCreatedAt());
                day = new BigDecimal(commonValueProperties.getMedicationAddCycleDays());
            }
            patientFollowDetailDTO.setPhaseCompleteTime(getCalendar(patientFollowDetailDTO.getPhaseBeginTime(), cycleDay, day));
        }
    }

    private Date getCalendar(Date date, BigDecimal cycleDay, BigDecimal day) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        // 添加天数
        calendar.add(Calendar.DAY_OF_MONTH, day.add(cycleDay).intValue()); // 例如，添加10天
        return calendar.getTime();
    }

    private MedicationCycleQueryDTO getMedicationCycleQueryDTO(Long ucPatientId, Long ucDoctorId, List<String> skuCodeList, List<String> skuNameList, Integer prescriptionOnline) {
        MedicationCycleQueryDTO medicationCycleQueryDTO = new MedicationCycleQueryDTO();
        medicationCycleQueryDTO.setUcDoctorId(Collections.singletonList(ucDoctorId));
        medicationCycleQueryDTO.setUcPatientId(Collections.singletonList(ucPatientId));
        medicationCycleQueryDTO.setMedicationCycleStatus(MedicationCycleStatusEnum.EFFECTIVE.getCode());
        medicationCycleQueryDTO.setPrescriptionOnline(prescriptionOnline);
        if (PrecriptionOnlineTypeEnum.isOnline(prescriptionOnline)) {
            medicationCycleQueryDTO.setSkuCodes(skuCodeList);
        } else {
            medicationCycleQueryDTO.setSkuNames(skuNameList);
        }
        return medicationCycleQueryDTO;
    }

    private List<PatientFollowPhaseDetailDTO> buildScaleNameAndUrl(List<PatientFollowupPhase> followupPhaseList, Map<Long, String> formName, Map<Long, Long> scaleRecorMap, Map<Long, ActivityProjectScaleRecordEntity> recordMap) {
        List<PatientFollowPhaseDetailDTO> patientFollowPhaseDetailDTOList = followupPhaseList.stream().map(followupPhase -> {
            PatientFollowPhaseDetailDTO patientFollowPhaseDetailDTO = new PatientFollowPhaseDetailDTO();
            BeanUtils.copyProperties(followupPhase, patientFollowPhaseDetailDTO);
            patientFollowPhaseDetailDTO.setPhase(followupPhase.getFollowPhase());
            //组装名称
            patientFollowPhaseDetailDTO.setScaleName(formName.get(followupPhase.getScaleId()));
            //组装url
            patientFollowPhaseDetailDTO.setScaleNameUrl(getScaleUrl(scaleRecorMap, followupPhase));
            patientFollowPhaseDetailDTO.setScaleRecordStaus(Objects.nonNull(recordMap.get(followupPhase.getScaleRecordId())) ? recordMap.get(followupPhase.getScaleRecordId()).getScaleStatus() : null);
            patientFollowPhaseDetailDTO.setScaleImages(Objects.nonNull(recordMap.get(followupPhase.getScaleRecordId())) ? recordMap.get(followupPhase.getScaleRecordId()).getScaleImages() : null);
            return patientFollowPhaseDetailDTO;
        }).collect(Collectors.toList());
        return patientFollowPhaseDetailDTOList;
    }
    private List<DoctorFollowPhaseDetailDTO> doctorBuildScaleNameAndUrl(List<PatientFollowupPhase> followupPhaseList, Map<Long, String> formName, Map<Long, Long> scaleRecorMap, Map<Long, ActivityProjectScaleRecordEntity> recordMap) {
        List<DoctorFollowPhaseDetailDTO> patientFollowPhaseDetailDTOList = followupPhaseList.stream().map(followupPhase -> {
            DoctorFollowPhaseDetailDTO doctorFollowPhaseDetailDTO = new DoctorFollowPhaseDetailDTO();
            BeanUtils.copyProperties(followupPhase, doctorFollowPhaseDetailDTO);
            Integer phase = followupPhase.getFollowPhase();
            doctorFollowPhaseDetailDTO.setPhase(phase);
            if (phase != null && phaseNameMap.containsKey(phase)) {
                doctorFollowPhaseDetailDTO.setPhaseName(phaseNameMap.get(phase));
            }
            //组装名称
            doctorFollowPhaseDetailDTO.setScaleName(formName.get(followupPhase.getScaleId()));
            //组装url
            doctorFollowPhaseDetailDTO.setScaleNameUrl(getScaleUrl(scaleRecorMap, followupPhase));
            doctorFollowPhaseDetailDTO.setScaleRecordStaus(Objects.nonNull(recordMap.get(followupPhase.getScaleRecordId())) ? recordMap.get(followupPhase.getScaleRecordId()).getScaleStatus() : null);
            doctorFollowPhaseDetailDTO.setScaleImages(Objects.nonNull(recordMap.get(followupPhase.getScaleRecordId())) ? recordMap.get(followupPhase.getScaleRecordId()).getScaleImages() : null);
            return doctorFollowPhaseDetailDTO;
        }).collect(Collectors.toList());
        return patientFollowPhaseDetailDTOList;
    }
    private String getScaleUrl(Map<Long, Long> scaleRecorMap, PatientFollowupPhase followupPhase) {
        if (PhaseStatusEnum.COMPLETED.getValue().equals(followupPhase.getPhaseStatus())) {
            //量表填写详情  https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readPretty&resultId=%s
            return String.format(scaleResultUrl, followupPhase.getScaleId(), scaleRecorMap.get(followupPhase.getScaleRecordId()));
        }
        if (PhaseStatusEnum.HAS_SEND.getValue().equals(followupPhase.getPhaseStatus())) {
            return String.format(scaleWriteUrl, followupPhase.getScaleId(),scaleRecorMap.get(followupPhase.getScaleRecordId()));
        }
        return CharSequenceUtil.EMPTY;
    }

    private List<ActivityProjectScaleRecordEntity> getScaleRecorMap(List<PatientFollowupPhase> followupPhaseList) {
        List<Long> scaleRecordIdList = followupPhaseList.stream().map(PatientFollowupPhase::getScaleRecordId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(scaleRecordIdList)) {
            return Lists.newArrayList();
        }
        return activityProjectRecordService.queryScaleRecordByIds(scaleRecordIdList);
    }

    private Map<Long, String> getFormName(List<Long> scaleIdList) {
        if (CollectionUtil.isEmpty(scaleIdList)) {
            return new HashMap<>();
        }
        FormListRequest listRequest = new FormListRequest();
        listRequest.setIds(scaleIdList);
        List<FormResponse> formList = customFormRemoteApiPlus.getFormList(listRequest);
        return CollectionUtil.isNotEmpty(formList)
                ? formList.stream().collect(Collectors.toMap(FormResponse::getId, FormResponse::getFormName, (a, b) -> a))
                : new HashMap<>();
    }

    @Override
    public List<PatientFollowDTO> queryPatienIdByCondition(PatientFollowConditionRequest patientFollowConditionRequest) {
        Integer status = patientFollowConditionRequest.getStatus();
        if (Objects.isNull(patientFollowConditionRequest.getBadFlag()) && Objects.isNull(status)) {
            return Lists.newArrayList();
        }
        List<PatientFollowDTO> patientFollowDTOS = new ArrayList<>();
        if (Objects.nonNull(status)) {
            //根据临观组查阶段
            Integer groupPhaseCount = activityProjectOrgGroupService.getGroupPhaseCount(patientFollowConditionRequest.getActivityGroupId());
            AssertUtils.notNull(groupPhaseCount, "临观组随访阶段不存在");
            patientFollowDTOS = patientFollowupPhaseDao.queryPatienIdByCondition(PhaseStatusEnum.COMPLETED.getValue(), patientFollowConditionRequest.getProjectId(), patientFollowConditionRequest.getObservationGroupId(), groupPhaseCount);
        }
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(Objects.nonNull(patientFollowConditionRequest.getBadFlag()) && 1 == patientFollowConditionRequest.getBadFlag(), PatientFollowupPhase::getBadnessFlag, patientFollowConditionRequest.getBadFlag());

        List<Long> ucPatientIdList = patientFollowConditionRequest.getUcPatientIds();
        List<Long> ucDoctorIdList = patientFollowConditionRequest.getUcDoctorIds();
        Set<Long> ucPatientIdSet = new HashSet<>();
        Set<Long> ucDoctorIdSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(ucPatientIdList)) {
            ucPatientIdSet.addAll(ucPatientIdList);
        }
        if (CollectionUtil.isNotEmpty(ucDoctorIdList)) {
            ucDoctorIdSet.addAll(ucDoctorIdList);
        }
        //已完成-状态为填写且条数为3
        if (Objects.nonNull(status) && PhaseStatusEnum.COMPLETED.getValue().equals(status)) {
            // 已完成为空返回
            if (CollectionUtil.isEmpty(patientFollowDTOS)) {
                return Lists.newArrayList();
            }
            List<Long> ucPatientIds = patientFollowDTOS.stream().map(PatientFollowDTO::getUcPatientId).collect(Collectors.toList());
            List<Long> ucDoctorIds = patientFollowDTOS.stream().map(PatientFollowDTO::getUcDoctorId).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(ucPatientIdList)) {
                // 取交集
                ucPatientIdSet.retainAll(new HashSet<>(ucPatientIds));
            } else {
                ucPatientIdSet.addAll(ucPatientIds);
            }
            if (CollectionUtil.isNotEmpty(ucDoctorIdList)) {
                // 取交集
                ucDoctorIdSet.retainAll(new HashSet<>(ucDoctorIds));
            } else {
                ucDoctorIdSet.addAll(ucDoctorIds);
            }
            if (CollectionUtil.isEmpty(ucPatientIdSet) || CollectionUtil.isEmpty(ucDoctorIdSet)) {
                return Lists.newArrayList();
            }
        }
        queryWrapper.in(CollectionUtil.isNotEmpty(ucPatientIdSet), PatientFollowupPhase::getUcPatientId, ucPatientIdSet)
                .in(CollectionUtil.isNotEmpty(ucDoctorIdSet), PatientFollowupPhase::getUcDoctorId, ucDoctorIdSet)
                .eq(Objects.nonNull(patientFollowConditionRequest.getProjectId()), PatientFollowupPhase::getProjectId, patientFollowConditionRequest.getProjectId())
                .eq(Objects.nonNull(patientFollowConditionRequest.getObservationGroupId()), PatientFollowupPhase::getObservationGroupId, patientFollowConditionRequest.getObservationGroupId())
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()));
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        Set<PatientFollowDTO> resultSet = new HashSet<>();
        for (PatientFollowupPhase patientFollowupPhase : list) {
            // 进行中的状态过滤掉已完成的医患
            if (sendStatusFilterCompletedStatus(status, PhaseStatusEnum.HAS_SEND.getValue(), patientFollowDTOS, patientFollowupPhase)) {
                continue;
            }
            // 已完成的状态过滤掉未完成的医患
            if (completeStatusFilterSendStatus(status, PhaseStatusEnum.COMPLETED.getValue(), patientFollowDTOS, patientFollowupPhase)) {
                continue;
            }
            PatientFollowDTO patientFollowDTO = new PatientFollowDTO();
            patientFollowDTO.setUcPatientId(patientFollowupPhase.getUcPatientId());
            patientFollowDTO.setUcDoctorId(patientFollowupPhase.getUcDoctorId());
            resultSet.add(patientFollowDTO);
        }
        return new ArrayList<>(resultSet);
    }

    private boolean sendStatusFilterCompletedStatus(Integer status, Integer phaseStatus, List<PatientFollowDTO> patientFollowDTOS, PatientFollowupPhase patientFollowupPhase) {
        if (Objects.nonNull(status) && phaseStatus.equals(status)) {
            if (CollectionUtil.isNotEmpty(patientFollowDTOS)) {
                Set<String> ucDoctorPatientSet = patientFollowDTOS.stream().map(patientFollowDTO -> patientFollowDTO.getUcDoctorId() + StrUtil.DASHED + patientFollowDTO.getUcPatientId()).collect(Collectors.toSet());
                if (ucDoctorPatientSet.contains(patientFollowupPhase.getUcDoctorId() + StrUtil.DASHED + patientFollowupPhase.getUcPatientId())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean completeStatusFilterSendStatus(Integer status, Integer phaseStatus, List<PatientFollowDTO> patientFollowDTOS, PatientFollowupPhase patientFollowupPhase) {
        if (Objects.nonNull(status) && phaseStatus.equals(status)) {
            if (CollectionUtil.isNotEmpty(patientFollowDTOS)) {
                Set<String> ucDoctorPatientSet = patientFollowDTOS.stream().map(patientFollowDTO -> patientFollowDTO.getUcDoctorId() + StrUtil.DASHED + patientFollowDTO.getUcPatientId()).collect(Collectors.toSet());
                if (!ucDoctorPatientSet.contains(patientFollowupPhase.getUcDoctorId() + StrUtil.DASHED + patientFollowupPhase.getUcPatientId())) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<Long> getPatientIds() {
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(PatientFollowupPhase::getPhaseStatus, PhaseStatusEnum.HAS_SEND.getValue());
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().map(PatientFollowupPhase::getPatientId).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public Map<String, List<PatientFollowPhaseDetailDTO>> queryPatienPhaseByPatientId(PatientPhaseQueryRequest patientPhaseQueryRequest) {
        if (CollectionUtil.isEmpty(patientPhaseQueryRequest.getUcPatientIds()) && CollectionUtil.isEmpty(patientPhaseQueryRequest.getUcDoctorIds())) {
            return new HashMap<>();
        }
        Integer fillInType = patientPhaseQueryRequest.getFillInType() != null
                ? patientPhaseQueryRequest.getFillInType()
                : AccountTypeEnum.PATIENT.getValue();

        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(patientPhaseQueryRequest.getUcPatientIds()), PatientFollowupPhase::getUcPatientId, patientPhaseQueryRequest.getUcPatientIds())
                .in(CollectionUtil.isNotEmpty(patientPhaseQueryRequest.getUcDoctorIds()), PatientFollowupPhase::getUcDoctorId, patientPhaseQueryRequest.getUcDoctorIds())
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.TO_BE_SEND.getValue(),PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()))
                .eq(Objects.nonNull(patientPhaseQueryRequest.getProjectId()), PatientFollowupPhase::getProjectId, patientPhaseQueryRequest.getProjectId())
                .eq(Objects.nonNull(patientPhaseQueryRequest.getObservationGroupId()), PatientFollowupPhase::getObservationGroupId, patientPhaseQueryRequest.getObservationGroupId())
                .eq(PatientFollowupPhase::getFillInType, fillInType)
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue());
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return new HashMap<>();
        }
        List<PatientFollowPhaseDetailDTO> patientFollowPhaseDetailDtos = list.stream().map(patientFollowupPhase -> {
            PatientFollowPhaseDetailDTO patientFollowPhaseDetailDto = new PatientFollowPhaseDetailDTO();
            BeanUtils.copyProperties(patientFollowupPhase, patientFollowPhaseDetailDto);
            patientFollowPhaseDetailDto.setPhase(patientFollowupPhase.getFollowPhase());
            return patientFollowPhaseDetailDto;
        }).collect(Collectors.toList());
        return patientFollowPhaseDetailDtos.stream().collect(Collectors.groupingBy(item -> item.getUcDoctorId() + "_" + item.getUcPatientId()));
    }

    @Override
    public void editPatientFollowupPhase(PatientFollowupPhaseDTO followupPhaseDTO) {
        if (Objects.isNull(followupPhaseDTO.getId())) {
            return;
        }
        PatientFollowupPhase patientFollowupPhase = this.getBaseMapper().selectById(followupPhaseDTO.getId());
        if (Objects.isNull(patientFollowupPhase)) {
            return;
        }
        if (Objects.nonNull(followupPhaseDTO.getScaleRecordId())) {
            patientFollowupPhase.setScaleRecordId(followupPhaseDTO.getScaleRecordId());
        }
        if (Objects.nonNull(followupPhaseDTO.getPhaseBeginTime())) {
            patientFollowupPhase.setPhaseBeginTime(followupPhaseDTO.getPhaseBeginTime());
        }
        if (Objects.nonNull(followupPhaseDTO.getPhaseCompleteTime())) {
            patientFollowupPhase.setPhaseCompleteTime(followupPhaseDTO.getPhaseCompleteTime());
        }
        if (Objects.nonNull(followupPhaseDTO.getPhaseStatus())) {
            patientFollowupPhase.setPhaseStatus(followupPhaseDTO.getPhaseStatus());
        }
        if (Objects.nonNull(followupPhaseDTO.getScaleId())) {
            patientFollowupPhase.setScaleId(followupPhaseDTO.getScaleId());
        }
        if (Objects.nonNull(followupPhaseDTO.getBadnessFlag())) {
            patientFollowupPhase.setBadnessFlag(followupPhaseDTO.getBadnessFlag());
        }
        patientFollowupPhase.setChangedAt(new Date());
        try {
            patientFollowupPhase.setChangedBy(UserUtil.getUserId());
        } catch (Exception e) {
        }
        this.updateById(patientFollowupPhase);
    }

    @Override
    public void updatePatientFollowupPhase(PatientFollowupPhaseRequest patientFollowupPhaseRequest) {
        log.info("PatientFollowPhaseController.updatePatientFollowupPhase:入参：{}", JSON.toJSONString(patientFollowupPhaseRequest));
        if (Objects.isNull(patientFollowupPhaseRequest.getScaleRecordId())) {
            return;
        }
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getScaleRecordId, patientFollowupPhaseRequest.getScaleRecordId())
               // .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue());
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        for (PatientFollowupPhase patientFollowupPhase : list) {
            patientFollowupPhase.setPhaseStatus(PhaseStatusEnum.COMPLETED.getValue());
            patientFollowupPhase.setPhaseCompleteTime(new Date());
            String scaleContentDetail = patientFollowupPhaseRequest.getScaleContentDetail();
            Map<String, Object> map = JSONObject.parseObject(scaleContentDetail, new TypeReference<Map<String, Object>>() {});
            if (CollectionUtil.isNotEmpty(map)) {
                if (Objects.nonNull(map.get("isRiskEvent"))) {
                    Object isRiskEventObj = map.get("isRiskEvent");
                    if (isRiskEventObj instanceof Integer) {
                        Integer isRiskEvent = (Integer) map.get("isRiskEvent");
                        patientFollowupPhase.setBadnessFlag(isRiskEvent);
                    }
                }
            }
            patientFollowupPhase.setChangedAt(new Date());
            this.updateById(patientFollowupPhase);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSavePatientFollowupPhase(List<PatientGroupDTO> patientGroupDTOS) {
        if (CollectionUtil.isEmpty(patientGroupDTOS)) {
            return;
        }
        // 是否存在随访阶段
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .in(PatientFollowupPhase::getObservationGroupId, patientGroupDTOS.stream().map(PatientGroupDTO::getGroupId).collect(Collectors.toList()))
                .in(PatientFollowupPhase::getUcPatientId, patientGroupDTOS.stream().map(PatientGroupDTO::getUcPatientId).collect(Collectors.toList()))
                .in(PatientFollowupPhase::getUcDoctorId, patientGroupDTOS.stream().map(PatientGroupDTO::getUcDoctorId).collect(Collectors.toList()))
                .in(PatientFollowupPhase::getFollowPhase, Arrays.asList(PhaseEnum.TWO.getValue(), PhaseEnum.THREE.getValue()))
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue());
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            // 生成随访阶段和 exectionLog定时扫描记录
            generateFollowPhaseAndExectionLog(patientGroupDTOS);
            return;
        }
        Map<String, List<PatientFollowupPhase>> phaseMap = list.stream().collect(Collectors.groupingBy(item -> item.getUcDoctorId() + StrUtil.DASHED + item.getUcPatientId() + StrUtil.DASHED + item.getObservationGroupId()));
        patientGroupDTOS.removeIf(item -> CollectionUtil.isNotEmpty(phaseMap.get(item.getUcDoctorId() + StrUtil.DASHED + item.getUcPatientId() + StrUtil.DASHED + item.getGroupId())));
        if (CollectionUtil.isEmpty(patientGroupDTOS)) {
            return;
        }
        // 生成随访阶段和 exectionLog定时扫描记录
        generateFollowPhaseAndExectionLog(patientGroupDTOS);
    }

    @Override
    public List<PatientFollowupSevenDayQueryVO> patientFollowPhaseForBeforeAfterSevenDay(PatientFollowupSevenDayQueryDTO queryDTO) {
        if (Objects.isNull(queryDTO)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .in(CollectionUtils.isNotEmpty(queryDTO.getUcPatientIds()), PatientFollowupPhase::getUcPatientId, queryDTO.getUcPatientIds())
                .in(CollectionUtils.isNotEmpty(queryDTO.getUcDoctorIds()), PatientFollowupPhase::getUcDoctorId, queryDTO.getUcDoctorIds())
                .in(CollectionUtils.isNotEmpty(queryDTO.getPhaseStatus()), PatientFollowupPhase::getPhaseStatus, queryDTO.getPhaseStatus())
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(PatientFollowupPhase::getDelFlag,DelFlagEnum.NO.getValue())
                ;

        // 处理 sendTime 查询范围
        if (Objects.nonNull(queryDTO.getSendTime())) {
            LocalDateTime startTime = queryDTO.getSendTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay().minusDays(preSendCheckDay);
            LocalDateTime endTime = queryDTO.getSendTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().atTime(LocalTime.MAX).plusDays(preSendCheckDay);

            queryWrapper.between(PatientFollowupPhase::getPhasePreSendTime, startTime, endTime);
        }

        List<PatientFollowupPhase> list = this.list(queryWrapper);
        // 构建返回结果，只存入存在医患数据的项
        Set<String> validKeys = new HashSet<>();
        List<PatientFollowupSevenDayQueryVO> result = new ArrayList<>();

        for (PatientFollowupPhase phase : list) {
            String key = phase.getUcDoctorId() + "_" + phase.getUcPatientId();
            if (!validKeys.contains(key)) {  // 避免重复存入
                validKeys.add(key);
                result.add(PatientFollowupSevenDayQueryVO.builder()
                        .ucDoctorId(phase.getUcDoctorId())
                        .ucPatientId(phase.getUcPatientId())
                        .checkFollowPhase(true)
                        .build());
            }
        }

        return result;
    }

    @Override
    public PatientFollowupPhaseVO queryPatientLastFollowupPhase(PatientFollowupQueryDTO patientFollowupQueryDTO) {
        if (Objects.isNull(patientFollowupQueryDTO.getPatientId()) || Objects.isNull(patientFollowupQueryDTO.getDoctorId())) {
            return null;
        }
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getPatientId, patientFollowupQueryDTO.getPatientId())
                .eq(PatientFollowupPhase::getDoctorId, patientFollowupQueryDTO.getDoctorId())
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()))
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(StringUtils.isNotEmpty(patientFollowupQueryDTO.getProjectCode()), PatientFollowupPhase::getProjectCode, patientFollowupQueryDTO.getProjectCode())
                .orderByDesc(PatientFollowupPhase::getCreatedAt, PatientFollowupPhase::getFollowPhase)
                .last("limit 1");
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        PatientFollowupPhase patientFollowupPhase = list.get(0);
        PatientFollowupPhaseVO patientFollowupPhaseVO = new PatientFollowupPhaseVO();
        BeanUtils.copyProperties(patientFollowupPhase, patientFollowupPhaseVO);
        patientFollowupPhaseVO.setPhase(patientFollowupPhase.getFollowPhase());
        return patientFollowupPhaseVO;
    }

    @Override
    public void savePatientFollowupPhaseBatch(List<PatientFollowupPhaseDTO> followupPhaseDTOS) {
        if (CollectionUtils.isEmpty(followupPhaseDTOS)){
            return;
        }
        List<PatientFollowupPhase> patientFollowupList = new ArrayList<>();
        for (PatientFollowupPhaseDTO dto:followupPhaseDTOS){
            PatientFollowupPhase patientFollowupPhase = new PatientFollowupPhase();
            BeanUtils.copyProperties(dto, patientFollowupPhase);
            patientFollowupPhase.setFollowPhase(dto.getPhase());
            patientFollowupList.add(patientFollowupPhase);
        }
        this.saveBatch(patientFollowupList);
    }

    @Override
    public List<PatientFollowupPhaseVO> queryProtocolPatientFollowupPhase(PatientFollowupProtocolQueryDTO queryDTO) {
        if (Objects.isNull(queryDTO)||Objects.isNull(queryDTO.getUcPatientId())||Objects.isNull(queryDTO.getScaleId())){
            log.error("个人信息量表以患者和量表模板为维度进行查询，参数异常:{}",queryDTO);
            return new ArrayList<>();
        }

        Integer fillInType = queryDTO.getFillInType() != null
                ? queryDTO.getFillInType()
                : AccountTypeEnum.PATIENT.getValue();

        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(PatientFollowupPhase::getUcPatientId, queryDTO.getUcPatientId())
                .eq(PatientFollowupPhase::getScaleId, queryDTO.getScaleId())
                .eq(PatientFollowupPhase::getFillInType, fillInType)
                .eq(PatientFollowupPhase::getDelFlag, DelFlagEnum.NO.getValue())
                .ne(PatientFollowupPhase::getScaleRecordId, 0)
                .orderByDesc(PatientFollowupPhase::getId);
        List<PatientFollowupPhase> list = this.list(queryWrapper);
        return BeanUtil.copyToList(list, PatientFollowupPhaseVO.class);
    }

    @Override
    public List<String> queryProtocolSyndromeSpecialList() {
        return protocolSyndromeSpecialList;
    }

    @Override
    public Boolean queryProtocolSyndromeRedisKey(Long scaleId, Long patientId) {
        String key = RedisKeyGenerator.genInitScaleRecordEntityLock(scaleId, patientId);
        boolean redisBoolean = RedissLockUtil.tryLock(key, TimeUnit.SECONDS, 0, protocolSyndromeRedisKeyTime);
        log.info("特殊情况量表，新增锁:{} redisBoolean：{}", key, redisBoolean);
        return redisBoolean;
    }

    @Override
    public Boolean queryProtocolSyndromeRedisKeyIsLock(Long scaleId, Long patientId) {
        String key = RedisKeyGenerator.genInitScaleRecordEntityLock(scaleId, patientId);
        RLock lock = redissonClient.getLock(key);
        return lock.isLocked();
    }

    @Override
    public void setBuildInitRecordRedis(ActivityRecordInitRedisDTO activityRecordInitRedisDTO) {
        if (Objects.isNull(activityRecordInitRedisDTO)
                ||Objects.isNull(activityRecordInitRedisDTO.getRecordResponse())
                ||Objects.isNull(activityRecordInitRedisDTO.getPatientId())
                ||Objects.isNull(activityRecordInitRedisDTO.getScaleId())){
            log.warn("setBuildInitRecordRedis 参数不合法: activityRecordInitRedisDTO={}", activityRecordInitRedisDTO);
            return;
        }
        String key = RedisKeyGenerator.genJoinProjectInitScaleRecordEntityLock(activityRecordInitRedisDTO.getScaleId(), activityRecordInitRedisDTO.getPatientId());
        try {
            String value = JSON.toJSONString(activityRecordInitRedisDTO.getRecordResponse());
            redisTemplate.opsForValue().set(key, value, 5, TimeUnit.MINUTES);
            log.info("初始化量表缓存已写入 Redis: key={}, value={}", key, value);
        } catch (Exception e) {
            log.error("写入初始化量表缓存失败: key={}, dto={}", key, activityRecordInitRedisDTO, e);
        }

    }

    private void generateFollowPhaseAndExectionLog(List<PatientGroupDTO> patientGroupDTOS) {
        List<Long> ucPatientIds = patientGroupDTOS.stream().map(PatientGroupDTO::getUcPatientId).collect(Collectors.toList());
        List<Long> ucDoctorIds = patientGroupDTOS.stream().map(PatientGroupDTO::getUcDoctorId).collect(Collectors.toList());
        // 获取医生
        Map<Long, Long> doctorIdMap = getDoctorIdMap(ucDoctorIds);
        // 获取患者
        Map<Long, Long> patientIdMap = getPatientIdMap(ucPatientIds);
        // 根据订阅者获取2周4周间隔
        Integer twoWeekCycle = eventActionProcessPlus.getSendCycleDayBySubcriber(twoWeekCycleSubscriber);
        Integer fourWeekCycle = eventActionProcessPlus.getSendCycleDayBySubcriber(fourWeekCycleSubscriber);
        // 保存
        for (PatientGroupDTO patientGroupDTO : patientGroupDTOS) {
            PatientFollowupPhase twoPatientFollowupPhase = buildFollPhase(doctorIdMap, patientIdMap, patientGroupDTO, PhaseEnum.TWO.getValue(), twoWeekCycle, fourWeekCycle);
            PatientFollowupPhase threePatientFollowupPhase = buildFollPhase(doctorIdMap, patientIdMap, patientGroupDTO, PhaseEnum.THREE.getValue(), twoWeekCycle, fourWeekCycle);
            this.save(twoPatientFollowupPhase);
            this.save(threePatientFollowupPhase);
            patientGroupDTO.setPatientId(patientIdMap.get(patientGroupDTO.getUcPatientId()));
            patientGroupDTO.setDoctorId(doctorIdMap.get(patientGroupDTO.getUcDoctorId()));
            patientGroupDTO.setFollowPhaseTwoId(twoPatientFollowupPhase.getId());
            patientGroupDTO.setFollowPhaseThreeId(threePatientFollowupPhase.getId());
        }
        //调用 exection_log
        eventActionProcessPlus.saveExectionLog(patientGroupDTOS);
    }

    private PatientFollowupPhase buildFollPhase(Map<Long, Long> doctorIdMap, Map<Long, Long> patientIdMap, PatientGroupDTO patientGroupDTO, Integer phase, Integer twoWeekCycle, Integer fourWeekCycle) {
        PatientFollowupPhase patientFollowupPhase = new PatientFollowupPhase();
        patientFollowupPhase.setFollowPhase(phase);
        patientFollowupPhase.setPatientId(patientIdMap.get(patientGroupDTO.getUcPatientId()));
        patientFollowupPhase.setUcPatientId(patientGroupDTO.getUcPatientId());
        patientFollowupPhase.setDoctorId(doctorIdMap.get(patientGroupDTO.getUcDoctorId()));
        patientFollowupPhase.setUcDoctorId(patientGroupDTO.getUcDoctorId());
        patientFollowupPhase.setPhaseStatus(PhaseStatusEnum.TO_BE_SEND.getValue());
        patientFollowupPhase.setObservationGroupId(patientGroupDTO.getGroupId());
        //线上线下设置执行时间
        buildExectionTime(patientGroupDTO, phase, patientFollowupPhase, twoWeekCycle, fourWeekCycle);
        return patientFollowupPhase;
    }

    private void buildExectionTime(PatientGroupDTO patientGroupDTO, Integer phase, PatientFollowupPhase patientFollowupPhase, Integer twoWeekCycle, Integer fourWeekCycle) {
        if (PrecriptionOnlineTypeEnum.isOffine(patientGroupDTO.getPrescriptionOnline())) {
            // 线下取用药开始时间
            if (PhaseEnum.TWO.getValue().equals(phase)) {
                Date fewDay = DateUtils.getFewDay(patientGroupDTO.getMedicationStartTime(), twoWeekCycle, 10, 0);
                patientFollowupPhase.setPhasePreSendTime(fewDay);
                patientGroupDTO.setExecutionTwoTime(fewDay);
            }
            if (PhaseEnum.THREE.getValue().equals(phase)) {
                Date fewDay = DateUtils.getFewDay(patientGroupDTO.getMedicationStartTime(), fourWeekCycle, 10, 0);
                patientFollowupPhase.setPhasePreSendTime(fewDay);
                patientGroupDTO.setExecutionThreeTime(fewDay);
            }
        } else {
            // 线上当前时间
            if (PhaseEnum.TWO.getValue().equals(phase)) {
                Date fewDay = DateUtils.getFewDay(new Date(), twoWeekCycle + 1, 10, 0);
                patientGroupDTO.setExecutionTwoTime(fewDay);
                patientFollowupPhase.setPhasePreSendTime(fewDay);
            }
            if (PhaseEnum.THREE.getValue().equals(phase)) {
                Date fewDay = DateUtils.getFewDay(new Date(), fourWeekCycle + 1, 10, 0);
                patientGroupDTO.setExecutionThreeTime(fewDay);
                patientFollowupPhase.setPhasePreSendTime(fewDay);
            }
        }
    }

    private Map<Long, Long> getPatientIdMap(List<Long> ucPatientIds) {
        Result<List<PatientVO>> listResult = patientService.selectByUcUserIds(ucPatientIds);
        List<PatientVO> patientVOList = listResult.getData();
        return patientVOList.stream().collect(Collectors.toMap(PatientVO::getUcUserId, PatientVO::getId, (a, b) -> a));
    }

    private Map<Long, Long> getDoctorIdMap(List<Long> ucDoctorIds) {
        Result<List<DoctorVO>> doctorResult = doctorService.selectByUcUserIds(ucDoctorIds);
        List<DoctorVO> doctorVOList = doctorResult.getData();
        return doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, DoctorVO::getId, (a, b) -> a));
    }

    private List<PatientFollowupPhase> getPatientFollowupPhaseList(Long observationGroupId, Long patientId, Long doctorId, Long projectId) {
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(Objects.nonNull(observationGroupId), PatientFollowupPhase::getObservationGroupId, observationGroupId)
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()))
                .eq(PatientFollowupPhase::getPatientId, patientId)
                .eq(PatientFollowupPhase::getDoctorId, doctorId)
                .eq(PatientFollowupPhase::getProjectId, projectId)
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getValue())
                ;
        return this.list(queryWrapper);
    }
    private List<PatientFollowupPhase> getPatientClimactericList(Long observationGroupId, Long patientId, Long doctorId, Long projectId) {
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(Objects.nonNull(observationGroupId), PatientFollowupPhase::getObservationGroupId, observationGroupId)
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()))
                .eq(PatientFollowupPhase::getPatientId, patientId)
                .eq(PatientFollowupPhase::getDoctorId, doctorId)
                .eq(PatientFollowupPhase::getProjectId, projectId)
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.PATIENT.getLongValue());
        return this.list(queryWrapper);
    }
    private List<PatientFollowupPhase> getDoctorClimactericList(Long observationGroupId, Long patientId, Long doctorId, Long projectId) {
        LambdaQueryWrapper<PatientFollowupPhase> queryWrapper = Wrappers.<PatientFollowupPhase>lambdaQuery()
                .eq(Objects.nonNull(observationGroupId), PatientFollowupPhase::getObservationGroupId, observationGroupId)
                .in(PatientFollowupPhase::getPhaseStatus, Arrays.asList(PhaseStatusEnum.HAS_SEND.getValue(), PhaseStatusEnum.COMPLETED.getValue()))
                .eq(PatientFollowupPhase::getPatientId, patientId)
                .eq(PatientFollowupPhase::getDoctorId, doctorId)
                .eq(PatientFollowupPhase::getProjectId, projectId)
                .eq(PatientFollowupPhase::getFillInType,AccountTypeEnum.DOCTOR.getLongValue());
        return this.list(queryWrapper);
    }
}
