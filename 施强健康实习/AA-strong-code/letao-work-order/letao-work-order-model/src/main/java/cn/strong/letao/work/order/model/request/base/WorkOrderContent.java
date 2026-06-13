package cn.strong.letao.work.order.model.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 工单内容
 */
@Data
public class WorkOrderContent implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "私聊会话id", required = true)
    private String sessionId;
    @ApiModelProperty(value = "标题", required = true)
    private String title;
    @ApiModelProperty(value = "用户信息，事件的触发者", notes = "事件为【回复患者消息超时】，为患者\n事件为【处理超时，处理】，为处理中；其他完成事件，表示完成者", required = true)
    private User user;
    @ApiModelProperty(value = "消息列表，取事件触发时最多前5条聊天内容", required = true)
    private List<Message> messages;
    @ApiModelProperty(value = "患者名称", required = true)
    private String patientName;

    @ApiModelProperty("操作时间")
    private Date operateTime;

    @ApiModelProperty("需处理人名称(流转对象)")
    private String processorName;

    @ApiModelProperty("操作行为")
    private Integer operateAction;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("操作账号")
    private String operateAccount;

    @ApiModelProperty("操作人ERP档案号")
    private String operateErpSn;

    @ApiModelProperty("原因")
    private String reason;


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
