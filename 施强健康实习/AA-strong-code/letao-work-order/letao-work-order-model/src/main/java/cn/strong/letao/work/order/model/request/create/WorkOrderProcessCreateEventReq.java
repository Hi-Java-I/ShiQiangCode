package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2024/7/11 10:06
 */
@ApiModel("工单处理过程创建事件请求对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class WorkOrderProcessCreateEventReq extends WorkOrderEventReq implements Serializable {

    @ApiModelProperty(value = "工单id")
    protected Long workOrderId;

    @ApiModelProperty(value = "工单记录内容")
    protected WorkOrderContent content;

}
