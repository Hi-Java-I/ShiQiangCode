package com.drstrong.health.assistant.service;



public interface IExitGroupService {

    void finishWorkOrderExitGroup(Long ucDoctorId, Long ucPatientId, Long daUcUserId);

    void initSatisfactionEvaluation(String groupId, Long ucPatientId);


    /**
     * 完成工单退群V2
     * @param workOrderId
     * @param ucDoctorId
     * @param ucPatientId
     * @param erpId
     */
    void finishWorkOrderExitGroupV2(Long workOrderId, Long ucDoctorId, Long ucPatientId, String erpId);
}
