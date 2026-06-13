package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 随访任务失效
 * @author wangjie
 * 2023/2/8 16:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HospitalFollowInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("主表patient_followup_plan 的 ID")
    private Long patientPlanId;

    private Long ucPatientId;

}
