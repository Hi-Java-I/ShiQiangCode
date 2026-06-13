package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/8/18 17:57
 */
@ApiModel("销售类型的工单创建")
@EqualsAndHashCode(callSuper = true)
@Data
public class SaleCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "扩展信息", required = true)
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号", required = true)
    private String belongUserErpSn;

}
