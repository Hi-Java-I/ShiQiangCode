package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author xushaohua
 * @since 2022/7/6
 */
@Data
@Accessors(chain = true)
public class ReserveCheckStatusVO {

    @ApiModelProperty(value = "校验通过返回true 不通过返回false")
    private boolean result;

    @ApiModelProperty(value = "不通过时 展示该提示语")
    private String message;
}
