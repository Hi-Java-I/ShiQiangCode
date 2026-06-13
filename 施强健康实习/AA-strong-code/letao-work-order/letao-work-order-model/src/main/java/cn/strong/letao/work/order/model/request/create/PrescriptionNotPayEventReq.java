package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 处方待支付事件--创建待支付工单
 */
@Data
public class PrescriptionNotPayEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;
}
