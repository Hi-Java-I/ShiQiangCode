package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Accessors(chain = true)
@Data
public class ImSearchMsgPositioningRequest {

    @ApiModelProperty("向上查询条数")
    @NotNull(message = "pageUpNum 不能为空")
    @Min(value = 0, message = "pageUpNum 不能小于0")
    private Integer pageUpNum;

    /**
     * 参数必须大于等于0
     */
    @ApiModelProperty("向下查询条数")
    @NotNull(message = "pageDownNum 不能为空")
    @Min(value = 0, message = "pageDownNum 不能小于0")
    private Integer pageDownNum;

    @ApiModelProperty("消息ID")
    @NotNull(message = "msgId 不能为空")
    private Long msgId;

    @ApiModelProperty("用户中心id 前端不传该参数")
    private Long userId;

    @ApiModelProperty("用户角色 前端不传该参数")
    private Integer role;

}


