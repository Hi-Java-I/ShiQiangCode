package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 随访结束事件
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowUpEndEventReq extends WorkOrderEventReq {
    @ApiModelProperty("处方编号")
    private String serialNumber;
}
