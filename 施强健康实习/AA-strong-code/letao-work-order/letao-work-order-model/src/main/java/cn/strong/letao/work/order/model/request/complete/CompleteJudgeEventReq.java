package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/2/6 11:50
 */
@Data
public class CompleteJudgeEventReq extends WorkOrderEventReq {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("是否有效 0:无效 1:有效")
    private Integer isValid;
}
