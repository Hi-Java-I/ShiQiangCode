package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/3/21 14:01
 */
@Data
@ApiModel("续方申请")
public class RenewalApplicationCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;
}
