package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


@Data
@SuppressWarnings({ "WeakerAccess", "unused" })
public class MedicalRecordDoctor implements Serializable {

    /**
     * 是否复诊时间  有
     */
    public static final int REVISITFALG_YES = 1;
    /**
     * 是否复诊时间  没有
     */
    public static final int REVISITFALG_NO = 2;
    /**
     * 模板类型 通用模板
     */
    public static final Integer TEMPLATE_TYPE_COMMON = 1;
    /**
     * 模板类型 肝病模板
     */
    public static final Integer TEMPLATE_TYPE_HEPATOPATHY = 2;
    public static final Integer TEMPLATE_TYPE_SCALE = 3;
    public static final String DATE_UNTI_DAY = "天";
    public static final String DATE_UNTI_WEKK = "周";
    public static final String DATE_UNTI_MONTH = "月";
    private static final long serialVersionUID = 6562155506173477159L;
    /**
     * 主诉
     */
    private String mainComplaint;
    /**
     * 现病史
     */
    private String presentDisease;
    /**
     * 既往史
     */
    private String pastHistory;
    /**
     * 体温
     */
    private Double temperature;
    /**
     * 体重
     */
    private Double weight;
    /**
     * 心率
     */
    private Integer heartRete;
    /**
     * 收缩压
     */
    private Integer systolic;
    /**
     * 舒张压
     */
    private Integer diastole;
    /**
     * 更多检查结果
     */
    private String moreExamine;
    /**
     * 谷丙转氨酶alt
     */
    private Integer alt;
    /**
     * 谷草转氨酶ast
     */
    private Integer ast;
    /**
     * HBV-DNA
     */
    private String hbvDna;
    /**
     * 诊断列表
     */
    private List<String> diagnosisList;
    /**
     * 医嘱小结
     */
    private String doctorOrder;
    /**
     * 是否有复诊时间（1有，2无）
     */
    private Integer revisitFalg;
    /**
     * 几天后复诊
     */
    private Integer revisitNumber;
    /**
     * 复诊时间单位(天，周，月)
     */
    private String revisitDateUnit;
    /**
     * 复诊时间
     */
    private Date revisitDate;
    /**
     * 图片列表
     * private List<ImgFile> imgList;
     * /**
     * 模板类型1:通用模板,2:肝病模板,3:通用量表模板
     */
    private Integer templateType;
    /**
     * 图片列表
     */
    private List<ImgFile> imgList;
    /**
     * 系统处方
     */
    private MedicalRecordRecom recom;
    /**
     * 量表
     */
    private MedicalRecordScale scale;
    /**
     * 模板id(量表需要)
     */
    private Long templateId;

    /**
     * 模板名称（目前量表需要）
     */
    private String templateName;

    /**
     * 诊断相关信息
     */
    private List<DiagnosisRecomBO> diagnosisInfoList;

    @SuppressWarnings("unused")
    public MedicalRecordDoctor() {

    }

    public List<DiagnosisRecomBO> getDiagnosisInfoList() {
        return diagnosisInfoList;
    }

    public void setDiagnosisInfoList(List<DiagnosisRecomBO> diagnosisInfoList) {
        this.diagnosisInfoList = diagnosisInfoList;
    }

