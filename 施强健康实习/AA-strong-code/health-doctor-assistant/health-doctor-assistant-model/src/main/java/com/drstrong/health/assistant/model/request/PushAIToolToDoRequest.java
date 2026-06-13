package com.drstrong.health.assistant.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PushAIToolToDoRequest {

    @ApiModelProperty("erp列表")
    private List<String> erpIds;

    @ApiModelProperty("类型")
    private Integer businessType;
}
