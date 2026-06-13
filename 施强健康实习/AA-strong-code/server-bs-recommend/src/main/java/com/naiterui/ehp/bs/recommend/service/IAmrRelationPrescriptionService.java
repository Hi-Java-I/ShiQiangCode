package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.vo.prescription.AdvanceMedicalRecordDetailVO;
import com.naiterui.ehp.bs.recommend.bean.AmrRelationPrescription;

import java.util.List;

/**
 * <p>
 * 预病历-治疗方案关联表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-05-14
 */
public interface IAmrRelationPrescriptionService extends IService<AmrRelationPrescription> {

    /**
     * 保存预病历-父处方关联关系
     *
     * @param amrRelationPrescription
     */
    void saveAmrRelationPrescription(AmrRelationPrescription amrRelationPrescription);


    /**
     * 通过治疗方案
     * @return
     */
    AmrRelationPrescription getByInstanceSn(String prescriptionSn);

    List<AmrRelationPrescription> getListByInstanceSnList(List<String> prescriptionSnList);

    AmrRelationPrescription getByAdvanceMedicalRecordId(Long advanceMedicalRecordId, Integer recordStatus);


    void update(AmrRelationPrescription amrRelationPrescription);

    /**
     * 批量查询预病历关联处方
     * @param advanceMedicalRecordIds
     * @return
     */
    List<AmrRelationPrescription> getByAdvanceMedicalRecordIds(List<Long> advanceMedicalRecordIds);

    Long getAccompanyIdByprescriptionSn(String prescriptionSn);

    AdvanceMedicalRecordDetailVO getAdvanceMedicalRecordByPrescriptionSn(String prescriptionSn);

    void updateAmrPatientInfo(BdAccompanyUpdateReq req);
}
