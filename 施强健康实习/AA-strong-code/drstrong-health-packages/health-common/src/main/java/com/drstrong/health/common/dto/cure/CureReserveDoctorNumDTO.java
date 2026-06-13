package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/8/28
 */
@Data
public class CureReserveDoctorNumDTO {

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "存在预约单数")
    private Integer cureReserveNum;

}