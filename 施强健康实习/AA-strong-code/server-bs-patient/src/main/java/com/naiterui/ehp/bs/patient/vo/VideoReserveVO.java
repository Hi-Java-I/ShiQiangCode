package com.naiterui.ehp.bs.patient.vo;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
public class VideoReserveVO implements java.io.Serializable {

    private static final long serialVersionUID = 2379325498658060632L;
    private String deviceInfo;
    private Long patientId;
    private Long doctorId;
    private Long startAt;
    private Integer gender;
    private Integer age;
    private String content;

    public String getDeviceInfo() {
        return this.deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getStartAt() {
        return this.startAt;
    }

    public void setStartAt(Long startAt) {
        this.startAt = startAt;
    }

    public Integer getGender() {
        return this.gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return this.age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void validator() throws BusinessException {
        if (StringUtils.isBlank(this.deviceInfo) || this.patientId == null || this.doctorId == null || this.startAt == null || this.gender == null
                || this.age == null || StringUtils.isBlank(this.content)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // EMOJE 表情过滤
        this.content = NameUtils.handleUtf8mb4(this.content, "");
        // 过滤完表情后,判断长度
        if (this.content.length() < 10 || this.content.length() > 300) {
            throw new BusinessException(ExceptionCodes.RESERVATION_CONTEXT_OUT_LENGTH);
        }
    }

    @Override
    public String toString() {
        return "VideoReserveVO{" + "deviceInfo='" + this.deviceInfo + '\'' + ", patientId=" + this.patientId + ", doctorId=" + this.doctorId
                + ", startAt=" + this.startAt + ", gender=" + this.gender + ", age=" + this.age + ", content='" + this.content + '\'' + '}';
    }
}
