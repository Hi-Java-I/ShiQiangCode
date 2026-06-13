package com.drstrong.health.user.vo.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Mars
 * @description 简单的患者用户 VO类
 * @createDate 2021/9/2 19:47
 */
@Data
@ApiModel("简单的患者用户 VO类")
public class SimplePatientVO {

    @ApiModelProperty("业务患者id列表")
    private Long patientId;

    @ApiModelProperty("所属机构id")
    private Integer agencyId;

    @ApiModelProperty("业务患者名称")
    private String patientName;

    @ApiModelProperty("患者昵称")
    private String patientNickName;

    @ApiModelProperty("手机号")
    private String mobile;
}
