package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("不同工单状态的工单数量 VO")
@Data
public class WorkOrderStateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("待处理工单数量（包括待处理、处理中）")
    private Integer pendingWorkOrderCnt = 0;

    @ApiModelProperty("已完成工单数量")
    private Integer completedWorkOrderCnt = 0;

    @ApiModelProperty("已失效工单数量")
    private Integer invalidWorkOrderCnt = 0;
}
