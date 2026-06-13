package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author Mars
 * @date 2023/8/23 9:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AutoCompleteEventReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单id不能为空")
    @ApiModelProperty("工单id")
    private Long workOrderId;

}
