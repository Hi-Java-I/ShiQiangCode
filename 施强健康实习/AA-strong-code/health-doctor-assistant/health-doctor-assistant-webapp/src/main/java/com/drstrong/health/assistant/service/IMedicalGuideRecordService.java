package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;

import java.util.List;

/**
 * @author huangpeng
 * @description IMedicalGuideRecordService
 * @since 2024/11/26
 */

public interface IMedicalGuideRecordService extends IService<MedicalGuideRecordEntity> {

    void insert(SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO);

    void savePatientBindDoctor(Long ucPatientId, Long ucDoctorId);

    MedicalGuideRecordEntity getByUcPatientId(Long ucPatientId);

    List<MedicalGuideRecordEntity> getByUcPatientIds(List<Long> ucPatientIds);

    MedicalGuideRecordEntity getByWorkOrderId(Long workOrderId);

    MedicalGuideRecordEntity getByGroupId(String groupId);

    void updateGuideInformFlag(Long workOrderId);

    MedicalGuideRecordEntity getByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId);

    List<MedicalGuideRecordEntity> getByWorkOrderIds(List<Long> workOrderIds);

}
