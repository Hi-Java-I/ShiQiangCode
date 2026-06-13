package com.drstrong.health.imapi.domain.dto;

import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;
/**
 * 主要用于调用者发送消息时，不知道群组id，但是知道医生和患者的id的情况
 *
 * doctorId和patientId字段说明：这两个字段就是业务上医生和患者的id，
 * 发送消息时会根据 医生和患者id定位到群组id
 */
@Data
@ApiModel
public class CustomMessagePatientDoctorDTO {

    /**
     * 聊天类型，users单聊，chatgroups群聊，chatrooms聊天室
     */
    @ApiModelProperty(value = "聊天类型，users单聊，chatgroups群聊，chatrooms聊天室",required = true)
    @NotNull(message = "聊天类型不能为空")
    private String chatType;
    /**
     * 发送者
     */
    @ApiModelProperty(value = "发送者")
    @NotNull(message = "发送者不能为空")
    private String from;

    /**
     * 发送者类型
     */
    @ApiModelProperty(value = "发送者类型")
    @NotNull(message = "发送者类型不能为空")
    private UserTypeEnum fromType;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生id不能为空")
    private Long doctorId;
    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    @NotNull(message = "患者id不能为空")
    private Long patientId;
    /**
     * 消息类型（业务）
     */
    @ApiModelProperty(value = "消息类型",required = true)
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;
    /**
     * 自定义消息体
     */
    @ApiModelProperty(value = "自定义消息体，key-value",required = true)
    private Map<String, Object> data;

    @ApiModelProperty(value = "群组id", required = false)
    private String groupId;

    /**
     * 扩展内容——扩展消息体
     */
    @ApiModelProperty(value = "扩展消息体，key-value",required = true)
    private Map<String, Object> extension;

}
