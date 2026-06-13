package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerConfigVO;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.user.dao.ActivityProjectManageDao;
import com.drstrong.health.user.dao.ActivityProjectPatientDao;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.request.eventTrace.ActivityProjectWomenOpenImTraceEvent;
import com.drstrong.health.user.dto.request.eventTrace.ActivityProjectWomenReadPopTraceEvent;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorTeamResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.entity.ActivityProjectCommonConfigEntity;
import com.drstrong.health.user.entity.ActivityProjectManageEntity;
import com.drstrong.health.user.entity.ActivityProjectOrgEntity;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityEventTraceEnum;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.enums.UserSceneEnum;
import com.drstrong.health.user.handler.AffiliationChangeLogHandler;
import com.drstrong.health.user.handler.PatientBacklogHandler;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.service.activity.*;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.activity.IActivityProjectOrgFromService;
import com.drstrong.health.user.service.activity.IActivityProjectOrgService;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.activity.bindStrategy.BindUserStrategyContext;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.eventTrace.factory.ActivityProjectWomenOpenImRecordFactory;
import com.drstrong.health.user.service.eventTrace.factory.ActivityProjectWomenReadPopRecordFactory;
import com.drstrong.health.user.service.source.ISourceService;
import com.drstrong.health.user.utils.GenerateUtil;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromQrCodeVO;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;
import com.drstrong.health.user.vo.source.ProjectPayloadResponse;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ActivityProjectManageServiceImpl extends ServiceImpl<ActivityProjectManageDao, ActivityProjectManageEntity> implements IActivityProjectManageService {

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private IActivityProjectOrgService activityProjectOrgService;

    @Resource
    private IActivityProjectOrgFromService activityProjectOrgFromService;

    @Resource
    private GenerateUtil generateUtil;
    @Resource
    private IDoctorService doctorService;

    @Value("${activity.join.doctor.limit:100000}")
    private Integer doctorLimit;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private BindUserStrategyContext strategyContext;

    @Resource
    private ISourceService sourceService;

    @Resource
    private ActivityProjectPatientDao activityProjectPatientDao;

    @Resource
    private AffiliationChangeLogHandler affiliationChangeLogHandler;

    @Value("${project.manager.configs:[\n" +
            "    {\n" +
            "        \"projectId\": 3,\n" +
            "        \"role\": 2,\n" +
            "        \"ucUserId\": 6023861\n" +
            "    },\n" +
            "    {\n" +
            "        \"projectId\": 3,\n" +
            "        \"role\": 3,\n" +
            "        \"ucUserId\": 6023861\n" +
            "    }\n" +
            "]}")
    private String projectManagerConfigs;

    /**
     * 项目-来源关系
     */
    @Value(value = "#{${uc.user.source.relation}}")
    private Map<String, Integer> ucUserSourceRelation;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    /**
     * 只查询心身临观项目的配置
     *
     * @return
     */
    public List<ProjectManagerConfigVO> parseManagerConfig(Long projectId) {
        if (StrUtil.isBlank(projectManagerConfigs)) {
            return Collections.emptyList();
        }
        try {
            List<ProjectManagerConfigVO> managerConfigs = JSON.parseArray(projectManagerConfigs, ProjectManagerConfigVO.class).stream()
                    .filter(item -> item.getProjectId() != null && projectId.equals(item.getProjectId()))
                    .collect(Collectors.toList());
            log.info("managerConfigs ={}", managerConfigs);
            return managerConfigs;
        } catch (Exception e) {
            log.error("解析 projectManagerConfigs 配置失败: {}", projectManagerConfigs, e);
            return Collections.emptyList();
        }
    }

    @Override
    public ActivityManageInfoResponse getImg(ActivityManageInfoRequest activityManageInfoRequest) {
        ActivityManageInfoResponse activityManageInfoResponse = new ActivityManageInfoResponse();
        ActivityProjectManageEntity activityProjectManageEntity = this.baseMapper.selectById(activityManageInfoRequest.getProjectId());
        if (Objects.isNull(activityProjectManageEntity)){
            return activityManageInfoResponse;
        }

        SourceCommonRequest sourceCommonRequest = new SourceCommonRequest();
        sourceCommonRequest.setUserType(AccountTypeEnum.PATIENT.getValue());
        ActivityProjectManageEntity json = new ActivityProjectManageEntity();
        Integer source = ucUserSourceRelation.get(activityProjectManageEntity.getProjectCode());
        if (Objects.nonNull(source)){
            //说明是项目来源
            sourceCommonRequest.setUserScene(UserSceneEnum.ACTIVITY_PROJECT.getValue());
        }else {
            source = UcUserSourceEnum.DEFAULT.getValue();
        }
        json.setProjectCode(activityProjectManageEntity.getProjectCode());
        sourceCommonRequest.setSource(source);
        sourceCommonRequest.setPayload(JSONObject.toJSONString(json));
        String imageUrl = Optional.ofNullable(sourceService.dynamicScanInfo(sourceCommonRequest))
                .filter(ProjectPayloadResponse.class::isInstance)
                .map(ProjectPayloadResponse.class::cast)
                .map(ProjectPayloadResponse::getUrl)
                .orElse("");

        activityManageInfoResponse.setProjectImgUrl(imageUrl);
        return activityManageInfoResponse;
    }

    @Override
    public ActivityManageInfoResponse getProjectStatus(ActivityManageInfoRequest activityManageInfoRequest) {
        Long projectId = activityManageInfoRequest.getProjectId();
        ActivityProjectManageEntity activityProjectManageEntity = this.baseMapper.selectById(projectId);
        Ensure.that(activityProjectManageEntity).isNotNull().orThrowBusinessException("project not exist");
        ActivityManageInfoResponse activityManageInfoResponse = BeanUtil.copyProperties(activityProjectManageEntity, ActivityManageInfoResponse.class);
        activityManageInfoResponse.setProjectId(projectId);
        // 设置邀请填写页中,填写名称的类别
        buildUserActivityConfig(activityProjectManageEntity.getProjectCommonConfig(), activityManageInfoResponse);
        return activityManageInfoResponse;
    }

    private void buildUserActivityConfig(String projectCommonConfig, ActivityManageInfoResponse activityManageInfoResponse) {
        if (StrUtil.isBlank(projectCommonConfig)) {
            activityManageInfoResponse.setPatientNameType(0);
        }
        ActivityProjectCommonConfigEntity activityProjectCommonConfigEntity = JSONUtil.toBean(projectCommonConfig, ActivityProjectCommonConfigEntity.class);
        if (Objects.isNull(activityProjectCommonConfigEntity) || Objects.isNull(activityProjectCommonConfigEntity.getPatientNameType())) {
            activityManageInfoResponse.setPatientNameType(0);
        } else {
            activityManageInfoResponse.setPatientNameType(activityProjectCommonConfigEntity.getPatientNameType());
        }
    }

    @Override
    public List<ActivityManageInfoResponse> getJoinProjectList(Integer userType, Long ucUserId) {

        // 查询医生加入项目的情况 需要考虑处理医生团队中的医生加入项目
        List<ActivityProjectPatientEntity> bindList = activityProjectPatientService.getBindProjectList(userType, ucUserId);

        if (CollectionUtils.isEmpty(bindList)) {
            return Lists.newArrayList();
        }
        List<ActivityProjectManageEntity> activityProjectManageEntities = this.baseMapper.selectBatchIds(bindList.stream().map(ActivityProjectPatientEntity::getProjectId).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(activityProjectManageEntities)) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(activityProjectManageEntities, ActivityManageInfoResponse.class);
    }

    @Override
    public List<ActivityManageInfoResponse> getProjectList(List<Long> projectIds) {
        if (CollectionUtils.isEmpty(projectIds)) {
            return Lists.newArrayList();
        }
        List<ActivityProjectManageEntity> activityProjectManageEntities = this.baseMapper.selectList(new LambdaQueryWrapper<ActivityProjectManageEntity>().in(ActivityProjectManageEntity::getId, projectIds)
                .eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        return BeanUtil.copyToList(activityProjectManageEntities, ActivityManageInfoResponse.class);
    }

    /**
     * 定时任务更新项目状态
     */
    @Override
    public void activityProjectStatus() {
        LambdaQueryWrapper<ActivityProjectManageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectManageEntity::getDelFlag, 0)
                .in(ActivityProjectManageEntity::getProjectStatus, ActivityProjectStatusEnum.NOT_STARTED.getValue(), ActivityProjectStatusEnum.IN_PROGRESS.getValue());
        List<ActivityProjectManageEntity> activityProjectManageEntities = this.baseMapper.selectList(queryWrapper);

        DateTime now = DateUtil.date();
        List<ActivityProjectManageEntity> updateList = new ArrayList<>();
        activityProjectManageEntities
                .forEach(project -> {
                    Date startTime = project.getStartTime();
                    Date endTime = project.getEndTime();

                    int newStatus;
                    if (DateUtil.compare(now, startTime) < 0) {
                        // 未开始
                        newStatus = ActivityProjectStatusEnum.NOT_STARTED.getValue();
                    } else if (DateUtil.compare(now, endTime) <= 0) {
                        // 进行中
                        newStatus = ActivityProjectStatusEnum.IN_PROGRESS.getValue();
                    } else {
                        // 已结束
                        newStatus = ActivityProjectStatusEnum.ENDED.getValue();
                    }

                    if (newStatus > project.getProjectStatus()) {
                        project.setProjectStatus(newStatus);
                        updateList.add(project);
                    }
                });
        //todo 定时任务处理已结束项目患者状态
        this.updateBatchById(updateList);

        // 处理 活动结束时 归属关系变更日志记录  医生及团队退出项目
        List<ActivityProjectManageEntity> endProjects = updateList.stream().filter(project -> Objects.equals(project.getProjectStatus(),
                ActivityProjectStatusEnum.ENDED.getValue())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(endProjects)) {
            Set<Long> endProjectIds = endProjects.stream().map(ActivityProjectManageEntity::getId).collect(Collectors.toSet());
            affiliationChangeLogHandler.doHandleProjectEnd(endProjectIds);
        }
    }

    @Override
    public PageResult<ActivityManageInfoResponse> findPageList(ActivityManageQueryRequest activityManageQueryRequest) {
        IPage<ActivityProjectManageEntity> iPage = new Page<>(activityManageQueryRequest.getPageNo(), activityManageQueryRequest.getPageSize());
        LambdaQueryWrapper<ActivityProjectManageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectManageEntity::getDelFlag, 0)
                .like(StrUtil.isNotBlank(activityManageQueryRequest.getProjectName()), ActivityProjectManageEntity::getProjectName, activityManageQueryRequest.getProjectName())
                .eq(Objects.nonNull(activityManageQueryRequest.getId()), ActivityProjectManageEntity::getId, activityManageQueryRequest.getId())
                .eq(Objects.nonNull(activityManageQueryRequest.getProjectStatus()), ActivityProjectManageEntity::getProjectStatus, activityManageQueryRequest.getProjectStatus())
                .ge(Objects.nonNull(activityManageQueryRequest.getStartTimeLeft()), ActivityProjectManageEntity::getStartTime, activityManageQueryRequest.getStartTimeLeft())
                .le(Objects.nonNull(activityManageQueryRequest.getStartTimeRight()), ActivityProjectManageEntity::getStartTime, activityManageQueryRequest.getStartTimeRight())
                .ge(Objects.nonNull(activityManageQueryRequest.getEndTimeLeft()), ActivityProjectManageEntity::getEndTime, activityManageQueryRequest.getEndTimeLeft())
                .le(Objects.nonNull(activityManageQueryRequest.getEndTimeRight()), ActivityProjectManageEntity::getEndTime, activityManageQueryRequest.getEndTimeRight())
                .orderByDesc(ActivityProjectManageEntity::getCreatedAt);
        IPage<ActivityProjectManageEntity> page = this.baseMapper.selectPage(iPage, queryWrapper);
        List<ActivityManageInfoResponse> activityManageInfoResponses = BeanUtil.copyToList(page.getRecords(), ActivityManageInfoResponse.class);
        return new PageResult<>(activityManageInfoResponses, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> saveProject(ActivityManageSaveRequest activityManageSaveRequest) {
        log.info("保存项目 : {}", JSONObject.toJSONString(activityManageSaveRequest));
        String projectName = activityManageSaveRequest.getProjectName();
        LambdaQueryWrapper<ActivityProjectManageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectManageEntity::getProjectName, projectName)
                .eq(ActivityProjectManageEntity::getDelFlag, 0);
        List<ActivityProjectManageEntity> entities = this.baseMapper.selectList(queryWrapper);
        if (CollectionUtils.isNotEmpty(entities)) {
            return Result.failed("项目名重复");
        }
        ActivityProjectManageEntity activityProjectManageEntity = BeanUtil.copyProperties(activityManageSaveRequest, ActivityProjectManageEntity.class);
        //开始时间从当天0点开始算和结束时间当天23点59分算
        activityProjectManageEntity.setStartTime(DateUtil.beginOfDay(activityProjectManageEntity.getStartTime()));
        //时间精度问题 强制截断毫秒
        String endTimeStr = DateUtil.format(activityProjectManageEntity.getEndTime(), "yyyy-MM-dd 23:59:59");
        activityProjectManageEntity.setEndTime(DateUtil.parse(endTimeStr));
        if (activityProjectManageEntity.getStartTime().after(activityProjectManageEntity.getEndTime())) {
            return Result.failed("开始时间大于结束时间");
        }
        activityProjectManageEntity.setProjectStatus(determineProjectStatus(activityProjectManageEntity));
        activityProjectManageEntity.setCreatedBy(UserUtil.getUserId());
        activityProjectManageEntity.setProjectCode(generateUtil.generateActivityCode());
        activityProjectManageEntity.setTitle(activityManageSaveRequest.getTitle());
        this.save(activityProjectManageEntity);

        ActivityProjectOrgEntity activityProjectOrgEntity = new ActivityProjectOrgEntity();
        activityProjectOrgEntity.setProjectId(activityProjectManageEntity.getId());
        activityProjectOrgEntity.setOrgType(1);
        activityProjectOrgEntity.setOrgName(activityProjectManageEntity.getProjectName());
        activityProjectOrgEntity.setCreatedBy(UserUtil.getUserId());
        activityProjectOrgEntity.setOrgCode(generateUtil.generateActivityOrgCode());
        //初始化机构
        activityProjectOrgService.save(activityProjectOrgEntity);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateProject(ActivityManageUpdateRequest activityManageUpdateRequest) {
        log.info("修改项目 : {}", JSONObject.toJSONString(activityManageUpdateRequest));
        //已开始项目不可修改开始时间
        ActivityProjectManageEntity entity = this.baseMapper.selectById(activityManageUpdateRequest.getId());
        if (ActivityProjectStatusEnum.IN_PROGRESS.getValue().equals(entity.getProjectStatus())) {
            if (!activityManageUpdateRequest.getStartTime().equals(entity.getStartTime())) {
                return Result.failed("已开始项目不可修改开始时间");
            }
        }
        if (ActivityProjectStatusEnum.ENDED.getValue().equals(entity.getProjectStatus())) {
            return Result.failed("已结束项目不可修改");
        }
        ActivityProjectManageEntity activityProjectManageEntity = BeanUtil.copyProperties(activityManageUpdateRequest, ActivityProjectManageEntity.class);
        activityProjectManageEntity.setProjectStatus(determineProjectStatus(activityProjectManageEntity));
        //开始时间从当天0点开始算和结束时间当天23点59分算
        activityProjectManageEntity.setStartTime(DateUtil.beginOfDay(activityProjectManageEntity.getStartTime()));
        //时间精度问题 强制截断毫秒
        String endTimeStr = DateUtil.format(activityProjectManageEntity.getEndTime(), "yyyy-MM-dd 23:59:59");
        activityProjectManageEntity.setEndTime(DateUtil.parse(endTimeStr));
        activityProjectManageEntity.setTitle(activityManageUpdateRequest.getTitle());
        activityProjectManageEntity.setChangedBy(UserUtil.getUserId());
        activityProjectManageEntity.setChangedAt(new Date());
        this.updateById(activityProjectManageEntity);
        return Result.success();
    }

    @Override
    @Dlock(
            prefix = RedisKeyGenerator.ACTIVITY_PROJECT_ADD_DOCTOR_LOCK,
            name = "#activityManageUpdateRequest.id",
            waitTime = 1,
            leaseTime = 10
    )
    public Result<Void> updateProjectContent(ActivityManageUpdateRequest activityManageUpdateRequest) {
        SpringUtil.getBean(ActivityProjectManageServiceImpl.class).updateProjectContentLock(activityManageUpdateRequest);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateProjectContentLock(ActivityManageUpdateRequest activityManageUpdateRequest) {
        log.info("修改项目内容 activityManageUpdateRequest:{}", JSONObject.toJSONString(activityManageUpdateRequest));
        Ensure.that(activityManageUpdateRequest).isNotNull().orThrowBusinessException("参数不能为null");
        Ensure.that(activityManageUpdateRequest.getId()).isNotNull().orThrowBusinessException("id不能为null");
        ActivityProjectManageEntity activityProjectManageEntity = this.baseMapper.selectById(activityManageUpdateRequest.getId());
        if (Objects.isNull(activityProjectManageEntity)) {
            throw new BusinessException("项目不存在");
        }
        if (ActivityProjectStatusEnum.ENDED.getValue().equals(activityProjectManageEntity.getProjectStatus())) {
            throw new BusinessException("已结束项目不可修改");
        }
        LambdaQueryWrapper<ActivityProjectOrgEntity> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.eq(ActivityProjectOrgEntity::getProjectId, activityManageUpdateRequest.getId())
                .eq(ActivityProjectOrgEntity::getOrgType, 1)
                .eq(ActivityProjectOrgEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectOrgEntity::getCreatedAt);
        ActivityProjectOrgEntity activityProjectOrgEntity = activityProjectOrgService.query()
                .getBaseMapper()
                .selectList(orgWrapper)
                .stream().findFirst().orElse(null);
        if (Objects.isNull(activityProjectOrgEntity)) {
            throw new BusinessException("项目机构信息初始化异常");
        }
        activityProjectOrgEntity.setProjectImgUrl(activityManageUpdateRequest.getProjectImgUrl());
        activityProjectOrgEntity.setProjectDoctorImgUrl(activityManageUpdateRequest.getProjectDoctorImgUrl());
        activityProjectOrgEntity.setProjectInfoImgUrl(activityManageUpdateRequest.getProjectInfoImgUrl());
        activityProjectOrgEntity.setProjectDoctorRegisterImgUrl(activityManageUpdateRequest.getProjectDoctorRegisterImgUrl());
        activityProjectOrgEntity.setChangedBy(UserUtil.getUserId());
        activityProjectOrgEntity.setChangedAt(new Date());
        activityProjectOrgService.updateById(activityProjectOrgEntity);
        activityManageUpdateRequest.setOrgId(activityProjectOrgEntity.getId());
        activityManageUpdateRequest.setProjectCode(activityProjectManageEntity.getProjectCode());
        //cms绑定医生到项目
        strategyContext.cmsBindDoctor(activityManageUpdateRequest);
        return Result.success();
    }

    private void dealDoctor(ActivityManageUpdateRequest activityManageUpdateRequest, ActivityProjectOrgEntity activityProjectOrgEntity) {
//        Set<Long> doctorSet = activityManageUpdateRequest.getDoctorVOS().stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet());
        Set<Long> doctorSet = activityManageUpdateRequest.getUcDoctorIds();
        if (doctorSet.size() > doctorLimit) {
            throw new BusinessException("选择参与医生不能超过" + doctorLimit + "个");
        }
        Long projectId = activityManageUpdateRequest.getId();
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .groupBy(ActivityProjectPatientEntity::getUcUserId);
        List<ActivityProjectPatientEntity> entities = activityProjectPatientService.lambdaQuery().getBaseMapper().selectList(queryWrapper);
        Set<Long> havingSet = entities.stream().map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toSet());
        //比较doctorUcIds和havingDoctorUcIds doctorUcIds中存在havingDoctorUcIds中不存在的则新增 doctorUcIds中不存在havingDoctorUcIds中存在的则删除
        List<Long> toAdd = new ArrayList<>(CollUtil.subtract(doctorSet, havingSet));
        List<Long> toRemove = new ArrayList<>(CollUtil.subtract(havingSet, doctorSet));
        // 处理新增医生
        if (!toAdd.isEmpty()) {
            log.info("dealDoctor 新增医生 toAdd:{}", JSONObject.toJSONString(toAdd));
            List<ActivityProjectPatientEntity> newEntities = toAdd.stream()
                    .map(id -> new ActivityProjectPatientEntity()
                            .setProjectId(projectId)
                            .setUcUserId(id)
                            .setUserType(AccountTypeEnum.DOCTOR.getValue())
                            .setOrgId(activityProjectOrgEntity.getId())
                            .setBindSource(ActivityUserBindSourceEnum.CMS.getCode())
                            .setUserStatus(0)
                            .setDelFlag(0)
                            .setCreatedBy(UserUtil.getUserId()))
                    .collect(Collectors.toList());
            activityProjectPatientService.saveBatch(newEntities);
            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
                    .joinProjectFlag(true)
                    .userType(AccountTypeEnum.DOCTOR.getValue())
                    .ucUserIds(toAdd)
                    .bussinessId(projectId)
                    .operator(UserUtil.getUserId())
                    .build());
        }

        // 处理删除医生
        if (!toRemove.isEmpty()) {
            log.info("dealDoctor 删除医生 toRemove:{}", JSONObject.toJSONString(toRemove));
            LambdaUpdateWrapper<ActivityProjectPatientEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                    .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
                    .in(ActivityProjectPatientEntity::getUcUserId, toRemove)
                    .set(ActivityProjectPatientEntity::getDelFlag, 1)
                    .set(ActivityProjectPatientEntity::getChangedBy, UserUtil.getUserId())
                    .set(ActivityProjectPatientEntity::getChangedAt, new Date());
            activityProjectPatientService.update(updateWrapper);
            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
                    .joinProjectFlag(false)
                    .userType(AccountTypeEnum.DOCTOR.getValue())
                    .ucUserIds(toRemove)
                    .bussinessId(projectId)
                    .operator(UserUtil.getUserId())
                    .build());
        }

    }

    @Override
    public ActivityManageInfoResponse getByCode(String projectCode) {
        ActivityProjectManageEntity activityProjectManageEntity = this.getOne(Wrappers.lambdaQuery(ActivityProjectManageEntity.class)
                .eq(ActivityProjectManageEntity::getProjectCode,projectCode)
                .last(" limit 1"));
        return Optional.ofNullable(activityProjectManageEntity).map(entity -> BeanUtil.copyProperties(entity, ActivityManageInfoResponse.class)).orElse(null);
    }

    @Override
    public ActivityProjectCommonConfigEntity getCommonConfigByCode(String projectCode) {
        if (StrUtil.isBlank(projectCode)) {
            return null;
        }
        ActivityProjectManageEntity activityProjectManageEntity = this.getOne(Wrappers.lambdaQuery(ActivityProjectManageEntity.class)
                .eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ActivityProjectManageEntity::getProjectCode, projectCode)
                .last(" limit 1"));
        if (Objects.isNull(activityProjectManageEntity) || StrUtil.isBlank(activityProjectManageEntity.getProjectCommonConfig())) {
            return null;
        }
        return JSONUtil.toBean(activityProjectManageEntity.getProjectCommonConfig(), ActivityProjectCommonConfigEntity.class);
    }

    @Override
    public ActivityManageInfoResponse queryActivityManageInfoByProjectId(Long projectId) {
        if (Objects.isNull(projectId)) {
            return null;
        }
        ActivityProjectManageEntity activityProjectManageEntity = this.getBaseMapper().selectById(projectId);
        if (Objects.isNull(activityProjectManageEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(activityProjectManageEntity, ActivityManageInfoResponse.class);
    }

    /**
     * 根据时间计算项目状态
     */
    private Integer determineProjectStatus(ActivityProjectManageEntity activityProjectManageEntity) {
        Date now = new Date();
        Date start = activityProjectManageEntity.getStartTime();
        Date end = activityProjectManageEntity.getEndTime();

        if (now.before(start)) {
            return ActivityProjectStatusEnum.NOT_STARTED.getValue();
        } else if (now.before(end) || now.equals(end)) {
            return ActivityProjectStatusEnum.IN_PROGRESS.getValue();
        } else {
            return ActivityProjectStatusEnum.ENDED.getValue();
        }
    }

    @Override
    public List<ActivityInfoVO> getActivityInfos(ActivityFindRequest activityFindRequest) {
        log.info("getActivityInfos activityFindRequest:{}", JSONObject.toJSONString(activityFindRequest));
        Ensure.that(activityFindRequest).isNotNull().orThrowBusinessException("参数不能为空");
        if (CollUtil.isEmpty(activityFindRequest.getProjectIds()) && CollUtil.isEmpty(activityFindRequest.getProjectCodes())) {
            throw new BusinessException("参数不能同时为空");
        }
        List<ActivityInfoVO> infoVOS = new ArrayList<>();
        LambdaQueryWrapper<ActivityProjectManageEntity> proWrapper = new LambdaQueryWrapper<>();
        if (CollUtil.isNotEmpty(activityFindRequest.getProjectIds())) {
            proWrapper.in(ActivityProjectManageEntity::getId, activityFindRequest.getProjectIds());
        } else {
            proWrapper.in(ActivityProjectManageEntity::getProjectCode, activityFindRequest.getProjectCodes());
        }
        proWrapper.eq(ActivityProjectManageEntity::getDelFlag, 0);
        List<ActivityProjectManageEntity> activityProjectManageEntities = this.list(proWrapper);
        List<Long> projectIds = activityProjectManageEntities.stream().map(ActivityProjectManageEntity::getId).collect(Collectors.toList());
        getInfoFromOrg(infoVOS, activityProjectManageEntities, projectIds);
        if (Objects.equals(activityFindRequest.getSearchType(), 1)) {
            getDoctorInfo(infoVOS, projectIds);
            getDoctorTeamInfo(infoVOS, projectIds);
        }
        buildInviteDoctorFlag(infoVOS);
        return infoVOS;
    }

    private void getDoctorTeamInfo(List<ActivityInfoVO> infoVOS, List<Long> projectIds) {
        if (CollUtil.isEmpty(projectIds)) {
            return;
        }
        Map<Long, List<ActivityProjectPatientEntity>> map = activityProjectPatientService.getProjectBindUserMap(AccountTypeEnum.DOCTOR_TEAM.getValue(), projectIds);
        Set<Long> allDoctorTeamIds = map.values().stream()
                .flatMap(List::stream)
                .map(ActivityProjectPatientEntity::getUcUserId)
                .collect(Collectors.toSet());
        if (CollUtil.isEmpty(allDoctorTeamIds)) {
            return;
        }


        List<ActivityCMSDoctorTeamResponse> teamInfos = batchGetDoctorTeamInfos(allDoctorTeamIds);
        Map<Long, ActivityCMSDoctorTeamResponse> doctorTeamMap = teamInfos.stream()
                .collect(Collectors.toMap(ActivityCMSDoctorTeamResponse::getTeamId, Function.identity()));
        infoVOS.forEach(infoVO -> {
            List<ActivityProjectPatientEntity> entities = map.get(infoVO.getProjectId());
            if (CollUtil.isNotEmpty(entities)) {
                List<ActivityCMSDoctorTeamResponse> doctorTeamVOS = entities.stream()
                        .map(ActivityProjectPatientEntity::getUcUserId)
                        .map(doctorTeamMap::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                infoVO.setDoctorTeamVOS(doctorTeamVOS);
            }
        });
    }

    private List<ActivityCMSDoctorTeamResponse> batchGetDoctorTeamInfos(Set<Long> allDoctorTeamIds) {
        List<DoctorTeamDetailResponse> teamDetailResponses = doctorRemotePlus.listTeamInfos(new ArrayList<>(allDoctorTeamIds));
        log.info("batchGetDoctorTeamInfos allDoctorTeamIds:{}, teamDetailResponses={}", JSONObject.toJSONString(allDoctorTeamIds), JSONObject.toJSONString(teamDetailResponses));
        // teamDetailResponses 根据id toMap
        Map<Long, DoctorTeamDetailResponse> teamDetailMap = teamDetailResponses.stream()
                .collect(Collectors.toMap(DoctorTeamDetailResponse::getId, Function.identity(), (v1, v2) -> v1));

        List<ActivityCMSDoctorTeamResponse> responses = new ArrayList<>();
        allDoctorTeamIds.forEach(teamId -> {
            DoctorTeamDetailResponse detailResponse = teamDetailMap.get(teamId);
            if (detailResponse != null) {
                ActivityCMSDoctorTeamResponse doctorTeamVO = new ActivityCMSDoctorTeamResponse();
                doctorTeamVO.setTeamId(teamId);
                doctorTeamVO.setLeaderId(detailResponse.getTeamLeaderId());
                doctorTeamVO.setTeamName(detailResponse.getTeamName());
                doctorTeamVO.setLeaderName(detailResponse.getTeamLeaderName());
                responses.add(doctorTeamVO);
            }
        });
        return responses;
    }

    private void getDoctorInfo(List<ActivityInfoVO> infoVOS, List<Long> projectIds) {
        if (CollUtil.isEmpty(projectIds)) {
            return;
        }
        Map<Long, List<ActivityProjectPatientEntity>> map = activityProjectPatientService.getProjectBindUserMap(AccountTypeEnum.DOCTOR.getValue(), projectIds);
        Set<Long> allDoctorUcIds = map.values().stream()
                .flatMap(List::stream)
                .map(ActivityProjectPatientEntity::getUcUserId)
                .collect(Collectors.toSet());
        if (CollUtil.isEmpty(allDoctorUcIds)) {
            return;
        }
        List<ActivityCMSDoctorResponse> doctorSimpleUserInfoResponses = doctorService.selectCMSDoctorSimpleUserInfoByUcUserIds(new ArrayList<>(allDoctorUcIds));
        List<ActivityCMSDoctorResponse> allDoctors = Optional.ofNullable(doctorSimpleUserInfoResponses)
                .orElse(Lists.newArrayList());
        Map<Long, ActivityCMSDoctorResponse> doctorMap = allDoctors.stream()
                .collect(Collectors.toMap(ActivityCMSDoctorResponse::getUcUserId, Function.identity()));
        infoVOS.forEach(infoVO -> {
            List<ActivityProjectPatientEntity> entities = map.get(infoVO.getProjectId());
            if (CollUtil.isNotEmpty(entities)) {
                List<ActivityCMSDoctorResponse> doctorVOS = entities.stream()
                        .map(ActivityProjectPatientEntity::getUcUserId)
                        .map(doctorMap::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                infoVO.setDoctorVOS(doctorVOS);
            }
        });
    }


    private void getInfoFromOrg(List<ActivityInfoVO> infoVOS, List<ActivityProjectManageEntity> activityProjectManageEntities, List<Long> projectIds) {
        if (CollUtil.isEmpty(projectIds)) {
            return;
        }
        LambdaQueryWrapper<ActivityProjectOrgEntity> orgWrapper = new LambdaQueryWrapper<>();
        orgWrapper.in(ActivityProjectOrgEntity::getProjectId, projectIds)
                .eq(ActivityProjectOrgEntity::getOrgType, 1)
                .eq(ActivityProjectOrgEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectOrgEntity::getCreatedAt);
        List<ActivityProjectOrgEntity> activityProjectOrgEntities = activityProjectOrgService.list(orgWrapper);
        Map<Long, ActivityProjectOrgEntity> orgEntityMap = activityProjectOrgEntities.stream().collect(Collectors.toMap(ActivityProjectOrgEntity::getProjectId, org -> org, (v1, v2) -> v1));
        activityProjectManageEntities.forEach(x -> {
            ActivityInfoVO activityInfoVO = new ActivityInfoVO();
            BeanUtil.copyProperties(x, activityInfoVO);
            activityInfoVO.setProjectId(x.getId());
            activityInfoVO.setProjectName(x.getProjectName());
            activityInfoVO.setProjectCode(x.getProjectCode());
            activityInfoVO.setProjectStatus(x.getProjectStatus());
            activityInfoVO.setStartTime(x.getStartTime());
            activityInfoVO.setEndTime(x.getEndTime());
            activityInfoVO.setProjectImgUrl(Objects.isNull(orgEntityMap.get(x.getId())) ? CharSequenceUtil.EMPTY : orgEntityMap.get(x.getId()).getProjectImgUrl());
            activityInfoVO.setProjectDoctorImgUrl(Objects.isNull(orgEntityMap.get(x.getId())) ? CharSequenceUtil.EMPTY : orgEntityMap.get(x.getId()).getProjectDoctorImgUrl());
            activityInfoVO.setProjectInfoImgUrl(Objects.isNull(orgEntityMap.get(x.getId())) ? CharSequenceUtil.EMPTY : orgEntityMap.get(x.getId()).getProjectInfoImgUrl());
            activityInfoVO.setProjectDoctorRegisterImgUrl(Objects.isNull(orgEntityMap.get(x.getId())) ? CharSequenceUtil.EMPTY : orgEntityMap.get(x.getId()).getProjectDoctorRegisterImgUrl());
            activityInfoVO.setTitle(x.getTitle());
            activityInfoVO.setJoinNum(strategyContext.getProjectJoinUserCount(x.getProjectCode()));
            infoVOS.add(activityInfoVO);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(ActivityManageUpdateRequest activityManageUpdateRequest) {
        log.info("delete activityManageUpdateRequest:{}", JSONObject.toJSONString(activityManageUpdateRequest));
        Ensure.that(activityManageUpdateRequest).isNotNull().orThrowBusinessException("参数不能为空");
        Ensure.that(activityManageUpdateRequest.getId()).isNotNull().orThrowBusinessException("id不能为空");
        Long projectId = activityManageUpdateRequest.getId();
        ActivityProjectManageEntity activityProjectManageEntity = this.baseMapper.selectById(projectId);
        Ensure.that(activityProjectManageEntity).isNotNull().orThrowBusinessException("项目不存在");
        Ensure.that(ActivityProjectStatusEnum.IN_PROGRESS.getValue().equals(activityProjectManageEntity.getProjectStatus()))
                .isFalse()
                .orThrowBusinessException("项目进行中无法删除");
        Ensure.that(ActivityProjectStatusEnum.ENDED.getValue().equals(activityProjectManageEntity.getProjectStatus()))
                .isFalse()
                .orThrowBusinessException("项目已结束无法删除");
        LambdaUpdateWrapper<ActivityProjectManageEntity> updateWrapper = new LambdaUpdateWrapper<ActivityProjectManageEntity>()
                .set(ActivityProjectManageEntity::getDelFlag, 1)
                .set(ActivityProjectManageEntity::getChangedBy, UserUtil.getUserId())
                .set(ActivityProjectManageEntity::getChangedAt, new Date())
                .eq(ActivityProjectManageEntity::getId, projectId);
        this.update(updateWrapper);
        LambdaQueryWrapper<ActivityProjectOrgEntity> queryOrgWrapper = new LambdaQueryWrapper<>();
        queryOrgWrapper.eq(ActivityProjectOrgEntity::getProjectId, projectId)
                .eq(ActivityProjectOrgEntity::getOrgType, 1)
                .eq(ActivityProjectOrgEntity::getDelFlag, 0);
        List<ActivityProjectOrgEntity> activityProjectOrgEntities = activityProjectOrgService.list(queryOrgWrapper);
        if (CollUtil.isNotEmpty(activityProjectOrgEntities)) {
            LambdaUpdateWrapper<ActivityProjectOrgEntity> updateOrgWrapper = new LambdaUpdateWrapper<>();
            updateOrgWrapper.set(ActivityProjectOrgEntity::getDelFlag, 1)
                    .set(ActivityProjectOrgEntity::getChangedBy, UserUtil.getUserId())
                    .set(ActivityProjectOrgEntity::getChangedAt, new Date())
                    .in(ActivityProjectOrgEntity::getId, activityProjectOrgEntities.stream().map(ActivityProjectOrgEntity::getId).collect(Collectors.toList()));
            activityProjectOrgService.update(updateOrgWrapper);
        }
        //项目删除处理关联医生或者患者
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .groupBy(ActivityProjectPatientEntity::getUcUserId);
        List<ActivityProjectPatientEntity> userEntities = activityProjectPatientService.lambdaQuery().getBaseMapper().selectList(queryWrapper);
        if (CollUtil.isNotEmpty(userEntities)) {
            //删除通知
            List<Long> doctorUcIds = userEntities.stream()
                    .filter(x -> AccountTypeEnum.DOCTOR.getValue().equals(x.getUserType()))
                    .map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
            List<Long> allUcIds = userEntities.stream().map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
                    .joinProjectFlag(false)
                    .userType(AccountTypeEnum.DOCTOR.getValue())
                    .ucUserIds(doctorUcIds)
                    .bussinessId(activityManageUpdateRequest.getId())
                    .operator(UserUtil.getUserId())
                    .build());
            //删除关联
            LambdaUpdateWrapper<ActivityProjectPatientEntity> updateUserWrapper = new LambdaUpdateWrapper<>();
            updateUserWrapper.set(ActivityProjectPatientEntity::getDelFlag, 1)
                    .set(ActivityProjectPatientEntity::getChangedBy, UserUtil.getUserId())
                    .set(ActivityProjectPatientEntity::getChangedAt, new Date())
                    .in(ActivityProjectPatientEntity::getUcUserId, allUcIds)
                    .eq(ActivityProjectPatientEntity::getProjectId, projectId)
                    .eq(ActivityProjectPatientEntity::getDelFlag, 0);
            activityProjectPatientService.update(updateUserWrapper);
        }
        return Result.success();
    }

    @Override
    public DigitalMarketingProjectDetailVO getActivityProjectDetailForDigital(Long projectId) {
        if (ObjectUtil.isNull(projectId)) {
            return null;
        }
        DigitalMarketingProjectDetailVO vo = new DigitalMarketingProjectDetailVO();
        ActivityFindRequest activityFindRequest = new ActivityFindRequest();
        activityFindRequest.setProjectIds(Collections.singletonList(projectId));
        List<ActivityInfoVO> activityInfos = this.getActivityInfos(activityFindRequest);
        if (CollectionUtil.isNotEmpty(activityInfos)) {
            vo.setActivityInfo(activityInfos.get(0));
        }
        ActivityProjectDoctorDetailRequest request = new ActivityProjectDoctorDetailRequest();
        request.setProjectId(projectId);
        log.info("获取医生详情 getProjectDoctorDetail request:{}", JSONObject.toJSONString(request));
        Ensure.that(request).isNotNull().orThrowBusinessException("参数为空");
        Ensure.that(request.getProjectId()).isNotNull().orThrowBusinessException("项目id不能为空");
        ActivityProjectManageEntity projectInfo = this.getById(request.getProjectId());
        Ensure.that(projectInfo).isNotNull().orThrowBusinessException("项目不存在");
        request.setThirdPartyType(ActivityEnum.getThirdPartyTypeByCode(projectInfo.getProjectCode()));
        List<ActivityProjectDoctorDetailResponse> activityProjectDoctorDetailResponseList = activityProjectPatientDao.getProjectDoctorDetailList(request);
        if (CollectionUtil.isNotEmpty(activityProjectDoctorDetailResponseList)) {
            vo.setActivityProjectDoctorDetails(activityProjectDoctorDetailResponseList);
        }
        return vo;
    }

    @Override
    public List<ActivityProjectManageEntity> getByCodeList(List<String> projectCode) {
        if (CollectionUtils.isEmpty(projectCode)){
            return new ArrayList<>();
        }
        return this.list(Wrappers.lambdaQuery(ActivityProjectManageEntity.class)
                .in(ActivityProjectManageEntity::getProjectCode, projectCode).orderByDesc(ActivityProjectManageEntity::getId));
    }

    @Override
    public List<ActivityManageInfoResponse> getActivityList(ActivityManageQueryListRequest request) {
        if (Objects.isNull(request)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ActivityProjectManageEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectManageEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(request.getId() != null, ActivityProjectManageEntity::getId, request.getId())
                .eq(request.getProjectId() != null, ActivityProjectManageEntity::getId, request.getProjectId())
                .eq(request.getProjectStatus() != null, ActivityProjectManageEntity::getProjectStatus, request.getProjectStatus())
                .in(CollectionUtils.isNotEmpty(request.getProjectCodeList()), ActivityProjectManageEntity::getProjectCode, request.getProjectCodeList())
                .like(StrUtil.isNotBlank(request.getProjectName()), ActivityProjectManageEntity::getProjectName, request.getProjectName());

        List<ActivityProjectManageEntity> activityProjectManageEntities = this.baseMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(activityProjectManageEntities, ActivityManageInfoResponse.class);
    }

    @Override
    public ProjectManagerInfoVO projectManagerInfos(ActivityProjectPatientDTO request) {
        log.info("获取项目管理信息 projectManagerInfos request:{}", JSONObject.toJSONString(request));
        AssertUtils.notTrue(request.getProjectId() == null, "项目id不能为空");

        ProjectManagerInfoVO vo = new ProjectManagerInfoVO().setProjectId(request.getProjectId())
                .setUcDoctorIds(new ArrayList<>()).setUcAssistantIds(new ArrayList<>());
        List<ProjectManagerConfigVO> managerConfigs = parseManagerConfig(request.getProjectId());
        // 将 managerConfigs 转为jsonString
        if (CollectionUtil.isNotEmpty(managerConfigs)) {
            vo.setProjectManagerConfigValue(JSON.toJSONString(managerConfigs));
            vo.setUcDoctorIds(managerConfigs.stream().filter(config -> config.getRole().equals(AccountTypeEnum.DOCTOR.getValue()))
                    .map(ProjectManagerConfigVO::getUcUserId).distinct().collect(Collectors.toList()));
            vo.setUcAssistantIds(managerConfigs.stream().filter(config -> config.getRole().equals(AccountTypeEnum.ASSISTANT.getValue()))
                    .map(ProjectManagerConfigVO::getUcUserId).distinct().collect(Collectors.toList()));
        }

        log.info("获取项目管理信息 projectManagerInfos response:{}", JSONObject.toJSONString(vo));
        return vo;
    }

    @Override
    public Boolean isDoctorManager(String projectCode, Long ucUserId) {
        log.info("查询用户是否是项目组管理员,projectCode:{},userId:{}", projectCode, ucUserId);
        ActivityEnum byCode = ActivityEnum.getByCode(projectCode);
        Ensure.that(byCode).isNotNull().orThrowBusinessException("项目不存在");
        ActivityProjectPatientDTO dto = new ActivityProjectPatientDTO();
        dto.setProjectCode(projectCode);
        dto.setProjectId(byCode.getId());
        ProjectManagerInfoVO projectManagerInfoVO = projectManagerInfos(dto);
        if (projectManagerInfoVO != null) {
            List<Long> ucDoctorIds = projectManagerInfoVO.getUcDoctorIds();
            return ucDoctorIds.contains(ucUserId);
        }
        return Boolean.FALSE;
    }

    @Override
    public Integer getSourceByCode(String projectCode) {
        if (Objects.isNull(ucUserSourceRelation)){
            return 0;
        }
        Integer integer = ucUserSourceRelation.get(projectCode);
        if (Objects.isNull(integer)){
            return 0;
        }
        return integer;
    }

    @Override
    public void buildProjectEventTrace(ActivityEventTraceRequest request) {
        AssertUtils.notTrue(Objects.isNull(request), "参数异常");
        ActivityEventTraceEnum traceEnum = Arrays.stream(ActivityEventTraceEnum.values())
                .filter(e -> e.getValue().equals(request.getActivityTraceType()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("请输入正确的项目操作类型"));

        switch (traceEnum) {
            case OPEN_IM_MSG:
                eventTraceSDK.preSaveBusinessEventRecord(new ActivityProjectWomenOpenImTraceEvent(), new ActivityProjectWomenOpenImRecordFactory(request,patientRemotePlus));
                // 打开短信链接逻辑
                break;
            case READ_POPULAR_SCIENCE:
                // 查看科普逻辑
                eventTraceSDK.preSaveBusinessEventRecord(new ActivityProjectWomenReadPopTraceEvent(), new ActivityProjectWomenReadPopRecordFactory(request,patientRemotePlus));
                break;
            default:
                throw new BusinessException("未知操作类型");
        }
    }


    private void buildInviteDoctorFlag(List<ActivityInfoVO> infoVOS) {
        try {
            if (CollectionUtils.isEmpty(infoVOS)) {
                return;
            }
            List<String> projectCodeList = infoVOS.stream().map(ActivityInfoVO::getProjectCode).distinct().collect(Collectors.toList());
            List<ActivityFromQrCodeRequest> request = new ArrayList<>();
            for (String projectCode : projectCodeList) {
                ActivityFromQrCodeRequest activityFromQrCodeRequest = new ActivityFromQrCodeRequest();
                activityFromQrCodeRequest.setProjectCode(projectCode);
                request.add(activityFromQrCodeRequest);
            }
            List<ActivityProjectFromQrCodeVO> formQrCodeMessage = activityProjectOrgFromService.getFormQrCodeMessage(request);
            if (CollectionUtils.isEmpty(formQrCodeMessage)) {
                return;
            }
            Map<String, ActivityProjectFromQrCodeVO> qrCodeVOMap = formQrCodeMessage.stream().collect(Collectors.toMap(ActivityProjectFromQrCodeVO::getProjectCode, t -> t, (v1, v2) -> v1));
            for (ActivityInfoVO activityInfoVO : infoVOS) {
                ActivityProjectFromQrCodeVO vo = qrCodeVOMap.get(activityInfoVO.getProjectCode());
                if (Objects.nonNull(vo)) {
                    activityInfoVO.setInviteDoctorFlag(YesNoEnum.YES.getValue());
                } else {
                    activityInfoVO.setInviteDoctorFlag(YesNoEnum.NO.getValue());
                }
            }
        } catch (Exception e) {
            log.error("获取获取项目微信分享内容失败", e);
        }
    }

    @Override
    public Map<Long, String> queryProjectCodeMapByScaleIdList(List<Long> scaleIdList) {
        if (CollectionUtil.isEmpty(scaleIdList)) {
            return Maps.newHashMap();
        }

        try {
            LambdaQueryWrapper<ActivityProjectManageEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(ActivityProjectManageEntity::getId, ActivityProjectManageEntity::getProjectCode);
            queryWrapper.eq(ActivityProjectManageEntity::getDelFlag, 0);

            // 使用 JSON_CONTAINS 函数查询包含指定 scaleId 的项目
            queryWrapper.and(wrapper -> {
                for (Long scaleId : scaleIdList) {
                    // 不再添加双引号，直接使用数值进行匹配
                    wrapper.or().apply("JSON_CONTAINS(scale_ids, CAST({0} AS JSON))", scaleId);
                }
            });

            List<ActivityProjectManageEntity> projectList = this.list(queryWrapper);

            return CollectionUtil.isNotEmpty(projectList) ?
                    projectList.stream()
                            .collect(Collectors.toMap(
                                    ActivityProjectManageEntity::getId,
                                    ActivityProjectManageEntity::getProjectCode
                            )) :
                    Maps.newHashMap();

        } catch (Exception e) {
            log.error("根据量表ID列表查询项目编码映射失败，scaleIdList: {}", scaleIdList, e);
            return Maps.newHashMap();
        }
    }
}
