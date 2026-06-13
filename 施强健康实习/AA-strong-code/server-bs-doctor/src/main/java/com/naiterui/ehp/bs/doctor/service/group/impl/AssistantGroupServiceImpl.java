package com.naiterui.ehp.bs.doctor.service.group.impl;

import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.BatchJoinGroupRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.group.IGroupSerivce;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author liping
 * @since 2023/6/1
 */
@Service
@Slf4j
public class AssistantGroupServiceImpl extends GroupServiceParent implements IGroupSerivce {

    @Override
    public void addCommonGroup(Long doctorId, String groupName) {
        super.addCommonGroup(doctorId, groupName);
    }

    @Override
    public void removeCommonGroup(Long groupId) {
        super.removeCommonGroup(groupId);
    }

    @Override
    public void modifyCommonGroup(Long doctorId, Long groupId, String groupName) {
        super.modifyCommonGroup(doctorId, groupId, groupName);
    }

    @Override
    public ResponseVO<Void> batchAddPatientToCommonGroup(Long groupId, String patientIds) {
        return super.batchAddPatientToCommonGroup(groupId, patientIds);
    }

    @Override
    public ResponseVO<Void> batchAddPatientToActivityGroup(BatchJoinGroupRequest request) {
        return super.batchAddPatientToActivityGroup(request);
    }

    @Override
    public ResponseVO<Void> batchRemovePatientFromCommonGroup(Long groupId, String patientIds) {
        return super.batchRemovePatientFromCommonGroup(groupId, patientIds);
    }

    @Override
    public ResponseVO<Void> batchRemovePatientFromActivityGroup(BatchExitGroupRequest request) {
        return super.batchRemovePatientFromActivityGroup(request);
    }

    @Override
    public ResponseVO<Void> singlePatientModifyGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, String groupIds, Long activityGroupId) {
        return super.singlePatientModifyGroup(operType, operUcUserId, doctorId, patientId, groupIds, activityGroupId);
    }

}
