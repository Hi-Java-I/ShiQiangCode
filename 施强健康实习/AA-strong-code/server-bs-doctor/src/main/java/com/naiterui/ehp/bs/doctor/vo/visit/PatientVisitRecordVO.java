package com.naiterui.ehp.bs.doctor.vo.visit;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 随访记录VO

 * @version 2016年11月8日 下午4:00:10
 */
public class PatientVisitRecordVO {

    @JsonInclude(Include.NON_NULL)
    private Long visitId;           // 随访记录id

    @JsonInclude(Include.NON_NULL)
    private Long patientId;         // 患者id

    @JsonInclude(Include.NON_NULL)
    private String patientName;     // 患者姓名

    @JsonInclude(Include.NON_NULL)
    private Long doctorId;          // 医生id

    @JsonInclude(Include.NON_NULL)
    private Long orderId;         // 订单id

    @JsonInclude(Include.NON_NULL)
    private Long templetId;         // 模板id

    @JsonInclude(Include.NON_NULL)
    private Integer visitStatus;    // 填写状态: 0.未填 1.已填

    @JsonInclude(Include.NON_NULL)
    private String visitSerialNumber;    // 随访表编号

    @JsonInclude(Include.NON_NULL)
    private String visitTime;       // 随访时间

    @JsonInclude(Include.NON_NULL)
    private List<DrVisitQuestionVO> visitContent;    // 随访内容

    @JsonInclude(Include.NON_NULL)
    private String visitDesc;

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getTempletId() {
        return templetId;
    }

    public void setTempletId(Long templetId) {
        this.templetId = templetId;
    }

    public Integer getVisitStatus() {
        return visitStatus;
    }

    public void setVisitStatus(Integer visitStatus) {
        this.visitStatus = visitStatus;
    }

    public List<DrVisitQuestionVO> getVisitContent() {
        return visitContent;
    }

    public void setVisitContent(List<DrVisitQuestionVO> visitContent) {
        this.visitContent = visitContent;
    }

    public String getVisitSerialNumber() {
        return visitSerialNumber;
    }

    public void setVisitSerialNumber(String visitSerialNumber) {
        this.visitSerialNumber = visitSerialNumber;
    }

    public String getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(String visitTime) {
        this.visitTime = visitTime;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getVisitDesc() {
        return visitDesc;
    }

    public void setVisitDesc(String visitDesc) {
        this.visitDesc = visitDesc;
    }

}
