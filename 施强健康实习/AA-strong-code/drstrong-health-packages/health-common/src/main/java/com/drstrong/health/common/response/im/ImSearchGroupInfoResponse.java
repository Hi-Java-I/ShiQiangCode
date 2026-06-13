package com.drstrong.health.common.response.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ImSearchGroupInfoResponse {

    //群组ID
    @ApiModelProperty("群组ID")
    private String imGroupId;

    @ApiModelProperty("群组基本信息")
    private ImSearchGroupSimpleResponse imSearchGroupSimpleResponse;

    @ApiModelProperty("匹配聊天记录条数")
    private Integer matchCount;

    @ApiModelProperty("最近匹配的消息内容")
    private ChatRecordVO latestMatchMsgInfo;

}


