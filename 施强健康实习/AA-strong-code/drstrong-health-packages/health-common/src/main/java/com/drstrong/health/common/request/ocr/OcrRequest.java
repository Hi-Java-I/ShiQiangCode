package com.drstrong.health.common.request.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OcrRequest {

    @ApiModelProperty("图片地址")
    private String imgUrl;

}
