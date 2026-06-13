package com.drstrong.health.cure.dto.appoint;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wuheng
 * 医生号源入参
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorNumberSourceReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("医生的ucUserId-优先传参")
    private Long ucDoctorId;
    @ApiModelProperty("医生ID")
    private Long doctorId;
    @ApiModelProperty("排班id")
    private String schedulId;

}
