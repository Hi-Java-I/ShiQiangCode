package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.assistant.dto.DoctorAssistantAndDoctorPatientRelationDealDTO;
import com.drstrong.health.assistant.entity.DaDoctorPatientRelationEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 健管-医患关联表 服务类
 * </p>
 *
 * @author liping
 * @since 2023-11-10
 */
public interface IDaDoctorPatientRelationService extends IService<DaDoctorPatientRelationEntity> {

    void checkAndAddRelation(DoctorAssistantAndDoctorPatientRelationDealDTO dto);

    void removeRelation(List<DoctorAssistantAndDoctorPatientRelationDealDTO> list);

    Boolean checkIsLastRelationWorkOrder(Long workOrderId, Long ucDoctorId, Long ucPatientId, String erpId);

    List<Long> getRelationUcUserIdListByUcUserId(Long ucUserId);

    List<DaDoctorPatientRelationEntity> getRelationEntityListByLetaoUserIdList(List<Long> letaoUserIdList);

    List<DaDoctorPatientRelationEntity> getRelationEntityListByUcUserIdList(List<Long> ucUserIdList);

    DaDoctorPatientRelationEntity getRelationByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);

}
