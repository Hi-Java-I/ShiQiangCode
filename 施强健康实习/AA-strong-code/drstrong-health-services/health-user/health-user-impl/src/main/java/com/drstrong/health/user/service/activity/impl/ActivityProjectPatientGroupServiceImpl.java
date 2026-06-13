package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PhaseStatusEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.user.dao.ActivityProjectPatientGroupDao;
import com.drstrong.health.user.dto.PatientFollowDTO;
import com.drstrong.health.user.dto.PatientFollowPhaseDetailDTO;
import com.drstrong.health.user.dto.request.PatientFollowConditionRequest;
import com.drstrong.health.user.dto.request.PatientPhaseQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityPhaseExecuteRuleRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.entity.ActivityProjectPatientGroupEntity;
import com.drstrong.health.user.enums.ActivityBindStatusEnum;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.remote.*;
import com.drstrong.health.user.service.activity.IActivityProjectOrgGroupService;
import com.drstrong.health.user.service.activity.IActivityProjectPatientGroupService;
import com.drstrong.health.user.service.activity.IPatientFollowupPhaseService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.activity.*;
import com.drstrong.health.user.vo.contract.UserItemActionProcessEventContent;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName ObservationActivityGroupServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/13 10:02
 */
@Service
@Slf4j
public class ActivityProjectPatientGroupServiceImpl extends ServiceImpl<ActivityProjectPatientGroupDao, ActivityProjectPatientGroupEntity> implements IActivityProjectPatientGroupService {

    @Autowired
    private PatientRemotePlus patientRemotePlus;

    @Autowired
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private IDoctorService doctorService;

    @Autowired
    private BdRemotePlus bdRemotePlus;

    @Autowired
    private ActivityProjectPatientGroupDao activityProjectPatientGroupDao;

    @Autowired
    private IActivityProjectOrgGroupService activityProjectOrgGroupService;

    @Autowired
    private IPatientFollowupPhaseService patientFollowupPhaseService;

    @Autowired
    private EventActionProcessPlus eventActionProcessPlus;

    @Autowired
    private AssistantRemotePlus assistantRemotePlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private CureRemotePlus cureRemotePlus;

    @Resource
    private IProjectPatientInfoService projectPatientInfoService;

    @Value("${health.user.activity.project.selectAllBd:1}")
    private String selectAllBd;

    @Value("#{'${project.diagnosisGroup.show:}'.split(',')}")
    private List<String> diagnosisGroupShowList;

    @Override
    public List<ActivityProjectPatientGroupSimpleVO> getPatientGroupPost(ActivityProjectPatientGroupQueryRequest queryDTO) {
        if (Objects.isNull(queryDTO)) {
            return new ArrayList<>();
        }
        List<ActivityProjectPatientGroupEntity> observationPatientGroups = this.list(Wrappers.<ActivityProjectPatientGroupEntity>lambdaQuery()
                .eq(queryDTO.getUcPatientId() != null, ActivityProjectPatientGroupEntity::getUcPatientId, queryDTO.getUcPatientId())
                .eq(queryDTO.getUcDoctorId() != null, ActivityProjectPatientGroupEntity::getUcDoctorId, queryDTO.getUcDoctorId())
                .eq(queryDTO.getProjectCode() != null, ActivityProjectPatientGroupEntity::getProjectCode, queryDTO.getProjectCode())
                .eq(queryDTO.getProjectId() != null, ActivityProjectPatientGroupEntity::getProjectId, queryDTO.getProjectId())
                .in(CollectionUtils.isNotEmpty(queryDTO.getProjectCodeList()),ActivityProjectPatientGroupEntity::getProjectCode, queryDTO.getProjectCodeList())
                .eq(ActivityProjectPatientGroupEntity::getPatientGroupStatus, 0)
                .eq(ActivityProjectPatientGroupEntity::getDeleteFlag, 0)
                .orderByDesc(ActivityProjectPatientGroupEntity::getId)
        );

        log.info("查询入组信息：count={}, queryDTO={}", observationPatientGroups.size(), JSON.toJSONString(queryDTO));
        List<ActivityProjectPatientGroupSimpleVO> observationPatientGroupSimpleVOS = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(observationPatientGroups)) {
            observationPatientGroupSimpleVOS = BeanUtil.copyToList(observationPatientGroups, ActivityProjectPatientGroupSimpleVO.class);
        }
        return observationPatientGroupSimpleVOS;
    }

    @Override
    public Long savePatientGroup(ActivityProjectPatientGroupSimpleVO saveSimple) {
        ActivityProjectPatientGroupEntity observationPatientGroup = BeanUtil.copyProperties(saveSimple, ActivityProjectPatientGroupEntity.class);
        boolean isSaved = this.save(observationPatientGroup);

        return isSaved ? observationPatientGroup.getId() : null;
    }

