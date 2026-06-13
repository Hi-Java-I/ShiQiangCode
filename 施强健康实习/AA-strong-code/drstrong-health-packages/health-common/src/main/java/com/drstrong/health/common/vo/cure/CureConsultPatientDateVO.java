package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liping
 * @since 2022/8/30
 */
@Data
@ApiModel
public class CureConsultPatientDateVO implements Serializable {

    private static final long serialVersionUID = -3181666279898849458L;

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "开始问诊时间")
    private Date cureDate;

    @ApiModelProperty(value = "创建时间")
    private Date createAt;

}
