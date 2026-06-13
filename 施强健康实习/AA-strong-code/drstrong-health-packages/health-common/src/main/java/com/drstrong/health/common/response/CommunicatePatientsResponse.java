package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommunicatePatientsResponse {

    @ApiModelProperty(value = "问诊id")
    private Long consultId;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty("是否库存不足")
    private Boolean inventoryNotEnoughFlag;
}
