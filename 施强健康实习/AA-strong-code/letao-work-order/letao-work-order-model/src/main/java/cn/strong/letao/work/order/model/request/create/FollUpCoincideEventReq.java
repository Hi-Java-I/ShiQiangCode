package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 随访计划重合事件
 * @author ：jiangHaoTing
 * @date ：2022/9/17 13:37
 */
@Data
public class FollUpCoincideEventReq extends CreateWorkOrderRequest<WorkOrderContent>  {

    @ApiModelProperty("扩展信息")
    protected HealthExtraInfo extraInfo;

}
