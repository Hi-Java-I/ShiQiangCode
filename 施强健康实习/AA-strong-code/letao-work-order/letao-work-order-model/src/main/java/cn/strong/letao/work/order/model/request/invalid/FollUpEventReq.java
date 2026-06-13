package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 随访计划取消事件
 * @author ：jiangHaoTing
 * @date ：2022/9/16 15:42
 */
@Data
public class FollUpEventReq extends WorkOrderEventReq {

    /**
     * 随访id
     */
    private Long follUpPlanId;
    /**
     * 随访是否重合
     */
    @ApiModelProperty("随访是否重合 0:不重合 1:重合")
    private Integer isRepeat;

}
