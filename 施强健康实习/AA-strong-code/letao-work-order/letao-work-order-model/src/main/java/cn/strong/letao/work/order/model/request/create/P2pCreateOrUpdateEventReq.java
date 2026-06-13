package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.AuthWorkOrderEventReq;
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 点对点工单编辑 请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class P2pCreateOrUpdateEventReq extends AuthWorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单id，编辑工单时有值")
    private Long workOrderId;

    @ApiModelProperty(value = "工单标题", required = true)
    private String title;

    @ApiModelProperty(value = "工单业务类型", required = true)
    private Integer businessType;

    @ApiModelProperty(value = "工单等级，10:低;20:中;30:高;", required = true)
    protected Integer priority;

    @ApiModelProperty(value = "接收人的用户ID", required = true)
    protected Long belongUserId;

    @ApiModelProperty(value = "工单开始时间，格式：yyyy-MM-dd hh:mm:ss")
    protected LocalDateTime startTime;

    @ApiModelProperty(value = "工单超时时间，格式：yyyy-MM-dd hh:mm:ss")
    protected LocalDateTime timeoutTime;

    @ApiModelProperty(value = "工单备注")
    protected String remark;

    @ApiModelProperty("扩展信息")
    private CustomExtraInfo extraInfo;

}