//
//    @Override
//    public PageResult<ActivityProjectGroupInfoVO> searchGroup(String name, String projectCode, Integer pageNum, Integer pageSize) {
//        //权限bd
//        ActivityProjectDoctorListVO activityProjectDoctorListVO = buildUcDoctorIdList(null, null);
//        //查询医生ID
//        List<Long> ucDoctorIds = activityProjectDoctorListVO.getUcDoctorId();
//        //患者名称查询
//        List<Long> ucPatientIds = buildUcPatientIdList(name, null);
//        if (CollectionUtils.isEmpty(ucDoctorIds) || CollectionUtils.isEmpty(ucPatientIds)) {
//            return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
//        }
//
//        int offset = (pageNum - 1) * pageSize;
//        List<ActivityProjectGroupInfoVO> groupList = activityProjectPatientGroupDao.getGroupStructure(name, projectCode, ucPatientIds, ucDoctorIds, offset, pageSize);
//
//        // 统计总数
//        int total = activityProjectPatientGroupDao.countGroupStructure(name, projectCode, ucPatientIds, ucDoctorIds);
//
//        return new PageResult<>(groupList, total, pageSize, pageNum);
//    }


    @Override
    public PageResult<ActivityProjectGroupInfoVO> searchGroup(String name, String projectCode, Integer pageNum, Integer pageSize) {
        //权限bd
        ActivityProjectDoctorListVO activityProjectDoctorListVO = buildUcDoctorIdList(null, null, projectCode, null);
        //查询医生ID
        List<Long> ucDoctorIds = activityProjectDoctorListVO.getUcDoctorId();

        if (StringUtils.isNotBlank(name)) {
            if (CollectionUtils.isEmpty(ucDoctorIds)){
                return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
            }

            //存在名称，连表查询，要求患者ucId满足或组名满足的都返回
            List<Long> ucPatientIds = buildUcPatientIdListWithDoctorList(name, null, projectCode, activityProjectDoctorListVO);
            PageResult<ActivityProjectGroupInfoVO> activityProjectGroupInfoVOPageResult = buildSearchGroup(name, projectCode, ucPatientIds, ucDoctorIds, pageNum, pageSize);
            if (CollectionUtils.isEmpty(activityProjectGroupInfoVOPageResult.getList())) {
                return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
            }
            //根据组id，查询患者数
            List<Long> groupIds = activityProjectGroupInfoVOPageResult.getList().stream().map(ActivityProjectGroupInfoVO::getId).distinct().collect(Collectors.toList());
            Map<Long, Integer> groupPatientCounts = this.getPatientCountsByGroupIdsAndDoctorIds(groupIds, ucDoctorIds);

            // 填充患者数到返回结果中
            activityProjectGroupInfoVOPageResult.getList().forEach(groupInfo -> {
                groupInfo.setPatientCount(groupPatientCounts.getOrDefault(groupInfo.getId(), 0));
            });
            return activityProjectGroupInfoVOPageResult;
        } else {
            //没有名称，根据projectCode分页查询组，获取组信息，然后根据医生列表获取每个组下的患者数
            PageResult<ActivityProjectOrgGroupSimpleVO> activityGroupByProjectCode = activityProjectOrgGroupService.getActivityGroupByProjectCode(projectCode, pageNum, pageSize);
            if (CollectionUtils.isEmpty(activityGroupByProjectCode.getList())) {
                return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
            }

            if (CollectionUtils.isEmpty(ucDoctorIds)) {
                List<ActivityProjectGroupInfoVO> result = new ArrayList<>();
                for (ActivityProjectOrgGroupSimpleVO group : activityGroupByProjectCode.getList()) {
                    ActivityProjectGroupInfoVO groupInfo = new ActivityProjectGroupInfoVO();
                    groupInfo.setId(group.getId());
                    groupInfo.setProjectId(group.getProjectId());
                    groupInfo.setOrgId(group.getOrgId());
                    groupInfo.setGroupName(group.getGroupName());
                    groupInfo.setGroupDescription(group.getGroupDescription());
                    groupInfo.setGroupStatus(group.getGroupStatus());
                    groupInfo.setPatientCount(0);
                    result.add(groupInfo);
                }
                return new PageResult<>(result, activityGroupByProjectCode.getTotalCount(), pageSize, pageNum);
            } else {
                //查询入组数据表，获取患者数
                List<Long> groupIds = activityGroupByProjectCode.getList().stream().map(ActivityProjectOrgGroupSimpleVO::getId).collect(Collectors.toList());
                Map<Long, Integer> groupPatientCounts = this.getPatientCountsByGroupIdsAndDoctorIds(groupIds, ucDoctorIds);
                List<ActivityProjectGroupInfoVO> result = new ArrayList<>();
                for (ActivityProjectOrgGroupSimpleVO group : activityGroupByProjectCode.getList()) {
                    ActivityProjectGroupInfoVO groupInfo = new ActivityProjectGroupInfoVO();
                    groupInfo.setId(group.getId());
                    groupInfo.setProjectId(group.getProjectId());
                    groupInfo.setOrgId(group.getOrgId());
                    groupInfo.setGroupName(group.getGroupName());
                    groupInfo.setGroupDescription(group.getGroupDescription());
                    groupInfo.setGroupStatus(group.getGroupStatus());
                    // 使用批量查询结果中的患者数
                    groupInfo.setPatientCount(groupPatientCounts.getOrDefault(group.getId(), 0));
                    result.add(groupInfo);
                }
                return new PageResult<>(result, activityGroupByProjectCode.getTotalCount(), pageSize, pageNum);
            }
        }
    }

    @Override
    public PageResult<ActivityProjectDoctorPatientInfoVO> searchPatientGroup(Long activityGroupId, String name, Integer getBadFlag, Integer status, Integer pageNum, Integer pageSize, String diagnosisGroupCode, Long doctorId) {
        // 1. 参数校验 & 获取项目信息
        ActivityProjectOrgGroupSimpleVO groupById = activityProjectOrgGroupService.getGroupById(activityGroupId);
        if (Objects.isNull(groupById)) {
            return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
        }
        // 2. 构建医生和患者ID列表
        // 权限bd
        ActivityProjectDoctorListVO activityProjectDoctorListVO = buildUcDoctorIdList(name, activityGroupId, groupById.getProjectCode(), doctorId);
        // 查询医生ID
        List<Long> ucDoctorIds = activityProjectDoctorListVO.getUcDoctorId();
        // 查询患者ID
        List<Long> ucPatientIds = buildUcPatientIdListWithDoctorList(name, activityGroupId, groupById.getProjectCode(),activityProjectDoctorListVO);

        // 3. 临观状态过滤，临观状态获取医患信息
        buildQueryDoctorPatientUcIdList(ucPatientIds, ucDoctorIds, getBadFlag, status, groupById.getProjectId(), activityGroupId);

        // 4. 权限控制判断医生端，患者为空则返回空；bd端，患者、医生为空则返回空
        if (AccountTypeEnum.isDoctor(UserUtil.getRole()) && CollectionUtils.isEmpty(ucPatientIds)) {
            return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
        }
        if (AccountTypeEnum.isAssistant(UserUtil.getRole()) && CollectionUtils.isEmpty(ucDoctorIds) && CollectionUtils.isEmpty(ucPatientIds)) {
            return new PageResult<>(Collections.emptyList(), 0, pageSize, pageNum);
        }

        // bd查询，且查询名称不为空，badFlag，Status都为空
        Boolean selectBdFlag = buildSelectBdFlag(UserUtil.getRole(), name, getBadFlag, status);
        //4.1 根据诊断组code获取诊断
        List<DiagnosisVO> diagnosis = assistantRemotePlus.getDiagnosisByDiagnosisGroupCode(diagnosisGroupCode);
        List<Long> diagnosisIds = diagnosis.stream().map(DiagnosisVO::getId).collect(Collectors.toList());
        // 5. 分页查询
        int offset = (pageNum - 1) * pageSize;
        List<ActivityProjectPatientInfoVO> patientList = activityProjectPatientGroupDao.searchPatientGroup(
                activityGroupId, ucDoctorIds, ucPatientIds, offset, pageSize, selectBdFlag, activityProjectDoctorListVO.getBindUcDoctorId(), diagnosisIds);
        int total = activityProjectPatientGroupDao.countPatientGroup(activityGroupId, ucDoctorIds, ucPatientIds, selectBdFlag, activityProjectDoctorListVO.getBindUcDoctorId(), diagnosisIds);
        if (CollectionUtils.isEmpty(patientList)) {
            return new PageResult<>(Collections.emptyList(), total, pageSize, pageNum);
        }

        // 6. 数据填充（医生、患者、随访阶段）
        enrichDoctorPatientInfo(patientList, groupById.getProjectId(), activityGroupId, groupById.getProjectCode());

        // 7. 分组封装返回结构
        List<ActivityProjectDoctorPatientInfoVO> resultList = groupByDoctor(patientList);

        return new PageResult<>(resultList, total, pageSize, pageNum);
    }

    @Override
    public ActivityProjectPatientGroupSimpleVO getPatienGroupById(Long id) {
        if (Objects.isNull(id)) {
            return new ActivityProjectPatientGroupSimpleVO();
        }
        ActivityProjectPatientGroupEntity activityProjectPatientGroupEntity = this.getById(id);
        if (Objects.isNull(activityProjectPatientGroupEntity)) {
            return new ActivityProjectPatientGroupSimpleVO();
        }
        return BeanUtil.copyProperties(activityProjectPatientGroupEntity, ActivityProjectPatientGroupSimpleVO.class);
    }

    @Override
    public List<ActivityProjectPatientGroupSimpleVO> getPatientGroupBatchPost(ActivityProjectPatientBatchQueryRequest queryDTO) {
        if (Objects.isNull(queryDTO) || CollectionUtil.isEmpty(queryDTO.getUcDoctorId()) || CollectionUtil.isEmpty(queryDTO.getUcPatientId())) {
            return new ArrayList<>();
        }
        List<ActivityProjectPatientGroupEntity> observationPatientGroups = this.list(Wrappers.<ActivityProjectPatientGroupEntity>lambdaQuery()
                .in(ActivityProjectPatientGroupEntity::getUcPatientId, queryDTO.getUcPatientId())
                .in(ActivityProjectPatientGroupEntity::getUcDoctorId, queryDTO.getUcDoctorId())
                .eq(ActivityProjectPatientGroupEntity::getDeleteFlag, 0)
                .orderByDesc(ActivityProjectPatientGroupEntity::getId)
        );
        return BeanUtil.copyToList(observationPatientGroups, ActivityProjectPatientGroupSimpleVO.class);
    }

    @Override
    public ActivityItemBusinessVO getBusinessByPatientGroupId(Long id) {
        if (Objects.isNull(id)) {
            return null;
        }
        ActivityProjectPatientGroupEntity projectPatientGroupEntity = this.getById(id);
        if (Objects.isNull(projectPatientGroupEntity)) {
            return null;
        }
        Long projectId = projectPatientGroupEntity.getProjectId();

        //获取action_config
        ActivityItemBusinessVO businessByPatientGroupId = eventActionProcessPlus.getBusinessByPatientGroupId(projectId);
        if (Objects.isNull(businessByPatientGroupId)) {
            return null;
        }
        ActivityItemBusinessVO activityItemBusinessVO = new ActivityItemBusinessVO();
        if (Objects.equals(projectPatientGroupEntity.getJoinBusinessType(), ActivityUserBindSourceEnum.PATIENT_BUY_TYPE.getCode())) {
            activityItemBusinessVO.setSkuBusinessCode(businessByPatientGroupId.getSkuBusinessCode());
        } else if (Objects.equals(projectPatientGroupEntity.getJoinBusinessType(), ActivityUserBindSourceEnum.SUPPLEMENT_TYPE.getCode())) {
            activityItemBusinessVO.setSkuBusinessName(businessByPatientGroupId.getSkuBusinessName());
        }
        return activityItemBusinessVO;
    }

    @Override
    public Map<Long, Integer> getPatientCountsByGroupIdsAndDoctorIds(List<Long> groupIds, List<Long> ucDoctorIds) {
        // 使用批量查询获取患者数
        List<ActivityProjectPatientGroupEntity> results = this.baseMapper.selectList(
                Wrappers.<ActivityProjectPatientGroupEntity>lambdaQuery()
                        .in(ActivityProjectPatientGroupEntity::getActivityGroupId, groupIds)
                        .in(ActivityProjectPatientGroupEntity::getUcDoctorId, ucDoctorIds)
                        .eq(ActivityProjectPatientGroupEntity::getPatientGroupStatus, 0)
                        .eq(ActivityProjectPatientGroupEntity::getDeleteFlag, 0)
        );

        // 将查询结果转换为 Map
        Map<Long, Integer> patientCounts = new HashMap<>();
        for (ActivityProjectPatientGroupEntity entity : results) {
            Long groupId = entity.getActivityGroupId();
            patientCounts.put(groupId, patientCounts.getOrDefault(groupId, 0) + 1);
        }

        return patientCounts;
    }

    @Override
    public ActivityProjectPatientGroupDetailVO getJoinPatientGroupValue(Long id, Long ucDoctorId, Long ucPatientId) {
        if (Objects.isNull(id) || Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }

        ActivityProjectPatientGroupEntity projectPatientGroupEntity = this.getById(id);
        if (Objects.isNull(projectPatientGroupEntity) || Objects.isNull(projectPatientGroupEntity.getDetail())) {
            return null;
        }

        return JSON.parseObject(projectPatientGroupEntity.getDetail(), ActivityProjectPatientGroupDetailVO.class);
    }

    private List<Long> buildUcPatientIdList(String patientName, Long activityGroupId, String projectCode) {
        List<Long> ucPatientIds = new ArrayList<>();
        List<Long> distinctPatientIds = activityProjectPatientGroupDao.getDistinctPatientIds(activityGroupId, projectCode, null);
        if (CollectionUtils.isEmpty(distinctPatientIds)) {
            return ucPatientIds;
        }

        if (StringUtils.isNotBlank(patientName)) {
            NameAndUcIdListResponse nameAndUcIdListResponse = new NameAndUcIdListResponse();
            nameAndUcIdListResponse.setName(patientName);
            nameAndUcIdListResponse.setUcIdList(distinctPatientIds);
            List<PatientVO> longs = patientRemotePlus.selectUcUserIdByLikeNameAndUcId(nameAndUcIdListResponse);
            if (CollectionUtils.isEmpty(longs)) {
                return ucPatientIds;
            }
            return longs.stream().map(PatientVO::getUcUserId).distinct().collect(Collectors.toList());
        }
        return distinctPatientIds.stream().distinct().collect(Collectors.toList());
    }

    private List<Long> buildUcPatientIdListWithDoctorList(String patientName, Long activityGroupId, String projectCode, ActivityProjectDoctorListVO activityProjectDoctorListVO) {
        List<Long> ucPatientIds = new ArrayList<>();
        if (Objects.isNull(activityProjectDoctorListVO) || CollectionUtils.isEmpty(activityProjectDoctorListVO.getBindUcDoctorId()) || Objects.isNull(activityProjectDoctorListVO.getSelectAll())) {
            return ucPatientIds;
        }
        List<Long> distinctPatientIds;
        //查询全部的情况
        if (Boolean.TRUE.equals(activityProjectDoctorListVO.getSelectAll())) {
            distinctPatientIds = new ArrayList<>(activityProjectPatientGroupDao.getDistinctPatientIds(activityGroupId, projectCode, null));
        }else {
            //非查询全部，获取绑定的医生下的患者信息
            distinctPatientIds = new ArrayList<>(activityProjectPatientGroupDao.getDistinctPatientIds(activityGroupId, projectCode, activityProjectDoctorListVO.getBindUcDoctorId()));
        }

        if (CollectionUtils.isEmpty(distinctPatientIds)) {
            return ucPatientIds;
        }

        if (StringUtils.isNotBlank(patientName)) {
            NameAndUcIdListResponse nameAndUcIdListResponse = new NameAndUcIdListResponse();
            nameAndUcIdListResponse.setName(patientName);
            nameAndUcIdListResponse.setUcIdList(distinctPatientIds);
            List<PatientVO> longs = patientRemotePlus.selectUcUserIdByLikeNameAndUcId(nameAndUcIdListResponse);
            if (CollectionUtils.isEmpty(longs)) {
                return ucPatientIds;
            }
            return longs.stream().map(PatientVO::getUcUserId).distinct().collect(Collectors.toList());
        }
        return distinctPatientIds.stream().distinct().collect(Collectors.toList());
    }

    private ActivityProjectDoctorListVO buildUcDoctorIdList(String doctorName, Long activityGroupId, String projectCode, Long doctorId) {
        ActivityProjectDoctorListVO activityProjectDoctorListVO = new ActivityProjectDoctorListVO();
        List<Long> ucDoctorIds = new ArrayList<>();
        Long ucDoctorId = Objects.nonNull(doctorId) ? doctorService.getUcDoctorIdByDoctorId(doctorId) : null;
        if (AccountTypeEnum.isDoctor(UserUtil.getRole())) {
            if (Objects.nonNull(ucDoctorId)) {
                ucDoctorIds.add(ucDoctorId);
                activityProjectDoctorListVO.setUcDoctorId(ucDoctorIds);
                activityProjectDoctorListVO.setBindUcDoctorId(ucDoctorIds);
                return activityProjectDoctorListVO;
            }
            ucDoctorIds.add(UserUtil.getUserId());
            activityProjectDoctorListVO.setUcDoctorId(ucDoctorIds);
            activityProjectDoctorListVO.setBindUcDoctorId(ucDoctorIds);
            return activityProjectDoctorListVO;
        } else if (AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            //权限操作，bd可以查询归属的医生，有些bd可以查询全部
            Boolean aBoolean = checkIfSelectBD(UserUtil.getUserId());
            activityProjectDoctorListVO.setSelectAll(aBoolean);
            //共性数据需求：如果传入doctorId，则只返回该医生信息
            if (Objects.nonNull(ucDoctorId)) {
                activityProjectDoctorListVO.setBindUcDoctorId(Collections.singletonList(ucDoctorId));
                if (StringUtils.isNotBlank(doctorName)){
                    NameAndUcIdListResponse response = new NameAndUcIdListResponse();
                    response.setName(doctorName);
                    response.setUcIdList(Collections.singletonList(ucDoctorId));
                    List<DoctorVO> doctorVOS = doctorRemotePlus.selectByDoctorNameAndUcIdList(response);
                    if (CollectionUtils.isEmpty(doctorVOS)){
                        activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
                        return activityProjectDoctorListVO;
                    }
                    List<Long> ucDoctorResult = doctorVOS.stream().map(DoctorVO::getUcUserId).distinct().collect(Collectors.toList());
                    activityProjectDoctorListVO.setUcDoctorId(ucDoctorResult);
                    return activityProjectDoctorListVO;
                }
                ucDoctorIds.add(ucDoctorId);
                activityProjectDoctorListVO.setUcDoctorId(ucDoctorIds);
                return activityProjectDoctorListVO;
            }
            //不是查询全部，获取bd下的医生
            if (Objects.equals(aBoolean, Boolean.FALSE)) {
                List<Long> ucBdList = new ArrayList<>();
                ucBdList.add(UserUtil.getUserId());
                List<DoctotIdInfoVO> doctotIdInfoVOS = bdRemotePlus.selectDoctorByUcBdId(ucBdList);
                if (CollectionUtils.isEmpty(doctotIdInfoVOS)){
                    activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
                    return activityProjectDoctorListVO;
                }
                List<Long> ucDoctorIdList = doctotIdInfoVOS.stream().map(DoctotIdInfoVO::getDoctorUcId).distinct().collect(Collectors.toList());
                activityProjectDoctorListVO.setBindUcDoctorId(ucDoctorIdList);
                //名称不为空
                if (StringUtils.isNotBlank(doctorName)){
                    NameAndUcIdListResponse response = new NameAndUcIdListResponse();
                    response.setName(doctorName);
                    response.setUcIdList(ucDoctorIdList);
                    List<DoctorVO> doctorVOS = doctorRemotePlus.selectByDoctorNameAndUcIdList(response);
                    if (CollectionUtils.isEmpty(doctorVOS)){
                        activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
                        return activityProjectDoctorListVO;
                    }
                    List<Long> ucDoctorResult = doctorVOS.stream().map(DoctorVO::getUcUserId).distinct().collect(Collectors.toList());
                    activityProjectDoctorListVO.setUcDoctorId(ucDoctorResult);
                    return activityProjectDoctorListVO;
                }
                //名称为空
                activityProjectDoctorListVO.setUcDoctorId(ucDoctorIdList);
                return activityProjectDoctorListVO;
            }else {
                //查询全部，先获取患者入组里的医患，再根据名称模糊匹配
                activityProjectDoctorListVO.setSelectAll(Boolean.TRUE);
                List<Long> distinctDoctorIds = activityProjectPatientGroupDao.getDistinctDoctorIds(activityGroupId, projectCode);
                if (CollectionUtils.isEmpty(distinctDoctorIds)){
                    activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
                    return activityProjectDoctorListVO;
                }
                activityProjectDoctorListVO.setBindUcDoctorId(distinctDoctorIds);
                if (StringUtils.isNotBlank(doctorName)){
                    NameAndUcIdListResponse response = new NameAndUcIdListResponse();
                    response.setName(doctorName);
                    response.setUcIdList(distinctDoctorIds);
                    List<DoctorVO> doctorVOS = doctorRemotePlus.selectByDoctorNameAndUcIdList(response);
                    if (CollectionUtils.isEmpty(doctorVOS)){
                        activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
                        return activityProjectDoctorListVO;
                    }
                    List<Long> ucDoctorResult = doctorVOS.stream().map(DoctorVO::getUcUserId).distinct().collect(Collectors.toList());
                    activityProjectDoctorListVO.setUcDoctorId(ucDoctorResult);
                    return activityProjectDoctorListVO;
                }
                //名称为空
                activityProjectDoctorListVO.setUcDoctorId(distinctDoctorIds);
                return activityProjectDoctorListVO;
            }
        }else {
            activityProjectDoctorListVO.setUcDoctorId(new ArrayList<>());
            return activityProjectDoctorListVO;
        }
    }

    private void buildQueryDoctorPatientUcIdList(List<Long> oldUcPatientIds, List<Long> oldUcDoctorIds, Integer getBadFlag, Integer status, Long projectId, Long activityGroupId) {
        if (Objects.isNull(getBadFlag) && Objects.isNull(status)) {
            return;
        }
        PatientFollowConditionRequest patientFollowConditionRequest = new PatientFollowConditionRequest();
        patientFollowConditionRequest.setBadFlag(Objects.nonNull(getBadFlag) ? getBadFlag : null);
        patientFollowConditionRequest.setStatus(Objects.nonNull(status) ? status : null);
        patientFollowConditionRequest.setUcDoctorIds(CollectionUtils.isNotEmpty(oldUcDoctorIds) ? oldUcDoctorIds : null);
        patientFollowConditionRequest.setUcPatientIds(CollectionUtils.isNotEmpty(oldUcPatientIds) ? oldUcPatientIds : null);
        patientFollowConditionRequest.setProjectId(Objects.nonNull(projectId) ? projectId : null);
        patientFollowConditionRequest.setActivityGroupId(activityGroupId);
        List<PatientFollowDTO> patientFollowDTOS = patientFollowupPhaseService.queryPatienIdByCondition(patientFollowConditionRequest);
        // 清空原列表，保证数据是覆盖的
        oldUcPatientIds.clear();
        oldUcDoctorIds.clear();
        if (CollectionUtils.isNotEmpty(patientFollowDTOS)){
            // 重新填充查询结果
            for (PatientFollowDTO dto : patientFollowDTOS) {
                if (dto.getUcPatientId() != null) {
                    oldUcPatientIds.add(dto.getUcPatientId());
                }
                if (dto.getUcDoctorId() != null) {
                    oldUcDoctorIds.add(dto.getUcDoctorId());
                }
            }
        }
    }

    private Boolean checkIfSelectBD(Long ucBdId) {
        List<Long> selectAllBdList = Arrays.stream(selectAllBd.split(","))
                .map(String::trim)
                .map(Long::valueOf)
                .collect(Collectors.toList());

        return selectAllBdList.contains(ucBdId);
    }

    private PageResult<ActivityProjectGroupInfoVO> buildSearchGroup(String activityGroupName, String projectCode, List<Long> ucPatientIds, List<Long> ucDoctorIds, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;

        // 查询符合条件的数据
        List<ActivityProjectGroupInfoVO> list = activityProjectPatientGroupDao.getGroupStructure(
                activityGroupName, projectCode,
                CollectionUtils.isEmpty(ucPatientIds) ? null : ucPatientIds,
                CollectionUtils.isEmpty(ucDoctorIds) ? null : ucDoctorIds,
                offset, pageSize
        );

        // 查询总数
        int totalCount = activityProjectPatientGroupDao.countGroupStructure(
                activityGroupName, projectCode,
                CollectionUtils.isEmpty(ucPatientIds) ? null : ucPatientIds,
                CollectionUtils.isEmpty(ucDoctorIds) ? null : ucDoctorIds
        );

        return new PageResult<>(list, totalCount, pageSize, pageNum);
    }

    private void enrichDoctorPatientInfo(List<ActivityProjectPatientInfoVO> patientList, Long projectId, Long activityGroupId,String projectCode) {
        // 获取医生和患者信息
        List<Long> ucDoctorIdList = patientList.stream()
                .map(ActivityProjectPatientInfoVO::getUcDoctorId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> ucPatientIdList = patientList.stream()
                .map(ActivityProjectPatientInfoVO::getUcPatientId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, DoctorVO> doctorMap = doctorRemotePlus.selectDoctorInfoByUcDoctorIds(ucDoctorIdList)
                .stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity(), (a, b) -> a));
        Map<Long, PatientVO> patientMap = patientRemotePlus.selectByUcUserIdsWithBody(ucPatientIdList)
                .stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity(), (a, b) -> a));

        // 查询患者随访阶段信息
        Map<String, List<PatientFollowPhaseDetailDTO>> phaseMap = queryFollowupPhases(patientList, ucDoctorIdList, ucPatientIdList, projectId, activityGroupId, projectCode,doctorMap,patientMap);
        // 查询医生随访阶段信息
        Map<String, List<PatientFollowPhaseDetailDTO>> doctorPhaseMap = queryDoctorFollowupPhases(patientList, ucDoctorIdList, ucPatientIdList, projectId, activityGroupId, projectCode,doctorMap,patientMap);
        // 赋值 doctorName、患者信息、随访阶段信息
        for (ActivityProjectPatientInfoVO vo : patientList) {
            DoctorVO doctorVO = doctorMap.get(vo.getUcDoctorId());
            if (doctorVO != null) {
                vo.setDoctorName(doctorVO.getName());
                vo.setDoctorId(doctorVO.getId());
            }
            PatientVO patient = patientMap.get(vo.getUcPatientId());
            if (patient != null) {
                vo.setPatientName(StrUtil.isBlank(patient.getName()) ? patient.getNickName() : patient.getName());
                vo.setGender(patient.getGender());
                vo.setAge(patient.getAge());
                vo.setHeadUrl(patient.getHeadUrl());
                vo.setPatientId(patient.getId());
            }
            String key = vo.getUcDoctorId() + "_" + vo.getUcPatientId();
            vo.setPatientFollowPhaseDetailDTOS(phaseMap.getOrDefault(key, new ArrayList<>()));
            vo.setDoctorFollowPhaseDetailDTOS(doctorPhaseMap.getOrDefault(key, new ArrayList<>()));
        }
    }

    private Map<String, List<PatientFollowPhaseDetailDTO>> queryFollowupPhases(List<ActivityProjectPatientInfoVO> patientList, List<Long> ucDoctorIdList, List<Long> ucPatientIdList, Long projectId, Long activityGroupId, String projectCode, Map<Long, DoctorVO> doctorMap, Map<Long, PatientVO> patientMap) {
        PatientPhaseQueryRequest request = new PatientPhaseQueryRequest();
        request.setUcDoctorIds(ucDoctorIdList);
        request.setUcPatientIds(ucPatientIdList);
        request.setProjectId(projectId);
        Map<String, List<PatientFollowPhaseDetailDTO>> phaseMap = patientFollowupPhaseService.queryPatienPhaseByPatientId(request);

        // 实时查询，获取是否发放
        return buildPhaseCanSend(patientList, phaseMap, activityGroupId, projectCode, doctorMap, patientMap);
    }

    private Map<String, List<PatientFollowPhaseDetailDTO>> queryDoctorFollowupPhases(List<ActivityProjectPatientInfoVO> patientList, List<Long> ucDoctorIdList, List<Long> ucPatientIdList, Long projectId, Long activityGroupId, String projectCode, Map<Long, DoctorVO> doctorMap, Map<Long, PatientVO> patientMap) {
        PatientPhaseQueryRequest request = new PatientPhaseQueryRequest();
        request.setUcDoctorIds(ucDoctorIdList);
        request.setUcPatientIds(ucPatientIdList);
        request.setProjectId(projectId);
        request.setFillInType(AccountTypeEnum.DOCTOR.getValue());
        return patientFollowupPhaseService.queryPatienPhaseByPatientId(request);
    }

    private List<ActivityProjectDoctorPatientInfoVO> groupByDoctor(List<ActivityProjectPatientInfoVO> patientList) {
        Map<Long, ActivityProjectDoctorPatientInfoVO> doctorMap = new LinkedHashMap<>();
        for (ActivityProjectPatientInfoVO vo : patientList) {
            doctorMap.computeIfAbsent(vo.getUcDoctorId(), id -> {
                ActivityProjectDoctorPatientInfoVO dto = new ActivityProjectDoctorPatientInfoVO();
                dto.setUcDoctorId(id);
                dto.setDoctorName(vo.getDoctorName());
                dto.setPatients(new ArrayList<>());
                return dto;
            }).getPatients().add(vo);
        }
        return new ArrayList<>(doctorMap.values());
    }

    private Map<String, List<PatientFollowPhaseDetailDTO>> buildPhaseCanSend(List<ActivityProjectPatientInfoVO> patientList, Map<String, List<PatientFollowPhaseDetailDTO>> phaseMap, Long activityGroupId, String projectCode, Map<Long, DoctorVO> doctorMap, Map<Long, PatientVO> patientMap) {
        if (phaseMap.isEmpty()) {
            return new HashMap<>();
        }
        //1.初始化量表推送阶段
        Map<String, List<PatientFollowPhaseDetailDTO>> initializationPhaseMap = buildInitializationPhaseMap(phaseMap, patientList, activityGroupId, projectCode, doctorMap, patientMap);
        //2.走配置化项目，删选掉不满足规则的数据
        ActivityPhaseExecuteRuleRequest ruleRequest = new ActivityPhaseExecuteRuleRequest();
        ruleRequest.setInitializationPhaseMap(initializationPhaseMap);
        ruleRequest.setPatientList(patientList);
        ruleRequest.setProjectCode(projectCode);
        ActivityPhaseExecuteRuleRequest activityPhaseExecuteRuleRequest = eventActionProcessPlus.phaseExecuteRule(ruleRequest);
        return activityPhaseExecuteRuleRequest.getInitializationPhaseMap();
    }

    private Map<String, List<PatientFollowPhaseDetailDTO>> buildInitializationPhaseMap(Map<String, List<PatientFollowPhaseDetailDTO>> phaseMap, List<ActivityProjectPatientInfoVO> patientList, Long activityGroupId, String projectCode, Map<Long, DoctorVO> doctorMap, Map<Long, PatientVO> patientMap) {
        // 获取该项目下的量表阶段总数
        Integer groupPhaseCount = activityProjectOrgGroupService.getGroupPhaseCount(activityGroupId);

        // 将列表转为Map
        Map<String, ActivityProjectPatientInfoVO> patientInfoVOMap = patientList.stream()
                .collect(Collectors.toMap(
                        vo -> vo.getUcDoctorId() + "_" + vo.getUcPatientId(),
                        vo -> vo,
                        (oldValue, newValue) -> newValue
                ));

        // 遍历每一个阶段数据
        for (Map.Entry<String, List<PatientFollowPhaseDetailDTO>> entry : phaseMap.entrySet()) {
            String key = entry.getKey();
            List<PatientFollowPhaseDetailDTO> dtoList = entry.getValue();
            // 判断是否为线上开方入组，并且为购买未签收状态（仅一条数据）
            if (Boolean.TRUE.equals(checkIfOnlineMedJoin(dtoList, patientInfoVOMap, key))) {
                // 线上开方入组，并且为购买未签收状态
                handleOnlineMedJoin(dtoList, patientInfoVOMap.get(key), projectCode, groupPhaseCount, doctorMap, patientMap);
            }
//            else {
//                // 补充诊疗、签收后数据
//                handleGeneralJoin(dtoList, groupPhaseCount);
//            }
//
//            // 排序：确保phase按升序排列
//            dtoList.sort(Comparator.comparing(PatientFollowPhaseDetailDTO::getPhase));
        }
        return phaseMap;
    }

    private void handleOnlineMedJoin(List<PatientFollowPhaseDetailDTO> dtoList, ActivityProjectPatientInfoVO infoVO, String projectCode, int groupPhaseCount, Map<Long, DoctorVO> doctorMap, Map<Long, PatientVO> patientMap) {
        // 如果没有找到对应的患者信息，直接返回
        if (infoVO == null) {
            return;
        }

        log.info("初始化缺失的阶段groupPhaseCount：{} dtoList：{}", groupPhaseCount, dtoList.size());
        // 初始化缺失的阶段
        for (int i = 2; i <= groupPhaseCount; i++) {
            // 初始化阶段并设置为待发送
            dtoList.add(buildPhaseDTO(dtoList.get(0), i, true));
        }

//        // 获取该项目的周期配置
//        List<ActionConfigVO> configList = eventActionProcessPlus.getActionConfigByProject(
//                ActionMethodEnums.SAVE_SEND_SCALE_RECORD_STRATEGY.getActionMethod(), projectCode);
//
//        // 如果配置为空，直接返回
//        if (CollectionUtils.isEmpty(configList)){
//            return;
//        }
//
//        // 获取配置的参数
//        ActionConfigVO configVO = configList.get(0);
//        if (configVO == null || StringUtils.isBlank(configVO.getParameters())) {
//            return;
//        }
//
//        // 解析周期发送天数参数
//        ParametersRequest request = JSON.parseObject(configVO.getParameters(), ParametersRequest.class);
//        if (request == null || StringUtils.isBlank(request.getSendingCycleDay())) {
//            return;
//        }
//
//        if (Objects.isNull(doctorMap.get(infoVO.getUcDoctorId())) || Objects.isNull(patientMap.get(infoVO.getUcPatientId()))) {
//            return;
//        }
//        // 转换周期天数并排序
//        List<Integer> cycleDays = Arrays.stream(request.getSendingCycleDay().split(","))
//                .map(String::trim).map(Integer::valueOf).sorted().collect(Collectors.toList());
//
//        // 查询患者的随访阶段详情
//        PatientFollowDetailDTO detail = patientFollowupPhaseService.queryPatienPhaseDetail(
//                infoVO.getObservationGroupId(), patientMap.get(infoVO.getUcPatientId()).getId(), doctorMap.get(infoVO.getUcDoctorId()).getId());
//
//        // 如果没有找到随访阶段或阶段时间为空，跳过该患者
//        if (detail == null || detail.getPhaseBeginTime() == null || detail.getPhaseCompleteTime() == null) {
//            return;
//        }
//
//        // 计算开始时间和完成时间之间的天数差，内部计算加上了2天，此处忽略签收时间
//        long daysBetween = ChronoUnit.DAYS.between(
//                detail.getPhaseBeginTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
//                detail.getPhaseCompleteTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
//        ) - 2;
//
//        // 根据周期天数判断已有阶段，并更新阶段信息
//        int existingPhase = 1;
//        for (Integer day : cycleDays) {
//            if (daysBetween > day && existingPhase < groupPhaseCount) {
//                existingPhase++;
//            }
//        }
//
//        log.info("比对周期值天数daysBetween：{} existingPhase:{} cycleDays:{}", daysBetween, existingPhase, JSON.toJSONString(cycleDays));
//        // 初始化缺失的阶段
//        for (int i = 2; i <= existingPhase; i++) {
//            // 初始化阶段并设置为待发送
//            dtoList.add(buildPhaseDTO(dtoList.get(0), i, true));
//        }
    }

    private void handleGeneralJoin(List<PatientFollowPhaseDetailDTO> dtoList, int groupPhaseCount) {
        // 获取当前阶段已有的阶段集合
        Set<Integer> existingPhases = dtoList.stream()
                .map(PatientFollowPhaseDetailDTO::getPhase)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 补充缺失的阶段
        for (int i = 1; i <= groupPhaseCount; i++) {
            if (!existingPhases.contains(i)) {
                dtoList.add(buildPhaseDTO(dtoList.get(0), i, false));
            }
        }
    }

    private PatientFollowPhaseDetailDTO buildPhaseDTO(PatientFollowPhaseDetailDTO reference, int phase, boolean verifyFlag) {
        // 构建一个新的患者阶段数据对象
        PatientFollowPhaseDetailDTO dto = new PatientFollowPhaseDetailDTO();
        dto.setPhase(phase);
        // 设置为待发送状态
        dto.setPhaseStatus(PhaseStatusEnum.TO_BE_SEND.getValue());
        dto.setUcPatientId(reference.getUcPatientId());
        dto.setPatientId(reference.getPatientId());
        dto.setUcDoctorId(reference.getUcDoctorId());
        dto.setDoctorId(reference.getDoctorId());
        // 设置是否验证
        dto.setVerifyFlag(verifyFlag);
        return dto;
    }


    /**
     * @param patientMap
     * @param key
     * @return java.lang.Boolean
     * @Description 确保是线上开方入组，key是String key = vo.getUcDoctorId() + "_" + vo.getUcPatientId();
     * @Date 2025/4/24
     **/
    private Boolean checkIfOnlineMedJoin(List<PatientFollowPhaseDetailDTO> dtoList, Map<String, ActivityProjectPatientInfoVO> patientMap, String key) {
        //只有一条，且为线上处方
        if (dtoList.size() > YesNoEnum.YES.getValue()) {
            return Boolean.FALSE;
        }
        if (!Objects.equals(dtoList.get(0).getPhase(), YesNoEnum.YES.getValue())) {
            return Boolean.FALSE;
        }
        ActivityProjectPatientInfoVO activityProjectPatientInfoVO = patientMap.get(key);
        if (Objects.isNull(activityProjectPatientInfoVO) || StringUtils.isBlank(activityProjectPatientInfoVO.getDetail())) {
            return Boolean.FALSE;
        }
        //skuCode存在说明是线上开方，其他都返回false
        ActivityProjectPatientGroupDetailVO activityProjectPatientGroupDetailVO = JSON.parseObject(activityProjectPatientInfoVO.getDetail(), ActivityProjectPatientGroupDetailVO.class);
        if (Objects.nonNull(activityProjectPatientGroupDetailVO) && CollectionUtils.isNotEmpty(activityProjectPatientGroupDetailVO.getMatchedItemList())) {
            List<UserItemActionProcessEventContent> matchedItemList = activityProjectPatientGroupDetailVO.getMatchedItemList();
            List<String> skuCodeList = matchedItemList.stream().map(UserItemActionProcessEventContent::getSkuCode).collect(Collectors.toList());
            List<String> skuNameList = matchedItemList.stream().map(UserItemActionProcessEventContent::getItemName).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(skuCodeList) || CollectionUtils.isNotEmpty(skuNameList)) {
                if (CollectionUtils.isNotEmpty(skuCodeList) && Objects.nonNull(skuCodeList.get(0))) {
                    return Boolean.TRUE;
                } else {
                    return Boolean.FALSE;
                }
            }
        }
        return Boolean.FALSE;
    }

    private Boolean buildSelectBdFlag(Integer getRole, String name, Integer getBadFlag, Integer status) {
        if (AccountTypeEnum.isAssistant(getRole) && Objects.nonNull(name) && Objects.isNull(getBadFlag) && Objects.isNull(status)) {
            return Boolean.TRUE;
        } else {
            return Boolean.FALSE;
        }
    }

    @Override
    public List<DiagnosisGroupVO> getDiagnosisGroup(String projectCode) {
        if (diagnosisGroupShowList.contains(projectCode)) {
            return assistantRemotePlus.getDiagnosisGroup(projectCode);
        }
        return Lists.newArrayList();
    }

    @Override
    public String initBusinessJoinTime(Integer updateFlag) {
        String result = "";
        int count = this.baseMapper.initBusinessJoinTime();
        result = "更新了" + count + "条原始数据";

        // 字段值不同说明已经处理过了
        List<ActivityProjectPatientGroupEntity> list = this.list(
                Wrappers.<ActivityProjectPatientGroupEntity>lambdaQuery()
                        .in(ActivityProjectPatientGroupEntity::getJoinBusinessType, Arrays.asList(3, 6, 8))
                        .eq(ActivityProjectPatientGroupEntity::getDeleteFlag, 0)
                        .apply("patient_join_time = business_join_time")
        );

        if (CollectionUtils.isEmpty(list)) {
            result = result + ", 没有需要初始化的数据";
            return result;
        }

        // 根据 joinBusinessType 分组
        Map<Integer, List<ActivityProjectPatientGroupEntity>> map = list.stream().collect(Collectors.groupingBy(ActivityProjectPatientGroupEntity::getJoinBusinessType));
        StringBuilder msg = new StringBuilder(StrUtil.EMPTY);
        for (Integer businessType : map.keySet()) {
            ActivityUserBindSourceEnum sourceEnum = ActivityUserBindSourceEnum.getByCode(businessType);
            if (sourceEnum == null) {
                continue;
            }
            List<ActivityProjectPatientGroupEntity> entities = map.get(businessType);
            switch (sourceEnum) {
                case PATIENT_BUY_TYPE:
                    msg.append(doBatchHandlePatientBuy(entities, updateFlag, businessType));
                    break;
                case ACCEPT_CONSULT_TYPE:
                    msg.append(doBatchHandleAcceptConsult(entities, updateFlag, businessType));
                    break;
                case SCAN_PROJECT_BINDING_DOCTOR:
                    msg.append(doBatchHandleBindDoctor(entities, updateFlag, businessType));
                    break;
                default:
                    break;
            }
        }

        return result + msg ;
    }

    private String doBatchHandleAcceptConsult(List<ActivityProjectPatientGroupEntity> entities, Integer updateFlag, Integer businessType) {
        List<ActivityProjectPatientGroupEntity> toUpdateEntities = new ArrayList<>();
        for (ActivityProjectPatientGroupEntity entity : entities) {
            // 根据入组时间  查询入组前最新的一个问诊
            CureConsultResponse cureConsult = cureRemotePlus.getLatestConsultBefore(entity.getBusinessJoinTime().getTime(), entity.getUcPatientId(), entity.getUcDoctorId());
            if (cureConsult != null) {
                entity.setBusinessJoinTime(cureConsult.getStartTime());
                toUpdateEntities.add(entity);
            }
        }

        // 批量更新
        String msg = batchUpdateEntities(updateFlag, toUpdateEntities, businessType);
        log.info(msg);
        return msg;
    }

    private String doBatchHandleBindDoctor(List<ActivityProjectPatientGroupEntity> entities, Integer updateFlag, Integer businessType) {
        List<ActivityProjectPatientGroupEntity> toUpdateEntities = new ArrayList<>();
        for (ActivityProjectPatientGroupEntity entity : entities) {
            // 查询医患绑定池中的问诊ID
            List<ProjectPatientInfoDTO> infoDTOS = projectPatientInfoService.patientPoolInfo(entity.getUcDoctorId(),
                    entity.getUcPatientId(), entity.getProjectId(), ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
            if (CollectionUtil.isNotEmpty(infoDTOS)) {
                Long consultId = infoDTOS.get(0).getConsultId();
                if (consultId != null && consultId > 0) {
                    CureConsultResponse cureConsult = cureRemotePlus.getCureConsultById(consultId);
                    if (cureConsult != null && cureConsult.getStartTime() != null) {
                        entity.setBusinessJoinTime(cureConsult.getStartTime());
                        toUpdateEntities.add(entity);
                    }
                }
            }
        }

        // 批量更新
        String msg = batchUpdateEntities(updateFlag, toUpdateEntities, businessType);
        log.info(msg);
        return msg;
    }

    private String doBatchHandlePatientBuy(List<ActivityProjectPatientGroupEntity> entities, Integer updateFlag, Integer businessType) {
        // 先获取所有处方编号 批量一起查询
        Set<String> serialNumbers = getSerialNumbersFromEntities(entities);
        List<ActivityProjectPatientGroupEntity> toUpdateEntities = new ArrayList<>();
        Map<String, Long> map = recomFeignPlus.batchQueryParentSnTime(serialNumbers);

        for (ActivityProjectPatientGroupEntity entity : entities) {
            Set<String> serialNumberList = getSerialNumbersFromEntity(entity);
            long time = Long.MAX_VALUE;
            for (String serialNumber : serialNumberList) {
                Long tempTime = map.get(serialNumber);
                if (tempTime != null && tempTime < time) {
                    time = tempTime;
                }
            }
            if (time != Long.MAX_VALUE) {
                entity.setBusinessJoinTime(new Date(time));
                toUpdateEntities.add(entity);
            }
        }

        // 批量更新
        String msg = batchUpdateEntities(updateFlag, toUpdateEntities, businessType);
        log.info(msg);
        return msg;
    }

    private String batchUpdateEntities(Integer updateFlag, List<ActivityProjectPatientGroupEntity> toUpdateEntities, Integer businessType) {
        if (CollectionUtil.isNotEmpty(toUpdateEntities)) {
            Date now = new Date();
            toUpdateEntities.forEach(entity -> {
                entity.setChangedAt(now);
                entity.setChangedBy(999L);
            });
            if (updateFlag > 0) {
                this.updateBatchById(toUpdateEntities);
            }
        }
        return ", 处理businessType=" + businessType + ", toUpdateEntities.size=" + toUpdateEntities.size() + ", updateFlag=" + updateFlag;
    }

    private Set<String> getSerialNumbersFromEntities(List<ActivityProjectPatientGroupEntity> entities) {
        return entities.stream()
                .map(entity -> JSON.parseObject(entity.getDetail(), ActivityProjectPatientGroupDetailVO.class))
                .filter(Objects::nonNull)
                .map(ActivityProjectPatientGroupDetailVO::getMatchedItemList)
                .filter(CollectionUtil::isNotEmpty)
                .flatMap(List::stream)
                .map(UserItemActionProcessEventContent::getSerialNumber)
                .filter(StrUtil::isNotEmpty)
                .collect(Collectors.toSet());
    }

    public Set<String> getSerialNumbersFromEntity(ActivityProjectPatientGroupEntity entity) {
        return Stream.of(entity)
                .filter(Objects::nonNull)
                .map(ActivityProjectPatientGroupEntity::getDetail)
                .filter(StrUtil::isNotBlank)
                .map(detail -> {
                    try {
                        return JSON.parseObject(detail, ActivityProjectPatientGroupDetailVO.class);
                    } catch (Exception e) {
                        log.error("解析详情失败: {}", detail, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .map(ActivityProjectPatientGroupDetailVO::getMatchedItemList)
                .filter(CollectionUtil::isNotEmpty)
                .flatMap(List::stream)
                .map(UserItemActionProcessEventContent::getSerialNumber)
                .filter(StrUtil::isNotEmpty)
                .collect(Collectors.toSet());
    }

}
