package com.drstrong.health.assistant.model.request.warningTip;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title WarningTipReadRequest
 * @description
 * @create 2023/11/23
 */
@Data
@ApiModel("预警已读请求实体类")
public class WarningTipReadRequest {

    @ApiModelProperty("页码")
    private String noonFlag;

}
