package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/8/28
 */
@Data
public class CureReserveBDNumDTO {

    @ApiModelProperty("bdid")
    private Long businessId;

    @ApiModelProperty("存在预约单数")
    private Integer cureReserveNum;

}
