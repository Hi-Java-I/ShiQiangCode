package com.drstrong.health.common.response.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Accessors(chain = true)
@Data
public class MessageOperationUserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "操作类型：1-点赞，2-点踩，3-撤回")
    private Integer operationType;

    @ApiModelProperty("操作人用户中心id")
    private Long ucUserId;

    @ApiModelProperty("用户角色  AccountTypeEnum 枚举类  3-BD 4-健管")
    private Integer role;

    @ApiModelProperty("操作人姓名")
    private String name;

    @ApiModelProperty("操作时间 时间戳")
    private Long operationTimestamp;

}
