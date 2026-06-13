package com.naiterui.ehp.bs.doctor.vo.reservation;

import java.util.List;

/**
 * Created by 王泽浩 on 16/7/23.
 * 视频预约详情
 */
public class PatientInfo implements java.io.Serializable {

    private static final long serialVersionUID = -4462229850578816854L;
    /**
     * 预约ID
     */
    private Long reservationId;
    /**
     * 患者姓名
     */
    private String name;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者填写的年龄
     */
    private int reservationAge;

    /**
     * 患者填写的性别
     */
    private String reservationGenderStr;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 患者头像
     */
    private String photo;
    /**
     * 患者性别
     */
    private String gender;
    /**
     * 患者手机号
     */
    private String phone;
    /**
     * 城市
     */
    private String city;
    /**
     * 病情描述
     */
    private String context;

    /**
     * 备注名称
     */
    private String remarkName;

    /**
     * 初诊复诊 0 初诊 1 复诊
     */
    private int firstisit;

    /**
     * 预约状态
     */
    private int status;

    /**
     * 状态描述
     */
    private String statusDescribe;

    /**
     * 是否可以通话 0:可以通话 1:不可以通话
     */
    private int timeOfAdvent;

    /**
     * 视频是否超时 0:没超时 1:超时
     */
    private int timeOut;
    /**
     * 是否是异常视频 0：正常 1 异常
     */
    private int isExceptionVideo;

    /**
     * 患者上传的图片
     */
    private List<String> file;

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public List<String> getFile() {
        return file;
    }

    public void setFile(List<String> file) {
        this.file = file;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getRemarkName() {
        return remarkName;
    }

    public void setRemarkName(String remarkName) {
        this.remarkName = remarkName;
    }

    public int getFirstisit() {
        return firstisit;
    }

    public void setFirstisit(int firstisit) {
        this.firstisit = firstisit;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getStatusDescribe() {
        return statusDescribe;
    }

    public void setStatusDescribe(String statusDescribe) {
        this.statusDescribe = statusDescribe;
    }

    public int getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(int timeOut) {
        this.timeOut = timeOut;
    }

    public int getTimeOfAdvent() {
        return timeOfAdvent;
    }

    public void setTimeOfAdvent(int timeOfAdvent) {
        this.timeOfAdvent = timeOfAdvent;
    }

    public int getIsExceptionVideo() {
        return isExceptionVideo;
    }

    public void setIsExceptionVideo(int isExceptionVideo) {
        this.isExceptionVideo = isExceptionVideo;
    }

    public int getReservationAge() {
        return reservationAge;
    }

    public void setReservationAge(int reservationAge) {
        this.reservationAge = reservationAge;
    }

    public String getReservationGenderStr() {
        return reservationGenderStr;
    }

    public void setReservationGenderStr(String reservationGenderStr) {
        this.reservationGenderStr = reservationGenderStr;
    }

}
