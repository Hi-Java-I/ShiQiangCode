package com.naiterui.ehp.bs.patient.vo.patient;

import java.util.Date;

import com.naiterui.ehp.bs.patient.utils.StringUtil;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "QuestionnaireVO", description = "调查问卷")
public class QuestionnaireVO {

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String name;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "上次检查时间")
    private Date lastCheckAt;

    @ApiModelProperty(value = "上次检查项目")
    private String lastCheckItem;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return StringUtil.securePhone(phone);
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getLastCheckAt() {
        return lastCheckAt;
    }

    public void setLastCheckAt(Date lastCheckAt) {
        this.lastCheckAt = lastCheckAt;
    }

    public String getLastCheckItem() {
        return lastCheckItem;
    }

    public void setLastCheckItem(String lastCheckItem) {
        this.lastCheckItem = lastCheckItem;
    }

    @Override
    public String toString() {
        return "QuestionnaireVO [patientId=" + patientId + ", name=" + name + ", phone=" + phone + ", lastCheckAt=" + lastCheckAt + ", lastCheckItem="
                + lastCheckItem + "]";
    }

}
