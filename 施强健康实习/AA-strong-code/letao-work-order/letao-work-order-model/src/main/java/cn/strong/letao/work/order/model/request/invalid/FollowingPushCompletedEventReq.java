package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 疗效跟踪(待推送) 该阶段完成(失效)
 * @author wangjie
 * 2023/2/8 16:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowingPushCompletedEventReq extends WorkOrderEventReq {

    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;

    @ApiModelProperty("疗效跟踪第N次")
    private Integer followingTimes;


}
