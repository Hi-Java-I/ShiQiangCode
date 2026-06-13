package com.drstrong.health.common.request.newfivedata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zzw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("扫码奖励查询request")
public class ScanRewardRequest {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

}
