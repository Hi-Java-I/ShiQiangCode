package com.drstrong.health.im.domain.vo;

import com.drstrong.health.im.domain.mongo.MessageOperationUserInfo;
import com.drstrong.health.im.domain.mongo.ReadStatus;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description: 环信群聊基本信息
 * @author: xushaohua
 * @date: 2021-8-19
 */
@Data
@Accessors(chain = true)
public class ChatRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息的 ID
     */
    @ApiModelProperty(value = "消息的 ID", required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long msgId;

    /**
     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
     */
    @ApiModelProperty(value = "业务消息类型，具体见 MsgTypeEnum 枚举类 code", required = true)
    private Integer msgType;

    /**
     * 消息状态 0：正常  -1 撤回
     */
    @ApiModelProperty(value = "消息状态 0：正常  -1 撤回", required = true)
    private Integer msgStatus;

    /**
     * chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调
     */
    @ApiModelProperty(value = "chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调", required = true)
    private String chatType;

    /**
     * 消息的发送方
     */
    @ApiModelProperty(value = "消息的发送方", required = true)
    private String from;

    @ApiModelProperty("消息的发送方的角色")
    private Integer fromIdentityType;

    /**
     * 消息的接收方 groupId
     */
    @ApiModelProperty(value = "消息的接收方 groupId", required = true)
    private String to;

    /**
     * 环信接收到此消息的时间戳
     */
    @ApiModelProperty(value = "环信接收到此消息的时间戳", required = true)
    private Long timestamp;

    /**
     * 撤回时间
     */
    @ApiModelProperty(value = "撤回此消息的时间戳", required = false)
    private long recallTimestamp;

    /**
     * 自定义扩展属性
     */
    @ApiModelProperty(value = "自定义扩展属性", required = true)
    private Map<String, Object> ext;

    private ReadStatus readStatus;

    /**
     * 消息体，不同类型的返回不一样
     * 文本类型消息
     * "bodies": [
     * {
     * "msg":"welcome to easemob!",
     * "type":"txt"
     * }
     * ]
     * <p>
     * 图片类型消息:"bodies": [
     * {
     * "file_length":128827, // 图片附件大小（单位：字节）
     * "filename":"test1.jpg",
     * "secret":"DRGM8OZrEeO1vafuJSo2IjHBeK", //在上传图片后会返回字符串，只有含有secret才能够下载此图片
     * "size":{"height":1325,"width":746},
     * "type":"img",
     * "url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/65e54a4a-fd0b-11e3-b821-ebde7b50cc4b",
     * // 上传图片消息地址，在上传成功后会返回UUID
     * }
     * ]
     * <p>
     * 地址位置类型消息: "bodies": [
     * {
     * "addr":"西城区西便门桥 ",
     * "lat":39.9053, // 纬度
     * "lng":116.36302, // 经度
     * "type":"loc"
     * }
     * ]
     * <p>
     * 语音类型消息: "bodies": [
     * {
     * "file_length":6630,
     * "filename":"test1.amr",
     * "length":10, // 语音时间（单位：秒）
     * "secret":"DRGM8OZrEeO1vafuJSo2IjHBeKlIhDp0GCnFu54xOF3M6KLr",
     * "type":"audio",
     * "url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/0637e55a-f606-11e3-ba23-51f25fd1215b"
     * }
     * ]
     * <p>
     * 视频类型消息:
     * "bodies": [
     * {
     * "file_length": 58103,
     * "filename": "1418105136313.mp4",
     * "length": 10,
     * "secret": "VfEpSmSvEeS7yU8dwa9rAQc-DIL2HhmpujTNfSTsrDt6eNb_",
     * "size":{"height":480,"width":360},
     * "thumb": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/67279b20-7f69-11e4-8eee-21d3334b3a97",
     * "thumb_secret": "ZyebKn9pEeSSfY03ROk7ND24zUf74s7HpPN1oMV-1JxN2O2I",
     * "type": "video",
     * "url": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/671dfe30-7f69-11e4-ba67-8fef0d502f46"
     * }
     * ]
     * <p>
     * 文件类型消息:  "bodies": [
     * {
     * "file_length":3279,
     * "filename":"record.md",
     * "secret":"2RNXCgeeEee2caV-fSQ1btZXJH4cgr2admVXn560He2PD3RX",
     * "type":"file",
     * "url":"https://a1.easemob.com/sxqxwdong/mychatdemo/chatfiles/d9135700-079e-11e7-b000-a7039876610f"
     * }
     * ]
     */
    @ApiModelProperty(value = "消息体内", required = true)
    private Map<String, Object> bodies;

    /**
     * 群成员快照ID
     */
    private String groupMemberSnapshotId;

    /**
     * 消息的接受人
     */
    @ApiModelProperty(value = "消息接受人的环信ID", required = true)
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

    @ApiModelProperty(value = "操作消息的用户信息汇总")
    private List<MessageOperationUserInfo> operationUsers;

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

    @Override
    public String toString() {
        return "ChatRecordVO{" +
                "msgId=" + msgId +
                ", msgType=" + msgType +
                ", chatType=" + chatType +
                ", from=" + from +
                ", to=" + to +
                ", timestamp=" + timestamp +
                ", date=" + (timestamp == null ? "" : new Date(timestamp)) +
                '}';
    }
}
