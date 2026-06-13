package com.drstrong.health.im.domain.dto;

import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ImGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("消息操作DTO")
public class MessageOperationDTO {

    @NotNull(message = "消息ID不能为空")
    @ApiModelProperty(value = "消息ID", required = true)
    private Long msgId;

    @ApiModelProperty(value = "操作类型：1-点赞，2-点踩，3-撤回  前端不需要传", required = false)
    private Integer operationType;

    @ApiModelProperty(value = "登录信息中获取  前端不需要传", required = false)
    private Long ucUserId;

    @ApiModelProperty(value = "登录信息中获取  前端不需要传", required = false)
    private Integer role;

    @ApiModelProperty(value = "群组详情  前端不需要传", required = false)
    private ImGroup imGroup;

    @ApiModelProperty(value = "消息详情  前端不需要传", required = false)
    private ChatRecord chatRecord;

}