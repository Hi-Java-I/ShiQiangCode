package com.drstrong.health.user.service.activity.bindStrategy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.DoctorOperationResultDTO;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.handler.AffiliationChangeLogHandler;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public abstract class AbstractBindStrategy implements BindUserStrategy {

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;


    @Value("${activity.join.doctor.limit:100000}")
    private Integer doctorLimit;

    @Value("${activity.join.doctorTeam.limit:1000}")
    private Integer doctorTeamLimit;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private AffiliationChangeLogHandler affiliationChangeLogHandler;

    @Override
    public UcUserSourceEnum getStrategyType() {
        return null;
    }

    @Override
    public abstract ActivityEnum getActivityEnum();

    @Override
    public void handle(BindUserSourceInfo bindUserSourceInfo) {

    }

    @Override
    public void doHandleLock(BindUserSourceInfo bindUserSourceInfo) {

    }

    @Override
    public Integer joinProjectCount(String projectCode) {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DoctorOperationResultDTO cmsBindDoctor(ActivityManageUpdateRequest activityManageUpdateRequest) {

        // 处理绑定医生
        DoctorOperationResultDTO dto = bindDoctorInfo(activityManageUpdateRequest);

        // 处理绑定医生团队
        bindDoctorTeamInfo(activityManageUpdateRequest);

        return dto;
    }

    private void bindDoctorTeamInfo(ActivityManageUpdateRequest activityManageUpdateRequest) {
        List<Long> doctorTeamIds = activityManageUpdateRequest.getDoctorTeamIds();
        if (doctorTeamIds == null) {
            doctorTeamIds = new ArrayList<>();
        }
        if (doctorTeamIds.size() > doctorTeamLimit) {
            throw new BusinessException("选择参与医生团队不能超过" + doctorTeamLimit + "个");
        }

        Long projectId = activityManageUpdateRequest.getId();
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .groupBy(ActivityProjectPatientEntity::getUcUserId);
        List<ActivityProjectPatientEntity> entities = activityProjectPatientService.lambdaQuery().getBaseMapper().selectList(queryWrapper);

        if (CollectionUtil.isEmpty(doctorTeamIds) && CollectionUtil.isEmpty(entities)) {
            log.info("处理绑定医生团队 doctorTeamIds为空");
            return;
        }

        Long userId = UserUtil.getUserId();
        List<Long> toAdd = new ArrayList<>();
        List<Long> toRemove;
        if (CollectionUtil.isEmpty(doctorTeamIds)) {
            // 清空绑定的医生团队
            toRemove = entities.stream().map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toList());
        } else {
            List<DoctorTeamDetailResponse> teamDetailResponses = doctorRemotePlus.listTeamInfos(new ArrayList<>(doctorTeamIds));
            Set<Long> effectTeamIds = teamDetailResponses.stream().filter(detailResponse -> detailResponse.getDismissFlag() == 0).map(DoctorTeamDetailResponse::getId).collect(Collectors.toSet());
            Set<Long> havingSet = entities.stream().map(ActivityProjectPatientEntity::getUcUserId).collect(Collectors.toSet());
            //比较doctorUcIds和havingDoctorUcIds doctorUcIds中存在havingDoctorUcIds中不存在的则新增 doctorUcIds中不存在havingDoctorUcIds中存在的则删除
            toAdd = new ArrayList<>(CollUtil.subtract(doctorTeamIds, havingSet));
            toRemove = new ArrayList<>(CollUtil.subtract(havingSet, doctorTeamIds));

            doHandleToAddDoctorTeam(activityManageUpdateRequest, toAdd, effectTeamIds, teamDetailResponses, projectId, userId);
        }

        // 处理删除医生团队
        doHandleRemoveDoctorTeam(toRemove, projectId, userId);

        // 处理 归属关系变更日志记录  医生团队出入项目记录
        affiliationChangeLogHandler.doHandleRecordProjectChange(AffiliationChangeRequest.PARTICIPANT_TYPE_TEAM, toAdd, toRemove, projectId, userId);

    }

    private void doHandleRemoveDoctorTeam(List<Long> toRemove, Long projectId, Long userId) {
        if (!toRemove.isEmpty()) {
            log.info("dealDoctorTeam 删除医生团队 toRemove:{}", JSONObject.toJSONString(toRemove));
            LambdaUpdateWrapper<ActivityProjectPatientEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                    .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                    .in(ActivityProjectPatientEntity::getUcUserId, toRemove)
                    .set(ActivityProjectPatientEntity::getDelFlag, 1)
                    .set(ActivityProjectPatientEntity::getChangedBy, userId)
                    .set(ActivityProjectPatientEntity::getChangedAt, new Date());
            activityProjectPatientService.update(updateWrapper);
//            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
//                    .joinProjectFlag(false)
//                    .userType(AccountTypeEnum.DOCTOR.getValue())
//                    .ucUserIds(toRemove)
//                    .bussinessId(projectId)
//                    .operator(UserUtil.getUserId())
//                    .build());

        }
    }

    private void doHandleToAddDoctorTeam(ActivityManageUpdateRequest activityManageUpdateRequest, List<Long> toAdd, Set<Long> effectTeamIds, List<DoctorTeamDetailResponse> teamDetailResponses, Long projectId, Long userId) {
        // 处理新增医生团队
        if (!toAdd.isEmpty()) {
            // 校验 toAdd 的元素在 effectTeamIds 里面都有
            if (!effectTeamIds.containsAll(toAdd)) {
                toAdd.removeAll(effectTeamIds);
                throw new BusinessException("选择的医生团队已解散或不存在：" + toAdd);
            }

            log.info("dealDoctorTeam 新增医生团队 toAdd:{}", JSONObject.toJSONString(toAdd));
            // 新增校验  只能加入新类型团队
            List<DoctorTeamDetailResponse> addTeams = teamDetailResponses.stream().filter(detailResponse -> toAdd.contains(detailResponse.getId())).collect(Collectors.toList());
            addTeams.forEach(team -> {
                AssertUtils.notTrue(team.getTeamType() != 2, team.getTeamName() + "不支持添加至项目中");
            });

            List<ActivityProjectPatientEntity> newEntities = toAdd.stream()
                    .map(id -> new ActivityProjectPatientEntity()
                            .setProjectId(projectId)
                            .setUcUserId(id)
                            .setUserType(AccountTypeEnum.DOCTOR_TEAM.getValue())
                            .setOrgId(activityManageUpdateRequest.getOrgId())
                            .setBindSource(ActivityUserBindSourceEnum.CMS.getCode())
                            .setUserStatus(0)
                            .setDelFlag(0)
                            .setCreatedBy(userId))
                    .collect(Collectors.toList());
            activityProjectPatientService.saveBatch(newEntities);
//            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
//                    .joinProjectFlag(true)
//                    .userType(AccountTypeEnum.DOCTOR.getValue())
//                    .ucUserIds(toAdd)
//                    .bussinessId(projectId)
//                    .operator(UserUtil.getUserId())
//                    .build());
        }
    }

    private DoctorOperationResultDTO bindDoctorInfo(ActivityManageUpdateRequest activityManageUpdateRequest) {
        // Set<Long> doctorSet = activityManageUpdateRequest.getDoctorVOS().stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet());
        Set<Long> doctorSet = activityManageUpdateRequest.getUcDoctorIds();
        if (CollectionUtil.isEmpty(doctorSet)) {
            doctorSet = activityManageUpdateRequest.getDoctorVOS().stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet());
        }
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
        Long userId = UserUtil.getUserId();
        // 处理新增医生
        if (!toAdd.isEmpty()) {
            log.info("dealDoctor 新增医生 toAdd:{}", JSONObject.toJSONString(toAdd));
            List<ActivityProjectPatientEntity> newEntities = toAdd.stream()
                    .map(id -> new ActivityProjectPatientEntity()
                            .setProjectId(projectId)
                            .setUcUserId(id)
                            .setUserType(AccountTypeEnum.DOCTOR.getValue())
                            .setOrgId(activityManageUpdateRequest.getOrgId())
                            .setBindSource(ActivityUserBindSourceEnum.CMS.getCode())
                            .setUserStatus(0)
                            .setDelFlag(0)
                            .setCreatedBy(userId))
                    .collect(Collectors.toList());
            activityProjectPatientService.saveBatch(newEntities);
            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
                    .joinProjectFlag(true)
                    .userType(AccountTypeEnum.DOCTOR.getValue())
                    .ucUserIds(toAdd)
                    .bussinessId(projectId)
                    .operator(userId)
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
                    .set(ActivityProjectPatientEntity::getChangedBy, userId)
                    .set(ActivityProjectPatientEntity::getChangedAt, new Date());
            activityProjectPatientService.update(updateWrapper);
            doctorRemotePlus.saveProjectNotice(SendAppNoticeReq.builder()
                    .joinProjectFlag(false)
                    .userType(AccountTypeEnum.DOCTOR.getValue())
                    .ucUserIds(toRemove)
                    .bussinessId(projectId)
                    .operator(userId)
                    .build());
        }

        // 处理 归属关系变更日志记录  医生出入项目记录
        affiliationChangeLogHandler.doHandleRecordProjectChange(AffiliationChangeRequest.PARTICIPANT_TYPE_DOCTOR, toAdd, toRemove, projectId, userId);

        return DoctorOperationResultDTO.builder()
                .addedDoctorIds(toAdd)
                .removedDoctorIds(toRemove)
                .build();
    }


}
