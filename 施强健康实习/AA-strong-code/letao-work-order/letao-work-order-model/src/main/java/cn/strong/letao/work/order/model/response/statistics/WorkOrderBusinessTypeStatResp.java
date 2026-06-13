package cn.strong.letao.work.order.model.response.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author wangjie
 * 2023/3/29 17:06
 */
@ApiModel("不同类型工单统计数据")
@Data
public class WorkOrderBusinessTypeStatResp implements Serializable {
    @ApiModelProperty("工单类型（1-私聊工单 2-建档工单 5-待支付 13-续方）")
    private Integer businessType;

    @ApiModelProperty("该工单类型的数量")
    private Integer workOrderCnt=0;

    @ApiModelProperty("已超时-数量")
    private Integer overtimeWorkOrderCnt = 0;
    @ApiModelProperty("未超时-数量")
    private Integer noOvertimeWorkOrderCnt = 0;

    @ApiModelProperty("已完成-数量")
    private Integer completedWorkOrderCnt = 0;

    @ApiModelProperty("已失效未沟通-数量")
    private Integer invalidNoCommunicateCnt = 0;
    @ApiModelProperty("已失效已沟通-数量")
    private Integer invalidCommunicateCnt = 0;

    @ApiModelProperty("人员详情")
    List<WorkOrderMemberStatResp> workOrderMemberStatList;
}
