package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

public class ABCPatientVo {
    
    private String key;
    private List<PatientVo> voList;
    public String getKey() {
        return key;
    }
    public void setKey(String key) {
        this.key = key;
    }
    public List<PatientVo> getVoList() {
        return voList;
    }
    public void setVoList(List<PatientVo> voList) {
        this.voList = voList;
    }

}
