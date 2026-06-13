package com.naiterui.ehp.bs.patient.vo.common;

import java.io.Serializable;

public class LimitValueVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5194148810457242191L;
    /** 随访表回复 */
    private LimitConfigVO visitAnswer;

    /** 预约内容描述限制 */
    private LimitConfigVO revacation;

    /** 患者身高 */
    private LimitConfigVO patientHeight;

    /** 患者体重 */
    private LimitConfigVO patientWeight;

    /** 其他过敏药物史、既往病史、家族病史、遗传病 */
    private LimitConfigVO diseaseOthers;

    /** 其他酒类 */
    private LimitConfigVO winesOthers;

    public LimitConfigVO getRevacation() {
        return this.revacation;
    }

    public void setRevacation(LimitConfigVO revacation) {
        this.revacation = revacation;
    }

    public LimitConfigVO getVisitAnswer() {
        return this.visitAnswer;
    }

    public void setVisitAnswer(LimitConfigVO visitAnswer) {
        this.visitAnswer = visitAnswer;
    }

    public LimitConfigVO getPatientHeight() {
        return this.patientHeight;
    }

    public void setPatientHeight(LimitConfigVO patientHeight) {
        this.patientHeight = patientHeight;
    }

    public LimitConfigVO getPatientWeight() {
        return this.patientWeight;
    }

    public void setPatientWeight(LimitConfigVO patientWeight) {
        this.patientWeight = patientWeight;
    }

    public LimitConfigVO getDiseaseOthers() {
        return this.diseaseOthers;
    }

    public void setDiseaseOthers(LimitConfigVO diseaseOthers) {
        this.diseaseOthers = diseaseOthers;
    }

    public LimitConfigVO getWinesOthers() {
        return this.winesOthers;
    }

    public void setWinesOthers(LimitConfigVO winesOthers) {
        this.winesOthers = winesOthers;
    }

}
