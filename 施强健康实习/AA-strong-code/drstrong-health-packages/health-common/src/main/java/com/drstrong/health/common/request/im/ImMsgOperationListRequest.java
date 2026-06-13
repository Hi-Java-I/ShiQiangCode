package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("IM消息消息操作统计查询")
public class ImMsgOperationListRequest implements Serializable {
    private static final long serialVersionUID = 202512041603523523L;

    @ApiModelProperty("群聊Id（三方、医生私聊、患者私聊）")
    private String groupId;

    @ApiModelProperty("最后操作类型：0-无操作，1-点赞，2-点踩，3-撤回")
    private Integer lastOperationType;

    @ApiModelProperty("最后操作时间-开始时间")
    private Date lastOperationStartTime;

    @ApiModelProperty("最后操作时间-结束时间")
    private Date lastOperationEndTime;

    @ApiModelProperty("查询条数")
    private Integer limitNum;
}
