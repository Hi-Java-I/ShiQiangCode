package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 创建工单请求
 *
 * @author wangjie
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("创建工单请求")
public class CreateWorkOrderRequest<C> extends WorkOrderEventReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单等级，10:低;20:中;30:高;", required = true)
    protected Integer priority;

    @ApiModelProperty(value = "标题")
    protected String title;

    @ApiModelProperty(value = "工单来源，1:系统;2:个人;", required = true)
    protected Integer source;

    @ApiModelProperty(value = "工单所属用户id")
    protected Long belongUserId;

    @ApiModelProperty(value = "工单记录内容")
    protected C content;

    @ApiModelProperty(value = "工单备注")
    protected String remark;


}
