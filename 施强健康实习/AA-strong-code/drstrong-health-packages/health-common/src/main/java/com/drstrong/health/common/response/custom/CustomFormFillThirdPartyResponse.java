package com.drstrong.health.common.response.custom;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName CustomFormFillThirdPartyRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/30 11:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomFormFillThirdPartyResponse implements Serializable {
    private static final long serialVersionUID = 202507301142523523L;

    @ApiModelProperty(value = "活动项目量表关联表id")
    private Long scaleRecordId;

    @ApiModelProperty(value = "关联量表结果id")
    private Long scaleResultId;
}
