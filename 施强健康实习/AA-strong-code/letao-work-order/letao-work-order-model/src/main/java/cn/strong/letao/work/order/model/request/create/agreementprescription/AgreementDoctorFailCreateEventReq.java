package cn.strong.letao.work.order.model.request.create.agreementprescription;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.CreateWorkOrderRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 协定方医生审核不通过
 * @author wangjie
 */
@Data
@ApiModel("协定方医生审核不通过")
public class AgreementDoctorFailCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;
}
