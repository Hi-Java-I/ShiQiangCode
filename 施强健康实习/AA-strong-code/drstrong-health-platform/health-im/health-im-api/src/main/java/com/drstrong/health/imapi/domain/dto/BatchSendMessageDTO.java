package com.drstrong.health.imapi.domain.dto;

import com.drstrong.health.common.enums.MsgTypeEnum;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author xushaohua
 * @desc 批量发送接口
 * @date 2022-9-5
 */
@Data
@Accessors(chain = true)
@Builder
public class BatchSendMessageDTO {

    /**
     * 销售每次请求的唯一标识：emUserId_timestamp
     */
    private String requestSerialNum;

    /**
     * 发送者用户中心id
     */
    @NotNull(message = "发送者用户中心id不能为空")
    private Long ucUserId;

    /**
     * 群成员类型
     */
    @NotNull(message = "群成员类型不能为空")
    private Integer identityType;

    /**
     * 消息内容，图片、语音消息为url，文本消息为字符文本
     */
    @NotEmpty(message = "消息内容不能为空")
    private String content;

    /**
     * 群组id
     */
    @NotNull(message = "群组id不能为空")
    private List<String> groupIds;

    /**
     * 消息类型
     */
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;

    /**
     * 异步发送消息列表
     */
    private List<AsyncBatchSendMsgDTO> asyncMsgList;

}
