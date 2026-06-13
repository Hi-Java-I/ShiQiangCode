package cn.strong.letao.work.order.model.request.order;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Set;

@ApiModel("批量挂起工单请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class BatchBizSuspendReq extends WorkOrderEventReq {

    @ApiModelProperty("挂起工单列表")
    private List<BizSuspendReq> suspendReqList;

    @ApiModelProperty(value = "工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起", required = true)
    private Integer suspendTag;

    @ApiModelProperty(value = "工单记录内容")
    private WorkOrderContent content;

}
