package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 疗效跟踪(待推送) 创建参数
 * @author wangjie
 * 2023/2/8 9:40
 */
@Data
public class FollowingPushEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
