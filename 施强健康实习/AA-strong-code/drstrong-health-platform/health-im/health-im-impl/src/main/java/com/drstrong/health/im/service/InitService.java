package com.drstrong.health.im.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.entity.BsUserDoctor;
import com.drstrong.health.imapi.domain.vo.GroupRecoveryVO;

import java.util.List;
import java.util.Set;

/**
 * @description: 群组service
 * @author: xushaohua
 * @date: 2021-8-5
 */
public interface InitService {

    CommonResponse userRegisterByPhone(String phone, String type);

    CommonResponse userRegister(Long userId, String type);

    CommonResponse pushChatRecord(Long ucDoctorId, Long timestamp);

    CommonResponse registerDoctorTeam();

    CommonResponse registerDoctorTeamByTeamIds(List<Long> teamIds);

    CommonResponse updateDoctorTeamGroupName();

    CommonResponse batchInitGroup();


    CommonResponse<Void> repairGroupHeadUrl(List<String> groupIds);

   /* CommonResponse batchInitUcUsersPre();

    CommonResponse batchInitUcUserRoles();

    CommonResponse batchInitGroupPre();

    CommonResponse batchInitGroup();*/

    CommonResponse pushChatRecordTest(Long ucDoctorId);

    List<BsUserDoctor> checkAssistant();

    void checkRepairRepeat();

    CommonResponse repairAssistant();

    CommonResponse batchDeleteEmUser(String ucUserIds, String type);

    CommonResponse<Void> repairChatRecordFileUrl(List<Long> msgIds);


    CommonResponse<Void> repairGroupHeadUrl2(List<String> groupIds);
    CommonResponse<Void> repairChatRecordFileUrl2(List<Long> msgIds);

    CommonResponse<Void> handlePrivateGroup(List<String> groupIds);

    CommonResponse<Void> handleYzExitPrivateGroup(List<String> groupIds);

    CommonResponse<List<Long>> getDaWorkOrderStatus();


    CommonResponse<Void> privateGroupDirtyData();


    CommonResponse<GroupRecoveryVO> groupRecovery(List<String> groupIds);

    CommonResponse<GroupRecoveryVO> groupPrivateRecovery();


    /*CommonResponse batchInitCuring();

    CommonResponse batchInitMsgTemplate();

    CommonResponse updatePatientPersonDoctorFlag(Integer flag);

    CommonResponse updateUcUserRole(Integer flag);

    CommonResponse rollbackOrigin();

    CommonResponse batchInitUcUsersPre();

    CommonResponse batchInitUcUserRoles();

    CommonResponse initRepairRegister();

    CommonResponse updateFlag();

    CommonResponse addRegister();

    CommonResponse batchInitGroupPre();

    CommonResponse batchInitGroup();

    CommonResponse initRepairCreate();

    CommonResponse batchBlockSendPre();

    CommonResponse batchBlockSend();

    CommonResponse batchInitChatRecord();

    CommonResponse batchInitChatRecordClear();

    //==================================================================================================================

    CommonResponse batchInitCureConsult();

    CommonResponse initMongo();

    CommonResponse clearMongoData();

    CommonResponse updateUcUserFlag(Integer flag);

    CommonResponse batchDestroyAll();

    CommonResponse repairRegister();

    CommonResponse repairDelete();

    CommonResponse destroyAllRest();

    CommonResponse initDevData();

    CommonResponse testBatchCreateGroup();

    CommonResponse testBatchRegisterTime();

    CommonResponse update();

    CommonResponse batchAssistantOn();

    CommonResponse batchRegister(int beginNum, int registerNum);

    CommonResponse doctorRegister(List<Long> doctorList, List<Long> patientList);*/

    void clearGroupMember( String key, List<String> groupIds);
}
