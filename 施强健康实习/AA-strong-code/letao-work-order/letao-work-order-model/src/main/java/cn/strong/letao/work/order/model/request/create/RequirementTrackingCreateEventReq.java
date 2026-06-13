package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/11/22 13:57
 */
@ApiModel("需求跟踪工单创建请求")
@Data
public class RequirementTrackingCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

}
