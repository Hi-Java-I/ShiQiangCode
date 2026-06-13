package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表详情VO
 */
@ApiModel(value = "ScaleRecordVO", description = "量表详情")
public class ScaleRecordVO implements Serializable {

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = -5473651441262958868L;

    @ApiModelProperty(value = "量表ID")
    private Long id;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "患者ID")
    private Long pateintId;
    @ApiModelProperty(value = "量表类型，1：勃起功能自测表(过去6月)，2：万艾可服用情况调查表，3：勃起功能自测表(过去8周)")
    private Integer scaleType;
    @ApiModelProperty(value = "量表编号")
    private String scaleSn;
    @ApiModelProperty(value = "时间")
    private Date time;
    @ApiModelProperty(value = "患者名称")
    private String patientName;
    @ApiModelProperty(value = "患者性别：0-女，1-男")
    private Integer gender;
    @ApiModelProperty(value = "患者年龄")
    private Integer age;
    @ApiModelProperty(value = "填写状态: 0.未填写,1-已填写")
    private Integer filled;
    @ApiModelProperty(value = "填写时效，单位：小时")
    private Integer limitation;
    @ApiModelProperty(value = "量表总得分")
    private Integer point;
    @ApiModelProperty(value = "量表得分描述")
    private String pointDesc;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "量表问题详情")
    @JsonInclude(Include.NON_NULL)
    private List<ScaleQuestionVO> questionInfo;
    @ApiModelProperty(value = "量表回执详情")
    @JsonInclude(Include.NON_NULL)
    private List<ScaleAnswerVO> answerInfo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPateintId() {
        return pateintId;
    }

    public void setPateintId(Long pateintId) {
        this.pateintId = pateintId;
    }

    public String getScaleSn() {
        return scaleSn;
    }

    public void setScaleSn(String scaleSn) {
        this.scaleSn = scaleSn;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public Integer getScaleType() {
        return scaleType;
    }

    public void setScaleType(Integer scaleType) {
        this.scaleType = scaleType;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getFilled() {
        return filled;
    }

    public void setFilled(Integer filled) {
        this.filled = filled;
    }

    public Integer getLimitation() {
        return limitation;
    }

    public void setLimitation(Integer limitation) {
        this.limitation = limitation;
    }

    public Integer getPoint() {
        return point;
    }

    public void setPoint(Integer point) {
        this.point = point;
    }

    public String getPointDesc() {
        return pointDesc;
    }

    public void setPointDesc(String pointDesc) {
        this.pointDesc = pointDesc;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public List<ScaleQuestionVO> getQuestionInfo() {
        return questionInfo;
    }

    public void setQuestionInfo(List<ScaleQuestionVO> questionInfo) {
        this.questionInfo = questionInfo;
    }

    public List<ScaleAnswerVO> getAnswerInfo() {
        return answerInfo;
    }

    public void setAnswerInfo(List<ScaleAnswerVO> answerInfo) {
        this.answerInfo = answerInfo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}
