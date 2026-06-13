package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName: DoctorRegisterEventReq
 * @Description: 医生注册工单
 * @Author: yaofeng
 * @create: 2024-07-15 10:21
 **/
@Data
public class DoctorRegisterEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;
}
