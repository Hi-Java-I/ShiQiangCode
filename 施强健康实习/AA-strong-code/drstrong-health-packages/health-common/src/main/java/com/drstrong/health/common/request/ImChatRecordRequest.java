package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ImChatRecordRequest {

    @ApiModelProperty("群组ID list")
    private List<String> groupIds;
    @ApiModelProperty("发送人UC ID")
    private Long ucUserId;
    @ApiModelProperty("发送人 类型")
    private Integer userType;
    @ApiModelProperty("开始时间时间戳")
    private Long startTime;
    @ApiModelProperty("结束时间时间戳")
    private Long endTime;
    @ApiModelProperty("消息类型")
    private List<Integer> msgTypeList;
    @ApiModelProperty("消息类型(非)")
    private List<Integer> notMsgTypeList;
            
}
