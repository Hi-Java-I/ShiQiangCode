package cn.strong.letao.work.order.model.request.transfer;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/20 17:38
 */
@Api("医助状态切换事件")
@Data
public class StatusChangeEventReq extends WorkOrderEventReq {

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;

    @ApiModelProperty("用户id")
    private Long belongUserId;

    @ApiModelProperty("变更类型 1:坐班中-->休息中  2:休息中-->坐班中")
    private Integer changeType;
}
