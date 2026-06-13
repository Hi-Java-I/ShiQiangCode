package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 *
 * @Description
 * @Author wxy
 * @Date 2025/12/19 10:15
 **/
@Data
@Accessors(chain = true)
@ApiModel("建管推送预警请求")
public class ConstructionAlarmRequest {

    /**
     * 消息体
     */
    @ApiModelProperty("消息体")
    private String messageBody;


}
