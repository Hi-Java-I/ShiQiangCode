package com.drstrong.health.common.request.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiOcrRequest {

    @ApiModelProperty("识别文本")
    private String text;

}
