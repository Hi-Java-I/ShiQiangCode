package com.drstrong.health.common.response.ocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiOcrResponse {

    @ApiModelProperty("药材名")
    private String medicineName;

    @ApiModelProperty("剂量/g")
    private String dosage;
}
