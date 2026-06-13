package com.naiterui.ehp.bs.doctor.enums;

public enum PatientPersonalTips {

    SOURCE_CONSULT_ACTIVITY (2, "来自于推荐活动", "该患者通过最近的医生推荐活动扫码关注了您");
    private Integer source;// 关注来源,2:推荐咨询活动
    private String sourceMsg;// 关注来源显示文案
    private String sourceTips;// 关注来源提示文案

    PatientPersonalTips(Integer source, String sourceMsg, String sourceTips) {
        this.source = source;
        this.sourceMsg = sourceMsg;
        this.sourceTips = sourceTips;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public String getSourceMsg() {
        return sourceMsg;
    }

    public void setSourceMsg(String sourceMsg) {
        this.sourceMsg = sourceMsg;
    }

    public String getSourceTips() {
        return sourceTips;
    }

    public void setSourceTips(String sourceTips) {
        this.sourceTips = sourceTips;
    }

}
