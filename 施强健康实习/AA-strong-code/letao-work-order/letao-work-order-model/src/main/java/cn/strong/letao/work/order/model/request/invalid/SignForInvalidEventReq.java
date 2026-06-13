package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/7/1 18:00
 */
@Data
@ApiModel("签收工单失效")
public class SignForInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("处方编号")
    private String serialNumber;
    @ApiModelProperty("是否是健管失效")
    private Boolean assistantStatus=false;
}
