package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 金数据量表详情VO
 * @author jiaozhenchao
 * @since V2.7.1
 */
@ApiModel(value = "ScaleDetailVO", description = "金数据量表详情")
public class ScaleDetailVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 9216839001377498191L;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "量表填写时间")
    private String scaleTime;

    @ApiModelProperty(value = "患者性别：0.女  1.男")
    private Integer gender;

    @ApiModelProperty(value = "患者年龄")
    private String age;

    @ApiModelProperty(value = "量表ID")
    private String scaleId;

    @ApiModelProperty(value = "表单ID")
    private String formId;

    @ApiModelProperty(value = "表单名称")
    private String formName;

    @ApiModelProperty(value = "表单问题和答案")
    List<ScaleVO> qaList;
    @ApiModelProperty(value = "金数据表单url")
    private  String scaleUrl;

    public String getScaleUrl() {
        return scaleUrl;
    }

    public void setScaleUrl(String scaleUrl) {
        this.scaleUrl = scaleUrl;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getScaleTime() {
        return scaleTime;
    }

    public void setScaleTime(String scaleTime) {
        this.scaleTime = scaleTime;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getScaleId() {
        return scaleId;
    }

    public void setScaleId(String scaleId) {
        this.scaleId = scaleId;
    }

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public List<ScaleVO> getQaList() {
        return qaList;
    }

    public void setQaList(List<ScaleVO> qaList) {
        this.qaList = qaList;
    }

}
