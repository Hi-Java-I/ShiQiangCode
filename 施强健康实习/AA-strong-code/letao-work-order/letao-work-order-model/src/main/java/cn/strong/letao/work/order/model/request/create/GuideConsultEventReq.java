package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 导诊咨询
 */
@Data
public class GuideConsultEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    @ApiModelProperty("扩展信息")
    protected HealthExtraInfo extraInfo;
}
