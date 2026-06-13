package com.drstrong.health.assistant.model.response.pool;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/10
 */
@Data
public class PatientPoolResponse {

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户ID")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("昵称")
    private String nickName;

    @ApiModelProperty("患者手机号码")
    private String patientPhone;

    @ApiModelProperty("BD ID")
    private Long bdId;

    @ApiModelProperty("BD用户中心ID")
    private Long ucBdId;

    @ApiModelProperty("绑定BD")
    private String bdName;

    @ApiModelProperty("BD手机号码")
    private String bdPhone;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生手机号码")
    private String doctorPhone;

    @ApiModelProperty("注册时间")
    private String createAt;

    @ApiModelProperty("认证状态")
    private String statusStr;

    @ApiModelProperty("认证状态")
    private Integer status;

    @ApiModelProperty("关注状态")
    private Integer cancel;

    @ApiModelProperty("关注状态")
    private String cancelStr;

    @ApiModelProperty("绑定医生人数")
    private Integer boundDoctorNum;

    @ApiModelProperty("三方")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊")
    private String guideConsultGroupId;

    public String getPatientName() {
        return desensitizedName(patientName);
    }

    public String getPatientPhone() {
        return desensitizedPhone(patientPhone);
    }

    public String getBdName() {
        return desensitizedName(bdName);
    }

    public String getBdPhone() {
        return desensitizedPhone(bdPhone);
    }

    public String getDoctorName() {
        return desensitizedName(doctorName);
    }

    public String getDoctorPhone() {
        return desensitizedPhone(doctorPhone);
    }

    private String desensitizedName(String name) {
        return StrUtil.isNotEmpty(name) ? StrUtil.hide(name, 1, name.length() > 2 ? name.length() - 1 : 2) : name;
    }

    private String desensitizedPhone(String phone) {
        return StrUtil.isNotEmpty(phone) ? DesensitizedUtil.mobilePhone(phone) : null;
    }

}
