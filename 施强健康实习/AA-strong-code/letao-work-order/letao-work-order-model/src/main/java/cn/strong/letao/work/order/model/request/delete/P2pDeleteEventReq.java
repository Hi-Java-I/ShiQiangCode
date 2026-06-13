package cn.strong.letao.work.order.model.request.delete;

import cn.strong.letao.work.order.model.request.base.AuthWorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 点对点工单删除 请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class P2pDeleteEventReq extends AuthWorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

}
