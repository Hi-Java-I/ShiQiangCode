package com.naiterui.ehp.bs.doctor.prodocl;

public class ReceiveInfo {

    private Integer receiveType;
    private String patientIds;
    private String groupIds;

    public static final int ALL = 1;
    public static final int GROUP = 2;
    public static final int GROUP_REVERSE = 3;
    public static final int DEFINED = 4;

    public Integer getReceiveType() {
        return receiveType;
    }

    public void setReceiveType(Integer receiveType) {
        this.receiveType = receiveType;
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

}
