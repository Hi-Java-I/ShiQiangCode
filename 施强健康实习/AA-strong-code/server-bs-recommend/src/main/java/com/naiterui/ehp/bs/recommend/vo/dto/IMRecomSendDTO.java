package com.naiterui.ehp.bs.recommend.vo.dto;

import java.io.Serializable;
import java.util.List;

import com.naiterui.ehp.bp.bo.im.DoctorsMedicalRecordBO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModelProperty;

/**
 * 推荐消息发送请求参数
 *
 * @author mudou
 * @since 2.9.0
 */
public class IMRecomSendDTO implements Serializable {

    /**
     * 序列化：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1212970604667812130L;

    private Long doctorId;
    private Long patientId;
    private Long recommendId;
    private Long requireId;
    private Integer showPublicFee;
    private Integer consultFee;
    private Integer visitFee;

    private Boolean send;
    private List<IMRecomSendItemDTO> items;
    private List<IMChineseRecomSendItemDTO> chineseItems;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;

    private DoctorsMedicalRecordBO doctorsMedicalRecord;// 医生填写病历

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

    public Long getRequireId() {
        return requireId;
    }

    public void setRequireId(Long requireId) {
        this.requireId = requireId;
    }

    public Integer getShowPublicFee() {
        return showPublicFee;
    }

    public void setShowPublicFee(Integer showPublicFee) {
        this.showPublicFee = showPublicFee;
    }

    public Integer getConsultFee() {
        return consultFee;
    }

    public void setConsultFee(Integer consultFee) {
        this.consultFee = consultFee;
    }

    public Integer getVisitFee() {
        return visitFee;
    }

    public void setVisitFee(Integer visitFee) {
        this.visitFee = visitFee;
    }

    public Boolean getSend() {
        return send;
    }

    public void setSend(Boolean send) {
        this.send = send;
    }

    public List<IMRecomSendItemDTO> getItems() {
        return items;
    }

    public void setItems(List<IMRecomSendItemDTO> items) {
        this.items = items;
    }

    public List<IMChineseRecomSendItemDTO> getChineseItems() {
        return chineseItems;
    }

    public void setChineseItems(List<IMChineseRecomSendItemDTO> chineseItems) {
        this.chineseItems = chineseItems;
    }

    public Summation getSummation() {
        return summation;
    }

    public void setSummation(Summation summation) {
        this.summation = summation;
    }

    public Usage getUsage() {
        return usage;
    }

    public void setUsage(Usage usage) {
        this.usage = usage;
    }

    public String getTaboo() {
        return taboo;
    }

    public void setTaboo(String taboo) {
        this.taboo = taboo;
    }

    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    @Override
    public String toString() {
        return "IMRecomSendDTO [doctorId=" + doctorId + ", patientId=" + patientId + ", recommendId=" + recommendId + ", requireId=" + requireId
                + ", showPublicFee=" + showPublicFee + ", consultFee=" + consultFee + ", visitFee=" + visitFee + ", send=" + send + ", items=" + items
                + ", chineseItems=" + chineseItems+ ", summation=" + summation+ ", usage=" + usage+ ", taboo=" + taboo
                + ", advice=" + advice+ "]";
    }

    public DoctorsMedicalRecordBO getDoctorsMedicalRecord() {
        return doctorsMedicalRecord;
    }

    public void setDoctorsMedicalRecord(DoctorsMedicalRecordBO doctorsMedicalRecord) {
        this.doctorsMedicalRecord = doctorsMedicalRecord;
    }

}
