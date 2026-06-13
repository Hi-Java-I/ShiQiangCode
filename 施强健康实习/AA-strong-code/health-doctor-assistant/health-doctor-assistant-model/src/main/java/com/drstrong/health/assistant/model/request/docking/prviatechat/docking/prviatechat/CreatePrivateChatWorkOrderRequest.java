package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import com.drstrong.health.assistant.model.request.docking.prviatechat.CreateWorkOrderRequest;
import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 私聊工单请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 11:38.
 */
@Data
@ApiModel("私聊工单请求")
public class CreatePrivateChatWorkOrderRequest extends CreateWorkOrderRequest<PrivateChatContent> implements WorkOrderEventRequest {

    @ApiModelProperty(value = "私聊工单事件,可传值：1:BD回复患者私聊消息超时;2:BD处理回复工单超时;5:换绑BD;", required = true)
    private Integer eventType;

    @ApiModelProperty(value = "工单类型，可传值：1:BD私聊回复工单;2:医助跟进工单;", required = true)
    private Integer type;

    @ApiModelProperty(value = "工单id，创建BD私聊回复工单时不需要，创建医助跟进工单时需要")
    private Long workOrderId;

    @ApiModelProperty(value = "关联的私聊工单id，当创建工单类型为医助跟进工单时，必传")
    private Long relatePrivateChatWorkOrderId;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;

    @ApiModelProperty("扩展信息")
    protected ExtraInfo extraInfo;

//    @ApiModelProperty(hidden = true)
//    private transient Integer businessType = WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode();
//
//    @ApiModelProperty(hidden = true)
//    private transient Integer source = WorkOrderSource.SYSTEM.getCode();

    @ApiModelProperty(hidden = true)
    protected Long belongUserId;


    @Data
    public static class ExtraInfo implements Serializable {
        @ApiModelProperty("环信消息id")
        private Long msgId;
        @ApiModelProperty("患者ID")
        private Long ucPatientId;
        @ApiModelProperty("患者姓名")
        private String ucPatientName;
        @ApiModelProperty("医生ID")
        private Long ucDoctorId;
        @ApiModelProperty("医生姓名")
        private String ucDoctorName;
        @ApiModelProperty("bdID")
        private Long ucBDId;
        @ApiModelProperty("bd姓名")
        private String ucBDName;
        @ApiModelProperty("工单受理者ID")
        private Long acceptorId;
        @ApiModelProperty("工单受理者姓名")
        private String acceptorName;
        @ApiModelProperty("创建私聊工单的超时时间，单位：秒")
        private Long sessionTimeoutSeconds;
        @ApiModelProperty("创建私聊工单的超时时间，单位：秒")
        private String messageId;
    }
}
