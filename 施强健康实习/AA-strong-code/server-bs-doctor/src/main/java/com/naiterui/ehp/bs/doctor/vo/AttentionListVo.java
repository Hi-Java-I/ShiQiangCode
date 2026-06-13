package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

public class AttentionListVo {
    
    private List<AttentionVo>  attentionList;
    
    private Long sysTime;

    public List<AttentionVo> getAttentionList() {
        return attentionList;
    }

    public void setAttentionList(List<AttentionVo> attentionList) {
        this.attentionList = attentionList;
    }

    public Long getSysTime() {
        return sysTime;
    }

    public void setSysTime(Long sysTime) {
        this.sysTime = sysTime;
    }

}
