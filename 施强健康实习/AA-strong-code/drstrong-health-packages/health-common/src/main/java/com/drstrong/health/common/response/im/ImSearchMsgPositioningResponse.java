package com.drstrong.health.common.response.im;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
public class ImSearchMsgPositioningResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int EXIST_MSG = 1;
    public static final int NOT_EXIST_MSG = 0;

    @ApiModelProperty("向上翻页 是否还有数据 0-否 1-是")
    private Integer existUpMsg = 0;

    @ApiModelProperty("向下翻页 是否还有数据 0-否 1-是")
    private Integer existDownMsg = 0;

    @ApiModelProperty("向上的msgInfos")
    private List<ChatRecordVO> pageUpMsgInfos = new ArrayList<>();

    @ApiModelProperty("定向的这条消息")
    private ChatRecordVO PositioningMsgInfo;

    @ApiModelProperty("向下的msgInfos")
    private List<ChatRecordVO> pageDownMsgInfos = new ArrayList<>();

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("消息ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long msgId;

    @ApiModelProperty("错误信息")
    private String errorMsg;

}


