package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NoFollowUpReconsultCntResponse {
    @ApiModelProperty("医生ucId")
    private Long doctorUcId;


    @ApiModelProperty("问诊未开方数量")
    private Integer noFollowUpReconsultCnt;
}
