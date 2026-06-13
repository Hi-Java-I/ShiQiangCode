package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 协定发待审核完成事件
 * @author wangjie
 */
@Data
public class AgreementCompleteEventReq extends WorkOrderEventReq {
    @ApiModelProperty("协定方编号")
    private String orderSn;

}
