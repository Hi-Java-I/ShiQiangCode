package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/28 11:58
 */
@Data
@ApiModel("痕迹详情")
public class ProcessTraceDetailVo {
    // 痕迹类型（1三方会话 2医生私聊 3患者私聊 4医生虚拟电话 5患者虚拟电话 6BD虚拟电话）
    @ApiModelProperty("痕迹类型")
    private Integer traceType;

    // 是否触达医生
    @ApiModelProperty("是否触达医生")
    private Boolean isReachDoctor = false;

    // 是否触达患者
    @ApiModelProperty("是否触达患者")
    private Boolean isReachPatient = false;

    // 是否触达BD
    @ApiModelProperty("是否触达BD")
    private Boolean isReachBd = false;

    // 如果是im处理痕迹，那就是发送的第一条消息的id，如果是通话，那就是通话的id
    @ApiModelProperty("消息id 或者 通话id")
    private String id;
}
