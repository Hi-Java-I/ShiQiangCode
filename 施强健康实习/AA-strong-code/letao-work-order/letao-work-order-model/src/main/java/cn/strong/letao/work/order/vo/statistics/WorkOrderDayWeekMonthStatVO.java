package cn.strong.letao.work.order.vo.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @date 2022/10/9 10:08
 */
@ApiModel("乐桃工单统计日周月 VO")
@Data
public class WorkOrderDayWeekMonthStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户类型（1-BD 2-三级部门（最小层级部门））")
    private Integer userType;

    @ApiModelProperty("新增工单数量")
    private Integer createWorkOrderCnt;

    @ApiModelProperty("已完成工单数量")
    private Integer completedWorkOrderCnt;

    @ApiModelProperty("已失效工单数量")
    private Integer invalidWorkOrderCnt;

    @ApiModelProperty("已过期工单数量")
    private Integer expiredWorkOrderCnt;

    @ApiModelProperty("待处理工单数量")
    private Integer pendingWorkOrderCnt;

    @ApiModelProperty("处理中工单数量")
    private Integer processingWorkOrderCnt;

    @ApiModelProperty("时间类型（1-日 2-周 3-月）")
    private Integer statType;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天)")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDate;

    @ApiModelProperty("业务类型 1:私聊工单 2:建档")
    private Integer businessType;

}
