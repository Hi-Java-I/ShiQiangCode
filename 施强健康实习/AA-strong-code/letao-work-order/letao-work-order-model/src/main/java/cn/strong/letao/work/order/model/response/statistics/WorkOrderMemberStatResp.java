package cn.strong.letao.work.order.model.response.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 * 2023/3/30 10:10
 */
@ApiModel("成员工单统计")
@Data
public class WorkOrderMemberStatResp implements Serializable {
    @ApiModelProperty("用户id")
    private Long userId;
    @ApiModelProperty("用户姓名")
    private String userName;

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
}
