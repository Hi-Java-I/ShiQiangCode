package com.drstrong.health.user.dto.request.patient;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/20 10:22
 */
@Data
public class ImproveInformationRequest implements Serializable {
    private String name;

    // 性别 0-女，1-男
    private Integer gender;

    private Date birthday;

    private Long ucPatientId;

    private String idCard;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
