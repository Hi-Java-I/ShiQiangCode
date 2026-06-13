package cn.strong.letao.work.order.model.request.health;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 */
@Data
@ApiModel("预约单变更事件入参")
public class CureReserveChangeEventReq  extends WorkOrderEventReq {

    @ApiModelProperty("预约单变更类型 1:取消 2:核销")
    private Integer changeType;

    @ApiModelProperty("预约单ID")
    private Long cureReserveId;

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;



}
