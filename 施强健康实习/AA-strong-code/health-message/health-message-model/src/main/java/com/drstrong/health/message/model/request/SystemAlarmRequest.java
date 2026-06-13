package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 企微报警request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:07 2025/11/26
 * @description ：企微报警request
 */
@Data
@Accessors(chain = true)
@ApiModel("企微报警请求")
public class SystemAlarmRequest {

    /**
     * 服务名
     */
    @ApiModelProperty("服务名")
    private String serviceName;
    /**
     * 任务名称
     */
    @ApiModelProperty("任务名称")
    private String taskName;
    /**
     * 时间
     */
    @ApiModelProperty("时间")
    private Date taskTime;
    /**
     * 错误信息
     */
    @ApiModelProperty("错误信息")
    private String errorMsg;
    /**
     * 重试次数
     */
    @ApiModelProperty("重试次数")
    private Integer retryTimes;
}