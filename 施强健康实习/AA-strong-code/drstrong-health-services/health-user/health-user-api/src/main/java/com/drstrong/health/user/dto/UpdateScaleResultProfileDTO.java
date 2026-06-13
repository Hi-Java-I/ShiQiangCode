package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/31 15:20
 * @ClassName: UpdateScaleResultProfileDTO
 * @Description : 修改量表结果就诊人信息DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateScaleResultProfileDTO {

    @ApiModelProperty("量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;
}
