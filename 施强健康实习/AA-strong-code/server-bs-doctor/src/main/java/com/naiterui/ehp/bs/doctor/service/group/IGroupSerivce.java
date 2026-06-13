package com.naiterui.ehp.bs.doctor.service.group;

import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.BatchJoinGroupRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;

/**
 * @author liping
 * @since 2023/6/1
 */
public interface IGroupSerivce {

    /**
     * 新增普通分组
     * @param doctorId
     * @param groupName
     */
    void addCommonGroup(Long doctorId, String groupName);

    /**
     * 删除普通分组
     * @param groupId
     */
    void removeCommonGroup(Long groupId);

    /**
     * 修改普通分组
     * @param doctorId
     * @param groupId
     * @param groupName
     */
    void modifyCommonGroup(Long doctorId, Long groupId, String groupName);

    /**
     * 向常规分组中批量添加患者
     * @param groupId
     * @param patientIds
     * @return
     */
    ResponseVO<Void> batchAddPatientToCommonGroup(Long groupId, String patientIds);

    /**
     * 向临观分组中批量添加患者
     * @param request
     * @return
     */
    ResponseVO<Void> batchAddPatientToActivityGroup(BatchJoinGroupRequest request);

    /**
     * 从常规分组中批量移出患者
     * @param groupId
     * @param patientIds
     * @return
     */
    ResponseVO<Void> batchRemovePatientFromCommonGroup(Long groupId, String patientIds);

    /**
     * 从临观分组中批量移出患者
     * @param request
     * @return
     */
    ResponseVO<Void> batchRemovePatientFromActivityGroup(BatchExitGroupRequest request);

    /**
     * 修改单个患者分组（常规组，临观组共用）
     * @param operType
     * @param operUcUserId
     * @param doctorId
     * @param patientId
     * @param groupIds
     * @param activityGroupId
     * @return
     */
    ResponseVO<Void> singlePatientModifyGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, String groupIds, Long activityGroupId);

}
