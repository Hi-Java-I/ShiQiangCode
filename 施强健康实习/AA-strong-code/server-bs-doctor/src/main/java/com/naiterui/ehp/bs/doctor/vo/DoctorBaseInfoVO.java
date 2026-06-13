package com.naiterui.ehp.bs.doctor.vo;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorBaseInfoVO implements java.io.Serializable {
    private static final long serialVersionUID = 3636416302750642738L;
    /**
     * 主键：
     */
    private Long id;

    /**
     * 姓名：
     */
    private String name;
    /**
     * 性别：
     */
    private Integer gender;
    /**
     * 联系电话：
     */
    @EncryptField
    // @SensitiveMobile
    private String phone;

    /**
     * 医生类型（0：A类，1：B类，2：C类）
     */
    private Integer doctorType;

    /**
     * 认证状态,0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善
     */
    @ApiModelProperty(value = "认证状态,0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善")
    private Integer status;

    @ApiModelProperty(value = "平台状态状态(0:未申请,1:待审核,2:审核通过,3:审核不通过)")
    private Integer recordStatus;

    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案")
    private Integer doctorRecordStatus;

    @ApiModelProperty(value = "资料状态 0：未提交，1：待审核，2：审核通过，3：审核不通过")
    private Integer dataStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date statusDate;
    /**
     * 职称
     */
    private Integer titleId;

    @ApiModelProperty(value = "职级标记（ 0：正式，1：临时）")
    private Integer titleTemporary;

    @ApiModelProperty(value = "职级名称")
    private String titleName;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private Integer careerType;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private String careerTypeString;

    /**
     * 科室id
     */
    private Integer departmentId;

    private String departmentName;

    /**
     * 医院id
     */
    private Integer hospitalId;
    /**
     * 医院名
     */
    private String hospitalName;

    private String hospitalLevel;

    private String hospitalCityName;

    /**
     * 医生简介
     */
    private String introduction;
    /**
     * 专业与专长
     */
    private String expertise;
    /**
     * 门诊地址
     */
    private String outpatienOn;
    /**
     * 账户状态0:正常，1:禁用
     */
    private Integer accountStatus;
    /**
     * 头像地址
     */
    private String headUrl;
    /**
     * 城市id
     */
    private Integer cityId;
    private String cityName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;
    /**
     * 测试帐号状态：0正式，1测试
     */
    private Integer type;
    /**
     * 用户标签类型:0：默认无标签；1.种子医生标签
     */
    private Integer labelType;


    /**
     * 医生提交审核时间
     */
    @ApiModelProperty(value = "医生提交审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitAuditTime;

    /**
     * 工作证
     */
    @ApiModelProperty(value = "工作证")
    private LicenceVO emCard;

    private String emCardUrl;
    /**
     * 医师职业证书
     */
    @ApiModelProperty(value = "医师职业证书")
    private LicenceVO medical;

    private String medicalUrl;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;
    @ApiModelProperty(value = "互联网医院名称")
    private String agencyName;

    /**
     * 满意度开关
     */
    private Integer evaluationFlag;

    @ApiModelProperty(value = "用户类别")
    private Integer userType;

    @ApiModelProperty(value = "执业证书编码")
    private String medicalLicenseNumber;

    public String getEmCardUrl() {
        return ObjectUtil.isNotNull(emCard) && CollectionUtil.isNotEmpty(emCard.getUrls()) ? emCard.getUrls().toString() : null;
    }

    public String getMedicalUrl() {
        return ObjectUtil.isNotNull(medical) && CollectionUtil.isNotEmpty(medical.getUrls()) ? medical.getUrls().toString() : null;
    }

}
