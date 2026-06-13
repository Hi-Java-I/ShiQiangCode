package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author zzw
 * @desc 异步批量发送消息接口
 * @date 2024-05-15
 */
@Data
@Accessors(chain = true)
public class AsyncBatchSendMsgDTO {

    /**
     * 每次批量请求的唯一标识：r_ucUserId_uuid
     */
    private String requestSerialNum;


    /**
     * 发送者用户中心id
     */
    @ApiModelProperty(value = "用户中心ID", required = true)
    @NotNull(message = "用户中心ID不能为空")
    private Long ucUserId;

    /**
     * 群成员身份类型
     */
    @ApiModelProperty(value = "群成员身份类型：1 医生、0患者、6医助、8医生辅助账号", required = true)
    @NotNull(message = "群成员身份类型不能为空")
    private Integer identityType;

    /**
     * 消息内容 文本/图片url
     */
    @ApiModelProperty(value = "消息内容 文本/图片url", required = true)
    @NotEmpty(message = "消息内容不能为空")
    private String content;

    /**
     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
     */
    @ApiModelProperty(value = "业务消息类型，具体见 MsgTypeEnum 枚举类 code", required = true)
    @NotNull(message = "业务消息类型不能为空")
    private Integer msgType;

    /**
     * 消息内容唯一编码
     */
    @ApiModelProperty(value = "消息内容唯一编码")
    private String msgIdentifier;

    /**
     * 群组id
     */
    @ApiModelProperty(value = "群组ID", required = true)
    @NotEmpty(message = "群组ID不能为空")
    private String groupId;

}
