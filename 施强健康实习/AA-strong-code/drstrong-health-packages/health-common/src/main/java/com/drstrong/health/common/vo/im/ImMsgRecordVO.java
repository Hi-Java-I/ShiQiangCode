package com.drstrong.health.common.vo.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/11/14 11:00
 * @ClassName: ImMsgRecordVO
 * @Description : IM消息记录VO类（参照ChatRecordVO类）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImMsgRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息的 ID
     */
    @ApiModelProperty(value = "消息的 ID",required = true)
    private Long msgId;

    /**
     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
     * @see com.drstrong.health.common.enums.MsgTypeEnum
     */
    @ApiModelProperty(value = "业务消息类型，具体见 MsgTypeEnum 枚举类 code",required = true)
    private Integer msgType;

    /**
     * 消息状态 0：正常  -1 撤回
     */
    @ApiModelProperty(value = "消息状态 0：正常  -1 撤回",required = true)
    private Integer msgStatus;

    /**
     * chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调
     */
    @ApiModelProperty(value = "chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调",required = true)
    private String chatType;

    /**
     * 消息的发送方
     */
    @ApiModelProperty(value = "消息的发送方",required = true)
    private String from;

    /**
     * 消息的接收方 groupId
     */
    @ApiModelProperty(value = "消息的接收方 groupId",required = true)
    private String to;

    /**
     * 环信接收到此消息的时间戳
     */
    @ApiModelProperty(value = "环信接收到此消息的时间戳",required = true)
    private Long timestamp;

    /**
     * 撤回时间
     */
    @ApiModelProperty(value = "撤回此消息的时间戳",required = false)
    private long recallTimestamp;

    /**
     * 自定义扩展属性
     */
    @ApiModelProperty(value = "自定义扩展属性",required = true)
    private Map<String, Object> ext;

    @ApiModelProperty(value = "消息体内",required = true)
    private Map<String, Object> bodies;

    /**
     * 群成员快照ID
     */
    private String groupMemberSnapshotId;

    /**
     * 消息的接受人
     */
    @ApiModelProperty(value = "消息接受人的环信ID",required = true)
    private List<String> msgRecipients;

    /**
     * 消息的已读人
     */
    @ApiModelProperty(value = "消息已读人")
    private List<MsgReaderInfoVo> readers;

    /**
     * 消息的追读人
     */
    @ApiModelProperty(value = "消息的追读人")
    private List<MsgReaderInfoVo> extraReaders;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MsgReaderInfoVo implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 1 医生，0患者，6销售，7 医助
         */
        private Integer identityType;

        /**
         * 用户中心ID
         */
        private Long ucUserId;

        /**
         * 环信ID
         */
        private String emUserId;

        /**
         * 用户姓名
         */
        private String userName;

        /**
         * 头像地址
         */
        private String headUrl;
    }
}

