package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Author Zan
 * @Create 2025/4/17 15:06
 * @ClassName: GenericMessageMsg
 * @Description : 通用消息消息体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class GenericMessageMsg extends BaseMessage {

    @ApiModelProperty("系统内通知")
    private String notice;

    @ApiModelProperty("推送内容")
    private String content;

    @ApiModelProperty("消息的跳转链接，非必填")
    private String messageJumpUrl;

    @ApiModelProperty("系统消息类型，1账户动态，2诊后随访结果，参照com.drstrong.health.common.enums.MessagePushTypeEnum")
    private Integer type;

    @ApiModelProperty("扩展字段，业务相关ID")
    private Long recordId;

    @ApiModelProperty("当前医生ID")
    private Long doctorId;
}
