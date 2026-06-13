package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.common.dto.ClimactericDoctorJoin;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.DoctorRecordStatusEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.user.config.properties.MqProperties;
import com.drstrong.health.user.dao.ActivityProjectPatientDao;
import com.drstrong.health.user.dao.ActivityProjectPatientGroupDao;
import com.drstrong.health.user.dao.UcUserDao;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.DoctorProjectPatientVO;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.handler.CommonThirdDealHandler;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.properties.activity.ActivityProperties;
import com.drstrong.health.user.remote.DoctorAssistantRemotePlus;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.activity.IActivityProjectOrgService;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.service.activity.bindStrategy.BindUserStrategy;
import com.drstrong.health.user.service.activity.bindStrategy.BindUserStrategyContext;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.google.common.collect.Lists;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Administrator
 * @description 针对表【activity_project_patient(活动项目患者关联表)】的数据库操作Service实现
 * @createDate 2025-03-06 19:52:22
 */
@Service
@Slf4j
public class ActivityProjectPatientServiceImpl extends ServiceImpl<ActivityProjectPatientDao, ActivityProjectPatientEntity> implements IActivityProjectPatientService {

    @Resource
    private ActivityProjectPatientDao activityProjectPatientDao;

    @Resource
    private BindUserStrategyContext strategyContext;

    @Resource
    private ActivityProperties activityProperties;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private UcUserDao ucUserDao;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IActivityProjectOrgService activityProjectOrgService;

    @Resource
    private CommonThirdDealHandler commonThirdDealHandler;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqProperties mqProperties;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Autowired
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private ActivityProjectPatientGroupDao activityProjectPatientGroupDao;

    @Value(value = "${working.woman.project.default.groupId:10}")
    private Long workingWomanProjectDefaultGroupId;

    @Value("#{'${activity.manager.project.list:2}'.split(',')}")
    private List<Long> projectIdList = new ArrayList<>();

    /**
     * 医患项目标签展示配置
     */
    @Value(value = "#{${doctor.patient.project.label.config:{\"ACT_XSLG\":\"心身临观\",\"ACT_ZYNX\":\"职业女性\",\"ACT_GNQ\":\"更年期睡眠健康\"}}}")
    private Map<String, String> doctorPatientProjectLabelConfig;

