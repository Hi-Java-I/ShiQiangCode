package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生登陆VO
 *
 * @author 王泽浩
 * @since 1.0.0
 */
@ApiModel(value = "LoginVO", description = "医生登陆信息VO")
public class LoginVO implements java.io.Serializable {

    private static final long serialVersionUID = 658696705294744518L;

    /**
     * 首次登录标识：0：普通用户
     */
    public static final Integer FIRST_FLAG_NORMAL = 0;
    /**
     * 首次登录标识：1：新注册用户
     */
    public static final Integer FIRST_FLAG_NEW_USER = 1;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 认证状态
     */
    @ApiModelProperty(value = "认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善")
    private Integer status;

    /**
     * 医生token
     */
    @ApiModelProperty(value = "医生token")
    private String token;


    /**
     * 第一次登陆标记
     */
    @ApiModelProperty(value = "第一次登陆标记")
    private Integer firstFlag;

    /**
     * 判断当前登录设备是否和上次登录设备相同
     */
    @ApiModelProperty(value = "判断当前登录设备是否和上次登录设备相同")
    private Integer deviceFlag;

    @ApiModelProperty(value = "实名认证参数")
    private TencentFaceIdVO tencentFaceAuth;

    // 因小程序版本和V2.1.9环信同账号问题解决，ios已经提审，规定这礼拜上线，因此在不改动IOS代码的前提下，后端尽量兼容客户端。。。。。因此环信ID和用户中心ID取名会有歧义。。
    @ApiModelProperty(value = "环信ID")
    private String ucUserId;

    @ApiModelProperty(value = "用户中心TOKEN")
    private String ucToken;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }


    public Integer getFirstFlag() {
        return firstFlag;
    }

    public void setFirstFlag(Integer firstFlag) {
        this.firstFlag = firstFlag;
    }

    public Integer getDeviceFlag() {
        return deviceFlag;
    }

    public void setDeviceFlag(Integer deviceFlag) {
        this.deviceFlag = deviceFlag;
    }

    public TencentFaceIdVO getTencentFaceAuth() {
        return tencentFaceAuth;
    }

    public void setTencentFaceAuth(TencentFaceIdVO tencentFaceAuth) {
        this.tencentFaceAuth = tencentFaceAuth;
    }

    public String getUcUserId() {
        return ucUserId;
    }

    public void setUcUserId(String ucUserId) {
        this.ucUserId = ucUserId;
    }

    public String getUcToken() {
        return ucToken;
    }

    public void setUcToken(String ucToken) {
        this.ucToken = ucToken;
    }

    @Override
    public String toString() {
        return "LoginVO [doctorId=" + doctorId + ", status=" + status + ", token=" + token
                + ", firstFlag=" + firstFlag + ", deviceFlag=" + deviceFlag + "]";
    }


}
