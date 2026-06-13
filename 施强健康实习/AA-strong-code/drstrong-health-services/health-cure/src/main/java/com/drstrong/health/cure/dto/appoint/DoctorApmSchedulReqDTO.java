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
 * 医生某一天排班入参
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorApmSchedulReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("医生的ucUserId-优先传参")
    private Long ucDoctorId;
    @ApiModelProperty("医生ID")
    private Long doctorId;
    @ApiModelProperty("上下午类型 0 上午 1 下午")
    private String type;
    @ApiModelProperty("某一天 yyyy-MM-dd")
    private String date;

}
