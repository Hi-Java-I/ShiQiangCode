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
@ApiModel("推荐处方审核未通过工单完成事件请求")
public class PrescriptionRecomDeniedCompleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心医生id")
    private Long ucDoctorId;

    @ApiModelProperty("推荐处方编号")
    private String prescriptionRecomSn;

    @ApiModelProperty("内容")
    private WorkOrderContent content;

}
