package com.naiterui.ehp.bs.emr.service;

import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;

/**
 * <pre>
 *      患者智能标签service
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/7/30 下午2:51
 * @since 1.0.0
 */
public interface IPatientIntelligentLabelService {
    /**
     * 通过病历更新患者复诊标签和诊断标签
     *
     * @param medicalRecord 病历数据
     */
    void updateRevisitTimeAndDiagnosis(MedicalRecord medicalRecord);
}
