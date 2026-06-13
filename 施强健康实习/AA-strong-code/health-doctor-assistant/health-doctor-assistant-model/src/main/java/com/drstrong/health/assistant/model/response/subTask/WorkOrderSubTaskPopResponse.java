package com.drstrong.health.assistant.model.response.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WorkOrderSubTaskPopResponse
 * @Description
 * @Author xuchenkang
 * @Date 2024/8/27 10:49
 */
@Data
public class WorkOrderSubTaskPopResponse implements Serializable {
    private static final long serialVersionUID = 202408271050523523L;

    @ApiModelProperty(value = "是否弹窗")
    private Boolean ifPopUpTag;

    @ApiModelProperty(value = "文案")
    private String message;
}
