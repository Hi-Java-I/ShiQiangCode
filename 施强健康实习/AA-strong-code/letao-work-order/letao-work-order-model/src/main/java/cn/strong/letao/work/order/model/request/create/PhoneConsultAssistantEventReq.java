package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 电话问诊健管工单创建request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:48 2025/11/18
 * @description ：电话问诊健管工单创建request
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PhoneConsultAssistantEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
