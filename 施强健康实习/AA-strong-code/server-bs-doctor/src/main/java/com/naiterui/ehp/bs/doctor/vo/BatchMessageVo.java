package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

public class BatchMessageVo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -8580405388414930263L;

    private String id;

    private String content;

    private String createdAt;

    private String name;

    private String title;

    private String hospital;

    private String department;

    private String recipients;

    private Long eduId;

    private String eduTitle;

    private String eduUrl;

    private Integer receiveType;

    private Integer groupReverse;

    private String patientIds;

    private String groupIds;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }


    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRecipients() {
        return recipients;
    }

    public void setRecipients(String recipients) {
        this.recipients = recipients;
    }

    public String getEduTitle() {
        return eduTitle;
    }

    public void setEduTitle(String eduTitle) {
        this.eduTitle = eduTitle;
    }

    public String getEduUrl() {
        return eduUrl;
    }

    public void setEduUrl(String eduUrl) {
        this.eduUrl = eduUrl;
    }

    public Integer getReceiveType() {
        return receiveType;
    }

    public void setReceiveType(Integer receiveType) {
        this.receiveType = receiveType;
    }

    public Integer getGroupReverse() {
        return groupReverse;
    }

    public void setGroupReverse(Integer groupReverse) {
        this.groupReverse = groupReverse;
    }

    public String getPatientIds() {
        return patientIds;
    }

    public void setPatientIds(String patientIds) {
        this.patientIds = patientIds;
    }

    public String getGroupIds() {
        return groupIds;
    }

    public void setGroupIds(String groupIds) {
        this.groupIds = groupIds;
    }

    public Long getEduId() {
        return eduId;
    }

    public void setEduId(Long eduId) {
        this.eduId = eduId;
    }

    @Override
    public String toString() {
        return "BatchMessageVo [id=" + id + ", content=" + content + ", createdAt=" + createdAt + ", name=" + name + ", title=" + title
                + ", hospital=" + hospital + ", department=" + department + ", recipients=" + recipients + ", eduTitle=" + eduTitle + ", eduUrl="
                + eduUrl + ", receiveType=" + receiveType + ", groupReverse=" + groupReverse + ", patientIds=" + patientIds + ", groupIds="
                + groupIds + "]";
    }



}
