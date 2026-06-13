package com.naiterui.ehp.bs.doctor.vo;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.MoreObjects;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生上传个人信息VO
 *
 * @author 王泽浩
 * @since 1.0.0
 */
@ApiModel(value = "DoctorParaRequestVO", description = "医生上传个人信息VO")
public class DoctorParaRequestVO implements java.io.Serializable {

    private static final long serialVersionUID = -7378530116632381831L;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 城市ID
     */
    @ApiModelProperty(value = "城市ID")
    private Integer cityId;

    /**
     * 自定义科室名
     */
    @ApiModelProperty(value = "自定义科室名")
    private String customDepartment;

    /**
     * 科室id
     */
    @ApiModelProperty(value = "科室id")
    private Integer departmentId;

    /**
     * 性别
     */
    @ApiModelProperty(value = "性别")
    private Integer gender;

    /**
     * 医院id
     */
    @ApiModelProperty(value = "医院id")
    private Integer hospitalId;

    /**
     * 自定义医院名
     */
    @ApiModelProperty(value = "自定义医院名")
    private String hospitalName;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String name;

    /**
     * 职业类型
     */
    @ApiModelProperty(value = "职业类型")
    private Integer careerType = 1;

    /**
     * 职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师
     */
    @ApiModelProperty(value = "职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private Integer titleId;

    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话")
    private String phone;

    /**
     * 专业与专长
     */
    @ApiModelProperty(value = "专业与专长")
    private String expertise;

    /**
     * 医生简介
     */
    @ApiModelProperty(value = "医生简介")
    private String introduction;
    
    @ApiModelProperty(value = "个人公告")
    private String notice;
    
    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

    @ApiModelProperty(value = "公告是否修改")
    private Integer noticeModifyFlag = 0;

    /**
     * 校验参数是否完整
     *
     * @throws BusinessException 参数不正确
     */
    public void validator() throws BusinessException {

        // 判断参数是否完整
        if (doctorId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        if (StringUtils.isEmpty(name) || null == titleId || null == departmentId || null == hospitalId) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_COMPLETE);
        }

    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getCustomDepartment() {
        return customDepartment;
    }

    public void setCustomDepartment(String customDepartment) {
        this.customDepartment = customDepartment;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getNotice() {
		return notice;
	}

	public void setNotice(String notice) {
		this.notice = notice;
	}

	public String getConsultationTime() {
		return consultationTime;
	}

	public void setConsultationTime(String consultationTime) {
		this.consultationTime = consultationTime;
	}

    public Integer getNoticeModifyFlag() {
        return noticeModifyFlag;
    }

    public void setNoticeModifyFlag(Integer noticeModifyFlag) {
        this.noticeModifyFlag = noticeModifyFlag;
    }

    public Integer getCareerType() {
        return careerType;
    }

    public void setCareerType(Integer careerType) {
        this.careerType = careerType;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("doctorId", doctorId).add("cityId", cityId).add("customDepartment", customDepartment)
                          .add("departmentId", departmentId).add("gender", gender).add("hospitalId", hospitalId).add("hospitalName", hospitalName)
                          .add("name", name).add("titleId", titleId).add("phone", phone)
                          .add("expertise", expertise).add("introduction", introduction).add("notice", notice)
                          .add("consultationTime", consultationTime)
                          .toString();
    }
}
