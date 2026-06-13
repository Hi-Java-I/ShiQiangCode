package cn.strong.letao.work.order.model.request.order;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2024/6/24 9:50
 */
@ApiModel("工单是否挂起请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class BizSuspendReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起", required = true)
    private Integer suspendTag;

    @ApiModelProperty(value = "工单记录内容")
    private WorkOrderContent content;

}
