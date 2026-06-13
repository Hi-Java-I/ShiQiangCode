package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/9/20 11:57
 * @ClassName: BindPatientInfoVO
 * @Description : 患者档案信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("患者档案信息")
public class BindPatientInfoVO {

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("患者年龄")
    private Integer age;

    @ApiModelProperty("患者性别")
    private Integer gender;

    @ApiModelProperty("诊费，单位：分，0:免费")
    private Integer charge;

    @ApiModelProperty("诊费")
    private String chargeString;

    @ApiModelProperty("默认设置的诊费 or 医生设置的诊费，0默认，1医生设置")
    private Integer chargeStatus;
}
