package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DeleteMedicationCartRequest {

    @ApiModelProperty("业务id")
    private List<Long> businessIdList;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("用户id")
    private Long userId;
}
