package cn.strong.letao.work.order.model.request.prviatechat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 私聊消息内容.
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/11 17:45.
 */
@Data
public class PrivateChatContent implements Serializable {
    @ApiModelProperty(value = "私聊会话id", required = true)
    private String sessionId;
    @ApiModelProperty(value = "标题", required = true)
    private String title;
    @ApiModelProperty(value = "用户信息，事件的触发者", notes = "事件为【BD回复患者私聊消息超时】，为患者\n事件为【BD处理回复工单超时】，为BD；其他完成事件，表示完成者", required = true)
    private User user;
    @ApiModelProperty(value = "消息列表，取事件触发时最多前5条聊天内容", required = true)
    private List<Message> messages;
    @ApiModelProperty(value = "患者名称", required = true)
    private String patientName;
    private String processorName;


    @Data
    public static class User implements Serializable {
        @ApiModelProperty(value = "用户id，ERP档案号", required = true)
        private String userId;
        @ApiModelProperty(value = "用户名", required = true)
        private String username;
        @ApiModelProperty(value = "用户角色，可选值 1:患者;2:BD;3:医助;", required = true)
        private Integer roleType;
        @ApiModelProperty(value = "用户头像", required = true)
        private String avatar;
    }

    @Data
    public static class Message implements Serializable {
        @ApiModelProperty(value = "消息ID")
        private String msgId;
        @ApiModelProperty(value = "消息发送者", required = true)
        private String username;
        @ApiModelProperty(value = "消息发送者角色，可选值 1:患者;2:BD;3:医助;", required = true)
        private String roleId;
        @ApiModelProperty(value = "消息内容，类型为文本时有值")
        private String content;
        @ApiModelProperty(value = "消息类型，可选值 txt:文本;img:图片;audio:语音;video:视频;", required = true)
        private String type;
        @ApiModelProperty(value = "媒体类消息url，类型为图片、语音、视频时有值")
        private String url;
        @ApiModelProperty(value = "媒体类消息的时长，类型为语音、视频时有值")
        private Integer duration;
        @ApiModelProperty(value = "消息发送时间，格式：yyyy-MM-dd hh:mm:ss", required = true)
        private LocalDateTime createTime;
    }

}