    private MedicalRecordDoctor(Builder builder) {
        this.setMainComplaint(builder.mainComplaint);
        this.setPresentDisease(builder.presentDisease);
        this.setPastHistory(builder.pastHistory);
        this.setTemperature(builder.temperature);
        this.setWeight(builder.weight);
        this.setHeartRete(builder.heartRete);
        this.setSystolic(builder.systolic);
        this.setDiastole(builder.diastole);
        this.setMoreExamine(builder.moreExamine);
        this.setAlt(builder.alt);
        this.setAst(builder.ast);
        this.setHbvDna(builder.hbvDna);
        this.setDiagnosisList(builder.diagnosisList);
        this.setDoctorOrder(builder.doctorOrder);
        this.setRevisitFalg(builder.revisitFalg);
        this.setRevisitNumber(builder.revisitNumber);
        this.setRevisitDateUnit(builder.revisitDateUnit);
        this.setRevisitDate(builder.revisitDate);
        this.setTemplateType(builder.templateType);
        this.setImgList(builder.imgList);
        this.setRecom(builder.recom);
        this.setTemplateId(builder.templateId);
        this.setScale(builder.scale);
        this.setTemplateName(builder.templateName);
        this.setDiagnosisInfoList(builder.diagnosisInfoList);
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

    @SuppressWarnings("unused")
    public static final class Builder {
        private String mainComplaint;
        private String presentDisease;
        private String pastHistory;
        private Double temperature;
        private Double weight;
        private Integer heartRete;
        private Integer systolic;
        private Integer diastole;
        private String moreExamine;
        private Integer alt;
        private Integer ast;
        private String hbvDna;
        private List<String> diagnosisList;
        private String doctorOrder;
        private Integer revisitFalg;
        private Integer revisitNumber;
        private String revisitDateUnit;
        private Date revisitDate;
        private Integer templateType;
        private List<ImgFile> imgList;
        private MedicalRecordRecom recom;
        private Long templateId;
        private MedicalRecordScale scale;
        private String templateName;
        private List<DiagnosisRecomBO> diagnosisInfoList;

        private Builder() {
        }

        public Builder mainComplaint(String mainComplaint) {
            this.mainComplaint = mainComplaint;
            return this;
        }

        public Builder diagnosisInfoList(List<DiagnosisRecomBO> diagnosisInfoList) {
            this.diagnosisInfoList = diagnosisInfoList;
            return this;
        }

        public Builder presentDisease(String presentDisease) {
            this.presentDisease = presentDisease;
            return this;
        }

        public Builder pastHistory(String pastHistory) {
            this.pastHistory = pastHistory;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder weight(Double weight) {
            this.weight = weight;
            return this;
        }

        public Builder heartRete(Integer heartRete) {
            this.heartRete = heartRete;
            return this;
        }

        public Builder systolic(Integer systolic) {
            this.systolic = systolic;
            return this;
        }

        public Builder diastole(Integer diastole) {
            this.diastole = diastole;
            return this;
        }

        public Builder moreExamine(String moreExamine) {
            this.moreExamine = moreExamine;
            return this;
        }

        public Builder alt(Integer alt) {
            this.alt = alt;
            return this;
        }

        public Builder ast(Integer ast) {
            this.ast = ast;
            return this;
        }

        public Builder hbvDna(String hbvDna) {
            this.hbvDna = hbvDna;
            return this;
        }

        public Builder diagnosisList(List<String> diagnosisList) {
            this.diagnosisList = diagnosisList;
            return this;
        }

        public Builder doctorOrder(String doctorOrder) {
            this.doctorOrder = doctorOrder;
            return this;
        }

        public Builder revisitFalg(Integer revisitFalg) {
            this.revisitFalg = revisitFalg;
            return this;
        }

        public Builder revisitNumber(Integer revisitNumber) {
            this.revisitNumber = revisitNumber;
            return this;
        }

        public Builder revisitDateUnit(String revisitDateUnit) {
            this.revisitDateUnit = revisitDateUnit;
            return this;
        }

        public Builder revisitDate(Date revisitDate) {
            this.revisitDate = revisitDate;
            return this;
        }

        public Builder templateType(Integer templateType) {
            this.templateType = templateType;
            return this;
        }

        public Builder imgList(List<ImgFile> imgList) {
            this.imgList = imgList;
            return this;
        }

        public Builder recom(MedicalRecordRecom recom) {
            this.recom = recom;
            return this;
        }

        public Builder templateId(Long templateId) {
            this.templateId = templateId;
            return this;
        }

        public Builder scale(MedicalRecordScale scale) {
            this.scale = scale;
            return this;
        }

        public Builder templateName(String templateName) {
            this.templateName = templateName;
            return this;
        }

        public MedicalRecordDoctor build() {
            return new MedicalRecordDoctor(this);
        }
    }

}
