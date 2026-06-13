package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Set;

@ApiModel("工单失效请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class BizInvalidReq extends WorkOrderEventReq {

    @ApiModelProperty("失效工单信息列表")
    private List<InvalidDTO> invalidList;

    @ApiModelProperty(value = "失效子状态")
    private Integer secondState;

    @ApiModelProperty(value = "失效事件类型")
    private Integer eventType;

    @ApiModelProperty(value = "工单内容")
    private WorkOrderContent content;

    @ApiModelProperty(value = "允许失效的白名单状态列表")
    private Set<Integer> whiteStates;

}
