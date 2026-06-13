package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("代办类型")
public class EventTypeVO implements Serializable {

    @ApiModelProperty("代办类型")
    private String eventType;

    @ApiModelProperty("代办类型")
    private String eventTypeContent;
}
