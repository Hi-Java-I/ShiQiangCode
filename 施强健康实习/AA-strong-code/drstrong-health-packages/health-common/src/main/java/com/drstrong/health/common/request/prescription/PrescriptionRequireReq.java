package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 续方req
 *
 * @author zhangzhenwu
 */
@Data
public class PrescriptionRequireReq {

    @ApiModelProperty("父处方编号")
    private String parentPreSn;

    @ApiModelProperty("处方实例ID")
    private Long recommendId;
}
