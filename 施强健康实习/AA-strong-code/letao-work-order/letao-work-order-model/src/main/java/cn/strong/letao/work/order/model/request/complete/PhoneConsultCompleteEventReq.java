package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 医生电话问诊完成req
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 09:47 2025/11/19
 * @description ：医生电话问诊完成req
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PhoneConsultCompleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("问诊ID")
    private Long cureConsultId;

    @ApiModelProperty("该工单业务类型下的完成类型，具体值由调用方决定")
    private Integer completeType;
}
