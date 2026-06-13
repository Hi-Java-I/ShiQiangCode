package com.naiterui.ehp.bs.recommend.vo.dto;

public class IMExamineSendItemDTO {

    /** 检查项id */
    private Long examineId;

    /** 检查项名称 */
    private String examineName;

    public Long getExamineId() {
        return examineId;
    }

    public void setExamineId(Long examineId) {
        this.examineId = examineId;
    }

    public String getExamineName() {
        return examineName;
    }

    public void setExamineName(String examineName) {
        this.examineName = examineName;
    }

}
