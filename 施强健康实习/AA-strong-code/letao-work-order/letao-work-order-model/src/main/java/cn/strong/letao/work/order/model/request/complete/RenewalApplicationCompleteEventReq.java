package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/3/21 14:25
 */
@Data
@ApiModel("续方申请完成")
public class RenewalApplicationCompleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("工单ID")
    private Long workOrderId;
    @ApiModelProperty("续方申请id")
    private Long medicationRequireId;
    @ApiModelProperty("1.BD点击取消续方申请 2.医生同意/拒绝该续方申请")
    private Integer completeType;

}
