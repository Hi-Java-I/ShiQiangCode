/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.google.common.base.MoreObjects;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/**
 * 个人中心VO
 * @author guoyongxiang
 * @since 2.0.0
 */
@ApiModel(value = "UserCenterVO", description = "个人中心VO")
public class UserCenterVO implements java.io.Serializable {
    /**
     * 不可以申请备案：<code>RECORD_CAN_NOT</code>
     */
    public static final int RECORD_CAN_NOT = 0;
    /**
     * 可以申请备案：<code>RECORD_CAN</code>
     */
    public static final int RECORD_CAN = 1;

    private static final long serialVersionUID = 3454097665105856091L;

    /** 是否显示"我的积分"，0.不显示 1.显示 */
    public static final int SHOW_POINT_NO = 0;

    /** 是否显示"我的积分"，0.不显示 1.显示 */
    public static final int SHOW_POINT_YES = 1;

    /** 是否显示同意书 0:不显示 1:显示 */
    public static final int SHOW_CONSENT_YES = 1;
    /** 是否显示同意书 0:不显示 1:显示 */
    public static final int SHOW_CONSENT_NO = 0;

    /** 是否有完整身份证信息 0:没有 1:有 */
    public static final int ID_CARD_YES = 1;
    /** 是否有完整身份证信息 0:没有 1:有 */
    public static final int ID_CARD_NOT = 0;

    /**
     * 医师执业类别(0:无 1：临床 2：中医)
     */
    @ApiModelProperty(value = "医师执业类别(0:无 1：临床 2：中医)")
    private Integer pracType;

    /**
     * 医生姓名：<code>name</code>
     */
    @ApiModelProperty(value = "医生姓名")
    private String name;

    /**
     * 头像地址：<code>headerImageUrl</code>
     */
    @ApiModelProperty(value = "头像地址")
    private String headerImageUrl;

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    /**
     * 职称：<code>title</code>
     */
    @ApiModelProperty(value = "职称id")
    private Integer titleId;

    /**
     * 职称：<code>title</code>
     */
    @ApiModelProperty(value = "职称")
    private String title;

    @ApiModelProperty(value = "职业类型")
    private Integer careerType;

    @ApiModelProperty(value = "职业")
    private String careerName;

    @ApiModelProperty("医生title")
    private String doctorTitle;

    /**
     * 是否可以申请备案 0:不可以申请 1:可以申请
     */
    @ApiModelProperty(value = "根据医生职级判断是否可以申请备案 0:不可以申请 1:可以申请")
    private Integer titleRecord;

    /**
     * 审核状态：<code>status</code>
     */
    @ApiModelProperty(value = "审核状态")
    private Integer status;

    /**
     * 是否可以申请备案 0:不可以申请 1:可以申请
     */
    @ApiModelProperty(value = "是否可以申请备案 0:不可以申请 1:可以申请")
    private Integer recordable;

    /**
     * 医生备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案
     */
    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案,5:不需要备案")
    private Integer recordStatus;

    /**
     * 认证资料状态（ 0：未提交，1：待审核，2：审核通过，3：审核不通过）
     */
    @ApiModelProperty(value = "认证资料状态（ 0：未提交，1：待审核，2：审核通过，3：审核不通过）")
    private Integer authDataStatus;

    /**
     * 备案资料状态（ 0：未提交，1：待审核，2：审核通过，3：审核不通过）
     */
    @ApiModelProperty(value = "备案资料状态（ 0：未提交，1：待审核，2：审核通过，3：审核不通过）")
    private Integer recordDataStatus;

    /**
     * 阳光化标示 1不是阳光化标示 2是阳光化标示
     */
    @ApiModelProperty(value = "阳光化标示 1不是阳光化标示 2是阳光化标示")
    private Integer isPublic;

    /** 是否显示"我的积分"，0.不显示 1.显示 */
    @ApiModelProperty(value = "是否显示我的积分，0.不显示 1.显示")
    private Integer showPoint;

    @ApiModelProperty(value = "账户总积分")
    private int totalPoint;

    @ApiModelProperty(value = "是否显示同意书 0:不显示 1:显示")
    private Integer isConsentShow;

    @ApiModelProperty(value = "医生缴税认证审核状态(0,未审核;1,审核中；2,审核通过;3,审核失败)")
    private Integer taxStatus;

    @ApiModelProperty(value = "是否有身份证信息状态标识 0:没有 1:有")
    private Integer idCardStatus;

    @ApiModelProperty("是否为合作医院或者合作科室")
    private Boolean cooperativeHospitalMark;

    @JsonRawValue
    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

    /**
     * 满意度开关:0 关 1开
     */
    @ApiModelProperty(value = "满意度开关:0 关 1开")
    private Integer evaluationFlag;

    /**
     * 锦旗开关:0 关 1开
     */
    @ApiModelProperty(value = "锦旗开关:0 关 1开")
    private Integer pennantFlag;

