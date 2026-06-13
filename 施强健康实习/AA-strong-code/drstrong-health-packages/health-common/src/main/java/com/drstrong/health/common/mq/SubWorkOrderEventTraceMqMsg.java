package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("子待办埋点数据消息体")
public class SubWorkOrderEventTraceMqMsg extends BaseMessage {

    @ApiModelProperty("埋点事件")
    private String eventType;

    @ApiModelProperty("子待办类型")
    private String bussinessType;

    @ApiModelProperty("子待办")
    private List<SubWorkOrderInfo> subWorkOrderInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SubWorkOrderInfo implements Serializable {

        @ApiModelProperty("子待办IDS")
        private Long subTaskRecordId;

        @ApiModelProperty("子待办操作人")
        private Long eventUser;

        @ApiModelProperty("子待办操作角色")
        private Integer eventUserType;

    }

}
