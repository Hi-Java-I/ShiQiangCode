package com.naiterui.ehp.bs.doctor.vo.visit;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 随访模板VO

 * @version 2016年11月8日 下午4:00:21
 */
public class DrVisitTempletVO {
    @JsonInclude(Include.NON_NULL)
    private Long templetId;                     // 模板id

    @JsonInclude(Include.NON_NULL)
    private Long doctorId;                      // 医生id

    @JsonInclude(Include.NON_NULL)
    private Integer isDefault;                  // 是否默认。0.否 1.是

    @JsonInclude(Include.NON_NULL)
    private String templetTitle;                // 模板标题

    @JsonInclude(Include.NON_NULL)
    private List<DrVisitQuestionVO> templet;    // 模板内容

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public List<DrVisitQuestionVO> getTemplet() {
        return templet;
    }

    public void setTemplet(List<DrVisitQuestionVO> templet) {
        this.templet = templet;
    }

    public Long getTempletId() {
        return templetId;
    }

    public void setTempletId(Long templetId) {
        this.templetId = templetId;
    }

    public String getTempletTitle() {
        return templetTitle;
    }

    public void setTempletTitle(String templetTitle) {
        this.templetTitle = templetTitle;
    }

}
