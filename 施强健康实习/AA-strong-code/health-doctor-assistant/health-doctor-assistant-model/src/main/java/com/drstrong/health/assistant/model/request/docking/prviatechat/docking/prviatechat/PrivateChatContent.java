package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import com.drstrong.health.common.vo.im.NormalMessageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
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
    private List<NormalMessageVO> messages;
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

}
