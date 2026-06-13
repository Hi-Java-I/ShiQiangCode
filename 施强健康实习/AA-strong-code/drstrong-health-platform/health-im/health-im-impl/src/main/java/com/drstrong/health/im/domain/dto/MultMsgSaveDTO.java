package com.drstrong.health.im.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("MultMsgSaveDTO")
public class MultMsgSaveDTO {
    @ApiModelProperty(value = "消息接收者",required = true)
    @NotBlank(message = "消息接收者不能为空")
    private String to;

    @ApiModelProperty(value = "消息id列表",required = true)
    @NotEmpty(message = "消息id列表不能为空")
    private List<Long> msgIds;

    @ApiModelProperty(value = "消息来源",required = true)
    @NotBlank(message = "消息来源不能为空")
    private String resource;

    @ApiModelProperty(value = "消息来源类型：1群聊、2单聊",required = true)
    @NotNull(message = "消息来源类型不能为空")
    private Integer resourceType;

}
