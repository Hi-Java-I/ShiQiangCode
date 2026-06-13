package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 建档工单请求
 */
@Data
public class BuildRecordCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> implements Serializable {

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;



}
