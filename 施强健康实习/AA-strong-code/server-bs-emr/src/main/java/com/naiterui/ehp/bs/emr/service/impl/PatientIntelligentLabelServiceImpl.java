package com.naiterui.ehp.bs.emr.service.impl;

import java.util.List;

import com.naiterui.ehp.bs.emr.service.PatientLastDiagnosisService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecordDoctor;
import com.naiterui.ehp.bs.emr.service.IPatientIntelligentLabelService;
import com.naiterui.ehp.bs.emr.utils.PatientIntelligentLabelUtil;

import javax.annotation.Resource;

/**
 * <pre>
 *      患者智能标签service实现
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/7/30 下午2:51
 * @since 1.0.0
 */
@Service
public class PatientIntelligentLabelServiceImpl implements IPatientIntelligentLabelService {

    @Resource
    PatientLastDiagnosisService patientLastDiagnosisService;

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientIntelligentLabelServiceImpl.class);

    @Override
    public void updateRevisitTimeAndDiagnosis(MedicalRecord medicalRecord) {
        Long doctorId = medicalRecord.getDoctorId();
        Long patientId = medicalRecord.getPatientId();
        MedicalRecordDoctor medicalRecordDoctor = medicalRecord.getRecordDoctor();
        if (medicalRecordDoctor.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {
            // 2018/7/30 下午1:46 王泽浩 将复诊时间放入到redis中
            PatientIntelligentLabelUtil.putRevisitTime(doctorId, patientId, medicalRecordDoctor.getRevisitDate());
        }
        List<String> diagnosisList = medicalRecordDoctor.getDiagnosisList();
        LOGGER.debug("获取病历诊断 {} ", diagnosisList);
        if (CollectionUtils.isNotEmpty(diagnosisList)) {
            // 这里直接存入 DB,不在使用 redis
            patientLastDiagnosisService.putDiagnosis(doctorId, patientId, diagnosisList);
        }
    }
}
