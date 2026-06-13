package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MsgVO {
    /**
     * 消息id
     */
    @ApiModelProperty(value = "消息id", required = true)
    private String msgId;

    /**
     * 消息id
     */
    @ApiModelProperty(value = "批量发送 消息ids", required = true)
    private List<String> msgIds;

    /**
     * 消息类型
     */
    private Integer msgType;

    public MsgVO(String msgId) {
        this.msgId = msgId;
    }

    public MsgVO(List<String> msgIds) {
        this.msgIds = msgIds;
    }

}
