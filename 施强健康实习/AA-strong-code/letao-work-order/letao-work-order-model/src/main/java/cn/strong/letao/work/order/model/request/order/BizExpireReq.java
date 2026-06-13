package cn.strong.letao.work.order.model.request.order;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * @author Mars
 * @date 2024/6/24 9:50
 */
@ApiModel("工单过期请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class BizExpireReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "允许过期的白名单状态列表")
    private Set<Integer> whiteStates;

    @ApiModelProperty(value = "工单记录内容")
    private WorkOrderContent content;

}
