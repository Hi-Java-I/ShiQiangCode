package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;


@ApiModel("处方待购数提醒工单创建请求")
@Data
public class PrescriptionWaitPurchaseNumCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("bd对应医生未购买处方数量")
    @Deprecated
    private Map<Long, Long> bdDoctorToRecomNumMap;

    @ApiModelProperty("bdUcId")
    private Long bdUcId;

    @ApiModelProperty("医生未购买处方数量")
    private Long num;

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

}
