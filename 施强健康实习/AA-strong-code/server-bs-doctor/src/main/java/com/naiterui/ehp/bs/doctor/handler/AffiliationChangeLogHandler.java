package com.naiterui.ehp.bs.doctor.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.AffiliationChangeLogInnerFacade;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Component
@Slf4j
public class AffiliationChangeLogHandler {

    @Resource
    private AffiliationChangeLogInnerFacade affiliationChangeLogInnerFacade;

    public void doHandleRecordDoctorTeamChange(List<Long> toAdd, List<Long> toRemove, Long teamId, Long operatorId, String reason) {
        log.info("医生出入医生团队记录: doHandleRecordDoctorTeamChange teamId={}, toAdd:{},toRemove:{}, reason={}", teamId, JSONObject.toJSONString(toAdd), JSONObject.toJSONString(toRemove), reason);
        if (CollectionUtil.isEmpty(toAdd) && CollectionUtil.isEmpty(toRemove)) {
            log.error("医生出入医生团队记录, toAdd为空或者toRemove为空");
            return;
        }
        if (teamId == null) {
            log.error("医生出入医生团队记录, teamId为空");
            return;
        }
        List<AffiliationChangeRequest> request = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(toAdd)) {
            toAdd.forEach(id -> {
                AffiliationChangeRequest affiliationChangeRequest = buildDefaultDoctorTeamChangeRequest(teamId, operatorId, reason);
                affiliationChangeRequest.setParticipantId(id);
                request.add(affiliationChangeRequest);
            });
        }
        if (CollectionUtil.isNotEmpty(toRemove)) {
            toRemove.forEach(id -> {
                AffiliationChangeRequest affiliationChangeRequest = buildDefaultDoctorTeamChangeRequest(teamId, operatorId, reason);
                affiliationChangeRequest.setParticipantId(id);
                affiliationChangeRequest.setActionType(AffiliationChangeRequest.ACTION_TYPE_QUIT);
                request.add(affiliationChangeRequest);
            });
        }

        Result<Void> result = affiliationChangeLogInnerFacade.batchLogAffiliationChange(request);
        log.info("医生出入医生团队记录结果 result={} doHandleRecordDoctorTeamChange teamId={}, toAdd:{},toRemove:{}, reason={}", result, teamId, JSONObject.toJSONString(toAdd), JSONObject.toJSONString(toRemove), reason);
    }

    public void doHandleRecordDoctorTeamsChange(Long toAdd, List<Long> teamIds, Long operatorId, String reason) {
        log.info("医生出入医生团队记录: doHandleRecordDoctorTeamsChange toAdd:{},teamIds={}, operatorId:{}, reason={}", toAdd, teamIds, operatorId, reason);
        if (toAdd == null || CollectionUtil.isEmpty(teamIds)) {
            log.error("医生出入医生团队记录, toAdd为空或者teamIds为空");
            return;
        }
        List<AffiliationChangeRequest> request = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(teamIds)) {
            teamIds.forEach(teamId -> {
                AffiliationChangeRequest affiliationChangeRequest = buildDefaultDoctorTeamChangeRequest(teamId, operatorId, reason);
                affiliationChangeRequest.setParticipantId(toAdd);
                request.add(affiliationChangeRequest);
            });
        }
        Result<Void> result = affiliationChangeLogInnerFacade.batchLogAffiliationChange(request);
        log.info("医生出入医生团队记录结果 result={} doHandleRecordDoctorTeamsChange toAdd:{},teamId={},operatorId:{}, reason={}", result, toAdd, teamIds, operatorId, reason);
    }

    private AffiliationChangeRequest buildDefaultDoctorTeamChangeRequest(Long teamId, Long operatorId, String reason) {
        AffiliationChangeRequest request = new AffiliationChangeRequest();
        request.setParticipantType(AffiliationChangeRequest.PARTICIPANT_TYPE_DOCTOR);
        request.setParticipantId(0L);
        request.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_TEAM);
        request.setAffiliationId(teamId);
        // 默认加入
        request.setActionType(AffiliationChangeRequest.ACTION_TYPE_JOIN);
        request.setActionTime(new Date());
        request.setReason(reason);
        request.setRemarks("");
        request.setOperatorId(operatorId);
        request.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
        request.setApprovalId(0L);
        return request;
    }

    public Integer doHandleInitDoctorTeamAffiliation(List<DrTeam> drTeams, List<DrTeamMember> allMembers) {
        if (CollectionUtil.isEmpty(drTeams)) {
            log.error("doHandleInitDoctorTeamAffiliation drTeams为空");
            return 0;
        }

        List<AffiliationChangeRequest> requests = new ArrayList<>();
        for (DrTeam drTeam : drTeams) {
            AffiliationChangeRequest request = new AffiliationChangeRequest();
            request.setParticipantType(AffiliationChangeRequest.PARTICIPANT_TYPE_DOCTOR);
            request.setParticipantId(drTeam.getUcTeamLeaderId());
            request.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_TEAM);
            request.setAffiliationId(drTeam.getId());
            // 默认加入
            request.setActionType(AffiliationChangeRequest.ACTION_TYPE_JOIN);
            request.setActionTime(drTeam.getCreatedAt());
            request.setReason("初始化医生团队数据-团长");
            request.setRemarks("");
            request.setOperatorId(0L);
            request.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
            request.setApprovalId(0L);
            requests.add(request);
        }

        for (DrTeamMember drTeamMember : allMembers) {
            if (drTeamMember.getMemberType().equals(UserTypeEnum.DOCTOR.getValue())) {
                AffiliationChangeRequest request = new AffiliationChangeRequest();
                request.setParticipantType(AffiliationChangeRequest.PARTICIPANT_TYPE_DOCTOR);
                request.setParticipantId(drTeamMember.getUcMemberId());
                request.setAffiliationType(AffiliationChangeRequest.AFFILIATION_TYPE_TEAM);
                request.setAffiliationId(drTeamMember.getTeamId());
                // 默认加入
                request.setActionType(AffiliationChangeRequest.ACTION_TYPE_JOIN);
                request.setActionTime(drTeamMember.getJoinTime());
                request.setReason("初始化医生团队数据-成员");
                request.setRemarks("");
                request.setOperatorId(0L);
                request.setOperatorType(AffiliationChangeRequest.OPERATOR_TYPE_SYSTEM);
                request.setApprovalId(0L);
                requests.add(request);
            }
        }

        log.info("初始化医生团队数据开始: doHandleInitDoctorTeamAffiliation requests.size={}", requests.size());
        Result<Void> result = affiliationChangeLogInnerFacade.batchLogAffiliationChange(requests);
        log.info("初始化医生团队数据结束: doHandleInitDoctorTeamAffiliation requests.size={},result={}", requests.size(), result);
        return requests.size();
    }
}
