package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/10/30 10:20
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("医助工单创建请求")
@Data
public class DaFollowCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
