package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description SkuLabelInfoVO
 * @since 2024/8/27
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SkuLabelInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("标签ID")
    private Long id;

    @ApiModelProperty("标签名称")
    private String labelName;

    @ApiModelProperty("标签Icon")
    private String icon;

}
