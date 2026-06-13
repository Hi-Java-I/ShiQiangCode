package com.drstrong.health.common.dto.patient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("患者就诊人信息请求体")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientProfileCommonDTO {

    @ApiModelProperty("就诊人ID  编辑时必传  新增时不需要传")
    private Long patientProfileId;

    @ApiModelProperty("所属患者账号ID")
    @NotNull(message = "所属患者账号ID不能为空")
    private Long ucPatientId;

    @ApiModelProperty("就诊人姓名")
    @NotNull(message = "就诊人姓名不能为空")
    private String patientProfileName;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("性别：0-女 1-男 2-未知")
    @NotNull(message = "性别不能为空")
    private Integer gender;

    @ApiModelProperty("年龄")
    @NotNull(message = "年龄不能为空")
    private Integer age;

    @ApiModelProperty("手机号")
    @NotNull(message = "手机号不能为空")
    private String phone;

    @ApiModelProperty("城市ID")
    private Integer cityId;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("关系：0-本人 1-父亲 2-母亲 3-爱人 4-子女 5-亲戚朋友 6-其他 com.drstrong.health.common.enums.PatientProfileRelationTypeEnum")
    private Integer relation;

    @ApiModelProperty("默认就诊人：0-否 1-是  不传默认否")
    private Integer defaultProfile = 0;
//
//    @ApiModelProperty("状态：0-正常 1-禁用删除")
//    private Integer profileStatus;

//    @ApiModelProperty("姓名拼音（首字母大写）")
//    private String firstNamePinyin;
//
//    @ApiModelProperty("姓名拼音（全拼）")
//    private String fullNamePinyin;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("用户中心id 前端不传该参数")
    private Long userId;

    @ApiModelProperty("用户角色 前端不传该参数")
    private Integer role;

}