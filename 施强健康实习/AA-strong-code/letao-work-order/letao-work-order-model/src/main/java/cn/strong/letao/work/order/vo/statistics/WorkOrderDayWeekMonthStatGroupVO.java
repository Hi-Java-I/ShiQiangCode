package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/10/9 10:08
 */
@ApiModel("乐桃工单统计日周月分组查询 VO")
@Data
public class WorkOrderDayWeekMonthStatGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户ERP档案号")
    private String erpSn;

    @ApiModelProperty("待处理的工单数量")
    private Integer pendingWorkOrderCnt = 0;

    @ApiModelProperty("处理中的工单数量")
    private Integer processingWorkOrderCnt = 0;

    @ApiModelProperty("已完成工单数量")
    private Integer completedWorkOrderCnt = 0;

    @ApiModelProperty("已失效工单数量")
    private Integer invalidWorkOrderCnt = 0;

}
