package com.naiterui.ehp.bs.emr.vo.scale;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bp.utils.date.DateUtil;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表祥情
 *
 * @author yingsu
 * @date 2018/11/15 16:38
 * @since 1.0.0
 */
@ApiModel(value = "ScaleDetailVO", description = "量表祥情")
public class ScaleDetailVO implements Serializable {
    /**
     * 量表类型 1：患者填写量表(注：患者填写量表才有删除、添加)
     */
    public static final int SCALE_DETAI_TYPE_PATIENT_WRITE = 1;
    /**
     * 量表类型 2：医生填写量表
     */
    public static final int SCALE_DETAI_TYPE_DOCTOR_WRITE = 2;
    private static final long serialVersionUID = 1230415327727959949L;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonFormat(pattern = DateUtil.DATE_FORMAT_BY_DIAGONAL)
    @ApiModelProperty(value = "量表填写时间")
    private Date scaleTime;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "患者性别：0.女  1.男")
    private Integer gender;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "患者年龄")
    private String age;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "表单名称")
    private String formName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "病历删除标识,0：未删除，1：已删除")
    private Integer available;

    @ApiModelProperty(value = "表单问题和答案")
    private List<ScaleVO> qaList;

    @ApiModelProperty(value = "量表类型：1：患者填写量表(注：患者填写量表才有删除、添加)，2：医生填写量表")
    private Integer type;

    public ScaleDetailVO() {

    }

    public String getPatientName() {
        return this.patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Date getScaleTime() {
        return this.scaleTime;
    }

    public void setScaleTime(Date scaleTime) {
        this.scaleTime = scaleTime;
    }

    public Integer getGender() {
        return this.gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getAge() {
        return this.age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getFormName() {
        return this.formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public Integer getAvailable() {
        return this.available;
    }

    public void setAvailable(Integer available) {
        this.available = available;
    }

    public List<ScaleVO> getQaList() {
        return this.qaList;
    }

    public void setQaList(List<ScaleVO> qaList) {
        this.qaList = qaList;
    }

    public Integer getType() {
        return this.type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
