package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/9/9 9:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("疗效判定完成请求")
public class EffectivenessCompleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("处方ID")
    private Long prescriptionId;

    @ApiModelProperty("内容")
    private WorkOrderContent content;

}
