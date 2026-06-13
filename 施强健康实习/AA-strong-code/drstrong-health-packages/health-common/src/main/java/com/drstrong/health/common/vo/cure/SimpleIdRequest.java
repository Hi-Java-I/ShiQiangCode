package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/8/31
 */
@Data
public class SimpleIdRequest {

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

}
