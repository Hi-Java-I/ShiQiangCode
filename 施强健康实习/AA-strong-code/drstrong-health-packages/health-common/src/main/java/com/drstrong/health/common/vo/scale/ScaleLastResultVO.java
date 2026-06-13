package com.drstrong.health.common.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName ScaleLastResultVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/9/11 13:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleLastResultVO implements Serializable {
    private static final long serialVersionUID = 202509111349523523L;

    @ApiModelProperty("女性协会-触达项目特性，上一量表填写结果")
    private String lastScaleResultUrl;

    @ApiModelProperty("女性协会-触达项目特性，上一量表模板")
    private Long lastScaleId;

    @ApiModelProperty("女性协会-触达项目特性，上一量表填写结果id")
    private Long lastScaleResultId;
}
