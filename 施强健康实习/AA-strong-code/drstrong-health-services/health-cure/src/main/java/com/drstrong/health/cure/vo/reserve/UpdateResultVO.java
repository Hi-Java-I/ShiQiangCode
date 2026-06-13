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
public class UpdateResultVO {

    @ApiModelProperty(value = "返回群组groupId")
    private String groupId;
}
