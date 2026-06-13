package com.naiterui.ehp.bs.recommend.config;

import cn.hutool.core.collection.CollectionUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

/**
 * 处方常用的配置项
 *
 * @author liuqiuyi
 * @date 2025/5/17 14:15
 */
@Data
@Configuration
public class RecommendCommonConfig {

    @Value("#{'${cooperation.xdfSn.whitelist:}'.split(',')}")
    private Set<String> cooperationXdfSnWhitelist;

    @Value("${combination.recommend.display.part.one:true}")
    private Boolean combinationRecommendDisplayPartOne;

    @Value("#{'${combination.prescription.part.one.list}'.split(',')}")
    private List<String> combinationPrescriptionPartOneList;

    @Value("${combination.prescription.recommend.show:true}")
    private Boolean combinationPrescriptionRecommendShow;

    @Value("${combination.prescription.enable.limit:true}")
    private Boolean combinationPrescriptionEnableLimit;

    @Value("${combination.prescription.cms.limit.count:500}")
    private Integer combinationPrescriptionCMSLimitCount;

    @Value("${bs.recommend.deduplicate.project.sort:{\"2\": 200, \"3\": 100}}")
    private String deduplicateProjectSort;

    @Value("${combination.recommended.sort.rule.v2}")
    private String sortRuleList;

    @Value("${combination.prescription.limit.count:3}")
    private Integer combinationPrescriptionLimitCount;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;

    /**
     * 诊断是否带入逻辑
     */
    @Value("${recommend.medication.diagnosis.visible.setting:false}")
    private Boolean recommendMedicationDiagnosisVisibleSetting;

    /**
     * 证型是否带入逻辑
     */
    @Value("${recommend.medication.chinese.diagnosis.visible.setting:false}")
    private Boolean recommendMedicationChineseDiagnosisVisibleSetting;

    @Value("#{'${protocol.diagnosis.special.list:}'.split(',')}")
    private List<String> protocolDiagnosisSpecialList;

    @Value("#{'${protocol.syndrome.special.list:}'.split(',')}")
    private List<String> protocolSyndromeSpecialList;

    /**
     * 处方生成IM消息各端可见配置
     */
    @Value("#{'${recommend.generate.prescription.visible.setting}'.split(',')}")
    private List<Integer> generatePrescriptionVisibleSetting;

    /**
     * 处方生成IM消息各端红点展示配置
     */
    @Value("#{'${recommend.generate.prescription.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> generatePrescriptionRedDotReminderSetting;

    @Value("${treatment-instance-sn.association.combination-sn.redis.expire.seconds:600}")
    private Integer treatmentInstanceSnRedisExpireSeconds;

    @Value("${virtual.combination.contain.recom.version:5.1.7}")
    private String virtualCombinationContainRecomVersion;

    /**
     * 量表测评预病历默认医生ID
     */
    @Value("${scale.center.advance.medical.record.doctor.default.doctor.id:1001897}")
    private Long scaleCenterAdvanceMedicalRecordDoctorDefaultDoctorId;

    /**
     * 动态表单填写详情地址
     */
    @Value("${custom.form.fill.detail.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readPretty&resultId=%s}")
    private String customFormFillDetailUrl;

    public boolean checkContainXdfSn(String xdfSn) {
        return CollectionUtil.isNotEmpty(cooperationXdfSnWhitelist) && cooperationXdfSnWhitelist.contains(xdfSn);
    }
}
