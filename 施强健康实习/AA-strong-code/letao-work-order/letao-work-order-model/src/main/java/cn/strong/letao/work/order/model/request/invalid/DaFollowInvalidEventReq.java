package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2024/4/24 11:09
 */
@ApiModel("健管工单失效请求对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class DaFollowInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;
}
