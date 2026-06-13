package com.drstrong.health.user.service.scale.center.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessListDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.combination.CheckPrescriptionOrSkuInfoVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.common.vo.recom.MedicineDetailInfoDTO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.user.config.CustomFormConfig;
import com.drstrong.health.user.config.ImMsgSettingConfig;
import com.drstrong.health.user.config.properties.ScaleCenterProperties;
import com.drstrong.health.user.constants.ScaleCenterConstant;
import com.drstrong.health.user.constants.ScaleConstant;
import com.drstrong.health.user.dao.ScaleCenterMapper;
import com.drstrong.health.user.dto.PatientDoctorInfoDTO;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.request.eventTrace.ScaleCenterClickSceneDetailTraceEvent;
import com.drstrong.health.user.dto.request.eventTrace.ScaleCenterClickSceneIntroductionTraceEvent;
import com.drstrong.health.user.dto.request.scale.ScaleCenterClickEventTraceRequest;
import com.drstrong.health.user.dto.request.scale.ScaleCenterRecordFillRequest;
import com.drstrong.health.user.dto.response.ScaleCenterRecordFillResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.entity.scale.*;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.feign.plus.AIAssistantFeignPlus;
import com.drstrong.health.user.feign.plus.IPatientFeignClientPlus;
import com.drstrong.health.user.remote.*;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrDepartmentService;
import com.drstrong.health.user.service.eventTrace.factory.ScaleCenterClickRecordFactory;
import com.drstrong.health.user.service.log.HealthLogHandler;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.scale.*;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.scale.center.IScaleCenterService;
import com.drstrong.health.user.service.scale.center.IScaleCenterTreeService;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.scale.*;
import com.naiterui.ehp.bp.bo.survey.SurveyResultSendBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.tuple.Pair;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @Author Zan
 * @Create 2025/9/16 14:24
 * @ClassName: ScaleCenterServiceImpl
 * @Description : 量表中心ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterServiceImpl extends ServiceImpl<ScaleCenterMapper, ScaleCenterEntity> implements IScaleCenterService {

    @Resource
    private ScaleCenterProperties scaleCenterProperties;

    @Resource
    private IScaleCenterResultService scaleCenterResultService;

    @Resource
    private IScaleCenterCategoryDictService scaleCenterCategoryDictService;

    @Resource
    private IScaleCenterTreeService scaleCenterTreeService;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    @Resource
    private IScaleCenterDepartmentService scaleCenterDepartmentService;

    @Resource
    private IScaleCenterSendService scaleCenterSendService;

    @Resource
    private IScaleCenterPushDrugService scaleCenterPushDrugService;

    @Resource
    private IScaleCenterDrugSettingService scaleCenterDrugSettingService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IPatientService patientService;

    @Resource
    private IDrDepartmentService drDepartmentService;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Resource
    private Redisson redisson;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private HealthLogHandler healthLogHandler;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Resource
    private IScaleCenterResultAiService scaleCenterResultAiService;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    /**
     * 简单的测试量表（患者若已填写，则不弹窗，这里是患者维度，不是就诊人维度）
     */
    @Override
    public ScaleSimpleVO simpleTestScale(Integer roleId, Long ucPatientId) {
        if (ObjectUtil.isNull(roleId) || ObjectUtil.isNull(ucPatientId)) {
            return null;
        }
        // 获取简单测试的量表ID（配置）
        Long userSimpleTestScaleId = scaleCenterProperties.getUserSimpleTestScaleId();
        if (ObjectUtil.isNull(userSimpleTestScaleId)) {
            log.error("简单测试的量表ID配置解析失败，roleId:{}, ucPatientId:{}", roleId, ucPatientId);
            return null;
        }
        // 查询一下
        ScaleSimpleVO scaleSimpleVO = scaleCenterBaseService.queryScaleSimpleByScaleTypeAndScaleId(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue(), userSimpleTestScaleId);
        if (ObjectUtil.isNull(scaleSimpleVO)) {
            return null;
        }
        // 通过量表ID和患者查询量表结果表，看是否已经填写过了
        List<ScaleCenterResultEntity> scaleCenterResultEntityList = scaleCenterResultService.queryScaleResultByScaleCenterIdAndWritingUserTypeAndUserId(scaleSimpleVO.getScaleCenterId(), roleId, ucPatientId);
        if (CollectionUtil.isEmpty(scaleCenterResultEntityList)
                || scaleCenterResultEntityList.stream().allMatch(s -> ObjectUtil.equals(ScaleStatusEnum.NO_WRITE.getValue(), s.getScaleStatus()))) {
            // 未填写，需要弹窗
            return ScaleSimpleVO.builder()
                    .scaleCenterId(scaleSimpleVO.getScaleCenterId())
                    .scaleCoverImg(scaleCenterProperties.getUserSimpleTestScaleCoverImg())
                    .scaleId(userSimpleTestScaleId)
                    .build();
        }
        // 已填写，不需要弹窗
        return null;
    }

    @Override
    public ScaleCategoryVO everyoneTestScale() {
        List<ScaleCategoryVO> scaleCategoryVOList = scaleCenterTreeService.queryScaleCategoryTreeByCategoryCodeList(Collections.singletonList(ScaleCategoryCodeEnum.POPULAR.getCode()), Boolean.TRUE, Boolean.TRUE);
        return scaleCategoryVOList.stream().findFirst().orElse(null);
    }

    @Override
    public List<ScaleCategoryVO> topicDictList(String categoryCode) {
        if (ObjectUtil.isNull(categoryCode)) {
            return Lists.newArrayList();
        }
        // 查询所有的主题
        List<ScaleCenterCategoryDictEntity> scaleCenterCategoryDictEntityList = scaleCenterCategoryDictService.queryScaleCategoryDictByCategoryType(ScaleCenterConstant.TOPIC);
        if (CollectionUtil.isEmpty(scaleCenterCategoryDictEntityList)) {
            return Lists.newArrayList();
        }
        List<String> categoryCodeList = new ArrayList<>();
        if (ObjectUtil.equals(ScaleCategoryCodeEnum.ALL_TOPIC.getCode(), categoryCode)) {
            // 展示全部主题（包含全部）
            categoryCodeList = scaleCenterCategoryDictEntityList.stream().sorted(Comparator.comparingInt(ScaleCenterCategoryDictEntity::getSortOrder)).map(ScaleCenterCategoryDictEntity::getCategoryCode).distinct().collect(Collectors.toList());
        } else if (ObjectUtil.equals(ScaleCategoryCodeEnum.TOPIC.getCode(), categoryCode)) {
            // 不包含全部
            categoryCodeList = scaleCenterCategoryDictEntityList.stream().sorted(Comparator.comparingInt(ScaleCenterCategoryDictEntity::getSortOrder)).map(ScaleCenterCategoryDictEntity::getCategoryCode).filter(code -> ObjectUtil.notEqual(ScaleCenterConstant.ALL_TOPIC, code)).distinct().collect(Collectors.toList());
        }
        return scaleCenterTreeService.queryScaleCategoryTreeByCategoryCodeList(categoryCodeList, Boolean.FALSE, Boolean.FALSE);
    }

    @Override
    public ScaleCategoryVO selectedListForYou(Long doctorId) {
        // 获取默认分类树
        List<ScaleCategoryVO> scaleCategoryVOList = scaleCenterTreeService.queryScaleCategoryTreeByCategoryCodeList(Collections.singletonList(ScaleCategoryCodeEnum.SELECT.getCode()), Boolean.TRUE, Boolean.TRUE);
        ScaleCategoryVO scaleCategoryVO = scaleCategoryVOList.stream().findFirst().orElse(null);
        if (ObjectUtil.isNull(scaleCategoryVO)) {
            return null;
        }
        // 如果没有医生信息，返回默认为你精选量表
        if (ObjectUtil.isNull(doctorId) || ObjectUtil.equals(0L, doctorId)) {
            return scaleCategoryVO;
        }
        // 支持根据当前患者绑定的医生的科室进行推荐，若当前科室下未配置量表则推荐默认量表
        DoctorEntity doctorEntity = doctorService.getById(doctorId);
        if (ObjectUtil.isNull(doctorEntity)) {
            return scaleCategoryVO;
        }
        Integer departmentId = doctorEntity.getDepartmentId();
        if (ObjectUtil.isNull(departmentId) || ObjectUtil.equals(0, departmentId)) {
            // 推荐默认量表
            return scaleCategoryVO;
        }
        // 需要过滤一下科室所包含的量表
        List<ScaleCenterDepartmentEntity> scaleCenterDepartmentEntityList = scaleCenterDepartmentService.queryScaleCenterDepartmentByAppTypeAndDepartmentId(AccountTypeEnum.PATIENT.getValue(), Long.valueOf(departmentId));
        if (CollectionUtil.isEmpty(scaleCenterDepartmentEntityList)) {
            return scaleCategoryVO;
        }
        // 获取科室关联的量表ID
        List<Long> scaleCenterIdList = scaleCenterDepartmentEntityList.stream().map(ScaleCenterDepartmentEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        // 获取关联的量表信息
        List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterBaseService.queryScaleSimpleListByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue());
        scaleCategoryVO.setScaleSimpleVOList(scaleSimpleVOList.stream().sorted(Comparator.comparingInt(ScaleSimpleVO::getScaleSort).reversed()).collect(Collectors.toList()));
        return scaleCategoryVO;
    }

    @Override
    public PageResult<ScaleCenterResultVO> queryScaleCenterResultList(Long patientId, Integer pageNum, Integer pageSize) {
        Long ucPatientId = null;
        if (ObjectUtil.isNotNull(patientId)) {
            PatientVO patientVO = patientService.selectPatientById(patientId);
            if (ObjectUtil.isNotNull(patientVO)) {
                ucPatientId = patientVO.getUcUserId();
            }
        } else {
            ucPatientId = UserUtil.getUserId();
        }
        if (ObjectUtil.isNull(ucPatientId)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageNum, pageSize);
        }
        // 查询就诊人信息
        PatientProfileBusinessListDTO patientProfileBusinessListDTO = new PatientProfileBusinessListDTO();
        patientProfileBusinessListDTO.setUcPatientId(ucPatientId);
        patientProfileBusinessListDTO.setUcDoctorId(0L);
        patientProfileBusinessListDTO.setBusinessType(PatientProfileBusinessListDTO.BUSINESS_SCALE_CENTER_CONFIRM_INFORMATION);
        List<PatientProfileCommonVO> patientProfileCommonVOList = patientRemotePlus.listBusinessPatientProfile(patientProfileBusinessListDTO);
        if (CollectionUtil.isEmpty(patientProfileCommonVOList)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageNum, pageSize);
        }
        Map<Long, PatientProfileCommonVO> patientProfileCommonMap = patientProfileCommonVOList.stream().collect(Collectors.toMap(PatientProfileCommonVO::getPatientProfileId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(patientProfileCommonMap)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageNum, pageSize);
        }

        List<ScaleCenterResultVO> scaleCenterResultVOList = new ArrayList<>();

        // todo zzy: 查询老随访量表填写记录，目前只返回新健康量表中心填写记录，也就是新量表的测评记录，后续如果要查老的，在此处进行维护逻辑
        List<ScaleCenterResultVO> oldResultVOList = queryOldScaleCenterResultVO(patientProfileCommonMap);

        // 查询新健康量表中心填写记录
        List<ScaleCenterResultVO> newScaleCenterResultVO = queryNewScaleCenterResultVO(patientProfileCommonMap);

        scaleCenterResultVOList.addAll(oldResultVOList);
        scaleCenterResultVOList.addAll(newScaleCenterResultVO);

        // 分页处理
        int total = scaleCenterResultVOList.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);

        List<ScaleCenterResultVO> pagedResultList = new ArrayList<>();
        if (startIndex < total) {
            pagedResultList = scaleCenterResultVOList.subList(startIndex, endIndex);
        }

        return new PageResult<>(pagedResultList, total, pageSize, pageNum);
    }

    /**
     * 根据就诊人信息查询老随访量表填写记录
     */
    private List<ScaleCenterResultVO> queryOldScaleCenterResultVO(Map<Long, PatientProfileCommonVO> patientProfileCommonMap) {
        Set<Long> patientProfileIdList = patientProfileCommonMap.keySet();
        // 通过就诊人ID查询对应已填写完成的记录

        return Lists.newArrayList();
    }

    /**
     * 根据就诊人信息查询量表中心填写记录
     */
    private List<ScaleCenterResultVO> queryNewScaleCenterResultVO(Map<Long, PatientProfileCommonVO> patientProfileCommonMap) {
        Set<Long> patientProfileIdList = patientProfileCommonMap.keySet();
        // 通过就诊人ID查询对应的填写记录
        List<ScaleCenterResultEntity> scaleCenterResultEntityList = scaleCenterResultService.queryScaleResultByWritingProfileIdListAndScaleStatus(new ArrayList<>(patientProfileIdList), ScaleStatusEnum.WRITE.getValue());
        if (CollectionUtil.isEmpty(scaleCenterResultEntityList)) {
            return Lists.newArrayList();
        }
        List<Long> scaleCenterIdList = scaleCenterResultEntityList.stream().map(ScaleCenterResultEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        // 通过量表中心查询详情
        List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterBaseService.queryScaleSimpleListByIds(scaleCenterIdList, null);
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Lists.newArrayList();
        }
        Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(scaleSimpleMap)) {
            return Lists.newArrayList();
        }
        // 处理新量表中心结构
        List<ScaleCenterResultVO> newResultVOList = new ArrayList<>();
        scaleCenterResultEntityList.forEach(scaleCenterResultEntity -> {
            ScaleCenterResultVO scaleCenterResultVO = BeanUtil.copyProperties(scaleCenterResultEntity, ScaleCenterResultVO.class);

            if (ObjectUtil.equals(ScaleStatusEnum.WRITE.getValue(), scaleCenterResultVO.getScaleStatus())) {
                // 已填写的情况下，赋值对应的填写时间
                scaleCenterResultVO.setWritingAt(scaleCenterResultEntity.getChangedAt());
            }

            PatientProfileCommonVO patientProfileCommonVO = patientProfileCommonMap.get(scaleCenterResultEntity.getWritingProfileId());
            // 赋值就诊人名称
            scaleCenterResultVO.setWritingProfileName(patientProfileCommonVO.getPatientProfileName());

            // 赋值量表基本信息
            ScaleSimpleVO scaleSimpleVO = scaleSimpleMap.get(scaleCenterResultEntity.getScaleCenterId());
            scaleCenterResultVO.setScaleId(scaleSimpleVO.getScaleId());
            scaleCenterResultVO.setScaleType(scaleSimpleVO.getScaleType());
            scaleCenterResultVO.setScaleName(scaleSimpleVO.getScaleName());
            scaleCenterResultVO.setSelfDesignName(scaleSimpleVO.getSelfDesignName());

            newResultVOList.add(scaleCenterResultVO);
        });
        return newResultVOList;
    }

    /**
     * 医生选择量表时默认展示当前医生所在二级科室及该科室下关联的量表
     * 如果医生所在二级科室无量表则默认展开科室列表，选择第一个科室。其他科室排序按医生多的科室排前面
     *
     * @param doctorId 医生ID
     * @return 科室分类VO
     */
    @Override
    public List<ScaleDepartmentVO> queryDepartmentListForScaleCenter(Long doctorId) {
        // 查询所有科室ID
        List<ScaleCenterDepartmentEntity> allScaleCenterDepartment = scaleCenterDepartmentService.queryAllScaleCenterDepartmentByAppType(AccountTypeEnum.DOCTOR.getValue());
        if (CollectionUtil.isEmpty(allScaleCenterDepartment)) {
            return Lists.newArrayList();
        }

        // 获取科室ID列表并去重
        List<Long> departmentIdList = allScaleCenterDepartment.stream().map(ScaleCenterDepartmentEntity::getDepartmentId).distinct().collect(Collectors.toList());

        // 查询科室名称映射
        Map<Long, String> departmentMap = drDepartmentService.selectNameMapByIdList(departmentIdList);

        // 获取医生及其医生科室ID
        DoctorEntity doctor = ObjectUtil.isNull(doctorId) ? doctorService.getDoctorByUcUserId(UserUtil.getUserId()) : doctorService.getById(doctorId);
        Long currentDoctorDeptId = Optional.ofNullable(doctor).map(DoctorEntity::getDepartmentId).map(Long::valueOf).orElse(null);

        // 各科室医生数
        Map<Long, Long> deptDoctorCount = doctorService.countDoctorsByDepartmentIds(departmentIdList);

        // 查询各个科室包含的量表信息
        Map<Long, List<ScaleSimpleVO>> scaleSimpleMap = scaleCenterBaseService.queryScaleSimpleVOMapByDepartmentIdList(departmentIdList);

        // 构建科室列表（医生数降序，优先展示医生多的科室）
        List<ScaleDepartmentVO> scaleDepartmentVOList = departmentIdList.stream()
                .filter(departmentMap::containsKey)
                .filter(scaleSimpleMap::containsKey)
                .sorted(Comparator.comparingLong((Long id) -> deptDoctorCount.getOrDefault(id, 0L)).reversed())
                .map(id -> {
                    // 对科室做量表检验（如果科室下没有配置量表，那么就不进行展示该科室）
                    List<ScaleSimpleVO> scaleSimpleVOList = scaleSimpleMap.get(id);
                    // 科室下量表信息为空
                    if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
                        return null;
                    }
                    ScaleDepartmentVO vo = new ScaleDepartmentVO();
                    vo.setDepartmentId(id);
                    vo.setDepartmentName(departmentMap.get(id));
                    vo.setShowFlag(Boolean.TRUE); // 默认展示
                    return vo;
                })
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());

        // 如果医生所在科室存在于列表中
        if (ObjectUtil.isNotNull(currentDoctorDeptId) && departmentMap.containsKey(currentDoctorDeptId)) {
            int idx = IntStream.range(0, scaleDepartmentVOList.size())
                    .filter(i -> scaleDepartmentVOList.get(i).getDepartmentId().equals(currentDoctorDeptId))
                    .findFirst()
                    .orElse(-1);

            if (ObjectUtil.notEqual(-1, idx)) {
                ScaleDepartmentVO current = scaleDepartmentVOList.remove(idx);
                // 放在第一位
                scaleDepartmentVOList.add(0, current);
                // 只有第一个展示，其他隐藏
                scaleDepartmentVOList.forEach(d -> d.setShowFlag(ObjectUtil.equals(currentDoctorDeptId, d.getDepartmentId())));
            }
        }

        return scaleDepartmentVOList;
    }

    @Override
    public List<ActivityJoinResponse> queryProjectListForScaleCenter(Long doctorId) {
        DoctorEntity doctorEntity = ObjectUtil.isNull(doctorId) ? doctorService.getDoctorByUcUserId(UserUtil.getUserId()) : doctorService.getById(doctorId);
        Long ucUserId = doctorEntity.getUcUserId();
        if (ObjectUtil.isNull(ucUserId)) {
            return Lists.newArrayList();
        }
        ActivityJoinRequest request = ActivityJoinRequest.builder()
                .userType(AccountTypeEnum.DOCTOR.getValue())
                .ucUserIds(Arrays.asList(ucUserId))
                .build();
        List<ActivityJoinResponse> activityJoinResponseList = activityProjectPatientService.joinProjectDoctorAndPatientInfos(request);
        if (CollectionUtil.isEmpty(activityJoinResponseList)) {
            return Lists.newArrayList();
        }
        List<Long> scaleProjectLabelWhiteList = scaleCenterProperties.getScaleProjectLabelWhiteList();
        return activityJoinResponseList.stream().filter(a -> scaleProjectLabelWhiteList.contains(a.getProjectId())).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScaleUsageCountEveryDay(List<Long> scaleCenterIdList) {
        log.info("【定时任务】修改量表中心各个量表使用人数，递增人数，scaleCenterIdList={}", scaleCenterIdList);
        List<ScaleCenterEntity> scaleCenterEntityList;
        if (CollectionUtil.isEmpty(scaleCenterIdList)) {
            // 所有的量表都进行处理
            scaleCenterEntityList = scaleCenterBaseService.queryAllScaleSimpleList(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        } else {
            scaleCenterEntityList = scaleCenterBaseService.queryScaleSimpleInfoByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue());
        }
        if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
            log.warn("量表记录为空，不修改使用人数数据，scaleCenterIdList={}", scaleCenterIdList);
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (ScaleCenterEntity scaleCenterEntity : scaleCenterEntityList) {
            // 生成1-5的随机增量
            int randomIncrement = random.nextInt(scaleCenterProperties.getScaleUsageCountIncrementMin(), scaleCenterProperties.getScaleUsageCountIncrementMax() + 1);
            Long currentCount = Optional.ofNullable(scaleCenterEntity.getScaleUsageCount()).orElse(0L);
            Long newCount = currentCount + randomIncrement;
            scaleCenterEntity.setScaleUsageCount(newCount);
            log.info("量表ID={} 使用人数: {} -> {}", scaleCenterEntity.getId(), currentCount, newCount);
        }

        // 3. 批量更新到数据库
        try {
            long startTime = System.currentTimeMillis();
            boolean updateResult = this.updateBatchById(scaleCenterEntityList);
            long endTime = System.currentTimeMillis();

            if (updateResult) {
                log.info("量表使用人数更新完成，成功更新{}个量表，耗时: {}ms", scaleCenterEntityList.size(), (endTime - startTime));
            } else {
                log.error("量表使用人数更新失败");
                throw new RuntimeException("量表使用人数更新失败");
            }
        } catch (Exception e) {
            log.error("批量更新量表使用人数时发生异常，影响记录数: {}", scaleCenterEntityList.size(), e);
            throw new RuntimeException("批量更新量表使用人数失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScaleCenterRecordFillResponse fillScaleCenterRecord(ScaleCenterRecordFillRequest request) {
        log.info("填写保存量表中心量表记录入参, request:{}", JSONObject.toJSONString(request));

        // 1. 初始化量表结果ID
        Integer scaleCenterFillSource = initScaleResultIdAndGetSource(request);

        // 2. 加锁处理填写逻辑
        Long scaleResultId = request.getScaleResultId();
        RLock lock = redisson.getLock(String.format(ScaleConstant.SCALE_FILL_LOCK, scaleResultId));
        boolean success = false;

        try {
            success = lock.tryLock(10, 60, TimeUnit.SECONDS);
            if (!success) {
                throw new BusinessException("表单填写记录正在被其他用户填写，请稍后再试");
            }

            // 检查是否已填写（前置校验）
            checkIfAlreadyFilled(scaleResultId);

            // 保存表单填写记录（表单中心数据）
            saveFormFillRecord(request);

            // 保存/修改量表中心结果（健康量表中心数据）
            ScaleCenterResultEntity entity = saveScaleCenterResult(request);

            // 获取ScaleCenterVO以获取scaleId
            ScaleCenterVO scaleCenterVO = scaleCenterBaseService.queryScaleCenterDetailByScaleCenterId(request.getScaleCenterId());

            // 处理IM卡片发送
            if (ObjectUtil.equals(ScaleCenterFillSourceEnum.IM_CARD.getCode(), scaleCenterFillSource)) {
                sendScaleCenterImCard(request, entity);

                // 记录量表填写日志
                ScaleCenterSendEntity scaleCenterSendEntity = scaleCenterSendService.queryScaleCenterSendByScaleResultId(scaleResultId);
                ScaleCenterSendRecordVO scaleCenterSendRecordVO = BeanUtil.copyProperties(scaleCenterSendEntity, ScaleCenterSendRecordVO.class);
                scaleCenterSendRecordVO.setScaleId(scaleCenterVO.getScaleId());
                healthLogHandler.pushScaleCenterFillLog(scaleCenterSendRecordVO);
            }

            // 处理更新随访子表
            try {
                handleRelatedFollowupInfo(scaleCenterVO, entity);
            } catch (Exception e) {
                log.error("处理更新随访子表异常, scaleResultId:{}", scaleResultId);
            }

            // 构建响应并处理药品推荐
            return BeanUtil.copyProperties(entity, ScaleCenterRecordFillResponse.class);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("表单填写被中断");
        } catch (Exception e) {
            log.error("新健康量表中心，表单填写失败，scaleResultId:{}", request.getScaleResultId(), e);
            throw new BusinessException("表单填写失败");
        } finally {
            if (success) {
                lock.unlock();
            }
        }
    }

    /**
     * 初始化量表结果ID并返回来源
     */
    private Integer initScaleResultIdAndGetSource(ScaleCenterRecordFillRequest request) {
        // 量表结果ID为空，说明从量表应用进来，没有初始化结果ID
        if (ObjectUtil.isNull(request.getScaleResultId())) {
            // 从量表应用进来，初始化结果ID
            Long scaleCenterId = request.getScaleCenterId();
            ScaleCenterVO scaleCenterVO = scaleCenterBaseService.queryScaleCenterDetailByScaleCenterId(scaleCenterId);
            if (ObjectUtil.isNull(scaleCenterVO)) {
                log.error("量表中心查询不到该量表信息, scaleCenterId:{}", scaleCenterId);
                throw new BusinessException("量表中心查询不到该量表信息");
            }

            FormFillAddRequest formFillAddRequest = new FormFillAddRequest();
            formFillAddRequest.setFormId(scaleCenterVO.getScaleId());
            formFillAddRequest.setFormVersion(request.getScaleCenterVersion());
            formFillAddRequest.setFillJson("{}");

            FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
            if (ObjectUtil.isNull(response)) {
                log.error("初始化量表结果有误, formFillAddRequest:{}", JSONObject.toJSONString(formFillAddRequest));
                throw new BusinessException("初始化量表结果有误");
            }

            // 回填初始化结果ID
            request.setScaleResultId(response.getId());

            return ScaleCenterFillSourceEnum.APPLICATION.getCode();
        } else {
            // IM卡片来源，已有结果ID，不需要初始化结果ID
            return ScaleCenterFillSourceEnum.IM_CARD.getCode();
        }
    }

    /**
     * 检查量表是否已填写（前置校验）
     */
    private void checkIfAlreadyFilled(Long scaleResultId) {
        ScaleCenterResultEntity scaleCenterResultEntity = scaleCenterResultService.queryScaleResultByScaleResultIdAndStatus(scaleResultId, ScaleStatusEnum.WRITE.getValue());
        if (ObjectUtil.isNotNull(scaleCenterResultEntity)) {
            log.error("该量表已填写, 错误数据, scaleResultId:{}", scaleResultId);
            throw new BusinessException("该量表已填写");
        }
    }

    /**
     * 保存表单填写记录
     */
    private void saveFormFillRecord(ScaleCenterRecordFillRequest request) {
        // 调用动态表单接口保存记录
        FormFillUpdateRequest formFillUpdateRequest = new FormFillUpdateRequest();
        formFillUpdateRequest.setId(request.getScaleResultId());
        formFillUpdateRequest.setFillJson(request.getScaleJson());
        // 版本为0，更新不启用乐观锁
        formFillUpdateRequest.setVersion(0);

        FormFillResponse response = customFormFillRemotePlus.updateFormFill(formFillUpdateRequest);
        if (ObjectUtil.isNull(response)) {
            log.error("保存表单填写记录失败, scaleResultId:{}", request.getScaleResultId());
            throw new BusinessException("保存表单填写记录失败");
        }
    }

    /**
     * 保存量表中心结果
     */
    private ScaleCenterResultEntity saveScaleCenterResult(ScaleCenterRecordFillRequest request) {
        // 通过结果ID查询是否已经有未填写的初始化记录
        ScaleCenterResultEntity entity = scaleCenterResultService.queryScaleResultByScaleResultIdAndStatus(request.getScaleResultId(), ScaleStatusEnum.NO_WRITE.getValue());
        if (ObjectUtil.isNull(entity)) {
            entity = new ScaleCenterResultEntity();
            entity.setCreatedBy(request.getWritingUserId());
            entity.setCreatedAt(new Date());
        }

        entity.setScaleCenterId(request.getScaleCenterId());
        entity.setScaleStatus(ScaleStatusEnum.WRITE.getValue());
        entity.setScaleResultId(request.getScaleResultId());
        entity.setWritingUserType(request.getWritingUserType());
        entity.setWritingUserId(request.getWritingUserId());
        entity.setChangedBy(request.getWritingUserId());
        entity.setChangedAt(new Date());

        // 获取患者和医生信息和就诊人信息
        PatientDoctorInfoDTO patientDoctorInfoDTO = getPatientDoctorInfo(request);

        entity.setUcDoctorId(patientDoctorInfoDTO.getUcDoctorId());
        entity.setUcPatientId(patientDoctorInfoDTO.getUcPatientId());
        entity.setWritingProfileId(patientDoctorInfoDTO.getPatientProfileId());
        entity.setWritingName(patientDoctorInfoDTO.getPatientProfileName());
        entity.setWritingFirstNamePinyin(patientDoctorInfoDTO.getPatientProfileFirstNamePinyin());

        // 保存量表测评来源
        entity.setScaleEvaluationSource(request.getScaleEvaluationSource());

        scaleCenterResultService.saveOrUpdate(entity);
        return entity;
    }

    /**
     * 获取患者医生信息
     */
    private PatientDoctorInfoDTO getPatientDoctorInfo(ScaleCenterRecordFillRequest request) {
        Long doctorId = ObjectUtil.defaultIfNull(request.getDoctorId(), 0L);
        Long patientId = request.getPatientId();

        if (ObjectUtil.isNull(patientId)) {
            log.info("患者信息为空, 填写失败, scaleResultId:{}", request.getScaleResultId());
            throw new BusinessException("患者信息为空，填写失败");
        }

        // 获取患者信息
        PatientEntity patientEntity = patientService.getById(patientId);
        if (ObjectUtil.isNull(patientEntity)) {
            log.error("患者信息查询不到, patientId:{}", patientId);
            throw new BusinessException("患者信息查询不到");
        }

        // 获取医生信息
        DoctorEntity doctorEntity = doctorService.getById(doctorId);
        Long ucDoctorId = ObjectUtil.isNull(doctorEntity) || ObjectUtil.isNull(doctorEntity.getUcUserId()) ? 0L : doctorEntity.getUcUserId();
        Long ucPatientId = patientEntity.getUcUserId();

        // 获取就诊人信息
        PatientProfileBusinessDTO profileBusinessDTO = new PatientProfileBusinessDTO();
        profileBusinessDTO.setUcDoctorId(ucDoctorId);
        profileBusinessDTO.setUcPatientId(ucPatientId);
        profileBusinessDTO.setSortType(PatientProfileBusinessDTO.SORT_TYPE_SELF);

        PatientProfileCommonVO patientProfileInfo = patientRemotePlus.getBusinessPatientProfileInfo(profileBusinessDTO);
        if (ObjectUtil.isNull(patientProfileInfo)) {
            log.error("查询不到就诊人信息, scaleResultId:{}", request.getScaleResultId());
            throw new BusinessException("查询不到就诊人信息");
        }

        return PatientDoctorInfoDTO.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .patientProfileId(patientProfileInfo.getPatientProfileId())
                .patientProfileName(patientProfileInfo.getPatientProfileName())
                .patientProfileFirstNamePinyin(PinyinUtil.getFirstLetter(patientProfileInfo.getPatientProfileName(), "").toUpperCase())
                .build();
    }

    /**
     * 发送量表中心量表IM卡片
     */
    private void sendScaleCenterImCard(ScaleCenterRecordFillRequest request, ScaleCenterResultEntity entity) {
        // IM卡片过来的，需要发送卡片，需要知道对应的发送时间
        ScaleCenterSendEntity scaleCenterSendEntity = scaleCenterSendService.queryScaleCenterSendByScaleResultId(request.getScaleResultId());
        if (ObjectUtil.isNull(scaleCenterSendEntity)) {
            log.error("查询不到发送量表记录，scaleResultId:{}", request.getScaleResultId());
            throw new BusinessException("查询不到发送量表记录");
        }
        Date sendTime = scaleCenterSendEntity.getCreatedAt();
        // 发送患者填写IM卡片
        List<ScaleCenterEntity> scaleCenterEntityList = scaleCenterBaseService.queryScaleSimpleInfoByIds(Collections.singletonList(request.getScaleCenterId()), ScaleCenterStatusEnum.ENABLE.getValue());
        if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
            log.error("表单不存在, scaleCenterId:{}", request.getScaleCenterId());
            throw new BusinessException("表单不存在");
        }
        ScaleCenterEntity scaleCenterEntity = scaleCenterEntityList.get(0);
        log.info("填写量表，推送IM消息卡片");
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getById(scaleCenterEntity.getScaleId());
        if (Objects.isNull(formDetailResponse)) {
            throw new BusinessException("表单不存在");
        }
        SurveyResultSendBO surveyResultSendBO = SurveyResultSendBO.builder()
                .doctorId(request.getDoctorId())
                .patientId(request.getPatientId())
                .formSendId(entity.getId())
                .formRecordId(scaleCenterEntity.getScaleId())
                .formSendTime(sendTime)
                .formSubmitTime(entity.getChangedAt())
                .formTitle(formDetailResponse.getFormName())
                .formUrl(String.format(customFormConfig.getCustomFormFillDetailUrl(), scaleCenterEntity.getScaleId(), request.getScaleResultId()))
                .sendType(4)
                .formResult("见随访详情")
                .build();
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(String.valueOf(entity.getUcPatientId()));
        customMessageDTO.setDoctorId(entity.getUcDoctorId());
        customMessageDTO.setPatientId(entity.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType());
        //参数拼接
        String jsonString = JSONObject.toJSONString(surveyResultSendBO);
        Map<String, Object> map = JSONObject.parseObject(jsonString, Map.class);
        Map<String, Object> settingBodyMap = buildImMsgSettingBodyMap();
        map.putAll(settingBodyMap);
        customMessageDTO.setData(map);
        customMessageDTO.setExtension(buildImMsgSettingExtMap());
        imRemotePlus.sendCustomMessageAndExtWithPatientDoctor(customMessageDTO);
    }

    /**
     * 红点提醒展示配置
     */
    private Map<String, Object> buildImMsgSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting()),
                Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting())
        );
    }

    /**
     * 红点提醒额外配置（为了入库）
     */
    private Map<String, Object> buildImMsgSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting());
        return extMap;
    }

    /**
     * 更新随访计划相关数据
     *
     * @param scaleCenterVO
     * @param entity
     */
    private void handleRelatedFollowupInfo(ScaleCenterVO scaleCenterVO, ScaleCenterResultEntity entity) {
        ScaleCenterResultEntity.ExtraInfo extraInfo = entity.getExtraInfo();
        if (ObjectUtil.isNull(extraInfo)) {
            log.info("没有额外信息字段，没有关联到随访, 不需要处理关联随访关系");
            return;
        }
        Long adPlanId = extraInfo.getAdPlanId();
        if (ObjectUtil.isNull(adPlanId)) {
            log.info("没有随访计划ID字段，没有关联到随访, 不需要处理关联随访关系, extraInfo:{}", extraInfo);
            return;
        }
        FollowupContentInfo contentInfo = new FollowupContentInfo()
                .setBusinessType(3)
                .setBusinessName("随访量表")
                .setExtra(scaleCenterVO.getScaleName())
                .setBusinessId(entity.getScaleCenterId())
                // 根据url获取回答后的url
                .setResult(String.format(customFormConfig.getCustomFormFillDetailUrl(), scaleCenterVO.getScaleId(), entity.getScaleResultId()))
                .setBusinessUrl(scaleCenterVO.getScaleUrl())
                .setCommitFlag(YesNoEnum.YES.getValue())
                .setCommitTime(new Date())
                .setCommitAccountType(UserUtil.getRole())
                .setCommitUserId(UserUtil.getUserId())
                .setSubBusinessType(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        UpdateFollowupResultDTO dto = new UpdateFollowupResultDTO()
                .setFollowupType(0)
                .setFuPlanRelationId(adPlanId)
                .setFollowupContentInfo(contentInfo);
        CommonResponse<Void> response = followupServiceApi.updateAllFollowUpResult(dto);
        log.info("处理量表关联随访结果, scaleResultId:{}, result:{}", entity.getScaleResultId(), response);
    }

    @Override
    public ScaleCenterRecordFillVO fillScaleCenterRecordDetail(Long scaleCenterId, Long scaleResultId) {
        if (ObjectUtil.isNull(scaleResultId)) {
            return null;
        }
        ScaleCenterRecordFillVO scaleCenterRecordFillVO = new ScaleCenterRecordFillVO();

        // 查询推药结果（状态为未申请状态，需要展示推荐药品）
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        if (ObjectUtil.isNull(formFillDetailResponse)) {
            log.error("未获取到表单填写结果, scaleResultId: {}", scaleResultId);
            return null;
        }

        // 处理温暖文案和推荐原因AI
        dealWarmContentAndRecommendReasonAi(scaleCenterId, scaleResultId, scaleCenterRecordFillVO);

        // 判断是否需要推荐药品
        if (shouldPushDrugs(formFillDetailResponse)) {
            // 符合规则，进行推药
            ScaleCenterPushDrugVO pushDrugVO = buildScaleCenterPushDrugVO(scaleCenterId);
            if (ObjectUtil.isNull(pushDrugVO)) {
                // 推药结果为空，不进行推药
                scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
                return scaleCenterRecordFillVO;
            }
            // 赋值关联推荐药品
            scaleCenterRecordFillVO.setScaleCenterPushDrugVO(pushDrugVO);
        } else {
            // 不符合规则，不进行推药
            scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
            return scaleCenterRecordFillVO;
        }

        // 查询预病历
        List<SimpleAdvanceMedicalRecordInfoVO> simpleAdvanceMedicalRecordInfoVOList = recomFeignPlus.getAdvanceByScaleResultIds(Collections.singletonList(scaleResultId));
        if (CollectionUtil.isEmpty(simpleAdvanceMedicalRecordInfoVOList)) {
            // 说明还没有申请购买，所以状态是 1-未申请
            scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.NOT_APPLY.getValue());
            scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
            log.warn("查询预病历详情失败，还未申请购买药品，scaleResultId:{}", scaleResultId);
            return scaleCenterRecordFillVO;
        }
        // 量表测评预病历（已经申请了）
        SimpleAdvanceMedicalRecordInfoVO simpleAdvanceMedicalRecordInfoVO = simpleAdvanceMedicalRecordInfoVOList.get(0);
        scaleCenterRecordFillVO.setSimpleAdvanceMedicalRecordInfoVO(simpleAdvanceMedicalRecordInfoVO);

        // 查询量表结果信息（药品/就诊人信息展示，申请过后都需要展示结果信息）
        // 查询购买人信息
        Long writingProfileId = simpleAdvanceMedicalRecordInfoVO.getPatientProfileId();
        PatientProfileListCommonDTO dto = new PatientProfileListCommonDTO();
        dto.setPatientProfileIds(Collections.singletonList(writingProfileId));
        List<PatientProfileCommonVO> patientProfileCommonVOList = patientFeignClientPlus.listPatientProfileCommonBatch(dto);
        if (CollectionUtil.isEmpty(patientProfileCommonVOList)) {
            log.error("未查询到购买人信息, scaleResultId:{}", scaleResultId);
            return null;
        }
        PatientProfileCommonVO patientProfileCommonVO = patientProfileCommonVOList.get(0);
        // 赋值购买人信息
        ScaleCenterResultBuyVO bugVO = new ScaleCenterResultBuyVO();
        bugVO.setPatientName(patientProfileCommonVO.getPatientProfileName());
        bugVO.setPatientAge(patientProfileCommonVO.getAge());
        bugVO.setPatientGender(patientProfileCommonVO.getGender());
        // 赋值患者头像信息
        Long ucPatientId = patientProfileCommonVO.getUcPatientId();
        PatientVO patientVO = patientRemotePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("未查询到患者信息, scaleResultId:{}", scaleResultId);
            return null;
        }
        bugVO.setPatientHeadUrl(patientVO.getHeadUrl());
        // 赋值购买药品信息以及申请时间
        bugVO.setBuyMedicineDetailVOList(simpleAdvanceMedicalRecordInfoVO.getMedicineDetailVOList());
        bugVO.setApplyTime(simpleAdvanceMedicalRecordInfoVO.getCreatedAt());
        // 赋值关联购买结果信息
        scaleCenterRecordFillVO.setScaleCenterResultBuyVO(bugVO);

        // 判断量表测评预病历状态
        ScaleCenterResultGroupVO scaleCenterResultGroupVO = new ScaleCenterResultGroupVO();
        Integer recordState = simpleAdvanceMedicalRecordInfoVO.getRecordState();
        Long ucDoctorId = simpleAdvanceMedicalRecordInfoVO.getUcDoctorId();
        // 获取群聊消息
        String groupId = imRemotePlus.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        // 获取医生信息
        DoctorEntity doctorEntity = doctorService.getDoctorByUcUserId(ucDoctorId);
        if (ObjectUtil.equals(AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue(), recordState)) {
            // 待确认状态（医生还未审核）
            scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.AFTER_SUBMIT.getValue());
        } else if (ObjectUtil.equals(AdvanceMedicalRecordStateEnum.CONFIRMED.getValue(), recordState)) {
            // 已确认状态（后续需要判断治疗方案的状态，购买状态以及是否失效）
            // 还需要判断一下处方药师审核中的情况，该状态也是待确认状态
            if (StrUtil.isEmpty(simpleAdvanceMedicalRecordInfoVO.getPrescriptionSn())) {
                // 未审核通过，未有关联关系，展示审核中状态
                scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.AFTER_SUBMIT.getValue());
                scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
                return scaleCenterRecordFillVO;
            }
            String parentSn = simpleAdvanceMedicalRecordInfoVO.getPrescriptionSn();
            // 查询父处方信息，看审核情况
            PrescriptionInstanceRelationResponse response = queryInstanceRelationResponse(parentSn);
            if (ObjectUtil.isNull(response)) {
                return null;
            }
            if (ObjectUtil.equals(0, response.getSendState())) {
                // 未审核通过，展示审核中状态
                scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.AFTER_SUBMIT.getValue());
                scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
                return scaleCenterRecordFillVO;
            }
            // 审核通过
            // 说明以及开方（有对应的父处方SN、购买状态）
            scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.HANDLE_PRE_MEDICAL_RECORD.getValue());
            // 判断治疗方案状态，是否失效 / 是否已购买
            if (ObjectUtil.equals(BdAccompanyRecomStatusEmun.ALL_PURCHASE.getCode(), simpleAdvanceMedicalRecordInfoVO.getBuyState())) {
                // 已购买
                scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.PAID.getValue());
                scaleCenterResultGroupVO.setGroupId(groupId);
                scaleCenterResultGroupVO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                scaleCenterResultGroupVO.setDoctorName(doctorEntity.getName());
            } else if (ObjectUtil.equals(BdAccompanyRecomStatusEmun.INVALID.getCode(), simpleAdvanceMedicalRecordInfoVO.getBuyState())
                    || ObjectUtil.equals(BdAccompanyRecomStatusEmun.CANCELED.getCode(), simpleAdvanceMedicalRecordInfoVO.getBuyState())) {
                // 已作废 / 已失效
                scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.INVALID_PRESCRIPTION.getValue());
            }
        } else if (ObjectUtil.equals(AdvanceMedicalRecordStateEnum.REJECT.getValue(), recordState)) {
            // 驳回状态（医生取消预病历）
            scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.CANCEL_PRE_MEDICAL_RECORD.getValue());
            scaleCenterResultGroupVO.setGroupId(groupId);
            scaleCenterResultGroupVO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            scaleCenterResultGroupVO.setDoctorName(doctorEntity.getName());
        } else if (ObjectUtil.equals(AdvanceMedicalRecordStateEnum.LOSE_EFFICACY.getValue(), recordState)) {
            // 失效状态（医生超时未处理预病历）
            scaleCenterRecordFillVO.setScaleResultSceneStatus(ScaleCenterResultSceneStatusEnum.TIMEOUT_PRE_MEDICAL_RECORD.getValue());
            scaleCenterResultGroupVO.setGroupId(groupId);
            scaleCenterResultGroupVO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            scaleCenterResultGroupVO.setDoctorName(doctorEntity.getName());
        }
        // 赋值关联群组
        scaleCenterRecordFillVO.setScaleCenterResultGroupVO(scaleCenterResultGroupVO);
        // 赋值关联关联填写结果场景
        scaleCenterRecordFillVO.buildScaleCenterResultSceneVO();
        return scaleCenterRecordFillVO;
    }

    private void dealWarmContentAndRecommendReasonAi(Long scaleCenterId, Long scaleResultId, ScaleCenterRecordFillVO scaleCenterRecordFillVO) {
        try {
            // 查询AI话术（是否已经生成过了）
            ScaleCenterResultAiEntity scaleCenterResultAiEntity = scaleCenterResultAiService.queryAiResultByScaleResultId(scaleResultId);
            if (ObjectUtil.isNull(scaleCenterResultAiEntity)) {
                // 没有生成过，需要生成
                ScaleCenterResultEntity scaleCenterResultEntity = scaleCenterResultService.queryScaleResultByScaleResultIdAndStatus(scaleResultId, ScaleStatusEnum.WRITE.getValue());
                if (ObjectUtil.isNull(scaleCenterResultEntity)) {
                    log.error("未获取到填写结果, scaleResultId: {}", scaleResultId);
                    return;
                }
                String scaleCenterFillResult = aiAssistantFeignPlus.call("", scaleCenterResultEntity.getUcPatientId(),
                        scaleCenterResultEntity.getUcDoctorId(), "", "scaleCenterFillResult");
                if (StrUtil.isEmpty(scaleCenterFillResult)) {
                    log.error("未获取到AI话术, scaleResultId: {}", scaleResultId);
                    return;
                }
                // 解析AI话术
                ScaleCenterResultAiVO scaleCenterResultAiVO = JSONUtil.toBean(scaleCenterFillResult, ScaleCenterResultAiVO.class);
                scaleCenterRecordFillVO.setScaleCenterResultAiVO(scaleCenterResultAiVO);

                // 插入数据（后续直接获取）
                scaleCenterResultAiEntity = new ScaleCenterResultAiEntity();
                scaleCenterResultAiEntity.setScaleCenterId(scaleCenterId);
                scaleCenterResultAiEntity.setScaleResultId(scaleResultId);
                if (StrUtil.isNotEmpty(scaleCenterResultAiVO.getWarmContent())) {
                    scaleCenterResultAiEntity.setWarmContentStatus(YesNoEnum.YES.getValue());
                    scaleCenterResultAiEntity.setWarmContent(scaleCenterResultAiVO.getWarmContent());
                }
                if (StrUtil.isNotEmpty(scaleCenterResultAiVO.getDrugRecommendReason())) {
                    scaleCenterResultAiEntity.setDrugRecommendStatus(YesNoEnum.YES.getValue());
                    scaleCenterResultAiEntity.setDrugRecommendReason(scaleCenterResultAiVO.getDrugRecommendReason());
                }
                scaleCenterResultAiService.save(scaleCenterResultAiEntity);

            } else {
                // 查询到AI话术
                ScaleCenterResultAiVO scaleCenterResultAiVO = new ScaleCenterResultAiVO();
                if (ObjectUtil.equals(YesNoEnum.YES.getValue(), scaleCenterResultAiEntity.getWarmContentStatus())) {
                    // 温暖话术
                    scaleCenterResultAiVO.setWarmContent(scaleCenterResultAiEntity.getWarmContent());
                }
                if (ObjectUtil.equals(YesNoEnum.YES.getValue(), scaleCenterResultAiEntity.getDrugRecommendStatus())) {
                    // 推荐理由
                    scaleCenterResultAiVO.setDrugRecommendReason(scaleCenterResultAiEntity.getDrugRecommendReason());
                }
                scaleCenterRecordFillVO.setScaleCenterResultAiVO(scaleCenterResultAiVO);
            }
        } catch (Exception e) {
            log.error("处理AI话术异常, scaleResultId: {}", scaleResultId, e);
        }
    }

    private PrescriptionInstanceRelationResponse queryInstanceRelationResponse(String parentSn) {
        List<PrescriptionInstanceRelationResponse> relationResponses = recomFeignPlus.listByInstanceSnList(Collections.singleton(parentSn));
        if (CollectionUtil.isEmpty(relationResponses)) {
            log.error("未查询到父处方信息, parentSn:{}", parentSn);
            return null;
        }
        Map<String, PrescriptionInstanceRelationResponse> instanceRelationMap = relationResponses.stream().collect(Collectors.toMap(PrescriptionInstanceRelationResponse::getInstanceSn, response -> response, (v1, v2) -> v1));
        if (MapUtil.isEmpty(instanceRelationMap)) {
            log.error("父处方信息转换Map失败, parentSn:{}", parentSn);
            return null;
        }
        PrescriptionInstanceRelationResponse response = instanceRelationMap.get(parentSn);
        if (ObjectUtil.isNull(response)) {
            log.error("未查询到父处方信息, parentSn:{}", parentSn);
            return null;
        }
        return response;
    }

    /**
     * 判断是否需要推荐药品
     */
    private boolean shouldPushDrugs(FormFillDetailResponse formFillDetailResponse) {
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(formFillDetailResponse.getFillJson());
        // isPushDrugs 量表中心定义的判断推药字段，规则目前由前端在量表中心进行配置，返回是否推药标识，后端直接返回推药的配置即可
        Object isPushDrugsRaw = jsonObject.get("isPushDrugs");
        return ObjectUtil.isNotNull(isPushDrugsRaw) && Boolean.parseBoolean(isPushDrugsRaw.toString());
    }

    /**
     * 构建药品推荐VO
     */
    private ScaleCenterPushDrugVO buildScaleCenterPushDrugVO(Long scaleCenterId) {
        // 推药主表数据
        ScaleCenterPushDrugEntity scaleCenterPushDrugEntity = scaleCenterPushDrugService.queryScaleCenterPushDrugByScaleCenterId(scaleCenterId);
        if (ObjectUtil.isNull(scaleCenterPushDrugEntity)) {
            log.info("该量表没有对应的推药配置, scaleCenterId:{}", scaleCenterId);
            return null;
        }

        // 推荐药品关联药品数据
        List<ScaleCenterDrugSettingEntity> scaleCenterDrugSettingEntityList = scaleCenterDrugSettingService.queryScaleCenterDrugSettingByScaleCenterId(scaleCenterId);
        if (CollectionUtil.isEmpty(scaleCenterDrugSettingEntityList)) {
            log.info("该量表没有关联推荐药品配置, scaleCenterId:{}", scaleCenterId);
            return null;
        }

        // 校验推荐方是否是正常状态（上架 / 药品有效）
        List<Long> combinationIdList = scaleCenterDrugSettingEntityList.stream().map(ScaleCenterDrugSettingEntity::getCombinationId).distinct().collect(Collectors.toList());
        Boolean combinationStatusFlag = recomFeignPlus.checkCombinationStatus(combinationIdList);
        if (!combinationStatusFlag) {
            // 推荐方状态异常
            log.info("该量表关联推荐方已下架, scaleCenterId:{}, combinationIdList:{}", scaleCenterId, combinationIdList);
            return null;
        }

        // 构建响应
        ScaleCenterPushDrugVO scaleCenterPushDrugVO = new ScaleCenterPushDrugVO();
        scaleCenterPushDrugVO.setScaleCenterId(scaleCenterId);
        scaleCenterPushDrugVO.setPushDrugTitle(scaleCenterPushDrugEntity.getPushDrugTitle());
        scaleCenterPushDrugVO.setDiagnosisVOList(scaleCenterPushDrugEntity.getDiagnosisInfo());
        scaleCenterPushDrugVO.setChineseDiagnosisVOList(scaleCenterPushDrugEntity.getChineseDiagnosisInfo());
        scaleCenterPushDrugVO.setScaleCenterDrugSettingVOList(buildDrugSettingVOList(scaleCenterDrugSettingEntityList));

        return scaleCenterPushDrugVO;
    }

    /**
     * 构建药品设置VO列表
     */
    private List<ScaleCenterDrugSettingVO> buildDrugSettingVOList(List<ScaleCenterDrugSettingEntity> drugSettingList) {
        if (CollectionUtil.isEmpty(drugSettingList)) {
            return Lists.newArrayList();
        }

        List<String> codeList = drugSettingList.stream().map(ScaleCenterDrugSettingEntity::getBusinessCode).distinct().collect(Collectors.toList());

        // 查询各个skuCode or prescriptionSn对应的详情数据
        Map<String, CheckPrescriptionOrSkuInfoVO> skuInfoMap = recomFeignPlus.getPrescriptionInfoOrSkuInfoMap(codeList);

        List<ScaleCenterDrugSettingVO> result = new ArrayList<>();

        drugSettingList.forEach(setting -> {
            ScaleCenterDrugSettingVO vo = BeanUtil.copyProperties(setting, ScaleCenterDrugSettingVO.class);
            CheckPrescriptionOrSkuInfoVO infoVO = skuInfoMap.get(setting.getBusinessCode());

            // 获取对应价格进行赋值
            if (ObjectUtil.isNotNull(infoVO)) {
                if (ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), setting.getBusinessType())) {
                    PrescriptionVO prescriptionVO = infoVO.getPrescriptionVO();
                    if (ObjectUtil.isNotNull(prescriptionVO)) {
                        ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
                        vo.setBusinessPrice(chinesePrescriptionInfo.getPrice());
                    }
                } else {
                    MedicineDetailInfoDTO skuInfoVO = infoVO.getSkuInfoVO();
                    if (ObjectUtil.isNotNull(skuInfoVO)) {
                        vo.setBusinessPrice(BigDecimalUtil.F2Y(skuInfoVO.getPrice()));
                    }
                }
            }
            result.add(vo);
        });

        return result;
    }

    @Override
    public void saveScaleCenterClickEventTrace(ScaleCenterClickEventTraceRequest request) {
        log.info("量表测评模块点击埋点，scaleCenterClickEventTraceRequest:{}", JSONObject.toJSONString(request));
        if (ObjectUtil.isNull(request) || ObjectUtil.isNull(request.getScaleCenterId()) || ObjectUtil.isNull(request.getClickSceneType())) {
            return;
        }
        Integer clickSceneType = request.getClickSceneType();
        ScaleCenterClickSceneEnum scaleCenterClickSceneEnum = ScaleCenterClickSceneEnum.getByValue(clickSceneType);
        switch (scaleCenterClickSceneEnum) {
            case INTRODUCTION_PAGE:
                eventTraceSDK.preSaveBusinessEventRecord(new ScaleCenterClickSceneIntroductionTraceEvent(), new ScaleCenterClickRecordFactory(request, scaleCenterBaseService, patientRemotePlus));
                break;
            case DETAIL_PAGE:
                eventTraceSDK.preSaveBusinessEventRecord(new ScaleCenterClickSceneDetailTraceEvent(), new ScaleCenterClickRecordFactory(request, scaleCenterBaseService, patientRemotePlus));
                break;
            default:
                break;
        }
    }

    @Override
    public ScaleCenterResultVO queryScaleResultById(Long scaleResultId) {
        if (ObjectUtil.isNull(scaleResultId)) {
            return null;
        }
        List<ScaleCenterResultEntity> scaleCenterResultEntityList = scaleCenterResultService.queryScaleResultByScaleResultIdList(Collections.singletonList(scaleResultId));
        if (CollectionUtil.isEmpty(scaleCenterResultEntityList)) {
            return null;
        }
        ScaleCenterResultEntity scaleCenterResultEntity = scaleCenterResultEntityList.get(0);
        Long scaleCenterId = scaleCenterResultEntity.getScaleCenterId();
        // 通过量表中心查询详情
        ScaleCenterVO scaleCenterVO = scaleCenterBaseService.queryScaleCenterDetailByScaleCenterId(scaleCenterId);
        if (ObjectUtil.isNull(scaleCenterVO)) {
            return null;
        }
        // 处理新量表中心结构
        ScaleCenterResultVO scaleCenterResultVO = BeanUtil.copyProperties(scaleCenterResultEntity, ScaleCenterResultVO.class);

        // 赋值量表基本信息
        scaleCenterResultVO.setScaleId(scaleCenterVO.getScaleId());
        scaleCenterResultVO.setScaleType(scaleCenterVO.getScaleType());
        scaleCenterResultVO.setScaleName(scaleCenterVO.getScaleName());
        scaleCenterResultVO.setSelfDesignName(scaleCenterVO.getSelfDesignName());

        return scaleCenterResultVO;
    }

    @Override
    public List<ScaleCenterEntity> queryAllScaleCenterList() {
        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }


    @Override
    public ScaleCenterFillVO queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(Long ucDoctorId, Long ucPatientId) {
        log.info("根据医患关系查询最近一次填写记录, ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);

        // 参数校验
        if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(ucPatientId)) {
            log.error("医患关系ID不能为空, ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
            return null;
        }

        try {
            // 1. 查询最近一次填写记录
            ScaleCenterResultEntity scaleCenterResultEntity = scaleCenterResultService.queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(ucDoctorId, ucPatientId);
            if (ObjectUtil.isNull(scaleCenterResultEntity)) {
                log.error("未找到患者的量表填写记录, ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
                return null;
            }

            // 2. 查询量表基本信息
            ScaleCenterEntity scaleCenterEntity = scaleCenterBaseService.queryScaleSimpleInfoById(scaleCenterResultEntity.getScaleCenterId());
            if (ObjectUtil.isNull(scaleCenterEntity)) {
                log.error("未找到对应的量表信息, scaleCenterId:{}", scaleCenterResultEntity.getScaleCenterId());
                return null;
            }

            // 3. 构建基础VO对象
            ScaleCenterFillVO scaleCenterFillVO = buildBaseScaleCenterFillVO(scaleCenterResultEntity, scaleCenterEntity);

            // 4. 处理表单填写结果
            processFormFillResult(scaleCenterResultEntity, scaleCenterFillVO);

            return scaleCenterFillVO;

        } catch (Exception e) {
            log.error("查询患者量表填写记录异常, ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId, e);
            return null;
        }
    }

    /**
     * 构建基础量表填写VO信息
     */
    private ScaleCenterFillVO buildBaseScaleCenterFillVO(ScaleCenterResultEntity resultEntity,
                                                         ScaleCenterEntity centerEntity) {
        return ScaleCenterFillVO.builder()
                .scaleCenterId(resultEntity.getScaleCenterId())
                .scaleId(centerEntity.getScaleId())
                .scaleName(centerEntity.getScaleName())
                .scaleIntroduceInfoVOList(parseScaleIntroduction(centerEntity.getScaleIntroduction()))
                .build();
    }

    /**
     * 解析量表介绍信息
     */
    private List<ScaleIntroduceInfoVO> parseScaleIntroduction(String scaleIntroduction) {
        if (StrUtil.isBlank(scaleIntroduction)) {
            return Lists.newArrayList();
        }
        try {
            // 注意！！！从数据库解析到会变成三个反斜杠，导致正常解析失败
            String cleanedJson = scaleIntroduction.replace("\\\"", "\"");
            return JSONUtil.toList(cleanedJson, ScaleIntroduceInfoVO.class);
        } catch (Exception e) {
            log.error("解析量表介绍信息失败, scaleIntroduction: {}", scaleIntroduction, e);
            return Lists.newArrayList();
        }
    }

    /**
     * 处理表单填写结果
     */
    private void processFormFillResult(ScaleCenterResultEntity resultEntity, ScaleCenterFillVO fillVO) {
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(resultEntity.getScaleResultId());

        if (ObjectUtil.isNull(formFillDetailResponse)) {
            log.error("未获取到表单填写结果, scaleResultId: {}", resultEntity.getScaleResultId());
            return;
        }

        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(formFillDetailResponse.getFillJson());

        // 处理得分标准
        processScoreInfo(jsonObject, fillVO);

        // 处理测评结果
        processEvaluationResult(jsonObject, fillVO);

        // 处理药品推荐逻辑
        processDrugRecommendation(jsonObject, fillVO, resultEntity.getScaleCenterId());
    }

    /**
     * 处理得分标准信息
     */
    private void processScoreInfo(cn.hutool.json.JSONObject jsonObject, ScaleCenterFillVO fillVO) {
        Object resultInterpretationRaw = jsonObject.get("resultInterpretation");
        if (ObjectUtil.isNotNull(resultInterpretationRaw)) {
            try {
                fillVO.setScaleScoreInfo(resultInterpretationRaw.toString());
            } catch (Exception e) {
                log.error("解析得分标准信息失败", e);
            }
        }
    }

    /**
     * 处理测评结果
     */
    private void processEvaluationResult(cn.hutool.json.JSONObject jsonObject, ScaleCenterFillVO fillVO) {
        ScaleFillResultVO scaleFillResultVO = new ScaleFillResultVO();

        // 处理测评结果列表
        Object evaluationResultListRaw = jsonObject.get("evaluationResults");
        if (ObjectUtil.isNotNull(evaluationResultListRaw)) {
            try {
                JSONArray jsonArray = JSONUtil.parseArray(evaluationResultListRaw);
                List<ScaleFillResultVO.EvaluationResult> evaluationResults = new ArrayList<>();

                for (int i = 0; i < jsonArray.size(); i++) {
                    cn.hutool.json.JSONObject item = jsonArray.getJSONObject(i);
                    // 使用 BeanUtil 进行属性拷贝
                    ScaleFillResultVO.EvaluationResult evaluationResult = JSONUtil.toBean(item, ScaleFillResultVO.EvaluationResult.class);
                    evaluationResults.add(evaluationResult);
                }
                scaleFillResultVO.setEvaluationResults(evaluationResults);
            } catch (Exception e) {
                log.error("解析测评结果列表失败", e);
            }
        }

        // 处理总分
        Object totalScoreRaw = jsonObject.get("totalScore");
        if (ObjectUtil.isNotNull(totalScoreRaw)) {
            scaleFillResultVO.setTotalScore(totalScoreRaw.toString());
        }

        fillVO.setScaleFillResultVO(scaleFillResultVO);
    }

    /**
     * 处理药品推荐逻辑
     */
    private void processDrugRecommendation(cn.hutool.json.JSONObject jsonObject, ScaleCenterFillVO fillVO, Long scaleCenterId) {
        // isPushDrugs 量表中心定义的判断推药字段，规则目前由前端在量表中心进行配置，返回是否推药标识，后端直接返回推药的配置即可
        Object isPushDrugsRaw = jsonObject.get("isPushDrugs");
        boolean isPushDrugs = ObjectUtil.isNotNull(isPushDrugsRaw) && Boolean.parseBoolean(isPushDrugsRaw.toString());

        fillVO.setRecommendDrug(isPushDrugs);

        if (isPushDrugs) {
            List<ScaleCenterDrugSettingEntity> drugSettingEntities = scaleCenterDrugSettingService.queryScaleCenterDrugSettingByScaleCenterId(scaleCenterId);
            fillVO.setScaleCenterDrugSettingVOList(buildDrugSettingVOList(drugSettingEntities));
        } else {
            fillVO.setScaleCenterDrugSettingVOList(Lists.newArrayList());
        }
    }
}
