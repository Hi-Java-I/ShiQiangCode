package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("挂起工单请求类")
public class SuspendResponse {

    public static final String DEFAULT_TITLE = "工单挂起超量";
    public static final String DEFAULT_MESSAGE = "工单挂起仅支持%d个工单，如需新增挂起工单，可取消部分挂起工单。";

    @ApiModelProperty(value = "返回结果")
    private Boolean result = true;

    @ApiModelProperty("提示语title")
    private String title;

    @ApiModelProperty("提示语文案")
    private String message;

}
