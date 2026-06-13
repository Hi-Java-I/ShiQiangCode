package com.naiterui.ehp.bs.recommend.vo.dto;

import java.util.List;

/**
 * 推荐消息发送请求参数
 * @author mudou
 * @since 2.9.0
 */
public class IMExamineSendDTO {

    private Long doctorId;
    private Long patientId;
    private Long recommendId;

    private String anamnesis;
    private String symptoms;
    private String relatedExamine;
    private String diagnosis;

    private String serialNumber;
    private List<IMExamineSendItemDTO> items;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public List<IMExamineSendItemDTO> getItems() {
        return items;
    }

    public void setItems(List<IMExamineSendItemDTO> items) {
        this.items = items;
    }

    public String getAnamnesis() {
        return anamnesis;
    }

    public void setAnamnesis(String anamnesis) {
        this.anamnesis = anamnesis;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getRelatedExamine() {
        return relatedExamine;
    }

    public void setRelatedExamine(String relatedExamine) {
        this.relatedExamine = relatedExamine;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

}
