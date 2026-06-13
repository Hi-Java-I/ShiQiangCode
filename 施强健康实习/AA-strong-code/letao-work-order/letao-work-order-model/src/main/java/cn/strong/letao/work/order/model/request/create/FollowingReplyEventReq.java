package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 疗效跟踪工单创建
 */
@Data
public class FollowingReplyEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

}
