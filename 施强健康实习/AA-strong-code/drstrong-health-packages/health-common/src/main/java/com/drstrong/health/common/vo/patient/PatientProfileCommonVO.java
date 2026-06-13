package com.drstrong.health.common.vo.patient;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Accessors(chain = true)
@ApiModel("患者就诊人信息响应体")
public class PatientProfileCommonVO {

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("所属患者账号ID")
    private Long ucPatientId;

    @ApiModelProperty("就诊人姓名")
    private String patientProfileName;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("性别：0-女 1-男 2-未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("城市ID")
    private Integer cityId;

    @ApiModelProperty("城市名")
    private String cityName;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("关系：0-本人 1-父亲 2-母亲 3-爱人 4-子女 5-亲戚朋友 6-其他 com.drstrong.health.common.enums.PatientProfileRelationTypeEnum")
    private Integer relation;

    @ApiModelProperty("默认就诊人：0-否 1-是")
    private Integer defaultProfile;

    @ApiModelProperty("默认选中：0-否 1-是")
    private Integer defaultSelected = 0;

    @ApiModelProperty("状态：0-正常 1-禁用删除")
    private Integer profileStatus;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("姓名首字母")
    private String firstNamePinyin;

    @ApiModelProperty("姓名拼音（全拼）")
    private String fullNamePinyin;

    /**
     * 重写 age 字段的set 方法
     */
    public PatientProfileCommonVO setAge(Integer age) {
        this.age = age;
        if (age != null && age == 0) {
            this.age = null;
        }
        return this;
    }

}