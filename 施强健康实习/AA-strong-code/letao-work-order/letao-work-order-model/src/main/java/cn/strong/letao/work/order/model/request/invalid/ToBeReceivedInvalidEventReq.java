package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 待接诊工单失效事件
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ToBeReceivedInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
}
