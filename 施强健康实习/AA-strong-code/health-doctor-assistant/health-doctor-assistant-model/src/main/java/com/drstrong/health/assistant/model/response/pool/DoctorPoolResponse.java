package com.drstrong.health.assistant.model.response.pool;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/10
 */
@Data
public class DoctorPoolResponse {

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生手机号码")
    private String doctorPhone;

    @ApiModelProperty("科室")
    private String deptName;

    @ApiModelProperty("执业医院")
    private String hospitalName;

    @ApiModelProperty("所属互联网医院")
    private String agencyName;

    @ApiModelProperty("绑定BD ID")
    private Long bdId;

    @ApiModelProperty("绑定BD")
    private String bdName;

    @ApiModelProperty("BD手机号码")
    private String bdPhone;

    @ApiModelProperty("注册时间")
    private String createAt;

    @ApiModelProperty("备案状态")
    private String recordStatusStr;

    @ApiModelProperty("备案状态")
    private Integer recordStatus;

    @ApiModelProperty("认证状态")
    private String statusStr;

    @ApiModelProperty("认证状态")
    private Integer status;

    @ApiModelProperty("注销状态")
    private String isCancelStr;

    @ApiModelProperty("注销状态")
    private Integer isCancel;

    @ApiModelProperty("绑定患者人数")
    private Integer boundPatientNum;

    @ApiModelProperty("绑定学生人数")
    private Integer boundStudentNum;

    @ApiModelProperty("评价开关")
    private Boolean evaluationSwitch;

    @ApiModelProperty("备注开关，true有备注，false无备注")
    private Boolean remarkSwitch = false;

    @ApiModelProperty("备注详情信息")
    private DoctorRemarkVO doctorRemarkVO;

    @ApiModelProperty("职业类型")
    private Integer careerType;

    @ApiModelProperty("职业类型str")
    private String careerTypeStr;

    public String getDoctorName() {
        return desensitizedName(doctorName);
    }

    public String getDoctorPhone() {
        return desensitizedPhone(doctorPhone);
    }

    public String getBdName() {
        return desensitizedName(bdName);
    }

    public String getBdPhone() {
        return desensitizedPhone(bdPhone);
    }

    private String desensitizedName(String name) {
        return StrUtil.isNotEmpty(name) ? StrUtil.hide(name, 1, name.length() > 2 ? name.length() - 1 : 2) : name;
    }

    private String desensitizedPhone(String phone) {
        return StrUtil.isNotEmpty(phone) ? DesensitizedUtil.mobilePhone(phone) : null;
    }
}
