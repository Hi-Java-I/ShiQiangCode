package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/16 15:42
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CompleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("内容")
    private WorkOrderContent content;

    @ApiModelProperty("健管工单子状态: 1-已解决 2-未解决 3-无需解决")
    private Integer completeState;

    @ApiModelProperty("是否有效 0:无效 1:有效")
    private Integer isValid;

    @ApiModelProperty("该工单业务类型下的完成类型，具体值由调用方决定")
    private Integer completeType;

    @ApiModelProperty("完成方式")
    private Integer completeWay;
}
