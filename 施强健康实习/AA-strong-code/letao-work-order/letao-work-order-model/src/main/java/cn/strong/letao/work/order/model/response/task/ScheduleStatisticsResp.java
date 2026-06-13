package cn.strong.letao.work.order.model.response.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "日程统计响应")
public class ScheduleStatisticsResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty("已完成任务数")
    private Long completedTaskNum;

    @ApiModelProperty("超时任务数")
    private Long timeoutTaskNum;

    @ApiModelProperty("总任务数")
    private Long totalTaskNum;

}
