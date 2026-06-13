package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;


/**
 * IM消息已读记录
 *
 * @author zhangzhenwu
 */
@Data
@Accessors(chain = true)
public class ChatReadRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;

    @ApiModelProperty("消息ID")
    private Long msgId;

    @ApiModelProperty("消息已读人")
    private List<ReadMsgMemberVO> reader;

    @ApiModelProperty("群成员快照ID")
    private String groupMemberSnapshotId;
}
