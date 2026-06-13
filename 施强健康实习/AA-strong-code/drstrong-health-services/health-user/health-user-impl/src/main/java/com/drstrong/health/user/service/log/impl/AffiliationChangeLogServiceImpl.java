package com.drstrong.health.user.service.log.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.user.dao.AffiliationChangeLogMapper;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.drstrong.health.user.dto.request.InitprojectAffiliationRequest;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.AffiliationChangeLog;
import com.drstrong.health.user.handler.AffiliationChangeLogHandler;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.log.AffiliationChangeLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class AffiliationChangeLogServiceImpl extends ServiceImpl<AffiliationChangeLogMapper, AffiliationChangeLog> implements AffiliationChangeLogService {

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    /**
     * 初始化数据
     *
     * @param request
     * @return
     */
    @Override
    public String initProjectLogAffiliation(InitprojectAffiliationRequest request) {
        log.info("initProjectLogAffiliation request:{}", JSONUtil.toJsonStr(request));
        if (!Objects.equals(request.getPermission(), "initProjectLogAffiliation")) {
            log.error("无权限操作initDoctorTeamAffiliation");
            return "无操作权限";
        }

        // 查询绑定项目的医生和团队
        List<ActivityProjectPatientEntity> toInitInfos = activityProjectPatientService.list(Wrappers.<ActivityProjectPatientEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(request.getProjectIds()), ActivityProjectPatientEntity::getProjectId, request.getProjectIds())
                // 只查询医生和医生团队类型  其他类型不查询
                .in(ActivityProjectPatientEntity::getUserType, Arrays.asList(AccountTypeEnum.DOCTOR.getValue(), AccountTypeEnum.DOCTOR_TEAM.getValue()))
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0));

        log.info("initProjectLogAffiliation toInitInfos.size={}", toInitInfos.size());
        if (CollectionUtil.isEmpty(toInitInfos)) {
            return "未查询到需要处理的数据";
        }

        List<AffiliationChangeRequest> requests = new ArrayList<>();
        for (ActivityProjectPatientEntity toInitInfo : toInitInfos) {
            AffiliationChangeRequest affiliationChangeRequest = new AffiliationChangeRequest();
            affiliationChangeRequest.setParticipantType(toInitInfo.getUserType());
            affiliationChangeRequest.setParticipantId(toInitInfo.getUcUserId());
            affiliationChangeRequest.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_PROJECT);
            affiliationChangeRequest.setAffiliationId(toInitInfo.getProjectId());
            // 默认加入
            affiliationChangeRequest.setActionType(AffiliationChangeRequest.ACTION_TYPE_JOIN);
            affiliationChangeRequest.setActionTime(toInitInfo.getCreatedAt());
            affiliationChangeRequest.setReason("初始化项目数据");
            affiliationChangeRequest.setRemarks("");
            affiliationChangeRequest.setOperatorId(0L);
            affiliationChangeRequest.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
            affiliationChangeRequest.setApprovalId(0L);
            requests.add(affiliationChangeRequest);
        }
        log.info("initProjectLogAffiliation 初始化项目数据开始 requests.size={}", requests.size());
        this.batchLogAffiliationChange(requests);
        log.info("initProjectLogAffiliation 初始化项目数据结束 requests.size={}", requests.size());
        return "";
    }

    @Override
    public void batchLogAffiliationChange(List<AffiliationChangeRequest> request) {
        log.info("batchLogAffiliationChange request.size={}, request={}", request.size(), JSONUtil.toJsonStr(request));

        if (CollectionUtil.isEmpty(request)) {
            log.info("batchLogAffiliationChange request is empty");
            return;
        }
        Date now = new Date();
        List<AffiliationChangeLog> affiliationChangeLogs = new ArrayList<>();
        for (AffiliationChangeRequest affiliationChangeRequest : request) {
            AffiliationChangeLog affiliationChangeLog = new AffiliationChangeLog();
            BeanUtils.copyProperties(affiliationChangeRequest, affiliationChangeLog);

            // 手动设置自动字段
            affiliationChangeLog.setCreatedBy(affiliationChangeRequest.getOperatorId());
            affiliationChangeLog.setChangedBy(affiliationChangeRequest.getChangedBy());
            affiliationChangeLog.setCreatedAt(now);
            affiliationChangeLog.setChangedAt(now);
            affiliationChangeLog.setDelFlag(0);
            if (affiliationChangeLog.getChangedBy() == null) {
                affiliationChangeLog.setChangedBy(affiliationChangeRequest.getOperatorId());
            }
            affiliationChangeLogs.add(affiliationChangeLog);
        }
        this.saveBatch(affiliationChangeLogs);

        log.info("logAffiliationChange success affiliationChangeLogIds={} - {}", affiliationChangeLogs.get(0).getId(), affiliationChangeLogs.get(affiliationChangeLogs.size() - 1).getId());
    }

}
