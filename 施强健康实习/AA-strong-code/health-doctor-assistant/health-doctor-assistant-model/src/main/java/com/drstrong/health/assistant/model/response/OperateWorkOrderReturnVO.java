package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title OperateWorkOrderReturnVO
 * @description
 * @create 2023/11/19
 */
@Data
public class OperateWorkOrderReturnVO {

    @ApiModelProperty("弹框消息")
    private String tipMessage;

}
