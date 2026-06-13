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
@ApiModel("工单修改请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class BizUpdateReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "失效的工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "工单备注")
    private String remark;

    @ApiModelProperty(value = "工单记录内容")
    private WorkOrderContent content;

}
