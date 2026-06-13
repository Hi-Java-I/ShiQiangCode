package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/9/7 13:53
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("疗效判定失效请求")
public class EffectivenessInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("处方ID")
    private Long prescriptionId;

    @ApiModelProperty("用药周期id")
    private String patientMedicationScheduleId;
}
