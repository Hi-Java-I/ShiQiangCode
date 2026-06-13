package com.naiterui.ehp.bs.patient.vo.questionnaire.scale;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bs.patient.utils.StringUtil;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表患者信息
 *
 * @author wangchuan
 * @since V2.19.0
 */
@ApiModel(value = "ScalePatientVO", description = "量表患者信息")
public class ScalePatientVO {
    /**
     * 表单唯一标识
     */
    @ApiModelProperty(value = "表单id")
    private String formId;
    /**
     * 表单业务id
     */
    @ApiModelProperty(value = "表单业务id")
    private String extId;

    /**
     * 表单结果唯一标识
     */
    @ApiModelProperty(value = "表单结果唯一标识")
    private String serialNumber;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String name;

    /**
     * 患者性别：0.女 1.男
     */
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer gender;

    /**
     * 出生日期：yyyy-MM-dd
     */
    @ApiModelProperty(value = "患者出生日期：yyyy-MM-dd")
    private String birthday;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "患者手机号")
    private String phone;
    /**
     * 家庭成员关系
     */
    @ApiModelProperty(value = "家庭成员关系 成员：0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员")
    private Integer relation;
    /**
     * 本人姓名
     */
    @ApiModelProperty(value = "本人姓名")
    private String oneselfName;

    /**
     * 本人性别：0.女 1.男
     */
    @ApiModelProperty(value = "本人性别：0.女 1.男")
    private Integer oneselfGender;

    /**
     * 本人出生日期：yyyy-MM-dd
     */
    @ApiModelProperty(value = "本人出生日期：yyyy-MM-dd")
    private String oneselfBirthday;

    /**
     * 本人手机号
     */
    @ApiModelProperty(value = "本人手机号")
    private String oneselfPhone;
    /**
     * 是否覆盖表单 1，是2，否
     */
    @ApiModelProperty(value = "是否覆盖表单 1，是0，否")
    private Integer ifCover;
    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id")
    private Long patientId;
    /**
     * 编号
     */
    @ApiModelProperty(value = "编号")
    private String sceneId;

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getExtId() {
        return extId;
    }

    public void setExtId(String extId) {
        this.extId = extId;
    }

    public Integer getIfCover() {
        return ifCover;
    }

    public void setIfCover(Integer ifCover) {
        this.ifCover = ifCover;
    }

    public Integer getRelation() {
        return relation;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    public String getOneselfName() {
        return oneselfName;
    }

    public void setOneselfName(String oneselfName) {
        this.oneselfName = oneselfName;
    }

    public Integer getOneselfGender() {
        return oneselfGender;
    }

    public void setOneselfGender(Integer oneselfGender) {
        this.oneselfGender = oneselfGender;
    }

    public String getOneselfBirthday() {
        return oneselfBirthday;
    }

    public void setOneselfBirthday(String oneselfBirthday) {
        this.oneselfBirthday = oneselfBirthday;
    }

    public String getOneselfPhone() {
        return oneselfPhone;
    }

    public void setOneselfPhone(String oneselfPhone) {
        this.oneselfPhone = oneselfPhone;
    }

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getPhone() {
        return StringUtil.securePhone(phone);
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("formId", formId)
                .append("extId", extId)
                .append("serialNumber", serialNumber)
                .append("name", name)
                .append("gender", gender)
                .append("birthday", birthday)
                .append("phone", phone)
                .append("relation", relation)
                .append("oneselfName", oneselfName)
                .append("oneselfGender", oneselfGender)
                .append("oneselfBirthday", oneselfBirthday)
                .append("oneselfPhone", oneselfPhone)
                .append("ifCover", ifCover)
                .append("patientId", patientId)
                .append("sceneId", sceneId)
                .toString();
    }
}
