package com.drstrong.health.message.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageAIChatRecordEventRequest implements Serializable {

    private static final long serialVersionUID = 6272811185190921343L;

    @ApiModelProperty(value = "消息ID")
    private String msgId;

    @ApiModelProperty(value = "消息来源 0：三方群  2：患者私聊群  9：AI知识库")
    private Integer msgSourceType;

    @ApiModelProperty(value = "ai风格 0普通、1专业、2通俗")
    private Integer aiStyle;

    @ApiModelProperty(value = "是否刷新")
    private Boolean refresh;

    @ApiModelProperty(value = "问题")
    private String question;

    @ApiModelProperty(value = "引用AI内容")
    private String quoteAiContent;

    @ApiModelProperty(value = "回复内容")
    private String answerContent;

    @ApiModelProperty(value = "用户中心id")
    private Long ucUserId;

    @ApiModelProperty(value = "角色")
    private Integer role;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "0未引用,1引用")
    private Integer quote;

    @ApiModelProperty(value = "群聊Id")
    private String groupId;

    @ApiModelProperty(value = "AI版本类型，1：默认新版，2：新增患者信息版")
    private Integer aiVersionType;

    @ApiModelProperty(value = "请求环境头", hidden = true)
    private String env;

    @ApiModelProperty(value = "修改问题")
    private String modifyQuestion;
}
