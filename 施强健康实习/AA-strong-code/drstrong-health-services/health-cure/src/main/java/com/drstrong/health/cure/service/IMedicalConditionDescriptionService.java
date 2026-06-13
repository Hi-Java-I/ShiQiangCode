package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.drstrong.health.cure.entity.MedicalConditionDescriptionEntity;

import java.util.List;

/**
 * <p>
 * 病情描述 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-10-31
 */
public interface IMedicalConditionDescriptionService extends IService<MedicalConditionDescriptionEntity> {


    /**
     * 保存记录
     *
     * @param dto
     */
    MedicalConditionDescriptionEntity saveRecord(MedicalConditionDescriptionDTO dto);

    /**
     * 提交病情咨询
     *
     * @param dto
     */
    void submitMedicalConsultation(MedicalConditionDescriptionDTO dto);


    MedicalConditionDescriptionEntity getByConsultId(Long businessId);

    List<MedicalConditionDescriptionEntity> listByConsultIdList(List<Long> businessIdList);

    /**
     * 上传检查单
     * @param ucPatientId
     * @param ucDoctorId
     * @param urlList
     * @return
     */
    Long uploadConsultChecklist(Long ucPatientId, Long patientProfileId, Long ucDoctorId, List<FileDTO> urlList);

}