    @Override
    public List<ActivityProjectPatientEntity> getBindList(Integer userType, Long ucUserId) {
        if (userType == null && ucUserId == null) {
            log.error("参数为空，会导致全表查询，返回空");
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ActivityProjectPatientEntity> lambdaQueryWrapper = new LambdaQueryWrapper<ActivityProjectPatientEntity>()
                .eq(userType != null, ActivityProjectPatientEntity::getUserType, userType)
                .eq(ucUserId !=null, ActivityProjectPatientEntity::getUcUserId, ucUserId)
                .eq(ActivityProjectPatientEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectPatientEntity::getCreatedAt);
        return this.baseMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public void handleBindUser(BindUserSourceInfo ucUserSourceInfo) {
        UcUserSourceEnum sourceEnum = UcUserSourceEnum.getByValue(ucUserSourceInfo.getSource());
        BindUserStrategy strategy = strategyContext.getStrategy(sourceEnum);

        if (strategy != null) {
            strategy.handle(ucUserSourceInfo);
        }else {
            BindUserStrategy defStrategy = strategyContext.getStrategy(UcUserSourceEnum.DEFAULT);
            defStrategy.handle(ucUserSourceInfo);
        }
    }

    @Override
    public Result<Void> bindActivityUser(ActivityManageInfoRequest activityManageInfoRequest) {
        log.info("绑定活动用户 activityManageInfoRequest:{}", JSONObject.toJSONString(activityManageInfoRequest));
        Long ucUserId = UserUtil.getUserId();
        UcUserEntity ucUserEntity = ucUserDao.selectById(ucUserId);
        Ensure.that(ucUserEntity).isNotNull().orThrowBusinessException("用户不存在");
        String unionId = ucUserEntity.getUnionId();
        if (StrUtil.isBlank(unionId)) {
            log.error("用户没有绑定微信 unionId为空 ucDoctorId:{}", ucUserId);
            return Result.failed("unionId为空");
        }
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getProjectId, activityManageInfoRequest.getProjectId())
                .eq(ActivityProjectPatientEntity::getOrgId, activityManageInfoRequest.getOrgId())
                .eq(ActivityProjectPatientEntity::getUnionId, unionId)
                .orderByDesc(ActivityProjectPatientEntity::getId);
        ActivityProjectPatientEntity activityProjectPatientEntity = activityProjectPatientDao.selectList(queryWrapper).stream().findFirst().orElse(null);
        if (activityProjectPatientEntity == null) {
            log.info("用户没有预关联项目 activityManageInfoRequest:{},ucUserId:{}", JSONObject.toJSONString(activityManageInfoRequest), ucUserId);
            //前端/record-source-info、/bindActivityUser、/user/patient/base存在并发问题，后续前端会调用/user/patient/base补偿，这里不做处理
            return Result.success("用户没有预关联项目");
        }
        if (ucUserId.equals(activityProjectPatientEntity.getUcUserId())) {
            log.info("用户已经关联项目 activityManageInfoRequest:{},ucUserId:{}", JSONObject.toJSONString(activityManageInfoRequest), ucUserId);
            return Result.success("用户已经关联项目");
        }
        activityProjectPatientEntity.setUcUserId(ucUserId);
        activityProjectPatientEntity.setUserType(AccountTypeEnum.PATIENT.getValue());
        activityProjectPatientEntity.setChangedAt(new Date());
        activityProjectPatientEntity.setChangedBy(ucUserId);
        activityProjectPatientEntity.setBindSource(ActivityUserBindSourceEnum.MINI_APP_SCAN.getCode());
        activityProjectPatientDao.updateById(activityProjectPatientEntity);
        return Result.success("绑定成功");
    }

    @Override
    public List<ActivityManageInfoResponse> findPatientActivityProjectList(Long userId) {
        log.info("查询患者参与项目列表 userId:{}", userId);
        List<ActivityManageInfoResponse> activityInfos = activityProjectPatientDao.findPatientActivityProjectList(userId);
        activityInfos.stream().filter(a -> activityProperties.getDefaultShowDoctorList().contains(a.getProjectId())).findFirst().ifPresent(activityManageResp -> {
            if (ObjectUtil.notEqual(activityManageResp.getProjectStatus(), ActivityProjectStatusEnum.IN_PROGRESS.getValue())) {
                return;
            }
            ActivityRecordInfoRequest request = new ActivityRecordInfoRequest();
            request.setUcUserId(userId);
            request.setProjectId(activityManageResp.getProjectId());
            request.setOrgId(activityManageResp.getOrgId());
            request.setUserType(AccountTypeEnum.PATIENT.getValue());
            ActivityRecordResponse scaleRecordInfo = activityProjectRecordService.getUserScaleRecordInfo(request);
            if (ObjectUtil.isNull(scaleRecordInfo) || ObjectUtil.equals(scaleRecordInfo.getScaleStatus(), 0)) {
                //目前职业女性有一个量表
                activityManageResp.setScaleNotFilledNum(BigDecimal.ONE.intValue());
            }
        });
        return activityInfos;
    }

    @Override
    public ObservationDoctorJoinResponse getObservationDoctorJoin(Long ucDoctorId) {
        log.info("查询医生是否加入临观项目组 getObservationDoctorJoin ucDoctorId:{}, projectIdList={}", ucDoctorId, projectIdList);
        AssertUtils.notTrue(ucDoctorId == null || ucDoctorId == 0, "医生id不能为空");
        ObservationDoctorJoinResponse response = new ObservationDoctorJoinResponse().setDefaultResponse(ucDoctorId);

        // 先查询活动是否有效进行中  将有效的查出  全部无效直接返回
        List<ActivityProjectManageEntity> activityList = activityProjectManageService.list(Wrappers.<ActivityProjectManageEntity>lambdaQuery()
                .in(ActivityProjectManageEntity::getId, projectIdList)
                .eq(ActivityProjectManageEntity::getProjectStatus, ActivityProjectStatusEnum.IN_PROGRESS.getValue())
                .eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(activityList)) {
            log.info("查询医生是否加入项目组 未查询到活动或者活动已失效 projectIdList={}, getObservationDoctorJoin ucDoctorId:{}", projectIdList, ucDoctorId);
            return response;
        }

        // 查询医生是否加入项目组
        List<Long> effectiveProjectIds = activityList.stream().map(ActivityProjectManageEntity::getId).collect(Collectors.toList());
        List<ActivityProjectPatientEntity> activityProjectPatientEntities = activityProjectPatientDao.selectList(Wrappers.<ActivityProjectPatientEntity>lambdaQuery()
                // 活动ID
                .in(ActivityProjectPatientEntity::getProjectId, effectiveProjectIds)
                // 医生ucDoctorId
                .eq(ActivityProjectPatientEntity::getUcUserId, ucDoctorId)
                // 状态未失效
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                // 医生类型
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
        );
        if (CollectionUtil.isNotEmpty(activityProjectPatientEntities)) {
            // distinct projectId
            List<Long> effectiveJoinProjectIds = activityProjectPatientEntities.stream().map(ActivityProjectPatientEntity::getProjectId).distinct().collect(Collectors.toList());
            List<Long> activityProjectPatientIds = activityProjectPatientEntities.stream().map(ActivityProjectPatientEntity::getId).distinct().collect(Collectors.toList());
            log.info("查询医生是否加入项目组 已加入的有效活动 effectiveProjectIds:{}, effectiveJoinProjectIds:{}", effectiveProjectIds, effectiveJoinProjectIds);
            response.setJoinFlag(Boolean.TRUE).setActivityProjectPatientIds(activityProjectPatientIds).setEffectiveJoinProjectIds(effectiveJoinProjectIds);
        }

        log.info("查询医生是否加入临观项目组 ucDoctorId:{}, projectIdList={}, response:{}", ucDoctorId, projectIdList, JSONObject.toJSONString(response));
        return response;
    }
    @Override
    public ClimactericDoctorJoin getClimactericDoctorJoin(Long ucDoctorId) {
        Long projectId=ActivityEnum.CLIMACTERIC.getId();
        log.info("查询医生是否加入更年期项目组 getObservationDoctorJoin ucDoctorId:{}, projectId={}", ucDoctorId, projectId);
        ClimactericDoctorJoin response = new ClimactericDoctorJoin();
        response.setJoinFlag(Boolean.FALSE);

        // 先查询活动是否有效进行中  将有效的查出  全部无效直接返回
        List<ActivityProjectManageEntity> activityList = activityProjectManageService.list(Wrappers.<ActivityProjectManageEntity>lambdaQuery()
                .eq(ActivityProjectManageEntity::getId, projectId)
                .eq(ActivityProjectManageEntity::getProjectStatus, ActivityProjectStatusEnum.IN_PROGRESS.getValue())
                .eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(activityList)) {
            log.info("查询医生是否加入更年期组 未查询到活动或者活动已失效 projectId={},  ucDoctorId:{}", projectId, ucDoctorId);
            return response;
        }
        ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
        activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        activityJoinRequest.setUcUserId(ucDoctorId);
        activityJoinRequest.setProjectCode(activityList.get(0).getProjectCode());

        //查询医生和患者关联项目信息，医生团队逻辑新增
        Result<List<ActivityJoinResponse>> listResult = joinProjectDoctorAndPatientInfo(activityJoinRequest);
        if (Objects.isNull(listResult) || !listResult.isSuccess() || CollectionUtils.isEmpty(listResult.getData()) || Objects.isNull(listResult.getData().get(0))) {
            return response;
        }
        List<ActivityJoinResponse> list = listResult.getData();
        response.setJoinFlag(Boolean.TRUE);
        response.setProjectId(list.get(0).getProjectId());
        response.setBindSource(UcUserSourceEnum.CLIMACTERIC.getValue());
        response.setOrgId(list.get(0).getOrgId());

        log.info("查询医生是否加入更年期组 ucDoctorId:{}, projectIdList={}, response:{}", ucDoctorId, projectId, JSONObject.toJSONString(response));
        return response;
    }

    /**
     * 查询医生和患者是否关联项目 返回0/1
     *
     * @param activityJoinRequest
     * @return
     */
    @Override
    public Result<Integer> joinProjectDoctorAndPatient(ActivityJoinRequest activityJoinRequest) {
        log.info("关联医生和患者 joinProjectDoctorAndPatient activityJoinRequest:{}", JSONObject.toJSONString(activityJoinRequest));
        Ensure.that(activityJoinRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(activityJoinRequest.getProjectCode()).isNotNull().orThrowBusinessException("项目Code不能为空");
        Ensure.that(activityJoinRequest.getUserType()).isNotNull().orThrowBusinessException("用户类型不能为空");
        Ensure.that(activityJoinRequest.getUcUserId()).isNotNull().orThrowBusinessException("用户id不能为空");
        List<ActivityJoinResponse> joinResponse = this.baseMapper.getJoinProjectDoctorOrPatient(activityJoinRequest);
        return Result.success(CollUtil.isEmpty(joinResponse) ? 0 : 1);
    }

    /**
     * 查询项目绑定用户列表
     *
     * @param value
     * @param projectIds
     * @return
     */
    @Override
    public Map<Long, List<ActivityProjectPatientEntity>> getProjectBindUserMap(Integer value, List<Long> projectIds) {
        if (CollUtil.isEmpty(projectIds)) {
            return Maps.newHashMap();
        }
        List<ActivityProjectPatientEntity> projectBindUserList = this.baseMapper.getProjectBindUserList(value, projectIds);
        if (CollUtil.isEmpty(projectBindUserList)) {
            return Maps.newHashMap();
        }
        return projectBindUserList.stream().collect(Collectors.groupingBy(ActivityProjectPatientEntity::getProjectId));
    }

    /**
     * 获取医患项目标签信息
     *
     * @param ucIdList
     * @return
     */
    @Override
    public Map<Long, Map<Long, UserJoinProjectInfoVO>> getDoctorPatientProjectLabelInfo(Map<Long, List<Long>> ucIdList) {
        if (CollUtil.isEmpty(ucIdList) || CollectionUtil.isEmpty(doctorPatientProjectLabelConfig)) {
            return Maps.newHashMap();
        }
        //1.获取医患加入的项目信息
        List<Long> patientUcIds = ucIdList.values().stream().flatMap(List::stream).collect(Collectors.toList());
        List<Long> doctorUcIds = Lists.newArrayList(ucIdList.keySet());
        Map<Long, List<ActivityJoinResponse>> patientJoinProjectInfoMap = this.baseMapper.getUserJoinProjectInfo(AccountTypeEnum.PATIENT.getValue(), patientUcIds, Lists.newArrayList(doctorPatientProjectLabelConfig.keySet()))
                .stream().collect(Collectors.groupingBy(ActivityJoinResponse::getUcUserId));
        Map<Long, List<ActivityJoinResponse>> doctorJoinProjectInfoMap = this.baseMapper.getUserJoinProjectInfo(AccountTypeEnum.DOCTOR.getValue(), doctorUcIds, Lists.newArrayList(doctorPatientProjectLabelConfig.keySet()))
                .stream().collect(Collectors.groupingBy(ActivityJoinResponse::getUcUserId));

        Map<Long, List<ActivityProjectPatientGroupEntity>> activityProjectPatientGroupMap = activityProjectPatientGroupDao.selectList(new LambdaQueryWrapper<ActivityProjectPatientGroupEntity>().in(ActivityProjectPatientGroupEntity::getUcDoctorId, ucIdList.keySet())
                        .in(ActivityProjectPatientGroupEntity::getProjectCode, Lists.newArrayList(doctorPatientProjectLabelConfig.keySet()))
                        .eq(ActivityProjectPatientGroupEntity::getDeleteFlag, DelFlagEnum.NO.getValue())
                        .eq(ActivityProjectPatientGroupEntity::getPatientGroupStatus, 0))
                .stream().collect(Collectors.groupingBy(ActivityProjectPatientGroupEntity::getUcDoctorId));
        //2.组装结果集
        Map<Long, Map<Long, UserJoinProjectInfoVO>> result = Maps.newHashMap();
        ucIdList.forEach((doctorUcId, patientUcIdList) -> {
            //医生加入的项目编码列表
            List<String> doctorJoinProjectCodeList = doctorJoinProjectInfoMap.getOrDefault(doctorUcId, Lists.newArrayList()).stream().map(ActivityJoinResponse::getProjectCode).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(doctorJoinProjectCodeList)) {
                Map<Long, UserJoinProjectInfoVO> userJoinProjectInfoVOMap = Maps.newHashMap();
                Map<String, ActivityJoinResponse> activityJoinMap = patientUcIdList.stream()
                        .map(patientJoinProjectInfoMap::get).filter(Objects::nonNull)
                        .flatMap(List::stream).collect(Collectors.toMap(ActivityJoinResponse::getProjectCode, dto -> dto, (v1, v2) -> v1));
                patientUcIdList.stream()
                        .map(patientJoinProjectInfoMap::get).filter(Objects::nonNull)
                        .flatMap(List::stream).filter(s -> s.getProjectCode().equals(ActivityEnum.WORK_WOMEN.getCode()) && doctorJoinProjectCodeList.contains(s.getProjectCode()))
                        .collect(Collectors.groupingBy(ActivityJoinResponse::getUcUserId))
                        .forEach((patientUcId, activityJoinResponseList) -> {
                            List<UserJoinProjectInfoVO.ProjectInfoVO> projectInfoVOList = activityJoinResponseList.stream()
                                    .map(s -> UserJoinProjectInfoVO.ProjectInfoVO.builder().projectCode(s.getProjectCode()).projectName(doctorPatientProjectLabelConfig.get(s.getProjectCode())).joinTime(s.getJoinTime()).build())
                                    .collect(Collectors.toList());
                            UserJoinProjectInfoVO userJoinProjectInfoVO = UserJoinProjectInfoVO.builder()
                                    .userType(AccountTypeEnum.PATIENT.getValue())
                                    .ucUserId(patientUcId)
                                    .projectInfoVOList(Lists.newArrayList(projectInfoVOList.stream().sorted(Comparator.comparing(UserJoinProjectInfoVO.ProjectInfoVO::getJoinTime))
                                                    .collect(Collectors.toMap(UserJoinProjectInfoVO.ProjectInfoVO::getProjectCode, dto -> dto, (v1, v2) -> v1)).values()).stream()
                                            .sorted(Comparator.comparing(UserJoinProjectInfoVO.ProjectInfoVO::getJoinTime)).collect(Collectors.toList()))
                                    .build();
                            userJoinProjectInfoVOMap.put(patientUcId, userJoinProjectInfoVO);
                        });
                Map<Long, List<ActivityProjectPatientGroupEntity>> patientGroupEntityMap = activityProjectPatientGroupMap.getOrDefault(doctorUcId, Lists.newArrayList())
                        .stream().filter(s -> patientUcIdList.contains(s.getUcPatientId()))
                        .collect(Collectors.groupingBy(ActivityProjectPatientGroupEntity::getUcPatientId));
                if (CollectionUtil.isNotEmpty(patientGroupEntityMap)) {
                    patientGroupEntityMap.forEach((patientUcId, groupEntitys) -> {
                        UserJoinProjectInfoVO userJoinProjectInfoVO = userJoinProjectInfoVOMap.getOrDefault(patientUcId, new UserJoinProjectInfoVO());
                        userJoinProjectInfoVO.setUserType(AccountTypeEnum.PATIENT.getValue());
                        userJoinProjectInfoVO.setUcUserId(patientUcId);
                        List<UserJoinProjectInfoVO.ProjectInfoVO> projectInfoVOS = Optional.ofNullable(userJoinProjectInfoVO.getProjectInfoVOList()).orElse(Lists.newArrayList());
                        groupEntitys.stream().sorted(Comparator.comparing(ActivityProjectPatientGroupEntity::getPatientJoinTime))
                                .collect(Collectors.toMap(ActivityProjectPatientGroupEntity::getProjectCode, dto -> dto, (v1, v2) -> v1)).forEach((k, v) -> {
                                    if (activityJoinMap.containsKey(v.getProjectCode()) && doctorJoinProjectCodeList.contains(v.getProjectCode())) {
                                        projectInfoVOS.add(UserJoinProjectInfoVO.ProjectInfoVO.builder().projectCode(v.getProjectCode()).projectName(doctorPatientProjectLabelConfig.get(v.getProjectCode())).joinTime(v.getPatientJoinTime()).build());
                                    }
                                });
                        userJoinProjectInfoVO.setProjectInfoVOList(projectInfoVOS.stream().sorted(Comparator.comparing(UserJoinProjectInfoVO.ProjectInfoVO::getJoinTime)).collect(Collectors.toList()));
                        userJoinProjectInfoVOMap.put(patientUcId, userJoinProjectInfoVO);
                    });
                }
                result.put(doctorUcId, userJoinProjectInfoVOMap);
            }
        });
        return result;
    }

    /**
     * 查询医生和患者关联项目信息
     *
     * @param activityJoinRequest
     * @return
     */
    @Override
    public Result<List<ActivityJoinResponse>> joinProjectDoctorAndPatientInfo(ActivityJoinRequest activityJoinRequest) {
        log.info("关联医生和患者 joinProjectDoctorAndPatientInfo activityJoinRequest:{}", JSONObject.toJSONString(activityJoinRequest));
        Ensure.that(activityJoinRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(activityJoinRequest.getUserType()).isNotNull().orThrowBusinessException("用户类型不能为空");
        Ensure.that(activityJoinRequest.getUcUserId()).isNotNull().orThrowBusinessException("用户id不能为空");
        List<ActivityJoinResponse> response = this.baseMapper.getJoinProjectDoctorOrPatient(activityJoinRequest);

        // 处理医生团队的医生加入项目情况
        handleDoctorTeamJoinProject(activityJoinRequest, response);
        return Result.success(response);
    }

    private void handleDoctorTeamJoinProject(ActivityJoinRequest activityJoinRequest, List<ActivityJoinResponse> response) {
        if (!Objects.equals(activityJoinRequest.getUserType(), AccountTypeEnum.DOCTOR.getValue())) {
            return;
        }
        // 是医生时  需要额外查询医生团队的医生加入项目情况
        log.info("handleDoctorTeamJoinProject 查询医生加入项目时需额外查询医生团队加入项目的情况");
        ActivityJoinRequest newRequest = BeanMapper.map(activityJoinRequest, ActivityJoinRequest.class);
        newRequest.setUserType(AccountTypeEnum.DOCTOR_TEAM.getValue());
        newRequest.setUcUserId(null);
        List<ActivityJoinResponse> doctorTeamResponse = this.baseMapper.getJoinProjectDoctorOrPatient(newRequest);
        if (CollectionUtil.isEmpty(doctorTeamResponse)) {
            log.info("handleDoctorTeamJoinProject 查询医生加入项目时需额外查询医生团队加入项目的情况 未查询到加入项目的医生团队");
            return;
        }
        // doctorTeamResponse 根据ucUserId分组
        Map<Long, List<ActivityJoinResponse>> doctorTeamResponseMap = doctorTeamResponse.stream().collect(Collectors.groupingBy(ActivityJoinResponse::getUcUserId));
        // 查询团队成员
        List<Long> teamIds = doctorTeamResponse.stream().map(ActivityJoinResponse::getUcUserId).collect(Collectors.toList());
        List<DoctorTeamDetailResponse> teamDetailResponses = doctorRemotePlus.listTeamInfos(teamIds);

        // 过滤掉已解散的团队
        teamDetailResponses = teamDetailResponses.stream().filter(detailResponse -> detailResponse.getDismissFlag() == 0).collect(Collectors.toList());
        if (CollUtil.isEmpty(teamDetailResponses)) {
            log.info("handleDoctorTeamJoinProject 过滤掉已解散团队后 无加入项目团队 teamIds={}", teamIds);
            return;
        }
        log.info("handleDoctorTeamJoinProject 绑定项目的医生团队teamIds:{}, 过滤已解散的团队后 teamIds:{}", teamIds, teamDetailResponses.stream().map(DoctorTeamDetailResponse::getId).collect(Collectors.toList()));
        for (DoctorTeamDetailResponse teamDetailResponse : teamDetailResponses) {
            if (teamDetailResponse.getAllUcDoctorIdList().contains(activityJoinRequest.getUcUserId())) {
                List<ActivityJoinResponse> activityJoinResponses = doctorTeamResponseMap.get(teamDetailResponse.getId());
                if (CollUtil.isNotEmpty(activityJoinResponses)) {
                    log.info("handleDoctorTeamJoinProject 团队成员包含该医生 医生加入项目 activityJoinRequest.getUcUserId():{}, teamId={}, projectId={}",
                            activityJoinRequest.getUcUserId(), teamDetailResponse.getId(), activityJoinResponses.stream().map(ActivityJoinResponse::getProjectId).collect(Collectors.toList()));
                    response.addAll(activityJoinResponses);
                }
            }
        }
    }

    /**
     * 考虑医生团队加入项目的情况
     *
     * @param userType
     * @param ucUserId
     * @return
     */
    @Override
    public List<ActivityProjectPatientEntity> getBindProjectList(Integer userType, Long ucUserId) {
        List<ActivityProjectPatientEntity> bindList = this.getBindList(userType, ucUserId);
        if (!Objects.equals(userType, AccountTypeEnum.DOCTOR.getValue())) {
            return bindList;
        }
        // 是医生时  需要额外查询医生团队的医生加入项目情况
        log.info("getBindProjectList 查询医生加入项目时需额外查询医生团队加入项目的情况");
        List<ActivityProjectPatientEntity> bindDoctorTeamList = this.getBindList(AccountTypeEnum.DOCTOR_TEAM.getValue(), null);
        if (CollectionUtil.isEmpty(bindDoctorTeamList)) {
            log.info("getBindProjectList 查询医生加入项目时需额外查询医生团队加入项目的情况 未查询到加入项目的医生团队");
            return bindList;
        }
        // doctorTeamResponse 根据ucUserId分组
        Map<Long, List<ActivityProjectPatientEntity>> doctorTeamResponseMap = bindDoctorTeamList.stream().collect(Collectors.groupingBy(ActivityProjectPatientEntity::getUcUserId));
        // 查询团队成员
        List<Long> teamIds = bindDoctorTeamList.stream().map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
        List<DoctorTeamDetailResponse> teamDetailResponses = doctorRemotePlus.listTeamInfos(teamIds);

        // 过滤掉已解散的团队
        teamDetailResponses = teamDetailResponses.stream().filter(detailResponse -> detailResponse.getDismissFlag() == 0).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(teamDetailResponses)) {
            log.info("getBindProjectList 过滤掉已解散团队后 无加入项目团队 teamIds={}", teamIds);
            return bindList;
        }
        log.info("getBindProjectList 绑定项目的医生团队teamIds:{}, 过滤已解散的团队后 teamIds:{}", teamIds, teamDetailResponses.stream().map(DoctorTeamDetailResponse::getId).collect(Collectors.toList()));
        for (DoctorTeamDetailResponse teamDetailResponse : teamDetailResponses) {
            if (teamDetailResponse.getAllUcDoctorIdList().contains(ucUserId)) {
                List<ActivityProjectPatientEntity> activityJoinResponses = doctorTeamResponseMap.get(teamDetailResponse.getId());
                if (CollUtil.isNotEmpty(activityJoinResponses)) {
                    log.info("getBindProjectList 团队成员包含该医生 医生加入项目 ucUserId():{}, teamId={}, projectId={}",
                            ucUserId, teamDetailResponse.getId(), activityJoinResponses.stream().map(ActivityProjectPatientEntity::getProjectId).collect(Collectors.toList()));
                    bindList.addAll(activityJoinResponses);
                }
            }
        }
        return bindList;
    }

    @Override
    public ActivityProjectDoctorInfoVO projectDoctorInfos(ActivityProjectPatientDTO request) {
        log.info("doctorInfos projectDoctorInfos request={}", request);
        AssertUtils.notTrue(request == null, "参数不能为空");
        AssertUtils.notTrue(request.getProjectId() == null && StrUtil.isEmpty(request.getProjectCode()), "项目id或code不能为空");
        ActivityProjectDoctorInfoVO vo = new ActivityProjectDoctorInfoVO();

        // 查询项目信息
        ActivityProjectManageEntity project = getActivityProjectManageEntity(request);
        if (project == null) {
            log.error("projectDoctorInfos 未查询到项目 request={}", request);
            return vo;
        }

        // 查询加入项目的医生和医生团队
        List<ActivityProjectPatientEntity> joinDoctorInfos = getJoinActivityProjectPatientEntities(project);
        if (CollUtil.isEmpty(joinDoctorInfos)) {
            log.info("projectDoctorInfos 未查询到加入项目的医生和医生团队 projectId={}", project.getId());
            return vo;
        }

        List<Long> doctorTypeUcDoctorIds = joinDoctorInfos.stream().filter(doctor -> doctor.getUserType().equals(AccountTypeEnum.DOCTOR.getValue()))
                .map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
        Set<Long> allDoctorIds = new HashSet<>();
        transUcDoctorIdToDoctorId(doctorTypeUcDoctorIds, allDoctorIds);


        // 查询医生团队信息  过滤掉已解散的团队
        Set<Long> teamTypeUcDoctorIds = new HashSet<>();
        Set<Long> teamTypeDoctorIds = new HashSet<>();
        List<Long> doctorTeamIds = fillDoctorTeamTypeResponse(joinDoctorInfos, teamTypeUcDoctorIds, teamTypeDoctorIds);

        Set<Long> allUcDoctorIds = new HashSet<>();
        if (CollectionUtil.isNotEmpty(doctorTypeUcDoctorIds)) {
            allUcDoctorIds.addAll(doctorTypeUcDoctorIds);
        }
        if (CollectionUtil.isNotEmpty(teamTypeDoctorIds)) {
            allDoctorIds.addAll(teamTypeDoctorIds);
        }
        allUcDoctorIds.addAll(teamTypeUcDoctorIds);

        vo.setDoctorTeamIds(doctorTeamIds);
        vo.setDoctorTypeUcDoctorIds(doctorTypeUcDoctorIds);
        vo.setTeamTypeUcDoctorIds(new ArrayList<>(teamTypeUcDoctorIds));
        vo.setAllUcDoctorIds(new ArrayList<>(allUcDoctorIds));
        vo.setAllDoctorIds(new ArrayList<>(allDoctorIds));

        return vo;
    }

    private List<Long> fillDoctorTeamTypeResponse(List<ActivityProjectPatientEntity> joinDoctorInfos, Set<Long> teamTypeUcDoctorIds, Set<Long> teamTypeDoctorIds) {
        List<Long> doctorTeamIds = joinDoctorInfos.stream().filter(doctor -> doctor.getUserType().equals(AccountTypeEnum.DOCTOR_TEAM.getValue()))
                .map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
        log.info("projectDoctorInfos 医生团队teamIds:{}", doctorTeamIds);
        List<DoctorTeamDetailResponse> teamDetailResponses = doctorRemotePlus.listTeamInfos(doctorTeamIds);
        teamDetailResponses = teamDetailResponses.stream().filter(detailResponse -> detailResponse.getDismissFlag() == 0).collect(Collectors.toList());
        doctorTeamIds = teamDetailResponses.stream().map(DoctorTeamDetailResponse::getId).collect(Collectors.toList());

        // 团队类型加入项目医生
        teamDetailResponses.forEach(teamDetailInfo -> {
            if (CollectionUtil.isNotEmpty(teamDetailInfo.getAllUcDoctorIdList())) {
                teamTypeUcDoctorIds.addAll(teamDetailInfo.getAllUcDoctorIdList());
                teamTypeDoctorIds.addAll(teamDetailInfo.getAllDoctorIdList());
            }
        });
        return doctorTeamIds;
    }

    private void transUcDoctorIdToDoctorId(List<Long> doctorTypeUcDoctorIds, Set<Long> allDoctorIds) {
        if (CollectionUtil.isNotEmpty(doctorTypeUcDoctorIds)) {
            // 根据 doctorTypeUcDoctorIds 查询 doctorIds
            List<DoctorVO> doctorVOS = doctorRemotePlus.selectDoctorInfoByUcDoctorIds(doctorTypeUcDoctorIds);
            if (CollectionUtil.isNotEmpty(doctorVOS)) {
                List<Long> doctorTypeDoctorIds = doctorVOS.stream().map(DoctorVO::getId).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(doctorTypeDoctorIds)) {
                    allDoctorIds.addAll(doctorTypeDoctorIds);
                }
            }
        }
    }

