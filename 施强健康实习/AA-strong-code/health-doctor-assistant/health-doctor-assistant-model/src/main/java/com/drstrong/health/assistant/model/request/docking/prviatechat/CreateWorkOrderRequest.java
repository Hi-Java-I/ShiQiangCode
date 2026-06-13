package com.drstrong.health.assistant.model.request.docking.prviatechat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 创建工单请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/11 17:29.
 */
@Data
@ApiModel("创建工单请求")
public class CreateWorkOrderRequest<C> implements WorkOrderEventRequest, Serializable {

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("事件类型")
    private Integer eventType;

    @ApiModelProperty(value = "工单分组ID")
    protected String groupId;

    @ApiModelProperty(value = "工单分组类型")
    protected Integer groupType;

    @ApiModelProperty(value = "关联业务类型", required = true)
    protected Integer businessType;

    @ApiModelProperty(value = "工单类型", required = true)
    protected Integer type;

    @ApiModelProperty(value = "工单等级，10:低;20:中;30:高;", required = true)
    protected Integer priority;

    @ApiModelProperty(value = "标题", required = true)
    protected String title;

    @ApiModelProperty("工单来源，1:系统;2:个人;")
    protected Integer source;

    @ApiModelProperty(value = "工单所属用户id", required = true)
    protected Long belongUserId;

    @ApiModelProperty(value = "工单记录内容", required = true)
    protected C content;

    @ApiModelProperty(value = "工单备注")
    protected String remark;

    @ApiModelProperty(value = "工单创建时间，格式：yyyy-MM-dd hh:mm:ss", required = true)
    protected LocalDateTime createTime;

    @ApiModelProperty(value = "工单超时时间（为空表示无超时时间），格式：yyyy-MM-dd hh:mm:ss")
    protected LocalDateTime timeoutTime;


}
