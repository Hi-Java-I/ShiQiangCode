package com.drstrong.health.assistant.bo;

import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工单分配
 */

@Data
public class WorkOrderAllocateBo {

    /**
     * 医生白名单类型<doctorId,类型>
     */
    private Map<Long, Integer> whiteDoctorMap;

    private Map<Long, Integer> blackDoctorMap;
    /**
     * 医生助手已有群组列表
     */
    Map<Long, Set<String>> ucAssistantGroupIdMap;
    /**
     * 测试医助助手已有群组列表
     */
    Map<Long, Set<String>> testUcAssistantGroupIdMap;

    /**
     * 医助已有工单数
     */
    Map<Long, Integer> assistantWorkOrderNumMap;

    /**
     * 坐班中医助列表
     */
    List<Long> allocatableAssistantIdList;

    /**
     * 测试医助已有工单数
     */
    Map<Long, Integer> testAssistantWorkOrderNumMap;

    /**
     * 坐班中测试医助列表
     */
    List<Long> testAllocatableAssistantIdList;

    /**
     * 查询医生绑定bd(doctor_id,BD用户中心id)
     */
    Map<Long, Long> doctorBindingBdMap;

    /**
     * 查询BD医助端的账号及状态<usUserId,status>
     */
    Map<Long, Integer> assistantBdStatusMap;

}
