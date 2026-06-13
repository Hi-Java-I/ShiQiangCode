package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 电话问诊BD工单创建request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:46 2025/11/18
 * @description ：电话问诊BD工单创建request
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PhoneConsultBdCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {
    @ApiModelProperty("bdUcId")
    private Long bdUcId;

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