    /**
     * 锦旗开关为开时，需要统计并展示锦旗总个数
     */
    @ApiModelProperty(value = "锦旗开关为开时，需要统计锦旗总个数")
    private Integer pennantTotalNum;

    public String getConsultationTime() {
        return consultationTime;
    }

    public void setConsultationTime(String consultationTime) {
        this.consultationTime = consultationTime;
    }

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "科室名称")
    private Integer departmentId;

    private double score;

    public String getDoctorTitle() {
        return doctorTitle;
    }

    public void setDoctorTitle(String doctorTitle) {
        this.doctorTitle = doctorTitle;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public BigDecimal getPercent() {
        return percent;
    }

    public void setPercent(BigDecimal percent) {
        this.percent = percent;
    }

    public String getPercentString() {
        return percentString;
    }

    public void setPercentString(String percentString) {
        this.percentString = percentString;
    }

    private BigDecimal percent;

    private String percentString;

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public Integer getEvaluationFlag() {
        return evaluationFlag;
    }

    public void setEvaluationFlag(Integer evaluationFlag) {
        this.evaluationFlag = evaluationFlag;
    }

    public Integer getPennantFlag() {
        return pennantFlag;
    }

    public void setPennantFlag(Integer pennantFlag) {
        this.pennantFlag = pennantFlag;
    }

    public Integer getPennantTotalNum() {
        return pennantTotalNum;
    }

    public void setPennantTotalNum(Integer pennantTotalNum) {
        this.pennantTotalNum = pennantTotalNum;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public Boolean getCooperativeHospitalMark() {
        return cooperativeHospitalMark;
    }

    public void setCooperativeHospitalMark(Boolean cooperativeHospitalMark) {
        this.cooperativeHospitalMark = cooperativeHospitalMark;
    }

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    /**
     * 医生医院
     */
    @ApiModelProperty(value = "医院id")
    private Integer hospitalId;

    /**
     * 医生医院
     */
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医院显示类型 0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty(value = "医院显示类型名称，和hospitalDisplayType有关")
    private String hospitalDisplayName;

    public Integer getHospitalDisplayType() {
        return hospitalDisplayType;
    }

    public void setHospitalDisplayType(Integer hospitalDisplayType) {
        this.hospitalDisplayType = hospitalDisplayType;
    }

    public String getHospitalDisplayName() {
        return hospitalDisplayName;
    }

    public void setHospitalDisplayName(String hospitalDisplayName) {
        this.hospitalDisplayName = hospitalDisplayName;
    }

    /**
     * 构造函数
     */
    public UserCenterVO() {
        super();
    }

    /**
     * 构造函数
     */
    public UserCenterVO(String name, String headerImageUrl, String title, Integer status, Integer recordStatus) {
        super();
        this.name = name;
        this.headerImageUrl = headerImageUrl;
        this.title = title;
        this.status = status;
        this.recordStatus = recordStatus;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public Integer getRecordable() {
        return recordable;
    }

    public void setRecordable(Integer recordable) {
        this.recordable = recordable;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("name", name).add("headerImageUrl", headerImageUrl).add("title", title).add("status", status)
                .add("recordable", recordable).add("recordStatus", recordStatus).add("isPublic", isPublic).add("titleRecord", titleRecord).toString();
    }

    public Integer getShowPoint() {
        return showPoint;
    }

    public void setShowPoint(Integer showPoint) {
        this.showPoint = showPoint;
    }

    public int getTotalPoint() {
        return totalPoint;
    }

    public void setTotalPoint(int totalPoint) {
        this.totalPoint = totalPoint;
    }

    public Integer getIsConsentShow() {
        return isConsentShow;
    }

    public void setIsConsentShow(Integer isConsentShow) {
        this.isConsentShow = isConsentShow;
    }

    public Integer getTaxStatus() {
        return taxStatus;
    }

    public void setTaxStatus(Integer taxStatus) {
        this.taxStatus = taxStatus;
    }

    public Integer getIdCardStatus() {
        return idCardStatus;
    }

    public void setIdCardStatus(Integer idCardStatus) {
        this.idCardStatus = idCardStatus;
    }

    public Integer getTitleRecord() {
        return titleRecord;
    }

    public void setTitleRecord(Integer titleRecord) {
        this.titleRecord = titleRecord;
    }

    public Integer getPracType() {
        return pracType;
    }

    public void setPracType(Integer pracType) {
        this.pracType = pracType;
    }

    public Integer getAuthDataStatus() {
        return authDataStatus;
    }

    public void setAuthDataStatus(Integer authDataStatus) {
        this.authDataStatus = authDataStatus;
    }

    public Integer getRecordDataStatus() {
        return recordDataStatus;
    }

    public void setRecordDataStatus(Integer recordDataStatus) {
        this.recordDataStatus = recordDataStatus;
    }

    public String getCareerName() {
        return careerName;
    }

    public void setCareerName(String careerName) {
        this.careerName = careerName;
    }

    public Integer getCareerType() {
        return careerType;
    }

    public void setCareerType(Integer careerType) {
        this.careerType = careerType;
    }
}