    private List<ActivityProjectPatientEntity> getJoinActivityProjectPatientEntities(ActivityProjectManageEntity project) {
        List<Integer> userTypes = Arrays.asList(AccountTypeEnum.DOCTOR.getValue(), AccountTypeEnum.DOCTOR_TEAM.getValue());
        return this.list(Wrappers.<ActivityProjectPatientEntity>lambdaQuery()
                .eq(ActivityProjectPatientEntity::getProjectId, project.getId())
                .in(ActivityProjectPatientEntity::getUserType, userTypes)
                .eq(ActivityProjectPatientEntity::getUserStatus, 0));
    }

    private ActivityProjectManageEntity getActivityProjectManageEntity(ActivityProjectPatientDTO request) {
        ActivityProjectManageEntity project = activityProjectManageService.getOne(Wrappers.<ActivityProjectManageEntity>lambdaQuery()
                .eq(request.getProjectId() != null, ActivityProjectManageEntity::getId, request.getProjectId())
                .eq(StrUtil.isNotEmpty(request.getProjectCode()), ActivityProjectManageEntity::getProjectCode, request.getProjectCode())
                .last("limit 1"));
        return project;
    }

    /**
     * 获取医生绑定患者中加入该项目的患者列表
     *
     * @param searchProjectPatientListReq
     * @return
     */
    @Override
    public PageResult<DoctorProjectPatientVO> searchProjectPatientList(SearchProjectPatientListReq searchProjectPatientListReq) {
        ActivityEnum activityEnum = ActivityEnum.getByCode(searchProjectPatientListReq.getProjectCode());
        Ensure.that(activityEnum).isNotNull().orThrowBusinessException("项目不存在");
        ActivityProjectManageEntity activityProjectManageEntity = activityProjectManageService.getOne(new LambdaQueryWrapper<ActivityProjectManageEntity>().eq(ActivityProjectManageEntity::getProjectCode, searchProjectPatientListReq.getProjectCode()).eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        Ensure.that(activityProjectManageEntity).isNotNull().orThrowBusinessException("项目不存在");
        if (Objects.isNull(searchProjectPatientListReq.getPageNo())) {
            searchProjectPatientListReq.setPageNo(1);
        }
        if (Objects.isNull(searchProjectPatientListReq.getPageSize())) {
            searchProjectPatientListReq.setPageSize(10);
        }
        Page<DoctorProjectPatientVO> page = new Page<>(searchProjectPatientListReq.getPageNo(), searchProjectPatientListReq.getPageSize());
        Page<DoctorProjectPatientVO> doctorProjectPatientVOPage = this.baseMapper.searchProjectPatientPageList(page, UserUtil.getUserId(), activityProjectManageEntity.getId(), searchProjectPatientListReq.getPatientName());
        List<DoctorProjectPatientVO> records = doctorProjectPatientVOPage.getRecords();
        if (CollectionUtil.isNotEmpty(records) && ActivityEnum.WORK_WOMEN.getCode().equals(activityProjectManageEntity.getProjectCode())) {
            records.forEach(s -> s.setGroupId(workingWomanProjectDefaultGroupId));
        }
        return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void compensatePatientAssociatedProject(Long ucUserId) {
        UcUserEntity ucUser = ucUserService.getById(ucUserId);
        if (Objects.isNull(ucUser)) {
            log.error("补偿关联项目失败，用户不存在 ucUserId:{}", ucUserId);
            throw new BusinessException("用户不存在");
        }
        String unionId = ucUser.getUnionId();
        if (StrUtil.isBlank(unionId)) {
            log.error("补偿关联项目失败，用户未绑定微信 ucUserId:{}", ucUserId);
            throw new BusinessException("用户未绑定微信");
        }
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getUnionId, unionId)
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.PATIENT.getValue())
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .eq(ActivityProjectPatientEntity::getUcUserId, 0);
        List<ActivityProjectPatientEntity> entities = this.baseMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(entities)) {
            return;
        }
        entities.forEach(entity -> {
            entity.setUcUserId(ucUserId);
            entity.setChangedBy(ucUserId);
            entity.setChangedAt(new Date());
        });
        this.updateBatchById(entities);
    }

    @Override
    public DoctorJoinProjectInfoDTO queryDoctorJoinProjectInfo(DoctorJoinRequest doctorJoinRequest) {
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.queryActivityManageInfoByProjectId(doctorJoinRequest.getProjectId());
        if (Objects.isNull(activityManageInfoResponse)) {
            return null;
        }
        ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
        activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        activityJoinRequest.setUcUserId(doctorJoinRequest.getUcUserId());
        activityJoinRequest.setProjectCode(activityManageInfoResponse.getProjectCode());
        //查询医生和患者关联项目信息，医生团队逻辑新增
        Result<List<ActivityJoinResponse>> listResult = joinProjectDoctorAndPatientInfo(activityJoinRequest);
        if (Objects.isNull(listResult) || !listResult.isSuccess() || CollectionUtils.isEmpty(listResult.getData()) || Objects.isNull(listResult.getData().get(0))) {
            return null;
        }
        List<ActivityJoinResponse> list = listResult.getData();
        DoctorJoinProjectInfoDTO doctorJoinProjectInfoDTO = new DoctorJoinProjectInfoDTO();
        doctorJoinProjectInfoDTO.setProjectEndTime(activityManageInfoResponse.getEndTime());
        doctorJoinProjectInfoDTO.setJoinTime(list.get(0).getJoinTime());
        return doctorJoinProjectInfoDTO;
    }

    @Override
    @Dlock(
            prefix = RedisKeyGenerator.ACTIVITY_PROJECT_BIND_DOCTOR_LOCK,
            name = "#activityJoinRequest.doctorMobile",
            waitTime = 1,
            leaseTime = 30
    )
    public Result<Void> mindBodyBindDoctor(ActivityJoinRequest activityJoinRequest) {
        Ensure.that(activityJoinRequest).isNotNull().orThrowBusinessException("参数不能为空");
        Ensure.that(activityJoinRequest.getDoctorMobile()).isNotNullOrEmpty().orThrowBusinessException("用户手机号");
        Ensure.that(activityJoinRequest.getProjectCode()).isNotNullOrEmpty().orThrowBusinessException("项目code不能为空");
        return SpringUtil.getBean(ActivityProjectPatientServiceImpl.class).mindBodyBindDoctorLock(activityJoinRequest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> mindBodyBindDoctorLock(ActivityJoinRequest activityJoinRequest) {
        DoctorEntity doctorByPhone = doctorService.getDoctorByPhone(activityJoinRequest.getDoctorMobile());
        if (Objects.isNull(doctorByPhone)) {
            throw new BusinessException("医生不存在");
        }
        Long ucUserId = doctorByPhone.getUcUserId();
        if (Objects.isNull(ucUserId)) {
            throw new BusinessException("医生ucUserId为空");
        }
        ActivityManageInfoResponse projectInfo = activityProjectManageService.getByCode(activityJoinRequest.getProjectCode());
        if (Objects.isNull(projectInfo)) {
            throw new BusinessException("项目不存在");
        }
        LambdaQueryWrapper<ActivityProjectOrgEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectOrgEntity::getProjectId, projectInfo.getProjectId())
                .eq(ActivityProjectOrgEntity::getOrgType, 1)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue());
        ActivityProjectOrgEntity orgInfo = activityProjectOrgService.query().getBaseMapper().selectList(queryWrapper).stream().findFirst().orElse(null);
        if (Objects.isNull(orgInfo)){
            throw new BusinessException("项目机构信息初始化异常");
        }
        LambdaQueryWrapper<ActivityProjectPatientEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProjectPatientEntity::getUcUserId, ucUserId)
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
                .eq(ActivityProjectPatientEntity::getProjectId, projectInfo.getProjectId())
                .eq(ActivityProjectPatientEntity::getOrgId, orgInfo.getId())
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, DelFlagEnum.NO.getValue());
        if (CollUtil.isNotEmpty(this.list(wrapper))){
            log.info("mindBodyBindDoctor 医生已关联项目");
            return Result.success();
        }
        ActivityProjectPatientEntity entity = new ActivityProjectPatientEntity();
        entity.setUserType(AccountTypeEnum.DOCTOR.getValue());
        entity.setUcUserId(ucUserId);
        entity.setProjectId(projectInfo.getProjectId());
        entity.setOrgId(orgInfo.getId());
        entity.setBindSource(ActivityUserBindSourceEnum.BD_PRE_REGISTER_SCAN.getCode());
        this.save(entity);
        return Result.success();
    }

    @Override
    public List<ActivityJoinResponse> joinProjectDoctorAndPatientInfos(ActivityJoinRequest activityJoinRequest) {
        log.info("关联医生和患者 joinProjectDoctorAndPatientInfos activityJoinRequest:{}", JSONObject.toJSONString(activityJoinRequest));
        Ensure.that(activityJoinRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(activityJoinRequest.getUserType()).isNotNull().orThrowBusinessException("用户类型不能为空");
        Ensure.that(activityJoinRequest.getUcUserIds()).isNotEmpty().orThrowBusinessException("用户ucId列表不能为空");
        return this.baseMapper.getJoinProjectDoctorOrPatients(activityJoinRequest);
    }

    @Override
    public PageResult<ActivityProjectDoctorDetailResponse> getProjectDoctorDetail(ActivityProjectDoctorDetailRequest request) {
        log.info("获取医生详情 getProjectDoctorDetail request:{}", JSONObject.toJSONString(request));
        Ensure.that(request).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(request.getProjectId()).isNotNull().orThrowBusinessException("项目id不能为空");
        ActivityProjectManageEntity projectInfo = activityProjectManageService.getById(request.getProjectId());
        Ensure.that(projectInfo).isNotNull().orThrowBusinessException("项目不存在");
        request.setThirdPartyType(ActivityEnum.getThirdPartyTypeByCode(projectInfo.getProjectCode()));
        //状态映射处理
        dealStatusMapping(request);
        Page<ActivityProjectDoctorDetailResponse> page = new Page<>(request.getPageNo(), request.getPageSize());
        Page<ActivityProjectDoctorDetailResponse> activityProjectDoctorDetailResponsePage = this.baseMapper.getProjectDoctorDetailPage(page, request);
        List<ActivityProjectDoctorDetailResponse> records = activityProjectDoctorDetailResponsePage.getRecords();
        records.forEach(this::processStatusMapping);
        return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    private void dealStatusMapping(ActivityProjectDoctorDetailRequest request) {
        // 使用枚举静态方法获取状态列表
        Optional.ofNullable(request.getAuthStatus())
                .ifPresent(status -> request.setAuthStatusList(
                        DoctorRecordStatusEnum.getByCertifiedStatus(status).stream()
                                .map(DoctorRecordStatusEnum::getValue)
                                .collect(Collectors.toList())
                ));

        Optional.ofNullable(request.getTaxStatus())
                .ifPresent(status -> {
                            if (status == 0) {
                                //未完成：除已完成临税登记的其他状态且无银行卡
                                request.setTaxStatusList(TaxStatusEnum.getByRegisteredStatus(status).stream().map(TaxStatusEnum::getValue).collect(Collectors.toList()));
                                request.setBankFlag(0);
                            } else if (status == 1) {
                                //已完成：已完成临税登记但无银行卡
                                request.setTaxStatusList(TaxStatusEnum.getByRegisteredStatus(status).stream().map(TaxStatusEnum::getValue).collect(Collectors.toList()));
                                request.setBankFlag(0);
                            } else if (status == 2) {
                                //已完成已提交：已完成临税登记且提交了银行卡
                                request.setTaxStatusList(TaxStatusEnum.getByRegisteredStatus(1).stream().map(TaxStatusEnum::getValue).collect(Collectors.toList()));
                                request.setBankFlag(1);
                            }
                        }
                );

        Optional.ofNullable(request.getRegisterStatus())
                .ifPresent(status -> request.setRegisterStatusList(
                        ThirdPartyRegisterExamineEnum.getByRegistrationStatus(status).stream()
                                .map(ThirdPartyRegisterExamineEnum::getValue)
                                .collect(Collectors.toList())
                ));
    }

    private void processStatusMapping(ActivityProjectDoctorDetailResponse response) {
        // 使用枚举直接处理映射
        response.setAuthStatusStr(response.getAuthStatus() != null ? DoctorRecordStatusEnum.fromCode(response.getAuthStatus()).toCertifiedStatusStr() : "未认证");
        response.setTaxStatusStr(response.getTaxStatus() != null ? TaxAndBankStatusEnum.getDescByValue(response.getTaxStatus()) : "未完成");
        response.setRegisterStatusStr(response.getRegisterStatus() != null ? ThirdPartyRegisterExamineEnum.fromCode(response.getRegisterStatus()).toRegistrationStatusStr() : "未注册");

        response.setAuthStatus(response.getAuthStatus() != null ? DoctorRecordStatusEnum.fromCode(response.getAuthStatus()).toCertifiedStatus() : 0);
        response.setTaxStatus(response.getTaxStatus() != null ? response.getTaxStatus() : 0);
        response.setRegisterStatus(response.getRegisterStatus() != null ? ThirdPartyRegisterExamineEnum.fromCode(response.getRegisterStatus()).toRegistrationStatus() : 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBacklog(BacklogUpdateRequest backlogUpdateRequest) {
        log.info("更新数字营销医生单个开关 updateBacklog backlogUpdateRequest:{}", JSONObject.toJSONString(backlogUpdateRequest));
        Ensure.that(backlogUpdateRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(backlogUpdateRequest.getId()).isNotNull().orThrowBusinessException("id不能为空");
        Ensure.that(backlogUpdateRequest.getBacklogFlag()).isNotNull().orThrowBusinessException("开关不能为空");
        ActivityProjectPatientEntity activityProjectPatientEntity = this.baseMapper.selectById(backlogUpdateRequest.getId());
        if (Objects.isNull(activityProjectPatientEntity)) {
            throw new BusinessException("关联信息不存在");
        }
        activityProjectPatientEntity.setBacklogFlag(backlogUpdateRequest.getBacklogFlag());
        this.updateById(activityProjectPatientEntity);
        if (backlogUpdateRequest.getBacklogFlag() == 0) {
            // 关闭待办，要失效该医生的三方待办
            InvalidHealthTaskBacklogRequest request = new InvalidHealthTaskBacklogRequest();
            Integer thirdPartyType = ActivityEnum.getById(activityProjectPatientEntity.getProjectId()).getThirdPartyType(); // 101 102
            request.setBacklogBusinessType(ObjectUtil.equals(ThirdPartyEnum.HEALTH_WAY.getValue(), thirdPartyType)
                    ? BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue() : ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), thirdPartyType) ? BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue() : -1);
            request.setUcDoctorIdList(Collections.singletonList(activityProjectPatientEntity.getUcUserId()));
            doctorAssistantRemotePlus.invalidThirdPartyHealthTaskBacklogForCms(request);
        }
    }

    @Override
    public void manuallyRegister(ManuallyRegisterRequest manuallyRegisterRequest) {
        log.info("手动注册 manuallyRegister manuallyRegisterRequest:{}", JSONObject.toJSONString(manuallyRegisterRequest));
        Ensure.that(manuallyRegisterRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(manuallyRegisterRequest.getId()).isNotNull().orThrowBusinessException("id不能为空");
        ActivityProjectPatientEntity activityProjectPatientEntity = this.baseMapper.selectById(manuallyRegisterRequest.getId());
        if (Objects.isNull(activityProjectPatientEntity)) {
            throw new BusinessException("关联信息不存在");
        }
        Long projectId = activityProjectPatientEntity.getProjectId();
        ActivityProjectManageEntity one = activityProjectManageService.getOne(new LambdaQueryWrapper<ActivityProjectManageEntity>().eq(ActivityProjectManageEntity::getId, projectId));
        if (Objects.isNull(one)) {
            throw new BusinessException("关联项目不存在");
        }
        Long ucUserId = activityProjectPatientEntity.getUcUserId();
        if (Objects.isNull(ucUserId)) {
            throw new BusinessException("ucUserId为空");
        }
        Integer thirdPartyType = ActivityEnum.getThirdPartyTypeByCode(one.getProjectCode());
        if (Objects.isNull(thirdPartyType) || thirdPartyType == 0) {
            throw new BusinessException("不属于数字营销项目");
        }

        List<DoctorDetailsVO> doctorDetailsVOS = commonThirdDealHandler.doHandlerDealThirdRegister(Collections.singletonList(ucUserId), thirdPartyType);

        doctorDetailsVOS.forEach(doctorDetailsVO -> {
            ThirdPartyRegisterMqMsg msg = ThirdPartyRegisterMqMsg.builder()
                    .doctorDetailsVOS(doctorDetailsVO)
                    .thirdPartyType(thirdPartyType)
                    .businessNode(3).build();
            mqMessageHandler.sendMsg(mqProperties.getDoctorRegisterTopic(), null, msg);
            log.info("手动注册绑定医生消息成功 ucUserId:{}", doctorDetailsVO.getUcUserId());
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllBacklog(BacklogUpdateRequest backlogUpdateRequest) {
        log.info("更新数字营销医生总开关 updateAllBacklog backlogUpdateRequest:{}", JSONObject.toJSONString(backlogUpdateRequest));
        Ensure.that(backlogUpdateRequest).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(backlogUpdateRequest.getId()).isNotNull().orThrowBusinessException("projectId不能为空");
        Ensure.that(backlogUpdateRequest.getBacklogFlag()).isNotNull().orThrowBusinessException("开关不能为空");
        ActivityProjectManageEntity activityProjectManageEntity = activityProjectManageService.getById(backlogUpdateRequest.getId());
        if (Objects.isNull(activityProjectManageEntity)) {
            throw new BusinessException("关联信息不存在");
        }
        activityProjectManageEntity.setAllBacklogFlag(backlogUpdateRequest.getBacklogFlag());
        activityProjectManageService.updateById(activityProjectManageEntity);
        if (backlogUpdateRequest.getBacklogFlag() == 0) {
            // 关闭待办，要失效下面所有医生的三方待办
            ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
            activityJoinRequest.setProjectId(backlogUpdateRequest.getId());
            activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
            List<ActivityJoinResponse> list = this.baseMapper.getJoinProjectUser(activityJoinRequest);
            if (CollectionUtil.isEmpty(list)) {
                return;
            }
            List<Long> ucDoctorIdList = list.stream().map(ActivityJoinResponse::getUcUserId).distinct().collect(Collectors.toList());
            InvalidHealthTaskBacklogRequest request = new InvalidHealthTaskBacklogRequest();
            Integer thirdPartyType = ActivityEnum.getById(activityProjectManageEntity.getId()).getThirdPartyType(); // 101 102
            request.setBacklogBusinessType(ObjectUtil.equals(ThirdPartyEnum.HEALTH_WAY.getValue(), thirdPartyType)
                    ? BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue() : ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), thirdPartyType) ? BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue() : -1);
            request.setUcDoctorIdList(ucDoctorIdList);
            doctorAssistantRemotePlus.invalidThirdPartyHealthTaskBacklogForCms(request);
        }
    }

    @Override
    public List<ActivityProjectDoctorDetailResponse> getWillRegisterDigitalDoctor() {
        return this.baseMapper.getWillRegisterDigitalDoctor();
    }

    @Override
    public List<ActivityJoinResponse> joinedActivityProjects(Long doctorTeamId) {
        if (doctorTeamId == null) {
            return Collections.emptyList();
        }
        ActivityJoinRequest request = new ActivityJoinRequest();
        request.setUserType(AccountTypeEnum.DOCTOR_TEAM.getValue());
        request.setUcUserId(doctorTeamId);
        List<ActivityJoinResponse> doctorTeamResponse = this.baseMapper.getJoinProjectDoctorOrPatient(request);
        // 如果不为空  则对doctorTeamResponse 做筛选，projectId 需要去重 只取一条即可
        if (CollectionUtil.isNotEmpty(doctorTeamResponse)) {
            // 去重
            doctorTeamResponse = doctorTeamResponse.stream()
                    .filter(res -> res.getProjectId() != null)  // 可选：过滤空 projectId
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(
                                    ActivityJoinResponse::getProjectId,  // 以 projectId 作为 key
                                    response -> response,                // 保留原始对象
                                    (existing, replacement) -> existing,  // 冲突时保留已存在的记录（可替换为保留新记录）
                                    LinkedHashMap::new
                            ),
                            map -> new ArrayList<>(map.values())
                    ));

        }
        return doctorTeamResponse;
    }

    @Override
    public List<Long> getProjectIdByUcDoctorId(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
        activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        activityJoinRequest.setUcUserId(ucDoctorId);
        List<ActivityJoinResponse> activityJoinResponseList = this.baseMapper.getJoinProjectDoctorOrPatient(activityJoinRequest);
        return activityJoinResponseList.stream()
                .filter(r -> ActivityProjectStatusEnum.IN_PROGRESS.getValue().equals(r.getProjectStatus()))
                .map(ActivityJoinResponse::getProjectId)
                .distinct()
                .collect(Collectors.toList());
    }
}




