package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * @author xialiang
 * @Description
 * @date Created in 10:00 2021/9/11
 */
@Data
@Accessors(chain = true)
@ApiModel("业务用户 VO类")
public class UserInfoVO {

    @ApiModelProperty("业务患者id")
    private Long patientId;

    @ApiModelProperty("患者id用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("所属机构id")
    private Integer agencyId;

    @ApiModelProperty("医生所属机构id")
    private Integer doctorAgencyId;

    @ApiModelProperty("业务患者名称")
    private String patientName;

    @ApiModelProperty("患者真实姓名")
    private String realName;

    @ApiModelProperty("患者昵称")
    private String patientNickName;

    @ApiModelProperty("手机号")
    private String patientPhone;


    @ApiModelProperty("业务医生id列表")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("业务医生名称")
    private String doctorName;

    @ApiModelProperty("医院ID，0代表其他")
    private Integer hospitalId;

    @ApiModelProperty("医院ID，0代表其他")
    private Integer departmentId;

    @ApiModelProperty("医助信息  key：医助用户中心id, value: 医助姓名")
    private Map<Long, String> doctorAssistantMap;
}
