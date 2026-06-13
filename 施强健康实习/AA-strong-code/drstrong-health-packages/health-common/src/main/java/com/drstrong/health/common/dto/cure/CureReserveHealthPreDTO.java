package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author wuheng
 * 预约单信息
 */
@Data
@ApiModel(value = "CureReserveHealthPreDTO对象", description = "预约单信息")
public class CureReserveHealthPreDTO implements Serializable {

    private static final long serialVersionUID = -7679759845405050483L;
    @ApiModelProperty(value = "预约单id")
    private Long id;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

}