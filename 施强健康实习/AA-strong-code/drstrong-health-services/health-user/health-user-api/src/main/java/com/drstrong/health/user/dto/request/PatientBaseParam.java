package com.drstrong.health.user.dto.request;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class PatientBaseParam {
    private String name;
    private String photo;
    private Integer gender;
    private Integer age;
    private Integer cityId;
    private String phone;
    private String code;

    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 出生日期
     */
    private String birthday;


    /**
     * 昵称
     */
    private String nickName;

    /**
     * 患者ucUserId
     */
    private Long ucUserId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    public boolean saveValidate() {
        if (StringUtils.isNotEmpty(this.phone) && (!StringUtils.isNumeric(this.phone) || StringUtils.isEmpty(this.code))) {// 电话号码非空，但不是数字或者没有验证码
            return false;
        }
        return true;
    }
}
