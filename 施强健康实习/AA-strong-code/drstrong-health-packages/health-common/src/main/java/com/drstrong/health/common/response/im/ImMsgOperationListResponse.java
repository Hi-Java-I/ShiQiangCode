package com.drstrong.health.common.response.im;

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
public class ImMsgOperationListResponse implements Serializable {
    private static final long serialVersionUID = 202512041608523523L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("消息唯一ID")
    private Long msgId;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("患者UCID")
    private Long ucPatientId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("最后操作时间")
    private Date lastOperationTime;

    @ApiModelProperty("最后操作类型：0-无操作，1-点赞，2-点踩，3-撤回")
    private Integer lastOperationType;

}
