package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.AuthWorkOrderEventReq;
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 点对点工单完成 请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class P2pCompleteEventReq extends AuthWorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty("内容信息")
    private CustomExtraInfo content;

}
