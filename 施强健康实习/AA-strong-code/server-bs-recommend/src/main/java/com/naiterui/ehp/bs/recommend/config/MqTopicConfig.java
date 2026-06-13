package com.naiterui.ehp.bs.recommend.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 健康商城新增 MQ 配置类
 * @Author zkp
 * @Date 2022/8/20 12:25
 **/
@Data
@Configuration
public class MqTopicConfig {


	@Value("${prescription.mall.add-cart-topic}")
	private String addPrescriptionCartTopic;

	@Value("${prescription.mall.invalid-topic}")
	private String invalidPrescriptionTopic;

	@Value("${tax.log.topic}")
	private String taxLogTopic;

	@Value("${tax.log.tag}")
	private String taxLogTag;

	@Value("${start.disease.course.cycle.topic}")
	private String startDiseaseCourseCycleTopic;

	@Value("${prescription.action.trace.topic}")
	private String prescriptionActionTraceTopic;

	@Value("${prescription.recommendation.relation.topic}")
	private String prescriptionRecommendationRelationTopic;

	@Value("${prescription.recommendation.relation.tag}")
	private String prescriptionRecommendationRelationTag;

	@Value("${sms.send.topic:top_message_sms}")
	private String smsSendTopic;

	@Value("${sms.send.tag:tag_message_sms}")
	private String smsSendTag;

	@Value("${medication.recommendation.sms.topic:topId_medication_recommendation_sms}")
	private String medicationRecommendationSmsTopic;

	@Value("${medication.recommendation.sms.tag:tagId_medication_recommendation_sms}")
	private String medicationRecommendationSmsTag;

	@Value("${medication.recommendation.esign.topic:topId_medication_recommendation_esign}")
	private String medicationRecommendationEsignTopic;

	@Value("${medication.recommendation.esign.tag:tagId_medication_recommendation_esign}")
	private String medicationRecommendationEsignTag;

	@Value("${save.virtual.combination.prescription.topic:topId_deal_virtual_combination}")
	private String saveVirtualCombinationTopic;

	@Value("${save.virtual.combination.prescription.tag:tagId_deal_virtual_combination}")
	private String saveVirtualCombinationTag;

	@Value("${recommend.update.patient.base.info.topic:topId_recommend_updatePatientBaseInfo}")
	private String recommendUpdatePatientBaseInfoTopic;

	@Value("${recommend.update.patient.base.info.tag:tag_recommend_updatePatientBaseInfo}")
	private String recommendUpdatePatientBaseInfoTag;

	@Value("${recommend.handle.patient.backlog.topic:topId_patient_handle_backlog}")
	private String recommendHandlePatientBacklogTopic;

	@Value("${recommend.patient.prescriptionUnpaid.backlog.invalid.delay.seconds:259200}")
	private Long recommendPatientPrescriptionUnpaidInvalidSeconds;

	@Value("${im.update.wait.audit.recommend.topic:topId_update_wait_audit_recommend}")
	private String imUpdateWaitAuditRecommendTopic;

	@Value("${recommend.valid.case.record.generate.topic:topId_valid_case_record_generate}")
	private String validRecordGenerateTopic;

	@Value("${auto.advance.medical.record.topic:topId_auto_advance_medical_record}")
	private String autoAdvanceMedicalRecordTopic;

    @Value("${bs.recommend.rocketmq.topic.followup.track.delay.topic:topId_followup_track_delay}")
    private String followupTrackDelayTopic;

    @Value("${bs.recommend.rocketmq.tag.followup.track.delay.tag:gId_followup_track_delay}")
    private String followupTrackDelayTag;

	@Value("${recommend.followup.date.delay.topic:topId_followup_date_delay}")
	private String followupDateDelayTopic;

	@Value("${recommend.followup.date.delay.seconds:3600}")
	private Long followupDateDelaySeconds;

	@Value("${recommend.supplement.medical.record.topic:topId_auto_create_supplement_medical_record}")
	private String supplementMedicalRecordTopic;

	@Value("${recommend.supplement.medical.record.delay.seconds:3600}")
	private Long supplementMedicalRecordDelaySeconds;

}
