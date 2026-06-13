package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("patient_profile")
@ApiModel("患者就诊人信息实体")
public class PatientProfile {

    /**
     * 默认就诊人
     */
    public static final int DEFAULT_PROFILE_NO = 0;
    public static final int DEFAULT_PROFILE_YES = 1;

    /**
     * 默认状态
     */
    public static final int PROFILE_STATUS_NORMAL = 0;
    public static final int PROFILE_STATUS_DELETED = 1;

    /**
     * 设置为input 支持自定义id
     */
    @TableId(value = "id", type = IdType.INPUT)
    @ApiModelProperty("就诊人ID")
    private Long id;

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
    private String cityName = "";

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("关系：0-本人 1-父母 3-爱人 4-子女 5-亲戚朋友 6-其他 com.drstrong.health.common.enums.PatientProfileRelationTypeEnum")
    private Integer relation;

    @ApiModelProperty("默认就诊人：0-否 1-是")
    private Integer defaultProfile;

    @ApiModelProperty("状态：0-正常 1-禁用删除")
    private Integer profileStatus;

    @ApiModelProperty("姓名拼音（首字母大写）")
    private String firstNamePinyin;

    @ApiModelProperty("姓名拼音（全拼）")
    private String fullNamePinyin;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @TableLogic
    @ApiModelProperty("是否删除（0：未删除，1：删除）")
    private Boolean delFlag;
}