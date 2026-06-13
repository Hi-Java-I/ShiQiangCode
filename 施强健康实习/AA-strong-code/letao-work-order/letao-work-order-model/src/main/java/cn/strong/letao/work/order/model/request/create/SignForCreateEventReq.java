package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/7/1 17:03
 */
@Data
public class SignForCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
