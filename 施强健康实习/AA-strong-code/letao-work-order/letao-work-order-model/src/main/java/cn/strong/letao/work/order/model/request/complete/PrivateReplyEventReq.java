package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author wangjie
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("私聊回复事件")
public class PrivateReplyEventReq extends WorkOrderEventReq {

    private static final long serialVersionUID = 1L;

    /**
     * @see cn.strong.letao.work.order.constants.health.PrivateReplyType
     */
    @ApiModelProperty("回复类型：1-销售；2-医助；3-患者所有消息撤回")
    private Integer type;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("工单内容")
    private WorkOrderContent content;
}
