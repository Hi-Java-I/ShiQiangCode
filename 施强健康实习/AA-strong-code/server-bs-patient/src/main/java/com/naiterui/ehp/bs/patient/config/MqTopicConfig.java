package com.naiterui.ehp.bs.patient.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @Author Zan
 * @Create 2025/8/14 14:12
 * @ClassName: MqTopicConfig
 * @Description : MQ配置
 */
@Data
@Configuration
public class MqTopicConfig {

    @Value("${handle.patient.backlog.topic:topId_patient_handle_backlog}")
    private String handlePatientBacklogTopic;

    @Value("${patient.supplementaryMedicalRecord.backlog.invalid.delay.seconds:604800}")
    private Long patientSupplementaryMedicalRecordBacklogInvalidDelaySeconds;

    @Value("${patient.supplementaryMedicalRecord.backlog.content:请及时上传门诊诊疗记录，便于医生掌握您的疾病情况。}")
    private String patientSupplementaryMedicalRecordBacklogContent;

    @Value("${patient.realNameAuthentication.backlog.content:根据互联网诊疗实名制要求，请您提供真实身份证明及基本信息。}")
    private String patientRealNameAuthenticationBacklogContent;

    @Value("${patient.noticeRecord.generate.topic:topId_patient_noticeRecord_generate}")
    private String patientNoticeRecordGenerateTopic;

    @Value("${patient.profile.saveOrUpdate.topic:topId_patient_profile_saveOrUpdate}")
    private String patientProfileSaveOrUpdateTopic;
}
