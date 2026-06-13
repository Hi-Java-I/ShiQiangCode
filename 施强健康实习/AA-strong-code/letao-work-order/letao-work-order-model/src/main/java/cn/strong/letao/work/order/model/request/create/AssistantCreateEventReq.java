package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 */
@Data
@ApiModel("健管工单创建请求")
public class AssistantCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent>{
    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单类型")
    private Integer workOrderBusinessType;

    @ApiModelProperty("工单所属用户id")
    private Long belongUserId;

    @ApiModelProperty("父工单id")
    private Long parentId;

}
