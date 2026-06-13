package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 签收工单创建请求参数
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SignCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    @ApiModelProperty("扩展信息")
    protected HealthExtraInfo extraInfo;
}
