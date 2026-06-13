package com.drstrong.health.user.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.log.AffiliationChangeLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class AffiliationChangeLogHandler {

    @Resource
    private AffiliationChangeLogService affiliationChangeLogService;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    public void doHandleRecordProjectChange(Integer participantType, List<Long> toAdd, List<Long> toRemove, Long projectId, Long operatorId) {
        log.info("医生或医生团队出入项目记录: doHandleRecordDoctorProjectChange projectId={},participantType={}, toAdd:{},toRemove:{}", projectId, participantType, JSONObject.toJSONString(toAdd), JSONObject.toJSONString(toRemove));
        List<AffiliationChangeRequest> request = new ArrayList<>();
        toAdd.forEach(id -> {
            AffiliationChangeRequest affiliationChangeRequest = buildDefaultDoctorProjectChangeRequest(projectId, operatorId, participantType);
            affiliationChangeRequest.setParticipantId(id);
            request.add(affiliationChangeRequest);
        });
        toRemove.forEach(id -> {
            AffiliationChangeRequest affiliationChangeRequest = buildDefaultDoctorProjectChangeRequest(projectId, operatorId, participantType);
            affiliationChangeRequest.setParticipantId(id);
            affiliationChangeRequest.setActionType(AffiliationChangeRequest.ACTION_TYPE_QUIT);
            request.add(affiliationChangeRequest);
        });

        affiliationChangeLogService.batchLogAffiliationChange(request);
    }

    private AffiliationChangeRequest buildDefaultDoctorProjectChangeRequest(Long projectId, Long operatorId, Integer participantType) {
        AffiliationChangeRequest request = new AffiliationChangeRequest();
        request.setParticipantType(participantType);
        request.setParticipantId(0L);
        request.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_PROJECT);
        request.setAffiliationId(projectId);
        // 默认加入
        request.setActionType(AffiliationChangeRequest.ACTION_TYPE_JOIN);
        request.setActionTime(new Date());
        request.setReason("CMS操作更新项目成员信息");
        request.setRemarks("");
        request.setOperatorId(operatorId);
        request.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
        request.setApprovalId(0L);
        return request;
    }

    public void doHandleProjectEnd(Set<Long> endProjectIds) {
        log.info("批量处理项目结束医患退出项目: doHandleProjectEnd endProjectIds={}", endProjectIds);

        // 查询绑定项目的医生和团队
        List<ActivityProjectPatientEntity> bindInfos = activityProjectPatientService.list(Wrappers.<ActivityProjectPatientEntity>lambdaQuery()
                .in(ActivityProjectPatientEntity::getProjectId, endProjectIds)
                // 只查询医生和医生团队类型  其他类型不查询
                .in(ActivityProjectPatientEntity::getUserType, Arrays.asList(AccountTypeEnum.DOCTOR.getValue(), AccountTypeEnum.DOCTOR_TEAM.getValue()))
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0));

        if (CollectionUtil.isEmpty(bindInfos)) {
            log.info("批量处理项目结束医患退出项目: doHandleProjectEnd endProjectIds={},无绑定医生和医生团队", endProjectIds);
            return;
        }

        log.info("批量处理项目结束医生退出项目: bindInfos.size={}, 开始处理记录", bindInfos.size());
        List<AffiliationChangeRequest> requests = new ArrayList<>();
        Date now = new Date();
        for (ActivityProjectPatientEntity bindInfo : bindInfos) {
            Integer userType = bindInfo.getUserType();

            AffiliationChangeRequest request = new AffiliationChangeRequest();
            request.setParticipantType(userType);
            request.setParticipantId(bindInfo.getUcUserId());
            request.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_PROJECT);
            request.setAffiliationId(bindInfo.getProjectId());
            request.setActionType(AffiliationChangeRequest.ACTION_TYPE_QUIT);
            request.setActionTime(now);
            request.setReason("项目结束 projectId:" + bindInfo.getProjectId());
            request.setRemarks("");
            request.setOperatorId(0L);
            request.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
            request.setApprovalId(0L);
            requests.add(request);
        }
        affiliationChangeLogService.batchLogAffiliationChange(requests);
        log.info("批量处理项目结束医生退出项目完成: size={}", requests.size());
    }
}
