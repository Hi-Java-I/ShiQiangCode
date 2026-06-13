package com.drstrong.health.common.response.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ImSearchMsgTextResponse {

    @ApiModelProperty("消息内容实体类")
    private ChatRecordVO msgSimpleInfoResponse;

    @ApiModelProperty("发送人信息")
    private MessageSendInfoResponse messageSendInfoResponse;

//    @ApiModelProperty("群组信息")
//    private ImSearchGroupSimpleResponse groupSimpleResponse;

}


