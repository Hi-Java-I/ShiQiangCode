package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 处方AI服务转人工-生成处方代购健管工单
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:55 2025/8/14
 * @description ：处方AI服务转人工生成健管工单
 */
@Data
public class PrescriptionCustomServiceEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
